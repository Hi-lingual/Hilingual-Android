package com.hilingual.devtools

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class DevToolsPreferences @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val preferences = context.getSharedPreferences("devtools_prefs", Context.MODE_PRIVATE)

    var isComposableNameVisible: Boolean
        get() = preferences.getBoolean(KEY_COMPOSABLE_NAME_VISIBLE, false)
        set(value) = preferences.edit(commit = true) { putBoolean(KEY_COMPOSABLE_NAME_VISIBLE, value) }

    private companion object {
        const val KEY_COMPOSABLE_NAME_VISIBLE = "is_composable_name_visible"
    }
}
