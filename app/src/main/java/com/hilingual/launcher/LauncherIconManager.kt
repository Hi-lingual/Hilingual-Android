package com.hilingual.launcher

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class LauncherIconManager @Inject constructor(@ApplicationContext context: Context) {
    private val packageManager = context.packageManager
    private val defaultLauncher = ComponentName(context.packageName, "${context.packageName}.DefaultLauncher")
    private val wrapUpLauncher = ComponentName(context.packageName, "${context.packageName}.WrapUpLauncher")

    fun updateIcon(useWrapUpIcon: Boolean): Result<Unit> = runCatching {
        val enabled = if (useWrapUpIcon) wrapUpLauncher else defaultLauncher
        val disabled = if (useWrapUpIcon) defaultLauncher else wrapUpLauncher
        if (isEnabled(enabled) && !isEnabled(disabled)) return@runCatching
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.setComponentEnabledSettings(
                listOf(
                    PackageManager.ComponentEnabledSetting(
                        enabled,
                        PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                        PackageManager.DONT_KILL_APP,
                    ),
                    PackageManager.ComponentEnabledSetting(
                        disabled,
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP,
                    ),
                ),
            )
        } else {
            packageManager.setComponentEnabledSetting(
                enabled,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
            packageManager.setComponentEnabledSetting(
                disabled,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
        }
    }

    private fun isEnabled(component: ComponentName): Boolean = when (
        packageManager.getComponentEnabledSetting(
            component,
        )
    ) {
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
        PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> component == defaultLauncher
        else -> false
    }
}
