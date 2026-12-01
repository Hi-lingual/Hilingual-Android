package com.hilingual.presentation.wrapup.page

import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpDisplayKo28
import com.hilingual.presentation.wrapup.R
import com.hilingual.presentation.wrapup.motion.LocalWrapUpMotionEnabled
import com.hilingual.presentation.wrapup.motion.rememberWrapUpProgress
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import com.hilingual.core.designsystem.R as DesignR

@Composable
internal fun WrapUpSealingScene(year: Int, onFinished: () -> Unit, modifier: Modifier = Modifier) {
    val enabled = LocalWrapUpMotionEnabled.current
    val progress = rememberWrapUpProgress(5700, easing = LinearEasing)
    LaunchedEffect(enabled) {
        if (enabled) delay(5700)
        onFinished()
    }
    val time = progress.value * 5700f
    val camera = ((time - 3250f) / 900f).coerceIn(0f, 1f)
    val rise = ((time - 700f) / 850f).coerceIn(0f, 1f)
    val shutter = ((time - 4350f) / 350f).coerceIn(0f, 1f)
    val message = ((time - 5150f) / 550f).coerceIn(0f, 1f)
    val bodyWidth = 193f + 321f * camera
    val bodyHeight = 275f + 458f * camera
    val bodyTop = 130f - 52f * camera + 620f * (1f - rise)
    Box(modifier = modifier.clipToBounds()) {
        Image(
            painter = painterResource(R.drawable.img_wrapup_capsule_body),
            contentDescription = null,
            modifier = Modifier.align(Alignment.TopCenter).offset(y = bodyTop.dp)
                .wrapContentSize(
                    Alignment.TopCenter,
                    unbounded = true,
                ).requiredSize(bodyWidth.dp, bodyHeight.dp).graphicsLayer {
                    alpha =
                        1f - shutter
                },
        )
        Image(
            painter = painterResource(R.drawable.img_wrapup_capsule_sealed_body),
            contentDescription = null,
            modifier = Modifier.align(Alignment.TopCenter).offset(x = (8f * camera).dp, y = bodyTop.dp)
                .wrapContentSize(
                    Alignment.TopCenter,
                    unbounded = true,
                ).requiredSize(bodyWidth.dp, bodyHeight.dp).graphicsLayer {
                    alpha = shutter
                    translationX =
                        if (time in 4750f..5250f) sin((time - 4750) / 500f * PI.toFloat() * 10) * 3.dp.toPx() else 0f
                },
        )
        Icon(
            painter = painterResource(DesignR.drawable.img_logo_small_gray),
            contentDescription = null,
            tint = HilingualTheme.colors.white,
            modifier = Modifier.align(Alignment.TopCenter).offset(y = (bodyTop + 14f + 22f * camera).dp)
                .size((95f + 158f * camera).dp, (19f + 32f * camera).dp),
        )
        if (time < 3050f) {
            val fly = ((time - 1300f) / 850f).coerceIn(0f, 1f)
            val insert = ((time - 2500f) / 550f).coerceIn(0f, 1f)
            Image(
                painter = painterResource(R.drawable.img_wrapup_envelope),
                contentDescription = null,
                modifier = Modifier.align(Alignment.TopCenter).offset(y = (280f - 139f * fly + 135f * insert).dp)
                    .size(87.dp, 54.dp).graphicsLayer {
                        rotationZ = -60f * fly
                        scaleX = 1f - 0.433f * fly
                        scaleY = scaleX
                        alpha = 1f - insert
                    },
            )
        }
        Text(
            text = "${year}년 타임캡슐이\n보관되었어요",
            style = HilingualTheme.typography.wrapUpDisplayKo28,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.TopCenter).offset(y = (421f + 24f * (1f - message)).dp)
                .graphicsLayer { alpha = message },
        )
        val burst = ((time - 4750f) / 1000f).coerceIn(0f, 1f)
        val white = HilingualTheme.colors.white
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (burst > 0f && burst < 1f) {
                val center = Offset(size.width / 2, 264.dp.toPx())
                drawCircle(
                    white,
                    radius = 110.dp.toPx() * burst,
                    center = center,
                    alpha = 0.8f * (1f - burst),
                    style = Stroke(width = 2.dp.toPx()),
                )
                repeat(18) { index ->
                    val angle = index / 18f * 2f * PI.toFloat()
                    val distance = (30f + 100f * burst).dp.toPx()
                    drawCircle(
                        color = white,
                        radius = (2f + index % 3).dp.toPx() * (1f - burst),
                        center = center + Offset(cos(angle) * distance, sin(angle) * distance),
                        alpha = 1f - burst,
                    )
                }
            }
        }
    }
}

@Composable
internal fun WrapUpSealedCapsuleScene(
    year: Int,
    modifier: Modifier = Modifier,
    messageAlpha: Float = 1f,
) {
    Box(modifier = modifier.clipToBounds()) {
        Image(
            painter = painterResource(R.drawable.img_wrapup_capsule_sealed_body),
            contentDescription = null,
            modifier = Modifier.align(
                Alignment.TopCenter,
            ).offset(x = 8.dp, y = 78.dp).wrapContentSize(Alignment.TopCenter, unbounded = true)
                .requiredSize(514.dp, 733.dp),
        )
        Icon(
            painter = painterResource(DesignR.drawable.img_logo_small_gray),
            contentDescription = null,
            tint = HilingualTheme.colors.white,
            modifier = Modifier.align(Alignment.TopCenter).offset(x = 8.dp, y = 114.dp).size(253.dp, 51.dp),
        )
        Text(
            text = "${year}년 타임캡슐이\n보관되었어요",
            style = HilingualTheme.typography.wrapUpDisplayKo28,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.TopCenter).offset(y = 421.dp).graphicsLayer { alpha = messageAlpha },
        )
    }
}
