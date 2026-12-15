package com.hilingual.presentation.wrapup.page

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.component.textfield.HilingualBasicTextField
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.presentation.wrapup.TIME_CAPSULE_MAX_LENGTH

@Composable
internal fun WrapUpTimeCapsuleWritePage(
    year: Int,
    nickname: String,
    text: String,
    isSaving: Boolean,
    onTextChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val haptic = LocalHapticFeedback.current
    BoxWithConstraints(modifier = modifier) {
        val isCompact = maxHeight < 400.dp
        Column(
            modifier = Modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (isCompact) 8.dp else 24.dp),
        ) {
            Text(text = "${year}년의 나를 기록해 주세요", style = HilingualTheme.typography.headSB20)
            val white = HilingualTheme.colors.white
            val blue = HilingualTheme.colors.hilingualBlue
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f).drawBehind {
                    val envelope = Path().apply {
                        moveTo(size.width / 2, 0f)
                        lineTo(size.width, 54.dp.toPx())
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        lineTo(0f, 54.dp.toPx())
                        close()
                    }
                    drawPath(envelope, white)
                    val front = Path().apply {
                        moveTo(0f, size.height * 0.73f)
                        lineTo(size.width / 2, size.height * 0.88f)
                        lineTo(size.width, size.height * 0.73f)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(front, blue)
                }.padding(
                    horizontal = 16.dp,
                ).padding(top = if (isCompact) 24.dp else 82.dp, bottom = if (isCompact) 24.dp else 84.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f)
                        .background(HilingualTheme.colors.gray100, RoundedCornerShape(8.dp)).padding(16.dp),
                ) {
                    Text(
                        text = "To. ${year + 1} $nickname",
                        style = HilingualTheme.typography.bodySB14,
                        color = HilingualTheme.colors.black,
                    )
                    HilingualBasicTextField(
                        value = text,
                        onValueChanged = onTextChanged,
                        placeholder = "Write about your $year...",
                        modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 8.dp),
                        placeholderTextStyle = HilingualTheme.typography.bodyR15,
                        inputTextStyle = HilingualTheme.typography.bodyR15,
                        singleLine = false,
                        maxLength = TIME_CAPSULE_MAX_LENGTH,
                        onDoneAction = {
                            focusManager.clearFocus()
                            keyboard?.hide()
                        },
                        backgroundColor = Color.Transparent,
                        paddingValues = PaddingValues(0.dp),
                        contentVerticalAlignment = Alignment.Top,
                        truncateOverflow = true,
                        onLengthExceeded = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                        readOnly = isSaving,
                    )
                    Text(
                        text = "${text.length}/$TIME_CAPSULE_MAX_LENGTH",
                        style = HilingualTheme.typography.captionR12,
                        color = HilingualTheme.colors.gray400,
                        modifier = Modifier.align(Alignment.End),
                    )
                }
            }
        }
    }
}
