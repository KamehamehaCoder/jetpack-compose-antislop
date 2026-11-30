package example.audit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import core.designsystem.AppModalBottomSheet
import core.designsystem.AppSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibrarySettingsAfter() {
    var downloadedOnly by rememberSaveable { mutableStateOf(false) }
    var showFilters by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.padding(AppSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
        Text(
            text = if (downloadedOnly) "Downloaded titles" else "All titles",
            style = MaterialTheme.typography.titleMedium
        )
        Button(onClick = { showFilters = true }, modifier = Modifier.heightIn(min = 48.dp)) {
            Text("Filters")
        }
    }

    if (showFilters) {
        AppModalBottomSheet(onDismissRequest = { showFilters = false }) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(AppSpacing.lg)) {
                Button(onClick = {
                    downloadedOnly = !downloadedOnly
                    showFilters = false
                }) {
                    Text(if (downloadedOnly) "Show all titles" else "Show downloads only")
                }
            }
        }
    }
}
