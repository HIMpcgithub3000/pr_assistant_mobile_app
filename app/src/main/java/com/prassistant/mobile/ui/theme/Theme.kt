package com.prassistant.mobile.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PureWhite = Color(0xFFFFFFFF)
val SlateBackground = Color(0xFFF8FAFC)
val SlateBorder = Color(0xFFE2E8F0)
val SlateTextPrimary = Color(0xFF0F172A)
val SlateTextSecondary = Color(0xFF64748B)

val BrandBlue = Color(0xFF2563EB)
val BrandBlueLight = Color(0xFFEFF6FF)
val EmeraldSuccess = Color(0xFF059669)
val EmeraldSuccessLight = Color(0xFFECFDF5)
val RoseDanger = Color(0xFFE11D48)
val RoseDangerLight = Color(0xFFFFF1F2)
val AmberWarning = Color(0xFFD97706)
val AmberWarningLight = Color(0xFFFEF3C7)
val PurpleAccent = Color(0xFF7C3AED)
val PurpleAccentLight = Color(0xFFF5F3FF)

private val LightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = PureWhite,
    primaryContainer = BrandBlueLight,
    onPrimaryContainer = BrandBlue,
    background = SlateBackground,
    onBackground = SlateTextPrimary,
    surface = PureWhite,
    onSurface = SlateTextPrimary,
    surfaceVariant = SlateBackground,
    onSurfaceVariant = SlateTextSecondary,
    outline = SlateBorder
)

@Composable
fun PRAssistantTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography(),
        content = content
    )
}
