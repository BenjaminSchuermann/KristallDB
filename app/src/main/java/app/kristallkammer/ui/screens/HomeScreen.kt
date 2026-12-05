package app.kristallkammer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kristallkammer.data.Format
import app.kristallkammer.ui.AppViewModelFactory
import app.kristallkammer.ui.HomeViewModel
import app.kristallkammer.ui.components.EmptyState
import app.kristallkammer.ui.components.PhotoImage
import app.kristallkammer.ui.components.StoneTile

@Composable
fun HomeScreen(
    onOpenCategory: (Long) -> Unit,
    onOpenAll: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenStone: (Long) -> Unit,
    onNewStone: () -> Unit,
    onNewCategory: () -> Unit,
    onStats: () -> Unit,
    onSettings: () -> Unit,
    vm: HomeViewModel = viewModel(factory = AppViewModelFactory),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val scroll = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Diamond, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Kristallkammer", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    IconButton(onClick = onOpenAll) { Icon(Icons.Outlined.Search, "Suchen") }
                    IconButton(onClick = onStats) { Icon(Icons.Outlined.BarChart, "Statistik") }
                    IconButton(onClick = onSettings) { Icon(Icons.Outlined.Settings, "Einstellungen & Sicherung") }
                },
                scrollBehavior = scroll,
            )
        },
        floatingActionButton = {
            if (state.loaded && (state.stoneCount > 0 || state.categories.isNotEmpty())) {
                ExtendedFloatingActionButton(
                    onClick = onNewStone,
                    icon = { Icon(Icons.Filled.Add, null) },
                    text = { Text("Neuer Stein") },
                )
            }
        },
    ) { padding ->
        if (!state.loaded) return@Scaffold

        if (state.stoneCount == 0 && state.categories.isEmpty()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                EmptyState(
                    Icons.Filled.Diamond,
                    "Willkommen in deiner Kristallkammer!",
                    "Lege zuerst Kategorien an – z. B. „Quarze“, „Edelsteine“ oder „Fundstücke“ – " +
                        "und fotografiere dann deine Steine. Jeder Stein kann mehrere Fotos haben.",
                )
                Button(onClick = onNewCategory, modifier = Modifier.fillMaxWidth(0.8f)) {
                    Icon(Icons.Outlined.CreateNewFolder, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Erste Kategorie anlegen")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onNewStone, modifier = Modifier.fillMaxWidth(0.8f)) {
                    Icon(Icons.Filled.Add, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Gleich einen Stein erfassen")
                }
            }
            return@Scaffold
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(160.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding() + 4.dp, bottom = padding.calculateBottomPadding() + 96.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Übersicht
            item(span = { GridItemSpan(maxLineSpan) }) {
                SummaryCard(
                    stones = state.stoneCount,
                    categories = state.categories.size,
                    value = if (state.totalValue > 0) Format.money(state.totalValue, currency) else null,
                )
            }

            // Schnellzugriff
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickTile(
                        "Alle Steine", "${state.stoneCount}", Icons.Outlined.Inventory2, state.allPhoto,
                        onOpenAll, Modifier.weight(1f),
                    )
                    QuickTile(
                        "Favoriten", "${state.favorites}", Icons.Filled.Star, state.favoritePhoto,
                        onOpenFavorites, Modifier.weight(1f),
                    )
                }
            }

            // Zuletzt hinzugefügt
            if (state.recent.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        SectionTitle("Zuletzt hinzugefügt")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(state.recent, key = { it.stone.id }) { s ->
                                StoneTile(s, onClick = { onOpenStone(s.stone.id) }, modifier = Modifier.width(120.dp))
                            }
                        }
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) { SectionTitle("Kategorien") }

            items(state.categories, key = { it.category.id }) { c ->
                CategoryCard(
                    name = c.category.name,
                    subtitle = when (c.stoneCount) {
                        0 -> "noch leer"
                        1 -> "1 Stein"
                        else -> "${c.stoneCount} Steine"
                    },
                    photo = c.category.coverPhoto ?: c.fallbackPhoto,
                    onClick = { onOpenCategory(c.category.id) },
                )
            }
            if (state.uncategorized > 0) {
                item(key = "uncategorized") {
                    CategoryCard(
                        name = "Ohne Kategorie",
                        subtitle = if (state.uncategorized == 1) "1 Stein" else "${state.uncategorized} Steine",
                        photo = state.uncategorizedPhoto,
                        onClick = { onOpenCategory(-1) },
                    )
                }
            }
            item(key = "new_category") {
                NewCategoryCard(onNewCategory)
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
    )
}

@Composable
private fun SummaryCard(stones: Int, categories: Int, value: String?) {
    Box(
        Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.secondaryContainer)
                ),
                RoundedCornerShape(20.dp),
            )
            .padding(18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            SummaryNumber("$stones", if (stones == 1) "Stein" else "Steine")
            SummaryNumber("$categories", if (categories == 1) "Kategorie" else "Kategorien")
            if (value != null) SummaryNumber(value, "Gesamtwert")
        }
    }
}

@Composable
private fun SummaryNumber(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

@Composable
private fun QuickTile(
    title: String, count: String, icon: ImageVector, photo: String?,
    onClick: () -> Unit, modifier: Modifier,
) {
    Card(onClick = onClick, modifier = modifier.height(72.dp), shape = RoundedCornerShape(16.dp)) {
        Box(Modifier.fillMaxSize()) {
            PhotoImage(photo, Modifier.fillMaxSize(), placeholderIconSize = 24.dp)
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.75f), Color.Black.copy(alpha = 0.15f))))
            )
            Row(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(count, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
fun CategoryCard(name: String, subtitle: String, photo: String?, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.85f)
        ) {
            PhotoImage(photo, Modifier.fillMaxSize(), placeholderIconSize = 56.dp)
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.45f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.8f),
                        )
                    )
            )
            Column(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(
                    name,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
                Text(subtitle, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun NewCategoryCard(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.85f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                Icons.Outlined.CreateNewFolder, null,
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text("Neue Kategorie", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
    }
}
