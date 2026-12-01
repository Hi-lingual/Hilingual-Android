package com.hilingual.presentation.wrapup.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.hilingual.core.designsystem.theme.HilingualTheme

@Composable
internal fun WrapUpButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    outlined: Boolean = false,
    containerColor: Color = HilingualTheme.colors.white,
    contentColor: Color = HilingualTheme.colors.black,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = 58.dp),
        shape = RoundedCornerShape(8.dp),
        color = containerColor.copy(
            alpha = if (outlined) {
                0.15f
            } else if (enabled) {
                1f
            } else {
                0.4f
            },
        ),
        border = if (outlined) BorderStroke(1.dp, HilingualTheme.colors.white) else null,
    ) {
        Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 18.dp), contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = HilingualTheme.typography.bodyM16,
                color = if (outlined) HilingualTheme.colors.white else contentColor,
            )
        }
    }
}
