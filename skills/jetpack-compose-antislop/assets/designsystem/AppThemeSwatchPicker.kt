// STARTER TEMPLATE
// Replace this package with <namespace>.core.designsystem using your build.gradle.kts.
package core.designsystem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun AppThemeSwatchRow(
    selectedPalette: AppPalettePreset,
    onSelectPalette: (AppPalettePreset) -> Unit,
    modifier: Modifier = Modifier,
    palettes: List<AppPalettePreset> = AppPalettePreset.entries,
    contentPadding: PaddingValues = PaddingValues(horizontal = AppSpacing.lg),
    paletteLabel: @Composable (AppPalettePreset) -> String = { it.palette.label }
) {
    LazyRow(
        modifier = modifier.selectableGroup(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
        items(items = palettes, key = { it.name }, contentType = { "palette-swatch" }) { preset ->
            PixelTriToneSwatch(
                palette = preset.palette,
                label = paletteLabel(preset),
                isSelected = preset == selectedPalette,
                onClick = { onSelectPalette(preset) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PixelTriToneSwatch(
    palette: EditorialPalette,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = palette.lightScheme
    val theme = MaterialTheme.colorScheme
    val selection by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "swatch-selection"
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(44.dp)) {
            val fraction = selection.coerceIn(0f, 1f)
            val stroke = 2.dp.toPx()
            val radius = size.minDimension / 2f
            val inset = 4.dp.toPx() * fraction
            val arcLength = 2f * (radius - inset)
            val arcOrigin = Offset(center.x - arcLength / 2f, center.y - arcLength / 2f)
            val arcSize = Size(arcLength, arcLength)
            drawArc(colors.primary, 180f, 180f, true, arcOrigin, arcSize)
            drawArc(colors.secondary, 90f, 90f, true, arcOrigin, arcSize)
            drawArc(colors.tertiary, 0f, 90f, true, arcOrigin, arcSize)

            if (fraction > 0f) {
                drawCircle(theme.primary, radius - stroke / 2f, alpha = fraction, style = Stroke(stroke))
                drawCircle(theme.primaryContainer, 10.dp.toPx() * fraction, alpha = fraction)
                val check = 1.dp.toPx() * fraction
                val elbow = center + Offset(-check, 3f * check)
                drawLine(theme.onPrimaryContainer, center + Offset(-4f * check, 0f), elbow,
                    strokeWidth = stroke, cap = StrokeCap.Round, alpha = fraction)
                drawLine(theme.onPrimaryContainer, elbow, center + Offset(5f * check, -3f * check),
                    strokeWidth = stroke, cap = StrokeCap.Round, alpha = fraction)
            }
        }
    }
}
