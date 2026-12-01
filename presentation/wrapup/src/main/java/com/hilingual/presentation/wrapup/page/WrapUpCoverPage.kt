package com.hilingual.presentation.wrapup.page

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpBody15
import com.hilingual.core.designsystem.theme.wrapUpDisplayEn50
import com.hilingual.core.designsystem.theme.wrapUpLabel13
import com.hilingual.core.designsystem.theme.wrapUpMist
import com.hilingual.core.designsystem.theme.wrapUpNightBase
import com.hilingual.presentation.wrapup.R

@Composable
internal fun WrapUpCoverPage(modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "2026 HILINGUAL REPORT",
            style = HilingualTheme.typography.wrapUpLabel13,
            color = HilingualTheme.colors.wrapUpMist,
        )
        Text(
            text = "ENGLISH DIARY\nWRAP UP",
            style = HilingualTheme.typography.wrapUpDisplayEn50,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp),
        )
        Box(
            modifier = Modifier.padding(top = 24.dp, bottom = 12.dp)
                .background(HilingualTheme.colors.white, RoundedCornerShape(24.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(
                text = "✳ 창문을 열어보세요!",
                style = HilingualTheme.typography.wrapUpBody15,
                color = HilingualTheme.colors.wrapUpNightBase,
            )
        }
        WrapUpCoverScene(modifier = Modifier.fillMaxWidth().weight(1f))
    }
}

@Composable
internal fun WrapUpCoverScene(modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier.clipToBounds()) {
        val scale = maxWidth.value / 360f
        Image(
            painter = painterResource(R.drawable.img_wrapup_scenery),
            contentDescription = null,
            modifier = Modifier.align(Alignment.BottomCenter).size((499 * scale).dp, (392 * scale).dp),
        )
        Box(
            modifier = Modifier.align(Alignment.BottomCenter).width((292 * scale).dp).height((342 * scale).dp),
        ) {
            Image(
                painter = painterResource(R.drawable.img_wrapup_house),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
            val shutters = listOf(
                Triple(R.drawable.img_wrapup_shutter_1, 34.9f to 175.04f, 47.73f to 66.82f),
                Triple(R.drawable.img_wrapup_shutter_2, 197.61f to 175.81f, 49.32f to 68.41f),
                Triple(R.drawable.img_wrapup_shutter_3, 202.08f to 262.16f, 49.32f to 49.32f),
                Triple(R.drawable.img_wrapup_shutter_4, 110.03f to 167.14f, 66.82f to 79.55f),
                Triple(R.drawable.img_wrapup_shutter_5, 40.7f to 261.46f, 46.14f to 46.14f),
                Triple(R.drawable.img_wrapup_shutter_6_left, 104.2f to 93.67f, 40.43f to 49.32f),
                Triple(R.drawable.img_wrapup_shutter_6_right, 146.5f to 93.67f, 40.43f to 49.32f),
            )
            shutters.forEach { (image, position, size) ->
                Image(
                    painter = painterResource(image),
                    contentDescription = null,
                    modifier = Modifier.offset((position.first * scale).dp, (position.second * scale).dp)
                        .size((size.first * scale).dp, (size.second * scale).dp),
                )
            }
        }
        Image(
            painter = painterResource(R.drawable.img_wrapup_ground),
            contentDescription = null,
            modifier = Modifier.align(Alignment.BottomCenter).offset(y = (230 * scale).dp)
                .size((360 * scale).dp, (251 * scale).dp),
        )
        Image(
            painter = painterResource(R.drawable.img_wrapup_tree_big),
            contentDescription = null,
            modifier = Modifier.align(Alignment.BottomStart).offset(x = 3.dp).size((44 * scale).dp, (70 * scale).dp),
        )
        Image(
            painter = painterResource(R.drawable.img_wrapup_snowman),
            contentDescription = null,
            modifier = Modifier.align(Alignment.BottomStart).offset(x = (23 * scale).dp)
                .size((33 * scale).dp, (43 * scale).dp),
        )
        Image(
            painter = painterResource(R.drawable.img_wrapup_tree_small),
            contentDescription = null,
            modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-39 * scale).dp)
                .size((27 * scale).dp, (45 * scale).dp),
        )
        Image(
            painter = painterResource(R.drawable.img_wrapup_mailbox),
            contentDescription = null,
            modifier = Modifier.align(Alignment.BottomEnd).size((52 * scale).dp, (74 * scale).dp),
        )
    }
}
