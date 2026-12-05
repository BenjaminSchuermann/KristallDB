package app.kristallkammer.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import app.kristallkammer.data.Format
import app.kristallkammer.data.Settings
import app.kristallkammer.ui.AppViewModelFactory
import app.kristallkammer.ui.SettingsViewModel
import app.kristallkammer.ui.components.SectionCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    vm: SettingsViewModel = viewModel(factory = AppViewModelFactory),
) {
    val currency by vm.currency.collectAsStateWithLifecycle()
    val lastBackup by vm.lastBackup.collectAsStateWithLifecycle()
    var pendingImport by rememberSaveable { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri -> if (uri != null) vm.export(uri) }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) pendingImport = uri.toString() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Einstellungen & Sicherung") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Zurück") }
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SectionCard("Währung", Icons.Outlined.Payments) {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    Settings.CURRENCIES.forEachIndexed { i, c ->
                        SegmentedButton(
                            selected = c == currency,
                            onClick = { vm.setCurrency(c) },
                            shape = SegmentedButtonDefaults.itemShape(i, Settings.CURRENCIES.size),
                        ) { Text(c) }
                    }
                }
            }

            SectionCard("Sicherung", Icons.Outlined.Backup) {
                Text(
                    "Alle Steine und Fotos sind nur auf diesem Handy gespeichert. " +
                        "Erstelle ab und zu eine Sicherung und lege sie z. B. auf einem Computer, " +
                        "USB-Stick oder in einer Cloud ab – dann ist die Sammlung auch bei einem " +
                        "kaputten oder neuen Handy nicht verloren.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(12.dp))
                val last = lastBackup
                val overdue = last == null || System.currentTimeMillis() - last > 30L * 24 * 60 * 60 * 1000
                Text(
                    if (last == null) "Letzte Sicherung: noch keine erstellt"
                    else "Letzte Sicherung: ${Format.dateTime(last)} (${Format.ago(last)})",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val date = SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.ROOT).format(Date())
                        exportLauncher.launch("Kristallkammer-Sicherung-$date.zip")
                    },
                    enabled = !vm.busy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Outlined.Save, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sicherung erstellen")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream", "*/*")) },
                    enabled = !vm.busy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Outlined.Restore, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sicherung wiederherstellen")
                }
                if (vm.busy) {
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
                vm.message?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                }
            }

            SectionCard("Über die App", Icons.Outlined.Info) {
                Text(
                    "Kristallkammer 1.0 – dein persönlicher Katalog für Kristalle, Edelsteine und Mineralien.\n\n" +
                        "Tipps:\n" +
                        "• Schreib die Inventarnummer (z. B. #0007) auf einen kleinen Aufkleber an der Schachtel – " +
                        "so findest du den Stein in der App sofort über die Suche.\n" +
                        "• Fotografiere Steine auf einem einfarbigen Untergrund bei Tageslicht.\n" +
                        "• Ein Foto mit Lineal oder Münze daneben zeigt die Größe.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }

    pendingImport?.let { uriString ->
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text("Sicherung wiederherstellen?") },
            text = {
                Text(
                    "Die aktuelle Sammlung auf diesem Handy wird dabei komplett durch den Inhalt der " +
                        "Sicherung ersetzt. Das kann nicht rückgängig gemacht werden."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingImport = null
                    vm.import(Uri.parse(uriString))
                }) { Text("Ersetzen", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { pendingImport = null }) { Text("Abbrechen") } },
        )
    }
}
