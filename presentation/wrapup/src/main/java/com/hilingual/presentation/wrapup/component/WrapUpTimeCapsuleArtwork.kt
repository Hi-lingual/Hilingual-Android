package com.hilingual.presentation.wrapup.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.presentation.wrapup.R
import com.hilingual.presentation.wrapup.motion.LocalWrapUpMotionEnabled
import com.hilingual.presentation.wrapup.motion.rememberWrapUpOscillation
import com.hilingual.core.designsystem.R as DesignR

@Composable
internal fun WrapUpTimeCapsuleArtwork(modifier: Modifier = Modifier) {
    val motionEnabled = LocalWrapUpMotionEnabled.current
    val first = rememberWrapUpOscillation(900)
    val second = rememberWrapUpOscillation(900, 900)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.requiredSize(327.dp, 180.dp).clipToBounds()) {
            Image(
                painter = painterResource(R.drawable.img_wrapup_capsule_body),
                contentDescription = null,
                modifier = Modifier.align(Alignment.TopStart).offset(x = 67.dp, y = 12.dp)
                    .wrapContentSize(Alignment.TopStart, unbounded = true).requiredSize(193.31.dp, 275.34.dp),
            )
            Icon(
                painter = painterResource(DesignR.drawable.img_logo_small_gray),
                contentDescription = null,
                tint = HilingualTheme.colors.white,
                modifier = Modifier.offset(x = 114.dp, y = 24.dp).requiredSize(100.dp, 25.dp),
            )
            Image(
                painter = painterResource(R.drawable.img_wrapup_envelope),
                contentDescription = null,
                modifier = Modifier.offset(x = 54.dp, y = 90.dp).requiredSize(97.53.dp, 74.dp),
            )
            Image(
                painter = painterResource(R.drawable.img_wrapup_sparkle_large),
                contentDescription = null,
                modifier = Modifier.offset(x = 281.dp, y = 74.dp).requiredSize(23.dp, 23.dp).graphicsLayer {
                    alpha = if (motionEnabled) 0.15f + first.value * 0.85f else 1f
                    scaleX = if (motionEnabled) 0.5f + first.value * 0.62f else 1f
                    scaleY = scaleX
                },
            )
            Image(
                painter = painterResource(R.drawable.img_wrapup_sparkle_small),
                contentDescription = null,
                modifier = Modifier.offset(x = 26.dp, y = 149.dp).requiredSize(15.dp, 15.dp).graphicsLayer {
                    alpha = if (motionEnabled) 0.15f + second.value * 0.85f else 1f
                    scaleX = if (motionEnabled) 0.5f + second.value * 0.62f else 1f
                    scaleY = scaleX
                },
            )
        }
    }
}
