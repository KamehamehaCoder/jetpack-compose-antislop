// STARTER TEMPLATE
// Replace this package with <namespace>.core.designsystem using your build.gradle.kts.
package core.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Use standard Material corners for the containers that structure a screen. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val AppExpressiveShapes = Shapes()

fun concentricCornerRadius(outerRadius: Dp, inset: Dp): Dp =
    (outerRadius - inset).coerceAtLeast(0.dp)

/** Reserve these silhouettes for focal artwork, emblems, or illustrations. */
enum class AppFocalShape {
    ARCH, SUNNY, COOKIE_7, COOKIE_9, SOFT_BURST, CLOVER_4, PILL;

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    fun toComposeShape(): Shape = when (this) {
        ARCH -> MaterialShapes.Arch
        SUNNY -> MaterialShapes.Sunny
        COOKIE_7 -> MaterialShapes.Cookie7Sided
        COOKIE_9 -> MaterialShapes.Cookie9Sided
        SOFT_BURST -> MaterialShapes.SoftBurst
        CLOVER_4 -> MaterialShapes.Clover4Leaf
        PILL -> MaterialShapes.Pill
    }.toShape()
}

@Composable
fun AppFocalShapeFrame(
    focalShape: AppFocalShape,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = focalShape.toComposeShape(),
        color = MaterialTheme.colorScheme.tertiaryContainer
    ) {
        Box(contentAlignment = Alignment.Center, content = content)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppEditorialHeroCard(
    headline: String,
    summary: String,
    media: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    cornerRadius: Dp = 28.dp,
    mediaInset: Dp = AppSpacing.md,
    actions: (@Composable ColumnScope.() -> Unit)? = null
) {
    val inner = remember(cornerRadius, mediaInset) {
        RoundedCornerShape(concentricCornerRadius(cornerRadius, mediaInset))
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) },
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = mediaInset, top = mediaInset, end = mediaInset)
                    .clip(inner),
                content = media
            )
            Column(
                modifier = Modifier.padding(AppSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
            ) {
                if (eyebrow != null) {
                    Text(eyebrow, style = MaterialTheme.typography.labelMediumEmphasized,
                        color = MaterialTheme.colorScheme.primary)
                }
                Text(headline, modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineMediumEmphasized)
                Text(summary, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                actions?.invoke(this)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppMorphingPrimaryControl(
    isActive: Boolean,
    contentDescription: String,
    onActiveChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable BoxScope.() -> Unit
) {
    val motion = MaterialTheme.motionScheme
    val colors = MaterialTheme.colorScheme
    val corners by animateIntAsState(
        if (isActive) 28 else 50, motion.fastSpatialSpec(), label = "control-corners"
    )
    val container by animateColorAsState(
        if (isActive) colors.primary else colors.primaryContainer,
        motion.fastEffectsSpec(), label = "control-container"
    )
    val content by animateColorAsState(
        if (isActive) colors.onPrimary else colors.onPrimaryContainer,
        motion.fastEffectsSpec(), label = "control-content"
    )
    val shape = RoundedCornerShape(percent = corners.coerceIn(0, 50))
    Surface(shape = shape, color = container, contentColor = content) {
        Box(
            modifier = modifier
                .size(56.dp)
                .clip(shape)
                .toggleable(value = isActive, role = Role.Switch, onValueChange = onActiveChange)
                .semantics { this.contentDescription = contentDescription },
            contentAlignment = Alignment.Center,
            content = icon
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppEditorialStatVignette(
    metric: String,
    label: String,
    supportingText: String,
    modifier: Modifier = Modifier,
    focalShape: AppFocalShape = AppFocalShape.ARCH
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppFocalShapeFrame(focalShape, Modifier.size(36.dp)) {}
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Text(metric, style = MaterialTheme.typography.headlineMediumEmphasized.tabularNumbers())
            Text(label, style = MaterialTheme.typography.titleMediumEmphasized)
            Text(supportingText, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
