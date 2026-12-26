package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

val AdaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun AdaKapsulTheme(
    accentColor: Color = IceCyan,
    darkTheme: Boolean = true,
    surfaceTint: Color = OledBlack,
    content: @Composable () -> Unit,
) {
    val onAccent = if (accentColor.luminance() > 0.45f) Color(0xFF04131B) else Color.White

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = onAccent,
            primaryContainer = accentColor.copy(alpha = 0.18f),
            onPrimaryContainer = accentColor,
            secondary = EmeraldCharge,
            onSecondary = Color(0xFF032318),
            secondaryContainer = EmeraldCharge.copy(alpha = 0.16f),
            onSecondaryContainer = EmeraldCharge,
            tertiary = LavenderTone,
            background = surfaceTint,
            onBackground = TextPrimaryDark,
            surface = ObsidianSurface,
            onSurface = TextPrimaryDark,
            surfaceVariant = ObsidianSurfaceVariant,
            onSurfaceVariant = TextSecondaryDark,
            surfaceContainerHigh = ObsidianContainerHigh,
            outline = ObsidianBorder,
            outlineVariant = ObsidianBorder.copy(alpha = 0.6f),
            error = CoralAlert,
        )
    } else {
        lightColorScheme(
            primary = accentColor,
            onPrimary = onAccent,
            primaryContainer = accentColor.copy(alpha = 0.14f),
            onPrimaryContainer = accentColor,
            secondary = Color(0xFF059669),
            onSecondary = Color.White,
            background = surfaceTint,
            onBackground = TextPrimaryLight,
            surface = FrostSurface,
            onSurface = TextPrimaryLight,
            surfaceVariant = FrostSurfaceVariant,
            onSurfaceVariant = TextSecondaryLight,
            outline = FrostBorder,
            outlineVariant = FrostBorder.copy(alpha = 0.65f),
            error = Color(0xFFE11D48),
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AdaTypography,
        shapes = AdaShapes,
        content = content,
    )
}
