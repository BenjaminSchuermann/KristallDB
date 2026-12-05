package app.kristallkammer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Scale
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kristallkammer.data.Format
import app.kristallkammer.data.StoneWithPhotos
import app.kristallkammer.ui.AppViewModelFactory
import app.kristallkammer.ui.CountEntry
import app.kristallkammer.ui.StatsViewModel
import app.kristallkammer.ui.components.EmptyState
import app.kristallkammer.ui.components.PhotoImage
import app.kristallkammer.ui.components.SectionCard

@Composable
fun StatsScreen(
    onBack: () -> Unit,
    onOpenStone: (Long) -> Unit,
    vm: StatsViewModel = viewModel(factory = AppViewModelFactory),
) {
    val s by vm.stats.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meine Sammlung in Zahlen") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Zurück") }
                },
            )
        },
    ) { padding ->
        if (!s.loaded) return@Scaffold
        if (s.stones == 0) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(Icons.Outlined.BarChart, "Noch keine Steine", "Sobald du Steine erfasst hast, siehst du hier spannende Zahlen.")
            }
            return@Scaffold
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigNumber("${s.stones}", "Steine", Modifier.weight(1f))
                BigNumber("${s.photos}", "Fotos", Modifier.weight(1f))
                BigNumber("${s.favorites}", "Favoriten", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigNumber(Format.money(s.totalValue, currency), "Gesamtwert", Modifier.weight(1f))
                BigNumber(Format.weight(s.totalWeight).substringBefore("  ("), "Gesamtgewicht", Modifier.weight(1f))
            }
            if (s.totalPurchase > 0 || s.countries > 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (s.totalPurchase > 0) BigNumber(Format.money(s.totalPurchase, currency), "Ausgegeben", Modifier.weight(1f))
                    if (s.countries > 0) BigNumber("${s.countries}", if (s.countries == 1) "Herkunftsland" else "Herkunftsländer", Modifier.weight(1f))
                }
            }

            if (s.mostValuable.isNotEmpty()) SectionCard("Die wertvollsten Steine", Icons.Outlined.EmojiEvents) {
                s.mostValuable.forEachIndexed { i, it ->
                    RankRow(i + 1, it, Format.money(it.stone.value, currency)) { onOpenStone(it.stone.id) }
                }
            }
            if (s.heaviest.isNotEmpty()) SectionCard("Die schwersten Steine", Icons.Outlined.Scale) {
                s.heaviest.forEachIndexed { i, it ->
                    RankRow(i + 1, it, Format.weight(it.stone.weightGrams).substringBefore("  (")) { onOpenStone(it.stone.id) }
                }
            }
            if (s.hardest != null && s.softest != null && s.hardest != s.softest) {
                SectionCard("Härte-Rekorde", Icons.Outlined.Diamond) {
                    RankRow(null, s.hardest!!, "Härte ${s.hardest!!.stone.mohsHardness}", label = "Härtester") { onOpenStone(s.hardest!!.stone.id) }
                    RankRow(null, s.softest!!, "Härte ${s.softest!!.stone.mohsHardness}", label = "Weichster") { onOpenStone(s.softest!!.stone.id) }
                }
            }

            Bars("Nach Kategorie", Icons.Outlined.Category, s.byCategory)
            Bars("Nach Form", Icons.Outlined.Diamond, s.byForm)
            Bars("Nach Farbe", Icons.Outlined.Palette, s.byColor)
            Bars("Wie bekommen?", Icons.Outlined.Place, s.byAcquisition)
        }
    }
}

@Composable
private fun BigNumber(value: String, label: String, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

@Composable
private fun RankRow(rank: Int?, item: StoneWithPhotos, value: String, label: String? = null, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (rank != null) {
            Text(
                "$rank.",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(28.dp),
            )
        }
        PhotoImage(
            item.mainPhoto,
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp)),
            placeholderIconSize = 20.dp,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            if (label != null) Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text(item.stone.name, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
            Text(
                Format.inventory(item.stone.inventoryNumber),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Bars(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, entries: List<CountEntry>) {
    // Nur anzeigen, wenn es etwas zu vergleichen gibt
    if (entries.isEmpty() || (entries.size == 1 && entries[0].label == "Ohne Angabe")) return
    val max = entries.maxOf { it.count }.coerceAtLeast(1)
    SectionCard(title, icon) {
        entries.take(10).forEach { e ->
            Column(Modifier.padding(vertical = 4.dp)) {
                Row {
                    Text(e.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${e.count}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(3.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(e.count.toFloat() / max)
                            .clip(RoundedCornerShape(5.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}
