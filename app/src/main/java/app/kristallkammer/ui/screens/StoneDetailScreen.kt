package app.kristallkammer.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kristallkammer.data.Catalog
import app.kristallkammer.data.Format
import app.kristallkammer.ui.AppViewModelFactory
import app.kristallkammer.ui.StoneDetailViewModel
import app.kristallkammer.ui.components.ConfirmDialog
import app.kristallkammer.ui.components.FactBox
import app.kristallkammer.ui.components.InfoRow
import app.kristallkammer.ui.components.PhotoImage
import app.kristallkammer.ui.components.SectionCard
import app.kristallkammer.ui.components.StarRating
import app.kristallkammer.ui.theme.StarGold
import kotlinx.coroutines.launch

@Composable
fun StoneDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onOpenPhoto: (Long, Int) -> Unit,
    onOpenCategory: (Long) -> Unit,
    vm: StoneDetailViewModel = viewModel(factory = AppViewModelFactory),
) {
    val data by vm.stone.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    var menu by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf(false) }

    val loaded = data ?: return
    val item = loaded.first
    if (item == null) {
        // Stein wurde gelöscht (oder existiert nicht) → zurück
        LaunchedEffect(Unit) { if (!deleting) onBack() }
        return
    }
    val s = item.stone
    val category = loaded.second
    val photos = item.photos

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(s.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Zurück") }
                },
                actions = {
                    IconButton(onClick = vm::toggleFavorite) {
                        if (s.favorite) Icon(Icons.Filled.Star, "Kein Favorit mehr", tint = StarGold)
                        else Icon(Icons.Outlined.StarOutline, "Als Favorit markieren")
                    }
                    IconButton(onClick = { onEdit(s.id) }) { Icon(Icons.Outlined.Edit, "Bearbeiten") }
                    Box {
                        IconButton(onClick = { menu = true }) { Icon(Icons.Outlined.MoreVert, "Mehr") }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(
                                text = { Text("Stein löschen") },
                                leadingIcon = { Icon(Icons.Outlined.Delete, null) },
                                onClick = { menu = false; confirmDelete = true },
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
        ) {
            // ---------- Fotos ----------
            if (photos.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.4f)
                ) {
                    PhotoImage(null, Modifier.fillMaxSize(), placeholderIconSize = 80.dp)
                    FilledTonalButton(
                        onClick = { onEdit(s.id) },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp),
                    ) {
                        Icon(Icons.Outlined.AddAPhoto, null)
                        Text("  Fotos hinzufügen")
                    }
                }
            } else {
                val pager = rememberPagerState { photos.size }
                val scope = rememberCoroutineScope()
                Box {
                    HorizontalPager(
                        state = pager,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f),
                        key = { photos[it].id },
                    ) { page ->
                        PhotoImage(
                            photos[page].fileName,
                            Modifier
                                .fillMaxSize()
                                .clickable { onOpenPhoto(s.id, page) },
                        )
                    }
                    if (photos.size > 1) {
                        Text(
                            "${pager.currentPage + 1} / ${photos.size}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                if (photos.size > 1) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        itemsIndexed(photos, key = { _, p -> p.id }) { i, p ->
                            val selected = i == pager.currentPage
                            PhotoImage(
                                p.fileName,
                                Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .then(
                                        if (selected) Modifier.border(
                                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                                            RoundedCornerShape(10.dp)
                                        ) else Modifier
                                    )
                                    .clickable { scope.launch { pager.animateScrollToPage(i) } },
                                placeholderIconSize = 20.dp,
                            )
                        }
                    }
                }
            }

            // ---------- Kopfbereich ----------
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        Format.inventory(s.inventoryNumber),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.tertiaryContainer, CircleShape)
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                    Spacer(Modifier.size(8.dp))
                    if (s.quality > 0) StarRating(s.quality, size = 18.dp)
                }
                Spacer(Modifier.height(6.dp))
                Text(s.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                if (!s.mineral.isNullOrBlank() && !s.mineral.equals(s.name, ignoreCase = true)) {
                    Text(s.mineral, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = { onOpenCategory(category?.id ?: -1L) },
                        label = { Text(category?.name ?: "Ohne Kategorie") },
                        leadingIcon = { Icon(Icons.Outlined.Folder, null, Modifier.size(18.dp)) },
                    )
                    if (s.value != null) AssistChip(
                        onClick = {},
                        label = { Text(Format.money(s.value, currency)) },
                    )
                    if (s.weightGrams != null) AssistChip(
                        onClick = {},
                        label = { Text(Format.weight(s.weightGrams)) },
                    )
                }
                val fact = Catalog.findMineral(s.mineral)?.fact ?: Catalog.findMineral(s.name)?.fact
                if (fact != null) {
                    Spacer(Modifier.height(10.dp))
                    FactBox(fact)
                }
            }

            // ---------- Details ----------
            Column(
                Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val hasProps = listOf(s.form, s.color, s.purity, s.transparency, s.mohsHardness, s.crystalSystem).any { !it.isNullOrBlank() }
                if (hasProps) SectionCard("Eigenschaften", Icons.Outlined.Science) {
                    InfoRow("Form", s.form)
                    InfoRow("Farbe", s.color)
                    InfoRow("Reinheit", s.purity)
                    InfoRow("Transparenz", s.transparency)
                    InfoRow("Mohs-Härte", s.mohsHardness)
                    InfoRow("Kristallsystem", s.crystalSystem)
                }

                val size = Format.size(s.lengthMm, s.widthMm, s.heightMm)
                if (s.weightGrams != null || size != null) SectionCard("Gewicht & Größe", Icons.Outlined.Scale) {
                    InfoRow("Gewicht", s.weightGrams?.let { Format.weight(it) })
                    InfoRow("Größe (L × B × H)", size)
                }

                if (s.value != null || s.purchasePrice != null) SectionCard("Wert", Icons.Outlined.Payments) {
                    InfoRow("Geschätzter Wert", s.value?.let { Format.money(it, currency) })
                    InfoRow("Kaufpreis", s.purchasePrice?.let { Format.money(it, currency) })
                }

                val hasOrigin = listOf(s.acquisition, s.acquiredFrom, s.locality, s.country).any { !it.isNullOrBlank() } || s.acquiredDate != null
                if (hasOrigin) SectionCard("Herkunft", Icons.Outlined.Place) {
                    InfoRow("Erhalten durch", s.acquisition)
                    InfoRow("Von / Händler", s.acquiredFrom)
                    InfoRow("Datum", s.acquiredDate?.let { Format.date(it) })
                    InfoRow("Fundort", s.locality)
                    InfoRow("Land", s.country)
                }

                if (!s.storageLocation.isNullOrBlank()) SectionCard("Aufbewahrung", Icons.Outlined.Inventory2) {
                    Text(s.storageLocation, style = MaterialTheme.typography.bodyLarge)
                }

                if (!s.notes.isNullOrBlank()) SectionCard("Notizen", Icons.AutoMirrored.Outlined.Notes) {
                    Text(s.notes, style = MaterialTheme.typography.bodyLarge)
                }

                Text(
                    "Erfasst am ${Format.date(s.createdAt)}" +
                        if (s.updatedAt - s.createdAt > 60_000) " · geändert am ${Format.date(s.updatedAt)}" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(4.dp),
                )
            }
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = "Stein löschen?",
            text = "„${s.name}“" + when (photos.size) {
                0 -> " wird endgültig gelöscht."
                1 -> " und sein Foto werden endgültig gelöscht."
                else -> " und alle ${photos.size} Fotos werden endgültig gelöscht."
            },
            confirmLabel = "Löschen",
            onConfirm = {
                deleting = true
                vm.delete { onBack() }
            },
            onDismiss = { confirmDelete = false },
        )
    }
}
