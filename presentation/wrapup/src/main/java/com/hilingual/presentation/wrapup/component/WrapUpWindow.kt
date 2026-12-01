package com.hilingual.presentation.wrapup.component

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.hilingual.presentation.wrapup.R
import com.hilingual.presentation.wrapup.motion.LocalWrapUpMotionEnabled
import kotlinx.coroutines.delay

@Composable
internal fun WrapUpWindow(
    number: Int,
    @DrawableRes front: Int,
    @DrawableRes inside: Int,
    isOpen: Boolean,
    onClick: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
) {
    val enabled = LocalWrapUpMotionEnabled.current
    val angle = remember { Animatable(0f) }
    LaunchedEffect(isOpen, enabled) {
        if (isOpen) {
            if (enabled) angle.animateTo(105f, tween(180)) else angle.snapTo(105f)
            delay(if (number == 6) 2640 else 1440)
            if (enabled) angle.animateTo(0f, tween(180)) else angle.snapTo(0f)
            onFinished()
        } else {
            angle.animateTo(0f, tween(if (enabled) 180 else 0))
        }
    }
    Box(modifier = modifier.clickable(enabled = interactive, onClickLabel = "${number}번 창문 열기", onClick = onClick)) {
        Image(painter = painterResource(inside), contentDescription = null, modifier = Modifier.fillMaxSize())
        if (number == 6) {
            Image(
                painter = painterResource(R.drawable.img_wrapup_shutter_6_left),
                contentDescription = "6번 창문",
                modifier = Modifier.fillMaxHeight().fillMaxWidth(0.49f).graphicsLayer {
                    rotationY = -angle.value
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    cameraDistance = 320.dp.toPx()
                },
            )
            Image(
                painter = painterResource(R.drawable.img_wrapup_shutter_6_right),
                contentDescription = null,
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(0.49f).graphicsLayer {
                    rotationY = angle.value
                    transformOrigin = TransformOrigin(1f, 0.5f)
                    cameraDistance = 320.dp.toPx()
                },
            )
        } else {
            Image(
                painter = painterResource(front),
                contentDescription = "${number}번 창문",
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    rotationY = if (number in listOf(2, 3)) angle.value else -angle.value
                    transformOrigin = TransformOrigin(if (number in listOf(2, 3)) 1f else 0f, 0.5f)
                    cameraDistance = 320.dp.toPx()
                },
            )
        }
    }
}
