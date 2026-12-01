package com.hilingual.presentation.wrapup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.presentation.wrapup.model.WrapUpUiModel
import com.hilingual.presentation.wrapup.motion.LocalWrapUpMotionEnabled
import com.hilingual.presentation.wrapup.motion.WrapUpStars

@Composable
internal fun WrapUpExportLayout(data: WrapUpUiModel, page: WrapUpPage, modifier: Modifier = Modifier) {
    CompositionLocalProvider(
        LocalContentColor provides HilingualTheme.colors.white,
        LocalWrapUpMotionEnabled provides false,
    ) {
        Box(
            modifier = modifier.requiredSize(360.dp, 640.dp).background(wrapUpBackground(data, page)),
        ) {
            WrapUpStars(modifier = Modifier.fillMaxSize())
            WrapUpPageContent(
                data = data,
                state = WrapUpState(page = page),
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 48.dp),
            )
        }
    }
}
