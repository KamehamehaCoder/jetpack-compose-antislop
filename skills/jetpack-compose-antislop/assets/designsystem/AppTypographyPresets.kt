// STARTER TEMPLATE
// Replace this package with <namespace>.core.designsystem using your build.gradle.kts.
package core.designsystem

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class AppTypographyArchetype(internal val displayFamily: FontFamily, internal val displayWeight: FontWeight) {
    EDITORIAL_SERIF(FontFamily.Serif, FontWeight.Normal),
    GOOGLE_FLEX(FontFamily.SansSerif, FontWeight.Medium),
    NEO_GEOMETRIC(FontFamily.SansSerif, FontWeight.SemiBold)
}

/** Pass bundled FontFamily values to use a specific font. Each role keeps its Material size and line height. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun buildAppTypography(
    archetype: AppTypographyArchetype = AppTypographyArchetype.EDITORIAL_SERIF,
    displayFontFamily: FontFamily = archetype.displayFamily,
    bodyFontFamily: FontFamily = FontFamily.SansSerif
): Typography {
    val base = Typography()
    val tracked = if (archetype == AppTypographyArchetype.EDITORIAL_SERIF) (-0.45).sp else (-0.25).sp
    fun TextStyle.display(emphasized: Boolean = false) = copy(
        fontFamily = displayFontFamily,
        fontWeight = if (emphasized) FontWeight.Bold else archetype.displayWeight,
        letterSpacing = tracked
    )
    fun TextStyle.reading() = copy(fontFamily = bodyFontFamily)

    return base.copy(
        displayLarge = base.displayLarge.display(),
        displayMedium = base.displayMedium.display(),
        displaySmall = base.displaySmall.display(),
        headlineLarge = base.headlineLarge.display(),
        headlineMedium = base.headlineMedium.display(),
        headlineSmall = base.headlineSmall.display(),
        titleLarge = base.titleLarge.reading(),
        titleMedium = base.titleMedium.reading(),
        titleSmall = base.titleSmall.reading(),
        bodyLarge = base.bodyLarge.reading(),
        bodyMedium = base.bodyMedium.reading(),
        bodySmall = base.bodySmall.reading(),
        labelLarge = base.labelLarge.reading(),
        labelMedium = base.labelMedium.reading(),
        labelSmall = base.labelSmall.reading(),
        displayLargeEmphasized = base.displayLargeEmphasized.display(emphasized = true),
        displayMediumEmphasized = base.displayMediumEmphasized.display(emphasized = true),
        displaySmallEmphasized = base.displaySmallEmphasized.display(emphasized = true),
        headlineLargeEmphasized = base.headlineLargeEmphasized.display(emphasized = true),
        headlineMediumEmphasized = base.headlineMediumEmphasized.display(emphasized = true),
        headlineSmallEmphasized = base.headlineSmallEmphasized.display(emphasized = true),
        titleLargeEmphasized = base.titleLargeEmphasized.reading(),
        titleMediumEmphasized = base.titleMediumEmphasized.reading(),
        titleSmallEmphasized = base.titleSmallEmphasized.reading(),
        bodyLargeEmphasized = base.bodyLargeEmphasized.reading(),
        bodyMediumEmphasized = base.bodyMediumEmphasized.reading(),
        bodySmallEmphasized = base.bodySmallEmphasized.reading(),
        labelLargeEmphasized = base.labelLargeEmphasized.reading(),
        labelMediumEmphasized = base.labelMediumEmphasized.reading(),
        labelSmallEmphasized = base.labelSmallEmphasized.reading()
    )
}

fun TextStyle.tabularNumbers(): TextStyle = copy(
    fontFeatureSettings = listOfNotNull(fontFeatureSettings?.takeIf { it.isNotBlank() }, "tnum")
        .joinToString(", ")
)
