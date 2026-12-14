package com.hilingual.presentation.wrapup.page

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.designsystem.theme.wrapUpCaption12
import com.hilingual.presentation.wrapup.R
import com.hilingual.presentation.wrapup.WrapUpPage
import com.hilingual.presentation.wrapup.WrapUpPagePreview
import com.hilingual.presentation.wrapup.component.WrapUpDiaryCard
import com.hilingual.presentation.wrapup.component.WrapUpFlipClockNumber
import com.hilingual.presentation.wrapup.component.WrapUpPageTitle
import com.hilingual.presentation.wrapup.model.WrapUpDiaryUiModel
import com.hilingual.presentation.wrapup.model.WrapUpTimeType
import com.hilingual.presentation.wrapup.model.WrapUpUiModel
import com.hilingual.presentation.wrapup.motion.LocalWrapUpMotionEnabled
import com.hilingual.presentation.wrapup.motion.rememberWrapUpElapsedSeconds
import com.hilingual.presentation.wrapup.motion.rememberWrapUpProgress
import com.hilingual.presentation.wrapup.motion.wrapUpKeyframe
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun WrapUpTimePage(
    data: WrapUpUiModel,
    onDiaryClick: (WrapUpDiaryUiModel) -> Unit,
    modifier: Modifier = Modifier,
    isDiaryExpanded: Boolean = false,
) {
    val writingTime = requireNotNull(data.writingTime)
    val card = rememberWrapUpProgress(600, 2650)
    val elapsed = rememberWrapUpElapsedSeconds()
    val enabled = LocalWrapUpMotionEnabled.current
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        WrapUpPageTitle(
            label = if (writingTime.timeType == WrapUpTimeType.EARLY_BIRD) "You are an" else "You are a",
            title = writingTime.timeType.title,
            subtitle = writingTime.timeType.description,
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier.size(width = 290.dp, height = 175.dp).clipToBounds(),
            ) {
                Image(
                    painter = painterResource(R.drawable.img_wrapup_clock_frame),
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.TopCenter).offset(y = 2.dp)
                        .wrapContentSize(Alignment.TopCenter, unbounded = true)
                        .requiredSize(width = 273.43.dp, height = 262.782.dp),
                )
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val timeIcon = when (writingTime.timeType) {
                            WrapUpTimeType.EARLY_BIRD -> R.drawable.img_wrapup_time_early_bird
                            WrapUpTimeType.DAYDREAMER -> R.drawable.img_wrapup_time_daydreamer
                            WrapUpTimeType.GOLDEN_HOUR -> R.drawable.img_wrapup_time_golden_hour
                            WrapUpTimeType.NIGHT_OWL -> R.drawable.img_wrapup_time_night_owl
                        }
                        Image(
                            painter = painterResource(timeIcon),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "평균 작성 시간",
                            style = HilingualTheme.typography.wrapUpCaption12,
                            color = HilingualTheme.colors.gray200,
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WrapUpFlipClockNumber(number = writingTime.averageTime.hour, delayMillis = 1300)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.height(16.dp).graphicsLayer {
                                alpha = if (enabled && elapsed.value >= 2.2f) {
                                    wrapUpKeyframe(
                                        (elapsed.value - 2.2f) % 1f,
                                        0f to 1f,
                                        0.45f to 1f,
                                        0.55f to 0.2f,
                                        0.95f to 0.2f,
                                        1f to 1f,
                                    )
                                } else {
                                    1f
                                }
                            },
                        ) {
                            repeat(2) {
                                Box(modifier = Modifier.size(4.dp).background(HilingualTheme.colors.white, CircleShape))
                            }
                        }
                        WrapUpFlipClockNumber(number = writingTime.averageTime.minute, delayMillis = 1580)
                    }
                }
            }
        }
        writingTime.latestDiary.let { diary ->
            WrapUpDiaryCard(
                diary = diary,
                title = "Up Late Writing... at ${requireNotNull(diary.savedTime).format(
                    DateTimeFormatter.ofPattern("h:mm a", Locale.US),
                )}",
                onClick = { if (!isDiaryExpanded) onDiaryClick(diary) },
                modifier = Modifier
                    .then(if (isDiaryExpanded) Modifier.clearAndSetSemantics {} else Modifier)
                    .graphicsLayer {
                        alpha = if (isDiaryExpanded) 0f else card.value
                        translationY = 70.dp.toPx() * (1f - card.value)
                    },
            )
        }
    }
}

@Preview(name = "TIME", widthDp = 360, heightDp = 780)
@Composable
private fun WrapUpTimePreview() = WrapUpPagePreview(WrapUpPage.TIME)
