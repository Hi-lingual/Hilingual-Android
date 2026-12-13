package com.hilingual.devtools

import android.app.Application
import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.hilingual.devtools.inspector.ComposableNameOverlay
import timber.log.Timber
import com.hilingual.core.designsystem.R as DesignSystemR

internal class DevToolsInitProvider : ContentProvider() {

    override fun onCreate(): Boolean {
        context?.let { context ->
            runCatching { registerShortcut(context) }.onFailure(Timber::e)
            if (DevToolsPreferences(context).isComposableNameVisible) {
                (context.applicationContext as? Application)?.let(ComposableNameOverlay::install)
            }
        }
        return true
    }

    private fun registerShortcut(context: Context) {
        val shortcut = ShortcutInfoCompat.Builder(context, SHORTCUT_ID)
            .setShortLabel("개발자 모드")
            .setIcon(IconCompat.createWithResource(context, DesignSystemR.drawable.ic_setting_24))
            .setIntent(Intent(context, DevToolsActivity::class.java).setAction(Intent.ACTION_VIEW))
            .build()
        ShortcutManagerCompat.pushDynamicShortcut(context, shortcut)
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = 0

    private companion object {
        const val SHORTCUT_ID = "devtools"
    }
}
