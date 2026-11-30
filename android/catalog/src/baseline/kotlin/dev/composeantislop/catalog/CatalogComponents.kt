package dev.composeantislop.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import core.designsystem.AppBaselineBottomSheet
import core.designsystem.AppBaselineTheme

@Composable
internal fun CatalogTheme(dark: Boolean, palette: Int, content: @Composable () -> Unit) {
    AppBaselineTheme(darkTheme = dark, content = content)
}

@Composable
internal fun CatalogHeading() {
    Text("Library settings", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
}

@Composable
internal fun CatalogAppearance(palette: Int, onPaletteChange: (Int) -> Unit, content: @Composable () -> Unit) {
    Column {
        AppearanceHeading()
        content()
    }
}

@Composable
internal fun CatalogLibrary(downloaded: Boolean, onFilters: () -> Unit) {
    Column {
        Text("Library", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        Text(if (downloaded) "Downloaded titles" else "All titles")
        FilledTonalButton(onClick = onFilters, modifier = Modifier.fillMaxWidth()) { Text("Filters") }
    }
}

@Composable
internal fun CatalogSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    AppBaselineBottomSheet(onDismissRequest = onDismiss, content = content)
}
