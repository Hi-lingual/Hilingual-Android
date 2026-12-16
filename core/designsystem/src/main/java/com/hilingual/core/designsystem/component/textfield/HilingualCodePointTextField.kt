package com.hilingual.core.designsystem.component.textfield

import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import com.hilingual.core.common.extension.takeCodePoints
import com.hilingual.core.designsystem.theme.HilingualTheme

@Composable
fun HilingualCodePointTextField(
    value: String,
    onValueChanged: (String) -> Unit,
    placeholder: String,
    maxCodePoints: Int,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = HilingualTheme.typography.bodyR15,
    readOnly: Boolean = false,
    onDoneAction: () -> Unit = {},
    onLengthExceeded: () -> Unit = {},
) {
    val boundedValue = remember(value, maxCodePoints) { value.takeCodePoints(maxCodePoints) }
    var editor by remember { mutableStateOf(TextFieldValue(boundedValue)) }
    LaunchedEffect(boundedValue, maxCodePoints) {
        if (editor.text != boundedValue) editor = editor.copy(text = boundedValue, composition = null)
    }

    BasicTextField(
        value = editor,
        onValueChange = { proposed ->
            val current = editor
            val accepted = if (
                proposed.text != current.text && proposed.text.codePointCount(0, proposed.text.length) > maxCodePoints
            ) {
                onLengthExceeded()
                truncateCodePointEdit(current, proposed, maxCodePoints)
            } else {
                proposed
            }
            editor = accepted
            if (accepted.text != current.text) onValueChanged(accepted.text)
        },
        modifier = modifier,
        readOnly = readOnly,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, hintLocales = LocaleList(Locale.current)),
        keyboardActions = KeyboardActions(onDone = { onDoneAction() }),
        textStyle = textStyle.copy(color = HilingualTheme.colors.black),
        decorationBox = { innerTextField ->
            HilingualTextFieldPlaceholder(editor.text.isEmpty(), placeholder, textStyle, innerTextField)
        },
    )
}

internal fun truncateCodePointEdit(
    current: TextFieldValue,
    proposed: TextFieldValue,
    maxCodePoints: Int,
): TextFieldValue {
    val editRange = current.composition ?: current.selection
    val start = current.text.commonPrefixWith(proposed.text).length.coerceAtMost(editRange.min)
    val suffix = current.text.substring(editRange.max).commonSuffixWith(proposed.text.substring(start))
    val editEnd = proposed.text.length - suffix.length
    val available = maxCodePoints - proposed.text.codePointCount(0, start) - suffix.codePointCount(0, suffix.length)
    if (available < 0) return current

    val acceptedEnd = proposed.text.offsetByCodePoints(start, available)
    val text = proposed.text.removeRange(acceptedEnd, editEnd)
    if (text == current.text) return current

    return TextFieldValue(text = text, selection = TextRange(acceptedEnd))
}
