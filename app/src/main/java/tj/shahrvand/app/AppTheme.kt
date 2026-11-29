package tj.shahrvand.app

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

internal data class ShahrvandPalette(
    val background: Color, val surface: Color, val surfaceVariant: Color,
    val ink: Color, val muted: Color, val border: Color,
    val navy: Color, val navyText: Color, val navyLight: Color, val gold: Color, val green: Color, val isDark: Boolean,
    val danger: Color, val selected: Color, val goldSurface: Color,
    val successSurface: Color, val successBorder: Color, val dangerSurface: Color
)

private val LightPalette = ShahrvandPalette(
    background = Color(0xFFF0F5FC),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE8F0FA),
    ink = Color(0xFF172638),
    muted = Color(0xFF66788D),
    border = Color(0xFFE1E9F2),
    navy = Color(0xFF315A91),
    navyText = Color(0xFF1C2F46),
    navyLight = Color(0xFF477FC2),
    gold = Color(0xFF9268D8),
    green = Color(0xFF31A969),
    danger = Color(0xFFC65E58),
    selected = Color(0xFFE9E2FA),
    goldSurface = Color(0xFFF3EEFF),
    successSurface = Color(0xFFEAF7EF),
    successBorder = Color(0xFFCBE8D5),
    dangerSurface = Color(0xFFFFF0EE),
    isDark = false
)

private val DarkPalette = ShahrvandPalette(
    background = Color(0xFF0B0D12),
    surface = Color(0xFF191E28),
    surfaceVariant = Color(0xFF2A303B),
    ink = Color(0xFFF4F6FA),
    muted = Color(0xFFB2BAC7),
    border = Color(0xFF303744),
    navy = Color(0xFF78B7FF),
    navyText = Color(0xFFF0F4FA),
    navyLight = Color(0xFF58A9F5),
    gold = Color(0xFFB878F2),
    green = Color(0xFF39D982),
    danger = Color(0xFFF08C82),
    selected = Color(0xFF26384D),
    goldSurface = Color(0xFF352744),
    successSurface = Color(0xFF18372C),
    successBorder = Color(0xFF2D664D),
    dangerSurface = Color(0xFF3A2928),
    isDark = true
)

internal val LocalShahrvandPalette = staticCompositionLocalOf { LightPalette }

@Composable
internal fun ShahrvandTheme(mode: String, content: @Composable () -> Unit) {
    val dark = when (mode) { "dark" -> true; "light" -> false; else -> isSystemInDarkTheme() }
    val palette = if (dark) DarkPalette else LightPalette
    val colors = if (dark) darkColorScheme(
        primary = palette.navyLight, onPrimary = Color(0xFF10212B),
        secondary = palette.gold, onSecondary = Color(0xFF211A10), tertiary = palette.green,
        background = palette.background, onBackground = palette.ink,
        surface = palette.surface, onSurface = palette.ink,
        surfaceVariant = palette.surfaceVariant, onSurfaceVariant = palette.muted,
        outline = palette.border, error = palette.danger
    ) else lightColorScheme(
        primary = palette.navy, onPrimary = Color.White,
        secondary = palette.gold, onSecondary = Color(0xFF211A10), tertiary = palette.green,
        background = palette.background, onBackground = palette.ink,
        surface = palette.surface, onSurface = palette.ink,
        surfaceVariant = palette.surfaceVariant, onSurfaceVariant = palette.muted,
        outline = palette.border, error = palette.danger
    )
    CompositionLocalProvider(LocalShahrvandPalette provides palette) {
        MaterialTheme(colorScheme = colors, content = content)
    }
}

@Composable
internal fun Modifier.shahrvandCanvas(): Modifier {
    val palette = LocalShahrvandPalette.current
    return if (palette.isDark) {
        this.background(palette.background)
    } else {
        this.background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFDCEBFF),
                    Color(0xFFFFE8CB),
                    Color(0xFFEAF2FF)
                )
            )
        )
    }
}
