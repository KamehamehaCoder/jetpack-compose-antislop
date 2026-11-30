package core.designsystem

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt

@Immutable
data class AppNavigationTransitions(
    val sharedAxisXEnter: EnterTransition,
    val sharedAxisXExit: ExitTransition,
    val sharedAxisXPopEnter: EnterTransition,
    val sharedAxisXPopExit: ExitTransition,
    val fadeThroughEnter: EnterTransition,
    val fadeThroughExit: ExitTransition
)

/** Captures the theme motion scheme in composition for use in navigation transition callbacks. */
@Composable
fun rememberAppNavigationTransitions(): AppNavigationTransitions {
    val motionScheme = MaterialTheme.motionScheme
    return remember(motionScheme) {
        val spatialOffsetSpec = motionScheme.defaultSpatialSpec<IntOffset>()
        val spatialScaleSpec = motionScheme.defaultSpatialSpec<Float>()
        val effectsInSpec = motionScheme.defaultEffectsSpec<Float>()
        val effectsOutSpec = motionScheme.fastEffectsSpec<Float>()

        AppNavigationTransitions(
            sharedAxisXEnter = slideInHorizontally(
                animationSpec = spatialOffsetSpec,
                initialOffsetX = { (it * 0.12f).roundToInt() }
            ) + fadeIn(animationSpec = effectsInSpec),
            sharedAxisXExit = slideOutHorizontally(
                animationSpec = spatialOffsetSpec,
                targetOffsetX = { -(it * 0.08f).roundToInt() }
            ) + fadeOut(animationSpec = effectsOutSpec),
            sharedAxisXPopEnter = slideInHorizontally(
                animationSpec = spatialOffsetSpec,
                initialOffsetX = { -(it * 0.08f).roundToInt() }
            ) + fadeIn(animationSpec = effectsInSpec),
            sharedAxisXPopExit = slideOutHorizontally(
                animationSpec = spatialOffsetSpec,
                targetOffsetX = { (it * 0.12f).roundToInt() }
            ) + fadeOut(animationSpec = effectsOutSpec),
            fadeThroughEnter = fadeIn(animationSpec = effectsInSpec) +
                scaleIn(animationSpec = spatialScaleSpec, initialScale = 0.96f),
            fadeThroughExit = fadeOut(animationSpec = effectsOutSpec) +
                scaleOut(animationSpec = effectsOutSpec, targetScale = 0.98f)
        )
    }
}
