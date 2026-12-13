package com.hilingual.presentation.wrapup.component

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpWindowBackground
import com.hilingual.core.designsystem.theme.wrapUpWindowFrame
import com.hilingual.presentation.wrapup.R
import com.hilingual.presentation.wrapup.motion.LocalWrapUpMotionEnabled
import com.hilingual.presentation.wrapup.motion.WrapUpEasings
import com.hilingual.presentation.wrapup.motion.wrapUpKeyframe
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    val windowShape = when (number) {
        2 -> RoundedCornerShape(
            topStart = CornerSize(50),
            topEnd = CornerSize(50),
            bottomEnd = CornerSize(0),
            bottomStart = CornerSize(0),
        )

        3 -> CircleShape

        else -> RoundedCornerShape(2.dp)
    }
    val enabled = LocalWrapUpMotionEnabled.current
    val angle = remember { Animatable(0f) }
    val character = remember { Animatable(0f) }
    LaunchedEffect(isOpen, enabled) {
        if (isOpen) {
            kotlinx.coroutines.coroutineScope {
                launch {
                    val opening = if (number == 6) 600 else 630
                    val hold = if (number == 6) 1800 else 540
                    val ease = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
                    if (enabled) angle.animateTo(105f, tween(opening, easing = ease)) else angle.snapTo(105f)
                    if (enabled) delay(hold.toLong())
                    if (enabled) angle.animateTo(0f, tween(opening, easing = ease)) else angle.snapTo(0f)
                }
                if (number == 6) {
                    launch {
                        character.snapTo(0f)
                        character.animateTo(1f, tween(if (enabled) 3000 else 0, easing = LinearEasing))
                    }
                }
            }
            onFinished()
        } else {
            angle.animateTo(0f, tween(if (enabled) 180 else 0))
        }
    }
    Box(
        modifier = modifier.clickable(
            enabled = interactive && !isOpen,
            onClickLabel = "${number}번 창문 열기",
            onClick = onClick,
        ),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().clip(windowShape)
                .background(HilingualTheme.colors.wrapUpWindowBackground)
                .border(2.5.dp, HilingualTheme.colors.wrapUpWindowFrame, windowShape),
        ) {
            Image(
                painter = painterResource(inside),
                contentDescription = null,
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    if (number == 6) {
                        val t = if (isOpen) character.value else 0f
                        translationY =
                            wrapUpKeyframe(
                                t,
                                0f to 18f,
                                0.2f to 18f,
                                0.32f to -3f,
                                0.4f to 0f,
                                0.76f to 0f,
                                0.9f to 18f,
                                1f to 18f,
                                easing = { WrapUpEasings.EaseInOut },
                            ).dp.toPx()
                        scaleX =
                            wrapUpKeyframe(
                                t,
                                0f to 0.8f,
                                0.2f to 0.8f,
                                0.32f to 1.04f,
                                0.4f to 1f,
                                0.76f to 1f,
                                0.9f to 0.8f,
                                1f to 0.8f,
                                easing = { WrapUpEasings.EaseInOut },
                            )
                        scaleY = scaleX
                    }
                },
            )
        }
        if (number == 6) {
            // Overlap the antialiased inner edges so the closed seam stays opaque.
            Image(
                painter = painterResource(R.drawable.img_wrapup_shutter_6_left),
                contentDescription = "6번 창문",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxHeight().fillMaxWidth(0.505f).graphicsLayer {
                    rotationY = -angle.value
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    cameraDistance = 320.dp.toPx()
                },
            )
            Image(
                painter = painterResource(R.drawable.img_wrapup_shutter_6_right),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(0.505f).graphicsLayer {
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
