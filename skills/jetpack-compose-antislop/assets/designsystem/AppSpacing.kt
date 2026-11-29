// STARTER TEMPLATE
// Agent instruction: Read `namespace` from the project's `build.gradle.kts`
// and replace `package core.designsystem` with `<namespace>.core.designsystem`.
package core.designsystem

import androidx.compose.ui.unit.dp

/**
 * Strict 4dp / 8dp spatial rhythm tokens shared across all screens and components.
 */
object AppSpacing {
    val xxs = 2.dp   // Gap between segmented grouped list rows
    val xs = 4.dp    // Tight icon-to-badge spacing
    val sm = 8.dp    // Inline icon-to-text, chip gaps
    val md = 12.dp   // Card internal spacing, standard list gap
    val lg = 16.dp   // Screen horizontal margin, card padding
    val xl = 24.dp   // Section separation, dialog padding
    val xxl = 32.dp  // Hero breathing room
}
