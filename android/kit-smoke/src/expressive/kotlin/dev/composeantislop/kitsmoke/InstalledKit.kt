package dev.composeantislop.kitsmoke

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import dev.composeantislop.kitsmoke.designsystem.AppExpressiveTheme
import dev.composeantislop.kitsmoke.designsystem.LibraryFiltersPattern

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun InstalledKit() {
    AppExpressiveTheme {
        LibraryFiltersPattern()
    }
}
