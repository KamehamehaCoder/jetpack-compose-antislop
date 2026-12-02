package example.audit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibrarySettingsBefore() {
    var downloadedOnly by rememberSaveable { mutableStateOf(false) }
    var showFilters by rememberSaveable { mutableStateOf(false) }

    Column {
        Text(if (downloadedOnly) "Downloaded titles" else "All titles")
        Button(onClick = { showFilters = true }, modifier = Modifier.height(48.dp)) {
            Text("Filters")
        }
    }

    if (showFilters) {
        ModalBottomSheet(onDismissRequest = { showFilters = false }) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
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
