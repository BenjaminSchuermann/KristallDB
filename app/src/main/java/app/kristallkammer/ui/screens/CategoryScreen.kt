package app.kristallkammer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kristallkammer.data.Format
import app.kristallkammer.ui.AppViewModelFactory
import app.kristallkammer.ui.CategoryViewModel
import app.kristallkammer.ui.components.EmptyState
import app.kristallkammer.ui.components.PhotoImage
import app.kristallkammer.ui.components.StoneTile

@Composable
fun CategoryScreen(
    onBack: () -> Unit,
    onOpenStone: (Long) -> Unit,
    onNewStone: (Long) -> Unit,
    onEditCategory: (Long) -> Unit,
    vm: CategoryViewModel = viewModel(factory = AppViewModelFactory),
) {
    val category by vm.category.collectAsStateWithLifecycle()
    val stones by vm.stones.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val isReal = vm.categoryId > 0
    val title = if (isReal) category?.name ?: "" else "Ohne Kategorie"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Zurück") }
                },
                actions = {
                    if (isReal) IconButton(onClick = { onEditCategory(vm.categoryId) }) {
                        Icon(Icons.Outlined.Edit, "Kategorie bearbeiten")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onNewStone(vm.categoryId) },
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text("Stein hinzufügen") },
            )
        },
    ) { padding ->
        val list = stones ?: return@Scaffold
        LazyVerticalGrid(
            columns = GridCells.Adaptive(110.dp),
            contentPadding = PaddingValues(
                start = 12.dp, end = 12.dp,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 96.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (isReal) {
                val c = category
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(20.dp))
                        ) {
                            PhotoImage(
                                c?.coverPhoto ?: list.firstNotNullOfOrNull { it.mainPhoto },
                                Modifier.fillMaxSize(), placeholderIconSize = 72.dp,
                            )
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .background(Brush.verticalGradient(0.5f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.7f)))
                            )
                            Column(
                                Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    c?.name ?: "",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White, fontWeight = FontWeight.Bold,
                                )
                                val total = list.sumOf { it.stone.value ?: 0.0 }
                                Text(
                                    buildString {
                                        append(if (list.size == 1) "1 Stein" else "${list.size} Steine")
                                        if (total > 0) append("  ·  ${Format.money(total, currency)}")
                                    },
                                    color = Color.White.copy(alpha = 0.9f),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                        val desc = c?.description
                        if (!desc.isNullOrBlank()) {
                            Text(
                                desc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 10.dp, start = 4.dp, end = 4.dp),
                            )
                        }
                    }
                }
            }
            if (list.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyState(
                        Icons.Filled.Diamond,
                        "Noch keine Steine",
                        "Tippe auf „Stein hinzufügen“, um den ersten Stein dieser Kategorie zu fotografieren.",
                    )
                }
            }
            items(list, key = { it.stone.id }) { s ->
                StoneTile(s, onClick = { onOpenStone(s.stone.id) })
            }
        }
    }
}
