package app.kristallkammer.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.HideImage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kristallkammer.ui.AppViewModelFactory
import app.kristallkammer.ui.CategoryEditViewModel
import app.kristallkammer.ui.components.ConfirmDialog
import app.kristallkammer.ui.components.PhotoImage
import app.kristallkammer.ui.components.rememberPhotoPicker

@Composable
fun CategoryEditScreen(
    onClose: () -> Unit,
    onSaved: (Long) -> Unit,
    onDeleted: () -> Unit,
    vm: CategoryEditViewModel = viewModel(factory = AppViewModelFactory),
) {
    val candidates by vm.candidatePhotos.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val picker = rememberPhotoPicker(multiple = false) { vm.importCover(it) }

    val tryClose = { if (vm.hasChanges()) confirmDiscard = true else onClose() }
    BackHandler(onBack = tryClose)

    LaunchedEffect(vm.message) {
        vm.message?.let { snackbar.showSnackbar(it); vm.message = null }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(if (vm.isNew) "Neue Kategorie" else "Kategorie bearbeiten") },
                navigationIcon = {
                    IconButton(onClick = tryClose) { Icon(Icons.Filled.Close, "Abbrechen") }
                },
                actions = {
                    Button(
                        onClick = { vm.save(onSaved) },
                        enabled = vm.loaded && !vm.busy,
                        modifier = Modifier.padding(end = 8.dp),
                    ) { Text("Speichern") }
                },
            )
        },
    ) { padding ->
        if (!vm.loaded) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
                .imePadding()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // ---------- Titelbild ----------
            Text("Titelbild", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { picker.openSheet() }
            ) {
                PhotoImage(vm.cover, Modifier.fillMaxSize(), placeholderIconSize = 72.dp)
                if (vm.busy) {
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = picker.openSheet, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Outlined.AddAPhoto, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Foto machen / wählen")
                }
                if (vm.cover != null) OutlinedButton(onClick = vm::removeCover) {
                    Icon(Icons.Outlined.HideImage, "Titelbild entfernen")
                }
            }
            if (candidates.isNotEmpty()) {
                Text(
                    "…oder ein Foto von einem deiner Steine nehmen:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    items(candidates, key = { it }) { name ->
                        PhotoImage(
                            name,
                            Modifier
                                .size(84.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !vm.busy) { vm.useStonePhoto(name) },
                            placeholderIconSize = 24.dp,
                        )
                    }
                }
            }

            // ---------- Name & Beschreibung ----------
            OutlinedTextField(
                value = vm.name,
                onValueChange = { vm.name = it; if (it.isNotBlank()) vm.nameError = false },
                label = { Text("Name der Kategorie *") },
                placeholder = { Text("z. B. Quarze, Edelsteine, Fossilien, Fundstücke") },
                isError = vm.nameError,
                supportingText = if (vm.nameError) {
                    { Text("Bitte einen Namen eingeben") }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = vm.description,
                onValueChange = { vm.description = it },
                label = { Text("Beschreibung (optional)") },
                minLines = 3,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )

            if (!vm.isNew) {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { confirmDelete = true }) {
                    Icon(Icons.Outlined.Delete, null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(6.dp))
                    Text("Kategorie löschen", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text("Änderungen verwerfen?") },
            text = { Text("Du hast Änderungen, die noch nicht gespeichert sind.") },
            confirmButton = {
                TextButton(onClick = { confirmDiscard = false; onClose() }) {
                    Text("Verwerfen", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text("Weiter bearbeiten") } },
        )
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = "Kategorie löschen?",
            text = "Die Kategorie „${vm.name}“ wird gelöscht. Die Steine darin bleiben erhalten " +
                "und landen unter „Ohne Kategorie“.",
            confirmLabel = "Löschen",
            onConfirm = { vm.delete(onDeleted) },
            onDismiss = { confirmDelete = false },
        )
    }
}
