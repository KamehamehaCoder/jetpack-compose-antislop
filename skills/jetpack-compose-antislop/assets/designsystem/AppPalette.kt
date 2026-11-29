// STARTER TEMPLATE
// Replace this package with <namespace>.core.designsystem using your build.gradle.kts.
package core.designsystem

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext

@Immutable
data class EditorialPalette(
    val label: String,
    val lightScheme: ColorScheme,
    val darkScheme: ColorScheme
)

enum class AppPalettePreset(val palette: EditorialPalette) {
    TERRACOTTA_INK(editorialPalette(
        "Terracotta Ink", Color(0xFFFFF8F6), Color(0xFF1A110F),
        AccentColors(Color(0xFF9C4228), Color(0xFF77574D), Color(0xFF6B5D2F)),
        AccentColors(Color(0xFFFFB5A0), Color(0xFFE7BDB0), Color(0xFFDCC78A))
    )),
    MATCHA_GROVE(editorialPalette(
        "Matcha Grove", Color(0xFFF8FAF0), Color(0xFF151911),
        AccentColors(Color(0xFF436835), Color(0xFF55624C), Color(0xFF386666)),
        AccentColors(Color(0xFFAAD18D), Color(0xFFBACBAA), Color(0xFFA2CDCB))
    )),
    COBALT_PRESS(editorialPalette(
        "Cobalt Press", Color(0xFFF8F9FF), Color(0xFF101521),
        AccentColors(Color(0xFF2E5998), Color(0xFF545F71), Color(0xFF6E5676)),
        AccentColors(Color(0xFFA9C7FF), Color(0xFFBDC8DE), Color(0xFFD8BCE4))
    )),
    OCHRE_PAPER(editorialPalette(
        "Ochre Paper", Color(0xFFFFF9EE), Color(0xFF1B150B),
        AccentColors(Color(0xFF7D5700), Color(0xFF6D5C3F), Color(0xFF4D6544)),
        AccentColors(Color(0xFFF2BF58), Color(0xFFDFC59D), Color(0xFFB4CDA6))
    )),
    PLUM_VELVET(editorialPalette(
        "Plum Velvet", Color(0xFFFFF8FC), Color(0xFF1B121C),
        AccentColors(Color(0xFF7B4E7F), Color(0xFF6B586B), Color(0xFF82524A)),
        AccentColors(Color(0xFFE5B5E7), Color(0xFFD8C1D8), Color(0xFFF1B8AB))
    ));
}

private data class AccentColors(val primary: Color, val secondary: Color, val tertiary: Color)

private fun editorialPalette(
    label: String,
    paper: Color,
    ink: Color,
    light: AccentColors,
    dark: AccentColors
): EditorialPalette = EditorialPalette(
    label = label,
    lightScheme = lightColorScheme().withEditorialColors(paper, ink, light, dark, isDark = false),
    darkScheme = darkColorScheme().withEditorialColors(ink, paper, dark, light, isDark = true)
)

private fun ColorScheme.withEditorialColors(
    background: Color,
    foreground: Color,
    accents: AccentColors,
    inverseAccents: AccentColors,
    isDark: Boolean
): ColorScheme {
    val onAccent = if (isDark) background else Color.White
    val mutedText = lerp(foreground, background, 0.23f)
    val surfaceOutline = lerp(foreground, background, 0.44f)
    val base = if (isDark) Color.Black else Color.White
    return copy(
        primary = accents.primary,
        onPrimary = onAccent,
        primaryContainer = lerp(background, accents.primary, 0.14f),
        onPrimaryContainer = foreground,
        inversePrimary = inverseAccents.primary,
        secondary = accents.secondary,
        onSecondary = onAccent,
        secondaryContainer = lerp(background, accents.secondary, 0.16f),
        onSecondaryContainer = foreground,
        tertiary = accents.tertiary,
        onTertiary = onAccent,
        tertiaryContainer = lerp(background, accents.tertiary, 0.18f),
        onTertiaryContainer = foreground,
        background = background,
        onBackground = foreground,
        surface = background,
        onSurface = foreground,
        onSurfaceVariant = mutedText,
        surfaceVariant = lerp(background, foreground, 0.13f),
        outline = surfaceOutline,
        outlineVariant = lerp(background, foreground, 0.24f),
        surfaceTint = accents.primary,
        inverseSurface = foreground,
        inverseOnSurface = background,
        surfaceBright = if (isDark) lerp(background, foreground, 0.18f) else background,
        surfaceDim = if (isDark) background else lerp(background, foreground, 0.16f),
        surfaceContainerLowest = lerp(background, base, 0.55f),
        surfaceContainerLow = lerp(background, foreground, 0.035f),
        surfaceContainer = lerp(background, foreground, 0.065f),
        surfaceContainerHigh = lerp(background, foreground, 0.095f),
        surfaceContainerHighest = lerp(background, foreground, 0.125f)
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppExpressiveTheme(
    preset: AppPalettePreset = AppPalettePreset.TERRACOTTA_INK,
    darkTheme: Boolean = isSystemInDarkTheme(),
    useDynamicColor: Boolean = false,
    typographyArchetype: AppTypographyArchetype = AppTypographyArchetype.EDITORIAL_SERIF,
    typography: Typography? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val palette = preset.palette
    val colorScheme = remember(context, palette, darkTheme, useDynamicColor) {
        if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (darkTheme) palette.darkScheme else palette.lightScheme
        }
    }
    val resolvedTypography = typography ?: remember(typographyArchetype) {
        buildAppTypography(typographyArchetype)
    }
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        typography = resolvedTypography,
        motionScheme = AppExpressiveMotion,
        shapes = AppExpressiveShapes,
        content = content
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val AppExpressiveMotion = MotionScheme.expressive()
