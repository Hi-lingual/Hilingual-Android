package com.hilingual.core.designsystem.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val HilingualColors.wrapUpNightBase: Color get() = Color(0xFF0A1236)
val HilingualColors.wrapUpWindowFrame: Color get() = Color(0xFFFFA080)
val HilingualColors.wrapUpWindowBackground: Color get() = Color(0xFF0B1340)
val HilingualColors.wrapUpNightCard: Color get() = Color(0xFF142356)
val HilingualColors.wrapUpMist: Color get() = Color(0xFFC9D4FF)
val HilingualColors.wrapUpDusk: Color get() = Color(0xFF8D9BD6)
val HilingualColors.wrapUpLamp: Color get() = Color(0xFFFFE45E)
val HilingualColors.wrapUpTagCard: Color get() = Color(0xFF2752C5)
val HilingualColors.wrapUpSky: Brush
    get() = Brush.verticalGradient(
        0f to Color(0xFF060A26),
        0.34f to Color(0xFF0B1340),
        0.72f to Color(0xFF14217A),
        1f to Color(0xFF1C2F92),
    )
val HilingualColors.wrapUpCardGradient: Brush
    get() = Brush.verticalGradient(
        0.0798f to Color(0xFF3D72FF),
        1f to Color(0xFF0E1E67),
    )

val HilingualColors.wrapUpEarlyBird: Brush
    get() = Brush.verticalGradient(listOf(Color(0xFF3661B2), Color(0xFFFFF3BC)))
val HilingualColors.wrapUpDaydreamer: Brush
    get() = Brush.verticalGradient(listOf(Color(0xFF014E97), Color(0xFFAEDFF7)))
val HilingualColors.wrapUpGoldenHour: Brush
    get() = Brush.verticalGradient(listOf(Color(0xFFFF7E33), Color(0xFF4E4CD8)))
