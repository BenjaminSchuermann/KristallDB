package app.kristallkammer.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kristallkammer.data.Catalog
import app.kristallkammer.data.Format
import app.kristallkammer.ui.AppViewModelFactory
import app.kristallkammer.ui.StoneEditViewModel
import app.kristallkammer.ui.components.ChoiceChips
import app.kristallkammer.ui.components.FactBox
import app.kristallkammer.ui.components.PhotoImage
import app.kristallkammer.ui.components.SectionCard
import app.kristallkammer.ui.components.StarRating
import app.kristallkammer.ui.components.rememberPhotoPicker
import app.kristallkammer.ui.theme.StarGold

@Composable
fun StoneEditScreen(
    onClose: () -> Unit,
    onSaved: (Long) -> Unit,
    vm: StoneEditViewModel = viewModel(factory = AppViewModelFactory),
) {
    val f = vm.form
    val categories by vm.categories.collectAsStateWithLifecycle()
    val storageLocations by vm.storageLocations.collectAsStateWithLifecycle()
    val currency by vm.currency.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    val picker = rememberPhotoPicker(multiple = true) { vm.addPhotos(it) }

    val tryClose = { if (vm.hasChanges()) confirmDiscard = true else onClose() }
    BackHandler(onBack = tryClose)

    LaunchedEffect(vm.message) {
        vm.message?.let {
            snackbar.showSnackbar(it)
            vm.message = null
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(if (vm.isNew) "Neuer Stein" else "Stein bearbeiten") },
                navigationIcon = {
                    IconButton(onClick = tryClose) { Icon(Icons.Filled.Close, "Abbrechen") }
                },
                actions = {
                    Button(
                        onClick = { vm.save(onSaved) },
                        enabled = vm.loaded && !vm.saving && vm.importing == 0,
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
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // ---------- Fotos ----------
            PhotoStrip(vm, onAdd = picker.openSheet)

            // ---------- Grunddaten ----------
            SectionCard("Was ist es?", Icons.Outlined.Diamond) {
                MineralField(
                    value = f.mineral,
                    onValueChange = { vm.update { copy(mineral = it) } },
                    onPick = { vm.applyMineral(it) },
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = f.name,
                    onValueChange = { vm.update { copy(name = it) } },
                    label = { Text("Name *") },
                    placeholder = { Text("z. B. Großer Amethyst aus Brasilien") },
                    isError = vm.nameError,
                    supportingText = if (vm.nameError) {
                        { Text("Bitte einen Namen eingeben") }
                    } else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                CategoryDropdown(
                    categories = categories.map { it.id to it.name },
                    selected = f.categoryId,
                    onSelect = { vm.update { copy(categoryId = it) } },
                )
                Spacer(Modifier.height(12.dp))
                Text("Qualität / wie schön ist er?", style = MaterialTheme.typography.labelLarge)
                StarRating(f.quality, onChange = { q -> vm.update { copy(quality = q) } }, size = 30.dp)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { vm.update { copy(favorite = !favorite) } }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        if (f.favorite) Icons.Filled.Star else Icons.Outlined.StarOutline, null,
                        tint = if (f.favorite) StarGold else MaterialTheme.colorScheme.outline,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Lieblingsstein (Favorit)", modifier = Modifier.weight(1f))
                    Switch(checked = f.favorite, onCheckedChange = { c -> vm.update { copy(favorite = c) } })
                }
                Catalog.findMineral(f.mineral)?.let {
                    Spacer(Modifier.height(8.dp))
                    FactBox(it.fact)
                }
            }

            // ---------- Eigenschaften ----------
            SectionCard("Eigenschaften", Icons.Outlined.Science) {
                Label("Form")
                ChoiceChips(Catalog.forms, f.form) { vm.update { copy(form = it) } }
                Label("Farbe")
                ChoiceChips(Catalog.colors, f.color) { vm.update { copy(color = it) } }
                Label("Reinheit")
                ChoiceChips(Catalog.purities, f.purity) { vm.update { copy(purity = it) } }
                Label("Transparenz")
                ChoiceChips(Catalog.transparencies, f.transparency) { vm.update { copy(transparency = it) } }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = f.hardness,
                    onValueChange = { vm.update { copy(hardness = it) } },
                    label = { Text("Mohs-Härte (1–10)") },
                    placeholder = { Text("z. B. 7") },
                    supportingText = { Text("1 = Talk (sehr weich) … 10 = Diamant (am härtesten)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Label("Kristallsystem")
                ChoiceChips(Catalog.crystalSystems, f.crystalSystem) { vm.update { copy(crystalSystem = it) } }
            }

            // ---------- Gewicht & Größe ----------
            SectionCard("Gewicht & Größe", Icons.Outlined.Scale) {
                val grams = Format.parseNumber(f.weight)
                NumberField(
                    value = f.weight,
                    onValueChange = { vm.update { copy(weight = it) } },
                    label = "Gewicht in Gramm",
                    suffix = "g",
                    hint = grams?.let { "= ${Format.number(it * 5, 2)} Karat" }
                        ?: "Tipp: 1 Karat = 0,2 g",
                    isError = f.weight.isNotBlank() && grams == null,
                )
                Spacer(Modifier.height(8.dp))
                Text("Größe in Millimetern", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumberField(f.length, { vm.update { copy(length = it) } }, "Länge", "mm", Modifier.weight(1f))
                    NumberField(f.width, { vm.update { copy(width = it) } }, "Breite", "mm", Modifier.weight(1f))
                    NumberField(f.height, { vm.update { copy(height = it) } }, "Höhe", "mm", Modifier.weight(1f))
                }
            }

            // ---------- Wert ----------
            SectionCard("Wert", Icons.Outlined.Payments) {
                NumberField(
                    f.value, { vm.update { copy(value = it) } }, "Geschätzter Wert", currency,
                    isError = f.value.isNotBlank() && Format.parseNumber(f.value) == null,
                )
                Spacer(Modifier.height(8.dp))
                NumberField(
                    f.purchasePrice, { vm.update { copy(purchasePrice = it) } }, "Kaufpreis (falls gekauft)", currency,
                    isError = f.purchasePrice.isNotBlank() && Format.parseNumber(f.purchasePrice) == null,
                )
            }

            // ---------- Herkunft ----------
            SectionCard("Herkunft", Icons.Outlined.Place) {
                Label("Wie bekommen?")
                ChoiceChips(Catalog.acquisitions, f.acquisition) { vm.update { copy(acquisition = it) } }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = f.acquiredFrom,
                    onValueChange = { vm.update { copy(acquiredFrom = it) } },
                    label = { Text("Von wem / wo gekauft?") },
                    placeholder = { Text("z. B. Oma, Mineralienbörse München") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = f.acquiredDate?.let { Format.date(it) } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Datum") },
                    trailingIcon = {
                        Row {
                            if (f.acquiredDate != null) IconButton(onClick = { vm.update { copy(acquiredDate = null) } }) {
                                Icon(Icons.Filled.Close, "Datum entfernen")
                            }
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(Icons.Outlined.CalendarMonth, "Datum wählen")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = f.locality,
                    onValueChange = { vm.update { copy(locality = it) } },
                    label = { Text("Fundort / Mine / Region") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = f.country,
                    onValueChange = { vm.update { copy(country = it) } },
                    label = { Text("Herkunftsland") },
                    placeholder = { Text("z. B. Brasilien") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // ---------- Aufbewahrung ----------
            SectionCard("Aufbewahrung", Icons.Outlined.Inventory2) {
                SuggestField(
                    value = f.storageLocation,
                    onValueChange = { vm.update { copy(storageLocation = it) } },
                    label = "Wo liegt der Stein?",
                    placeholder = "z. B. Vitrine oben, Schachtel 3, Fach B",
                    suggestions = storageLocations,
                )
            }

            // ---------- Notizen ----------
            SectionCard("Notizen & Details", Icons.AutoMirrored.Outlined.Notes) {
                OutlinedTextField(
                    value = f.notes,
                    onValueChange = { vm.update { copy(notes = it) } },
                    placeholder = { Text("Alles, was sonst noch spannend ist: Geschichte, Besonderheiten, leuchtet unter UV, …") },
                    minLines = 4,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Button(
                onClick = { vm.save(onSaved) },
                enabled = !vm.saving && vm.importing == 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) { Text("Speichern", style = MaterialTheme.typography.titleMedium) }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = f.acquiredDate ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    vm.update { copy(acquiredDate = state.selectedDateMillis) }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Abbrechen") } },
        ) {
            DatePicker(state = state)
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
            dismissButton = {
                TextButton(onClick = { confirmDiscard = false }) { Text("Weiter bearbeiten") }
            },
        )
    }
}

@Composable
private fun Label(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
    )
}

@Composable
private fun PhotoStrip(vm: StoneEditViewModel, onAdd: () -> Unit) {
    Column {
        Text("Fotos", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(
            "Mehrere Fotos aus verschiedenen Blickwinkeln helfen, den Stein später wiederzuerkennen. " +
                "Das erste Foto ist das Hauptfoto – tippe auf ein Foto für mehr Optionen.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
        ) {
            item {
                Box(
                    Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable(onClick = onAdd),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.AddAPhoto, null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            "Foto hinzufügen",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
            itemsIndexed(vm.photos, key = { _, name -> name }) { index, name ->
                var menu by remember { mutableStateOf(false) }
                Box {
                    Box(
                        Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .then(
                                if (index == 0) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                                else Modifier
                            )
                            .clickable { menu = true }
                    ) {
                        PhotoImage(name, Modifier.fillMaxSize())
                        if (index == 0) {
                            Text(
                                "Hauptfoto",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.85f))
                                    .padding(vertical = 3.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            )
                        }
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        if (index != 0) DropdownMenuItem(
                            text = { Text("Als Hauptfoto") },
                            leadingIcon = { Icon(Icons.Filled.Star, null) },
                            onClick = { menu = false; vm.makeMain(name) },
                        )
                        if (index > 0) DropdownMenuItem(
                            text = { Text("Nach links") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) },
                            onClick = { menu = false; vm.movePhoto(name, -1) },
                        )
                        if (index < vm.photos.lastIndex) DropdownMenuItem(
                            text = { Text("Nach rechts") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.ArrowForward, null) },
                            onClick = { menu = false; vm.movePhoto(name, 1) },
                        )
                        DropdownMenuItem(
                            text = { Text("Foto entfernen") },
                            leadingIcon = { Icon(Icons.Outlined.Delete, null) },
                            onClick = { menu = false; vm.removePhoto(name) },
                        )
                    }
                }
            }
            if (vm.importing > 0) {
                item {
                    Box(
                        Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center,
                    ) { CircularProgressIndicator() }
                }
            }
        }
    }
}

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    suffix: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    hint: String? = null,
    isError: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { new -> onValueChange(new.filter { it.isDigit() || it == ',' || it == '.' }) },
        label = { Text(label, maxLines = 1) },
        suffix = { Text(suffix) },
        supportingText = when {
            isError -> { { Text("Bitte eine Zahl eingeben") } }
            hint != null -> { { Text(hint) } }
            else -> null
        },
        isError = isError,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier,
    )
}

/** Eingabefeld für das Mineral mit Vorschlägen aus dem Steinlexikon. */
@Composable
private fun MineralField(
    value: String,
    onValueChange: (String) -> Unit,
    onPick: (app.kristallkammer.data.MineralInfo) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val suggestions = Catalog.suggestMinerals(value)
    ExposedDropdownMenuBox(
        expanded = expanded && suggestions.isNotEmpty(),
        onExpandedChange = { expanded = it },
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = { onValueChange(it); expanded = true },
            label = { Text("Steinart / Mineral") },
            placeholder = { Text("z. B. Amethyst, Rosenquarz …") },
            supportingText = { Text("Bekannte Steine werden vorgeschlagen und füllen Härte & Kristallsystem aus.") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryEditable),
        )
        ExposedDropdownMenu(
            expanded = expanded && suggestions.isNotEmpty(),
            onDismissRequest = { expanded = false },
        ) {
            suggestions.forEach { m ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(m.name)
                            Text(
                                listOfNotNull(m.hardness?.let { "Härte $it" }, m.crystalSystem).joinToString(" · "),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    onClick = { onPick(m); expanded = false },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}

@Composable
private fun CategoryDropdown(
    categories: List<Pair<Long, String>>,
    selected: Long?,
    onSelect: (Long?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = categories.firstOrNull { it.first == selected }?.second ?: "Ohne Kategorie"
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text("Kategorie") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Ohne Kategorie") },
                onClick = { onSelect(null); expanded = false },
            )
            categories.forEach { (id, name) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = { onSelect(id); expanded = false },
                )
            }
        }
    }
}

/** Textfeld mit Vorschlägen aus bereits verwendeten Werten. */
@Composable
private fun SuggestField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    suggestions: List<String>,
) {
    var expanded by remember { mutableStateOf(false) }
    val filtered = suggestions.filter {
        !it.equals(value, ignoreCase = true) && (value.isBlank() || it.contains(value.trim(), ignoreCase = true))
    }.take(8)
    ExposedDropdownMenuBox(
        expanded = expanded && filtered.isNotEmpty(),
        onExpandedChange = { expanded = it },
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = { onValueChange(it); expanded = true },
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryEditable),
        )
        ExposedDropdownMenu(
            expanded = expanded && filtered.isNotEmpty(),
            onDismissRequest = { expanded = false },
        ) {
            filtered.forEach { s ->
                DropdownMenuItem(text = { Text(s) }, onClick = { onValueChange(s); expanded = false })
            }
        }
    }
}
