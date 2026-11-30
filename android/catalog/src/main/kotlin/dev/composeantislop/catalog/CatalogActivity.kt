package dev.composeantislop.catalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

class CatalogActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        setContent {
            Catalog { dark ->
                insetsController.isAppearanceLightStatusBars = !dark
                insetsController.isAppearanceLightNavigationBars = !dark
            }
        }
    }
}

@Composable
private fun Catalog(onDarkAppearance: (Boolean) -> Unit) {
    var darkTheme by rememberSaveable { mutableStateOf(false) }
    var palette by rememberSaveable { mutableStateOf(0) }
    var downloadedOnly by rememberSaveable { mutableStateOf(false) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    SideEffect { onDarkAppearance(darkTheme) }

    CatalogTheme(darkTheme, palette) {
        Scaffold { insets ->
            Box(
                modifier = Modifier.fillMaxSize().padding(insets),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .testTag("settings")
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    CatalogHeading()
                    CatalogAppearance(palette, onPaletteChange = { palette = it }) {
                        SettingSwitch("Dark appearance", darkTheme, onCheckedChange = { darkTheme = it })
                    }
                    CatalogLibrary(downloadedOnly) { showFilters = true }
                }
            }
        }
        if (showFilters) {
            FilterSheet(
                downloadedOnly = downloadedOnly,
                onDismiss = { showFilters = false },
                onApply = {
                    downloadedOnly = it
                    showFilters = false
                }
            )
        }
    }
}

@Composable
private fun FilterSheet(downloadedOnly: Boolean, onDismiss: () -> Unit, onApply: (Boolean) -> Unit) {
    var draft by rememberSaveable { mutableStateOf(downloadedOnly) }
    CatalogSheet(onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .testTag("filters")
                .padding(start = 24.dp, end = 24.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Library filters", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
            SettingSwitch("Downloaded only", draft, onCheckedChange = { draft = it })
            Button(onClick = { onApply(draft) }, modifier = Modifier.fillMaxWidth()) {
                Text("Apply filters")
            }
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
        }
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
internal fun ColumnScope.AppearanceHeading() {
    Text("Appearance", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
}
