package com.hilingual.presentation.home.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.presentation.home.R

@Composable
internal fun WrapUpBanner(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(R.drawable.img_wrapup_banner_2026),
        contentDescription = "2026 연말결산, 나의 WRAP UP 확인하기",
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(328f / 72f)
            .clickable(role = Role.Button, onClick = onClick),
        contentScale = ContentScale.Fit,
    )
}

@Preview(showBackground = true, widthDp = 328)
@Composable
private fun WrapUpBannerPreview() {
    HilingualTheme {
        WrapUpBanner(onClick = {})
    }
}
