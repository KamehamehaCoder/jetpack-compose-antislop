package dev.composeantislop.kitsmoke

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import dev.composeantislop.kitsmoke.designsystem.AppBaselineBottomSheet
import dev.composeantislop.kitsmoke.designsystem.AppBaselineTheme

@Composable
fun InstalledKit(onDismiss: () -> Unit) {
    AppBaselineTheme {
        AppBaselineBottomSheet(onDismissRequest = onDismiss) {
            Text("Library filters")
        }
    }
}
