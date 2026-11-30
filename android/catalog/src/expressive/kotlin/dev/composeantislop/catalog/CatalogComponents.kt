package dev.composeantislop.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import core.designsystem.AppEditorialHeroCard
import core.designsystem.AppExpressiveTheme
import core.designsystem.AppFocalShape
import core.designsystem.AppFocalShapeFrame
import core.designsystem.AppGroupedListItem
import core.designsystem.AppGroupedListSection
import core.designsystem.AppModalBottomSheet
import core.designsystem.AppPalettePreset
import core.designsystem.AppThemeSwatchRow
import core.designsystem.GroupedItemPosition
import core.designsystem.LibraryFiltersPattern

@Composable
internal fun CatalogTheme(dark: Boolean, palette: Int, content: @Composable () -> Unit) {
    AppExpressiveTheme(preset = AppPalettePreset.entries[palette], darkTheme = dark, content = content)
}

@Composable
internal fun CatalogHeading() {
    AppEditorialHeroCard(
        headline = "Library settings",
        summary = "Personalize the catalog and choose what appears in your library.",
        media = {
            Box(
                Modifier.fillMaxWidth().height(92.dp).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                AppFocalShapeFrame(AppFocalShape.CLOVER_4, Modifier.size(64.dp)) {}
            }
        }
    )
}

@Composable
internal fun CatalogAppearance(palette: Int, onPaletteChange: (Int) -> Unit, content: @Composable () -> Unit) {
    Column {
        AppearanceHeading()
        AppThemeSwatchRow(
            palettes = AppPalettePreset.entries,
            selectedPalette = AppPalettePreset.entries[palette],
            onSelectPalette = { onPaletteChange(it.ordinal) }
        )
        Text("Palette: ${AppPalettePreset.entries[palette].palette.label}", style = MaterialTheme.typography.bodyMedium)
        content()
    }
}

@Composable
internal fun CatalogLibrary(downloaded: Boolean, onFilters: () -> Unit) {
    var showPattern by rememberSaveable { mutableStateOf(false) }
    AppGroupedListSection(title = "Library") {
        AppGroupedListItem(
            title = "Filters",
            subtitle = if (downloaded) "Downloaded titles" else "All titles",
            position = GroupedItemPosition.TOP,
            onClick = onFilters
        )
        AppGroupedListItem(
            title = if (showPattern) "Hide library filter pattern" else "Library filter pattern",
            position = GroupedItemPosition.BOTTOM,
            onClick = { showPattern = !showPattern }
        )
    }
    if (showPattern) {
        LibraryFiltersPattern(Modifier.padding(top = 16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CatalogSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    AppModalBottomSheet(onDismissRequest = onDismiss, content = content)
}
