package core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private enum class Genre(val label: String) {
    Fiction("Fiction"), Essays("Essays"), Memoir("Memoir"), Poetry("Poetry"),
    History("History"), Design("Design")
}

private data class LibraryBook(
    val title: String,
    val author: String,
    val genre: Genre,
    val downloaded: Boolean
)

private val library = listOf(
    LibraryBook("Persuasion", "Jane Austen", Genre.Fiction, true),
    LibraryBook("The Common Reader", "Virginia Woolf", Genre.Essays, true),
    LibraryBook("The Secret Garden", "Frances Hodgson Burnett", Genre.Fiction, true),
    LibraryBook("Essays of Elia", "Charles Lamb", Genre.Essays, true),
    LibraryBook("Silas Marner", "George Eliot", Genre.Fiction, true),
    LibraryBook("Walden", "Henry David Thoreau", Genre.Essays, true),
    LibraryBook("Jane Eyre", "Charlotte Brontë", Genre.Fiction, false),
    LibraryBook("The Story of My Life", "Helen Keller", Genre.Memoir, true),
    LibraryBook("Leaves of Grass", "Walt Whitman", Genre.Poetry, false),
    LibraryBook("The Histories", "Herodotus", Genre.History, true),
    LibraryBook("The Grammar of Ornament", "Owen Jones", Genre.Design, false)
)

private fun matchingBooks(genres: List<String>, downloadedOnly: Boolean) = library.filter { book ->
    (genres.isEmpty() || book.genre.name in genres) && (!downloadedOnly || book.downloaded)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryFiltersPattern(modifier: Modifier = Modifier) {
    var appliedGenres by rememberSaveable { mutableStateOf(arrayListOf("Fiction", "Essays")) }
    var appliedDownloaded by rememberSaveable { mutableStateOf(true) }
    var draftGenres by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var draftDownloaded by rememberSaveable { mutableStateOf(false) }
    var sheetOpen by rememberSaveable { mutableStateOf(false) }
    val books = matchingBooks(appliedGenres, appliedDownloaded)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Your library", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
        Text(bookCount(books.size), Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        FilledTonalButton(onClick = {
            draftGenres = ArrayList(appliedGenres)
            draftDownloaded = appliedDownloaded
            sheetOpen = true
        }) { Text("Filter books") }

        if (books.isEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("No books match", style = MaterialTheme.typography.titleMedium)
                Text("Clear your filters to see the full library.", style = MaterialTheme.typography.bodyMedium)
                FilledTonalButton(onClick = {
                    appliedGenres = arrayListOf()
                    appliedDownloaded = false
                }) { Text("Clear filters") }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            books.forEachIndexed { index, book ->
                BookRow(book, index, books.lastIndex)
            }
        }
    }

    if (sheetOpen) {
        AppModalBottomSheet(onDismissRequest = { sheetOpen = false }) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                Column(
                    Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Filter library", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
                    Text("Genres", Modifier.semantics { heading() }, style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Genre.entries.forEach { genre ->
                            val selected = genre.name in draftGenres
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    draftGenres = ArrayList(
                                        if (selected) draftGenres - genre.name else draftGenres + genre.name
                                    )
                                },
                                label = { Text(genre.label) },
                                modifier = Modifier.heightIn(min = 48.dp),
                                shape = if (selected) RoundedCornerShape(50) else MaterialTheme.shapes.medium,
                                leadingIcon = if (selected) {
                                    { SelectedCheck() }
                                } else {
                                    null
                                }
                            )
                        }
                    }
                    DownloadedFilter(draftDownloaded) { draftDownloaded = it }
                }

                FilterActions(
                    count = matchingBooks(draftGenres, draftDownloaded).size,
                    canReset = draftGenres.isNotEmpty() || draftDownloaded,
                    onReset = {
                        draftGenres = arrayListOf()
                        draftDownloaded = false
                    },
                    onApply = {
                        appliedGenres = ArrayList(draftGenres)
                        appliedDownloaded = draftDownloaded
                        sheetOpen = false
                    }
                )
            }
        }
    }
}

@Composable
private fun BookRow(book: LibraryBook, index: Int, lastIndex: Int) {
    val colors = MaterialTheme.colorScheme
    val coverColors = when (index % 3) {
        0 -> colors.primaryContainer to colors.onPrimaryContainer
        1 -> colors.secondaryContainer to colors.onSecondaryContainer
        else -> colors.tertiaryContainer to colors.onTertiaryContainer
    }
    val top = if (index == 0) 20.dp else 6.dp
    val bottom = if (index == lastIndex) 20.dp else 6.dp
    Surface(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom),
        color = colors.surfaceContainerLow
    ) {
        Row(
            Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(width = 40.dp, height = 48.dp).clearAndSetSemantics {},
                shape = RoundedCornerShape(10.dp),
                color = coverColors.first,
                contentColor = coverColors.second
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(book.title.take(1), style = MaterialTheme.typography.titleMedium, maxLines = 1)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(book.title, style = MaterialTheme.typography.titleMedium)
                Text("${book.author} · ${book.genre.label}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            BookAvailability(book.downloaded)
        }
    }
}

@Composable
private fun BookAvailability(downloaded: Boolean) {
    val colors = MaterialTheme.colorScheme
    val label = if (downloaded) "Available offline" else "Online only"
    Surface(
        modifier = Modifier.size(26.dp).semantics { contentDescription = label },
        shape = RoundedCornerShape(50),
        color = if (downloaded) colors.primary else colors.surfaceContainerLow,
        contentColor = if (downloaded) colors.onPrimary else colors.onSurfaceVariant
    ) {
        Box(contentAlignment = Alignment.Center) {
            val ink = LocalContentColor.current
            Canvas(Modifier.size(17.dp)) {
                val u = size.width / 24f
                val icon = Path().apply {
                    if (downloaded) {
                        moveTo(12 * u, 4 * u)
                        lineTo(12 * u, 15 * u)
                        moveTo(8 * u, 11 * u)
                        lineTo(12 * u, 15 * u)
                        lineTo(16 * u, 11 * u)
                        moveTo(7 * u, 19 * u)
                        lineTo(17 * u, 19 * u)
                    } else {
                        moveTo(7 * u, 18 * u)
                        cubicTo(1 * u, 18 * u, 1 * u, 10 * u, 7 * u, 10 * u)
                        cubicTo(10 * u, 5 * u, 17 * u, 7 * u, 18 * u, 12 * u)
                        cubicTo(24 * u, 12 * u, 23 * u, 18 * u, 18 * u, 18 * u)
                        close()
                    }
                }
                drawPath(icon, ink, style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round))
            }
        }
    }
}

@Composable
private fun SelectedCheck() {
    val color = LocalContentColor.current
    Canvas(Modifier.size(18.dp)) {
        val start = Offset(size.width * .2f, size.height * .53f)
        val middle = Offset(size.width * .42f, size.height * .75f)
        val end = Offset(size.width * .82f, size.height * .29f)
        drawLine(color, start, middle, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        drawLine(color, middle, end, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
    }
}

@Composable
private fun DownloadedFilter(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = if (checked) colors.secondaryContainer else colors.surfaceContainerHighest
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp)
                .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Downloaded only", style = MaterialTheme.typography.titleSmall)
                Text("Available offline", style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = checked, onCheckedChange = null)
        }
    }
}

@Composable
private fun FilterActions(count: Int, canReset: Boolean, onReset: () -> Unit, onApply: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp)) {
        val stacked = maxWidth < 320.dp || LocalDensity.current.fontScale >= 1.5f
        val label = "Show ${bookCount(count)}"
        if (stacked) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FilledTonalButton(onClick = onReset, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = canReset) {
                    Text("Reset")
                }
                Button(onClick = onApply, Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                    Text(label, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = onReset, Modifier.heightIn(min = 48.dp), enabled = canReset) {
                    Text("Reset")
                }
                Button(onClick = onApply, Modifier.weight(1f).heightIn(min = 56.dp)) {
                    Text(label, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
        }
    }
}

private fun bookCount(count: Int) = if (count == 1) "1 book" else "$count books"
