package app.kristallkammer.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ViewModule
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kristallkammer.ui.AppViewModelFactory
import app.kristallkammer.ui.SortMode
import app.kristallkammer.ui.StoneListViewModel
import app.kristallkammer.ui.components.EmptyState
import app.kristallkammer.ui.components.StoneTile

@Composable
fun StoneListScreen(
    onBack: () -> Unit,
    onOpenStone: (Long) -> Unit,
    onNewStone: () -> Unit,
    vm: StoneListViewModel = viewModel(factory = AppViewModelFactory),
) {
    val stones by vm.stones.collectAsStateWithLifecycle()
    val categories by vm.categories.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    val catFilter by vm.categoryFilter.collectAsStateWithLifecycle()
    val favOnly by vm.favoritesOnly.collectAsStateWithLifecycle()
    val sort by vm.sort.collectAsStateWithLifecycle()
    var sortMenu by rememberSaveable { mutableStateOf(false) }
    var bigTiles by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (vm.favoritesOnlyStart) "Favoriten" else "Alle Steine") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Zurück") }
                },
                actions = {
                    IconButton(onClick = { bigTiles = !bigTiles }) {
                        Icon(
                            if (bigTiles) Icons.Outlined.ViewModule else Icons.Outlined.GridView,
                            if (bigTiles) "Kleine Bilder" else "Große Bilder",
                        )
                    }
                    Box {
                        IconButton(onClick = { sortMenu = true }) {
                            Icon(Icons.AutoMirrored.Filled.Sort, "Sortieren")
                        }
                        DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                            SortMode.entries.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m.label) },
                                    onClick = { vm.sort.value = m; sortMenu = false },
                                    trailingIcon = { if (m == sort) Icon(Icons.Filled.Check, null) },
                                )
                            }
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewStone) { Icon(Icons.Filled.Add, "Neuer Stein") }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { vm.query.value = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                placeholder = { Text("Suchen: Name, Fundort, Farbe, #Nummer …") },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                trailingIcon = {
                    if (query.isNotEmpty()) IconButton(onClick = { vm.query.value = "" }) {
                        Icon(Icons.Filled.Close, "Suche löschen")
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = favOnly,
                        onClick = { vm.favoritesOnly.value = !favOnly },
                        label = { Text("Favoriten") },
                        leadingIcon = { Icon(Icons.Filled.Star, null) },
                    )
                }
                item {
                    FilterChip(
                        selected = catFilter == null,
                        onClick = { vm.categoryFilter.value = null },
                        label = { Text("Alle Kategorien") },
                    )
                }
                items(categories, key = { it.id }) { c ->
                    FilterChip(
                        selected = catFilter == c.id,
                        onClick = { vm.categoryFilter.value = if (catFilter == c.id) null else c.id },
                        label = { Text(c.name) },
                    )
                }
                item {
                    FilterChip(
                        selected = catFilter == -1L,
                        onClick = { vm.categoryFilter.value = if (catFilter == -1L) null else -1L },
                        label = { Text("Ohne Kategorie") },
                    )
                }
            }

            val list = stones ?: return@Column
            if (list.isEmpty()) {
                EmptyState(
                    Icons.Outlined.Search,
                    "Nichts gefunden",
                    if (query.isNotBlank() || catFilter != null || favOnly) "Versuche einen anderen Suchbegriff oder Filter."
                    else "Hier erscheinen alle deine Steine.",
                )
                return@Column
            }
            Text(
                if (list.size == 1) "1 Stein" else "${list.size} Steine",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(if (bigTiles) 170.dp else 105.dp),
                contentPadding = PaddingValues(
                    start = 12.dp, end = 12.dp, top = 8.dp,
                    bottom = padding.calculateBottomPadding() + 88.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(list, key = { it.stone.id }) { s ->
                    StoneTile(s, onClick = { onOpenStone(s.stone.id) })
                }
            }
        }
    }
}
