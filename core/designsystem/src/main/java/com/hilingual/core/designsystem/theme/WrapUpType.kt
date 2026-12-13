package com.hilingual.core.designsystem.theme

import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.hilingual.core.designsystem.R

private val AntonRegular = FontFamily(Font(R.font.anton_regular))
private val OswaldSemiBold = FontFamily(
    Font(
        resId = R.font.oswald_variable,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
    ),
)

val HilingualTypography.wrapUpDisplayEn50: TextStyle
    get() = wrapUpTextStyle(fontFamily = AntonRegular, fontSize = 50.sp, lineHeight = 51.sp)
val HilingualTypography.wrapUpDisplayEn40: TextStyle
    get() = wrapUpTextStyle(fontFamily = AntonRegular, fontSize = 40.sp, lineHeight = 42.sp)
val HilingualTypography.wrapUpDisplayEn32: TextStyle
    get() = wrapUpTextStyle(fontFamily = AntonRegular, fontSize = 32.sp, lineHeight = 33.6.sp)
val HilingualTypography.wrapUpDisplayKo28: TextStyle
    get() = wrapUpTextStyle(fontFamily = PretendardBold, fontSize = 28.sp, lineHeight = 36.4.sp)
val HilingualTypography.wrapUpLabel13: TextStyle
    get() = wrapUpTextStyle(fontFamily = OswaldSemiBold, fontSize = 13.sp, lineHeight = 15.6.sp)
val HilingualTypography.wrapUpBody15: TextStyle
    get() = wrapUpTextStyle(fontFamily = PretendardMedium, fontSize = 15.sp, lineHeight = 22.5.sp)
val HilingualTypography.wrapUpCaption12: TextStyle
    get() = wrapUpTextStyle(fontFamily = PretendardRegular, fontSize = 12.sp, lineHeight = 18.sp)

private fun wrapUpTextStyle(
    fontFamily: FontFamily,
    fontSize: TextUnit,
    lineHeight: TextUnit,
) = TextStyle(
    fontFamily = fontFamily,
    fontSize = fontSize,
    lineHeight = lineHeight,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
        mode = LineHeightStyle.Mode.Fixed,
    ),
)

val HilingualTypography.wrapUpDiaryLabel14: TextStyle
    get() = wrapUpTextStyle(fontFamily = AntonRegular, fontSize = 14.sp, lineHeight = 14.7.sp)
