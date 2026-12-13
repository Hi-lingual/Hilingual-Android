package com.hilingual.devtools

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hilingual.core.designsystem.theme.HilingualTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
internal class DevToolsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HilingualTheme {
                DevToolsRoute()
            }
        }
    }
}
