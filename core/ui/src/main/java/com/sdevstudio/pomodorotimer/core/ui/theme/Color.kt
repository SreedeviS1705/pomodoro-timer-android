package com.sdevstudio.pomodorotimer.core.ui.theme

import androidx.compose.ui.graphics.Color
import com.sdevstudio.pomodorotimer.core.model.SessionType

// Session Accent Colors
val FocusPrimary = Color(0xFFD94F3D)
val FocusContainer = Color(0xFFFFDAD5)
val ShortBreakPrimary = Color(0xFF2A8A7E)
val ShortBreakContainer = Color(0xFFC2F0E8)
val LongBreakPrimary = Color(0xFF3A6EA5)
val LongBreakContainer = Color(0xFFD1E4FF)

// Light Palette
val LightBackground = Color(0xFFFAF9F7)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1EFEC)
val LightOnSurface = Color(0xFF1C1B1F)
val LightOnSurfaceVariant = Color(0xFF5F5D62)

// Dark Palette
val DarkBackground = Color(0xFF121316)
val DarkSurface = Color(0xFF1C1D21)
val DarkSurfaceVariant = Color(0xFF282A30)
val DarkOnSurface = Color(0xFFE6E1E5)
val DarkOnSurfaceVariant = Color(0xFFA3A0A8)

fun SessionType.accentColor(): Color = when (this) {
    SessionType.FOCUS -> FocusPrimary
    SessionType.SHORT_BREAK -> ShortBreakPrimary
    SessionType.LONG_BREAK -> LongBreakPrimary
}

fun SessionType.containerColor(): Color = when (this) {
    SessionType.FOCUS -> FocusContainer
    SessionType.SHORT_BREAK -> ShortBreakContainer
    SessionType.LONG_BREAK -> LongBreakContainer
}