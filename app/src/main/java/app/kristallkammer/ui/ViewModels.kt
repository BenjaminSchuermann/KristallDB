package app.kristallkammer.ui

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kristallkammer.KristallApp
import app.kristallkammer.data.Catalog
import app.kristallkammer.data.Category
import app.kristallkammer.data.CategoryWithStats
import app.kristallkammer.data.Format
import app.kristallkammer.data.MineralInfo
import app.kristallkammer.data.Stone
import app.kristallkammer.data.StoneWithPhotos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Eine Fabrik für alle ViewModels der App. */
val AppViewModelFactory = viewModelFactory {
    initializer { HomeViewModel(app()) }
    initializer { CategoryViewModel(app(), createSavedStateHandle()) }
    initializer { StoneListViewModel(app(), createSavedStateHandle()) }
    initializer { StoneDetailViewModel(app(), createSavedStateHandle()) }
    initializer { StoneEditViewModel(app(), createSavedStateHandle()) }
    initializer { CategoryEditViewModel(app(), createSavedStateHandle()) }
    initializer { StatsViewModel(app()) }
    initializer { SettingsViewModel(app()) }
}

private fun androidx.lifecycle.viewmodel.CreationExtras.app(): KristallApp =
    this[APPLICATION_KEY] as KristallApp

private fun <T> kotlinx.coroutines.flow.Flow<T>.state(vm: ViewModel, initial: T): StateFlow<T> =
    stateIn(vm.viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)

// ------------------------------------------------------------------
// Startseite
// ------------------------------------------------------------------

data class HomeState(
    val loaded: Boolean = false,
    val categories: List<CategoryWithStats> = emptyList(),
    val stoneCount: Int = 0,
    val totalValue: Double = 0.0,
    val favorites: Int = 0,
    val uncategorized: Int = 0,
    val uncategorizedPhoto: String? = null,
    val favoritePhoto: String? = null,
    val allPhoto: String? = null,
    val recent: List<StoneWithPhotos> = emptyList(),
)

class HomeViewModel(app: KristallApp) : ViewModel() {
    private val repo = app.repository
    val currency = app.settings.currency

    val state: StateFlow<HomeState> = combine(repo.categoriesWithStats(), repo.stones()) { cats, stones ->
        val uncategorized = stones.filter { it.stone.categoryId == null }
        val favs = stones.filter { it.stone.favorite }
        HomeState(
            loaded = true,
            categories = cats,
            stoneCount = stones.size,
            totalValue = stones.sumOf { it.stone.value ?: 0.0 },
            favorites = favs.size,
            uncategorized = uncategorized.size,
            uncategorizedPhoto = uncategorized.firstNotNullOfOrNull { it.mainPhoto },
            favoritePhoto = favs.firstNotNullOfOrNull { it.mainPhoto },
            allPhoto = stones.firstNotNullOfOrNull { it.mainPhoto },
            recent = stones.take(12),
        )
    }.state(this, HomeState())
}

// ------------------------------------------------------------------
// Kategorie-Ansicht (id = -1 → "Ohne Kategorie")
// ------------------------------------------------------------------

class CategoryViewModel(app: KristallApp, handle: SavedStateHandle) : ViewModel() {
    private val repo = app.repository
    val categoryId: Long = handle.get<Long>("id") ?: -1L
    val currency = app.settings.currency

    val category: StateFlow<Category?> =
        (if (categoryId > 0) repo.category(categoryId) else kotlinx.coroutines.flow.flowOf(null))
            .state(this, null)

    val stones: StateFlow<List<StoneWithPhotos>?> = repo.stones().map { list ->
        list.filter { if (categoryId > 0) it.stone.categoryId == categoryId else it.stone.categoryId == null }
    }.state(this, null)

    fun deleteCategory(done: () -> Unit) {
        val c = category.value ?: return
        viewModelScope.launch {
            repo.deleteCategory(c)
            done()
        }
    }
}

// ------------------------------------------------------------------
// Alle Steine / Favoriten / Suche
// ------------------------------------------------------------------

enum class SortMode(val label: String) {
    NEWEST("Neueste zuerst"),
    OLDEST("Älteste zuerst"),
    NAME("Name A–Z"),
    NUMBER("Inventarnummer"),
    VALUE("Wert (höchster zuerst)"),
    WEIGHT("Gewicht (schwerster zuerst)"),
    QUALITY("Qualität (beste zuerst)"),
}

class StoneListViewModel(app: KristallApp, handle: SavedStateHandle) : ViewModel() {
    private val repo = app.repository
    val favoritesOnlyStart: Boolean = handle.get<String>("mode") == "fav"

    val query = MutableStateFlow("")
    val categoryFilter = MutableStateFlow<Long?>(null) // null = alle, -1 = ohne Kategorie
    val favoritesOnly = MutableStateFlow(favoritesOnlyStart)
    val sort = MutableStateFlow(SortMode.NEWEST)

    val categories: StateFlow<List<Category>> = repo.categories().state(this, emptyList())

    val stones: StateFlow<List<StoneWithPhotos>?> = combine(
        repo.stones(), query, categoryFilter, favoritesOnly, sort,
    ) { list, q, cat, fav, s ->
        val needle = q.trim()
        list.asSequence()
            .filter { !fav || it.stone.favorite }
            .filter {
                when (cat) {
                    null -> true
                    -1L -> it.stone.categoryId == null
                    else -> it.stone.categoryId == cat
                }
            }
            .filter { needle.isEmpty() || it.stone.matches(needle) }
            .toList()
            .let { sortStones(it, s) }
    }.state(this, null)

    private fun sortStones(list: List<StoneWithPhotos>, s: SortMode): List<StoneWithPhotos> = when (s) {
        SortMode.NEWEST -> list.sortedByDescending { it.stone.createdAt }
        SortMode.OLDEST -> list.sortedBy { it.stone.createdAt }
        SortMode.NAME -> list.sortedBy { it.stone.name.lowercase() }
        SortMode.NUMBER -> list.sortedBy { it.stone.inventoryNumber }
        SortMode.VALUE -> list.sortedByDescending { it.stone.value ?: -1.0 }
        SortMode.WEIGHT -> list.sortedByDescending { it.stone.weightGrams ?: -1.0 }
        SortMode.QUALITY -> list.sortedByDescending { it.stone.quality }
    }
}

private fun Stone.matches(q: String): Boolean {
    val numberQuery = q.removePrefix("#").toIntOrNull()
    if (numberQuery != null && inventoryNumber == numberQuery) return true
    return listOfNotNull(
        name, mineral, form, color, locality, country, storageLocation, notes, acquiredFrom, purity,
    ).any { it.contains(q, ignoreCase = true) }
}

// ------------------------------------------------------------------
// Stein-Details
// ------------------------------------------------------------------

class StoneDetailViewModel(app: KristallApp, handle: SavedStateHandle) : ViewModel() {
    private val repo = app.repository
    val stoneId: Long = handle.get<Long>("id") ?: 0L
    val currency = app.settings.currency

    /** null = lädt noch; Pair.first == null → gelöscht/nicht gefunden */
    val stone: StateFlow<Pair<StoneWithPhotos?, Category?>?> =
        combine(repo.stone(stoneId), repo.categories()) { s, cats ->
            s to cats.firstOrNull { it.id == s?.stone?.categoryId }
        }.state(this, null)

    fun toggleFavorite() {
        val s = stone.value?.first?.stone ?: return
        viewModelScope.launch { repo.setFavorite(s.id, !s.favorite) }
    }

    fun delete(done: () -> Unit) {
        viewModelScope.launch {
            repo.deleteStone(stoneId)
            done()
        }
    }
}

// ------------------------------------------------------------------
// Stein bearbeiten / neu anlegen
// ------------------------------------------------------------------

data class StoneForm(
    val name: String = "",
    val mineral: String = "",
    val categoryId: Long? = null,
    val form: String? = null,
    val color: String? = null,
    val weight: String = "",
    val length: String = "",
    val width: String = "",
    val height: String = "",
    val purity: String? = null,
    val transparency: String? = null,
    val quality: Int = 0,
    val hardness: String = "",
    val crystalSystem: String? = null,
    val value: String = "",
    val purchasePrice: String = "",
    val acquisition: String? = null,
    val acquiredFrom: String = "",
    val acquiredDate: Long? = null,
    val locality: String = "",
    val country: String = "",
    val storageLocation: String = "",
    val favorite: Boolean = false,
    val notes: String = "",
)

class StoneEditViewModel(app: KristallApp, handle: SavedStateHandle) : ViewModel() {
    private val repo = app.repository
    val stoneId: Long = handle.get<Long>("id") ?: 0L
    val isNew = stoneId == 0L
    val currency = app.settings.currency

    var form by mutableStateOf(StoneForm(categoryId = handle.get<Long>("categoryId")?.takeIf { it > 0 }))
        private set
    val photos = mutableStateListOf<String>()
    var loaded by mutableStateOf(isNew)
        private set
    var importing by mutableIntStateOf(0)
        private set
    var message by mutableStateOf<String?>(null)
    var nameError by mutableStateOf(false)
        private set
    var saving by mutableStateOf(false)
        private set

    private var original: Stone? = null
    private var originalPhotos: List<String> = emptyList()
    private val newFiles = mutableSetOf<String>()
    private var saved = false

    val categories: StateFlow<List<Category>> = repo.categories().state(this, emptyList())
    val storageLocations: StateFlow<List<String>> = repo.storageLocations().state(this, emptyList())

    init {
        if (!isNew) viewModelScope.launch {
            val s = repo.getStone(stoneId)
            if (s != null) {
                original = s.stone
                form = s.stone.toForm()
                photos.clear()
                originalPhotos = s.photos.map { it.fileName }
                photos.addAll(originalPhotos)
            }
            loaded = true
        }
    }

    fun update(block: StoneForm.() -> StoneForm) {
        form = form.block()
        if (form.name.isNotBlank()) nameError = false
    }

    /** Mineral aus dem Lexikon gewählt: leere Felder automatisch ausfüllen. */
    fun applyMineral(info: MineralInfo) {
        update {
            copy(
                mineral = info.name,
                name = name.ifBlank { info.name },
                hardness = hardness.ifBlank { info.hardness ?: "" },
                crystalSystem = crystalSystem ?: info.crystalSystem,
            )
        }
    }

    fun addPhotos(uris: List<Uri>) {
        viewModelScope.launch {
            var failed = 0
            for (uri in uris) {
                importing++
                try {
                    val name = repo.photos.importFromUri(uri)
                    if (name != null) {
                        newFiles += name
                        photos += name
                    } else failed++
                } finally {
                    importing--
                }
            }
            if (failed > 0) message = "$failed Foto(s) konnten nicht geladen werden."
        }
    }

    fun removePhoto(name: String) {
        photos.remove(name)
        if (name in newFiles) {
            newFiles -= name
            repo.photos.delete(name)
        }
    }

    fun makeMain(name: String) {
        if (photos.remove(name)) photos.add(0, name)
    }

    fun movePhoto(name: String, delta: Int) {
        val i = photos.indexOf(name)
        val j = i + delta
        if (i < 0 || j !in photos.indices) return
        photos.removeAt(i)
        photos.add(j, name)
    }

    fun save(onSaved: (Long) -> Unit) {
        if (saving || importing > 0) return
        val f = form
        val name = f.name.trim().ifBlank { f.mineral.trim() }
        if (name.isBlank()) {
            nameError = true
            message = "Bitte gib dem Stein einen Namen."
            return
        }
        val base = original ?: Stone(name = name)
        val stone = base.copy(
            name = name,
            mineral = f.mineral.trim().ifBlank { null },
            categoryId = f.categoryId,
            form = f.form,
            color = f.color,
            weightGrams = Format.parseNumber(f.weight),
            lengthMm = Format.parseNumber(f.length),
            widthMm = Format.parseNumber(f.width),
            heightMm = Format.parseNumber(f.height),
            purity = f.purity,
            transparency = f.transparency,
            quality = f.quality,
            mohsHardness = f.hardness.trim().ifBlank { null },
            crystalSystem = f.crystalSystem,
            value = Format.parseNumber(f.value),
            purchasePrice = Format.parseNumber(f.purchasePrice),
            acquisition = f.acquisition,
            acquiredFrom = f.acquiredFrom.trim().ifBlank { null },
            acquiredDate = f.acquiredDate,
            locality = f.locality.trim().ifBlank { null },
            country = f.country.trim().ifBlank { null },
            storageLocation = f.storageLocation.trim().ifBlank { null },
            favorite = f.favorite,
            notes = f.notes.trim().ifBlank { null },
        )
        saving = true
        viewModelScope.launch {
            try {
                val id = repo.saveStone(stone, photos.toList())
                saved = true
                newFiles.clear()
                onSaved(id)
            } catch (e: Exception) {
                message = "Speichern fehlgeschlagen: ${e.message}"
            } finally {
                saving = false
            }
        }
    }

    /** Gibt true zurück, wenn ungespeicherte Änderungen vorhanden sind. */
    fun hasChanges(): Boolean {
        if (newFiles.isNotEmpty()) return true
        val o = original
        return if (o == null) form != StoneForm(categoryId = form.categoryId) || photos.isNotEmpty()
        else form != o.toForm() || photos.toList() != originalPhotos
    }

    override fun onCleared() {
        // Nicht gespeicherte, neu aufgenommene Fotos wieder entfernen
        if (!saved) repo.photos.deleteAll(newFiles.toList())
    }
}

private fun Stone.toForm() = StoneForm(
    name = name,
    mineral = mineral ?: "",
    categoryId = categoryId,
    form = form,
    color = color,
    weight = Format.editable(weightGrams),
    length = Format.editable(lengthMm),
    width = Format.editable(widthMm),
    height = Format.editable(heightMm),
    purity = purity,
    transparency = transparency,
    quality = quality,
    hardness = mohsHardness ?: "",
    crystalSystem = crystalSystem,
    value = Format.editable(value),
    purchasePrice = Format.editable(purchasePrice),
    acquisition = acquisition,
    acquiredFrom = acquiredFrom ?: "",
    acquiredDate = acquiredDate,
    locality = locality ?: "",
    country = country ?: "",
    storageLocation = storageLocation ?: "",
    favorite = favorite,
    notes = notes ?: "",
)

// ------------------------------------------------------------------
// Kategorie bearbeiten / neu anlegen
// ------------------------------------------------------------------

class CategoryEditViewModel(app: KristallApp, handle: SavedStateHandle) : ViewModel() {
    private val repo = app.repository
    val categoryId: Long = handle.get<Long>("id") ?: 0L
    val isNew = categoryId == 0L

    var name by mutableStateOf("")
    var description by mutableStateOf("")
    var cover by mutableStateOf<String?>(null)
        private set
    var loaded by mutableStateOf(isNew)
        private set
    var busy by mutableStateOf(false)
        private set
    var nameError by mutableStateOf(false)
    var message by mutableStateOf<String?>(null)

    private var original: Category? = null
    private val newFiles = mutableSetOf<String>()
    private var saved = false

    /** Fotos von Steinen, die als Titelbild gewählt werden können (eigene Kategorie zuerst). */
    val candidatePhotos: StateFlow<List<String>> = repo.stones().map { list ->
        val own = list.filter { it.stone.categoryId == categoryId && categoryId > 0 }
        val others = list.filter { !(it.stone.categoryId == categoryId && categoryId > 0) }
        (own.flatMap { s -> s.photos.map { it.fileName } } + others.mapNotNull { it.mainPhoto }).distinct().take(60)
    }.state(this, emptyList())

    init {
        if (!isNew) viewModelScope.launch {
            repo.getCategory(categoryId)?.let {
                original = it
                name = it.name
                description = it.description ?: ""
                cover = it.coverPhoto
            }
            loaded = true
        }
    }

    private fun changeCover(newCover: String?) {
        val old = cover
        if (old != null && old in newFiles && old != newCover) {
            newFiles -= old
            repo.photos.delete(old)
        }
        cover = newCover
    }

    fun importCover(uris: List<Uri>) {
        val uri = uris.firstOrNull() ?: return
        busy = true
        viewModelScope.launch {
            val f = repo.photos.importFromUri(uri)
            if (f != null) {
                newFiles += f
                changeCover(f)
            } else message = "Das Foto konnte nicht geladen werden."
            busy = false
        }
    }

    /** Ein Stein-Foto als Titelbild übernehmen (wird kopiert, damit es unabhängig bleibt). */
    fun useStonePhoto(fileName: String) {
        busy = true
        viewModelScope.launch {
            val f = repo.photos.duplicate(fileName)
            if (f != null) {
                newFiles += f
                changeCover(f)
            }
            busy = false
        }
    }

    fun removeCover() = changeCover(null)

    fun save(onSaved: (Long) -> Unit) {
        if (busy) return
        if (name.isBlank()) {
            nameError = true
            return
        }
        busy = true
        viewModelScope.launch {
            try {
                val c = (original ?: Category(name = name.trim())).copy(
                    name = name.trim(),
                    description = description.trim().ifBlank { null },
                    coverPhoto = cover,
                )
                val id = repo.saveCategory(c)
                saved = true
                // nur das gewählte Titelbild ist "in Benutzung", Zwischenstände löschen
                repo.photos.deleteAll(newFiles.filter { it != cover })
                newFiles.clear()
                onSaved(id)
            } catch (e: Exception) {
                message = "Speichern fehlgeschlagen: ${e.message}"
            } finally {
                busy = false
            }
        }
    }

    fun delete(done: () -> Unit) {
        val o = original ?: return
        busy = true
        viewModelScope.launch {
            repo.deleteCategory(o)
            done()
        }
    }

    fun hasChanges(): Boolean {
        val o = original
        return if (o == null) name.isNotBlank() || description.isNotBlank() || cover != null
        else name != o.name || description != (o.description ?: "") || cover != o.coverPhoto
    }

    override fun onCleared() {
        if (!saved) repo.photos.deleteAll(newFiles.toList())
    }
}

// ------------------------------------------------------------------
// Statistik
// ------------------------------------------------------------------

data class CountEntry(val label: String, val count: Int, val value: Double = 0.0)

data class Stats(
    val loaded: Boolean = false,
    val stones: Int = 0,
    val categories: Int = 0,
    val photos: Int = 0,
    val favorites: Int = 0,
    val totalValue: Double = 0.0,
    val totalPurchase: Double = 0.0,
    val totalWeight: Double = 0.0,
    val byCategory: List<CountEntry> = emptyList(),
    val byForm: List<CountEntry> = emptyList(),
    val byColor: List<CountEntry> = emptyList(),
    val byAcquisition: List<CountEntry> = emptyList(),
    val mostValuable: List<StoneWithPhotos> = emptyList(),
    val heaviest: List<StoneWithPhotos> = emptyList(),
    val hardest: StoneWithPhotos? = null,
    val softest: StoneWithPhotos? = null,
    val countries: Int = 0,
)

class StatsViewModel(app: KristallApp) : ViewModel() {
    private val repo = app.repository
    val currency = app.settings.currency

    val stats: StateFlow<Stats> = combine(repo.stones(), repo.categories()) { stones, cats ->
        fun groups(sel: (Stone) -> String?): List<CountEntry> =
            stones.groupBy { sel(it.stone) ?: "Ohne Angabe" }
                .map { (k, v) -> CountEntry(k, v.size, v.sumOf { it.stone.value ?: 0.0 }) }
                .sortedByDescending { it.count }

        val catNames = cats.associate { it.id to it.name }
        val withHardness = stones.mapNotNull { s -> s.stone.hardnessValue()?.let { s to it } }
        Stats(
            loaded = true,
            stones = stones.size,
            categories = cats.size,
            photos = stones.sumOf { it.photosUnsorted.size },
            favorites = stones.count { it.stone.favorite },
            totalValue = stones.sumOf { it.stone.value ?: 0.0 },
            totalPurchase = stones.sumOf { it.stone.purchasePrice ?: 0.0 },
            totalWeight = stones.sumOf { it.stone.weightGrams ?: 0.0 },
            byCategory = groups { s -> s.categoryId?.let { catNames[it] } ?: "Ohne Kategorie" },
            byForm = groups { it.form },
            byColor = groups { it.color },
            byAcquisition = groups { it.acquisition },
            mostValuable = stones.filter { (it.stone.value ?: 0.0) > 0 }
                .sortedByDescending { it.stone.value }.take(5),
            heaviest = stones.filter { (it.stone.weightGrams ?: 0.0) > 0 }
                .sortedByDescending { it.stone.weightGrams }.take(5),
            hardest = withHardness.maxByOrNull { it.second }?.first,
            softest = withHardness.minByOrNull { it.second }?.first,
            countries = stones.mapNotNull { it.stone.country?.trim()?.lowercase()?.ifBlank { null } }.toSet().size,
        )
    }.state(this, Stats())
}

/** "6,5–7" → 6.5 (unterer Wert) */
fun Stone.hardnessValue(): Double? =
    mohsHardness?.split('–', '-', '/')?.firstOrNull()?.trim()?.replace(',', '.')?.toDoubleOrNull()

// ------------------------------------------------------------------
// Einstellungen & Sicherung
// ------------------------------------------------------------------

class SettingsViewModel(private val app: KristallApp) : ViewModel() {
    val currency = app.settings.currency
    val lastBackup = app.settings.lastBackup
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)

    fun setCurrency(code: String) = app.settings.setCurrency(code)

    private fun summary(r: app.kristallkammer.data.BackupManager.Result): String {
        fun n(count: Int, one: String, many: String) = "$count ${if (count == 1) one else many}"
        return listOf(
            n(r.stones, "Stein", "Steine"),
            n(r.categories, "Kategorie", "Kategorien"),
            n(r.photos, "Foto", "Fotos"),
        ).joinToString(", ")
    }

    fun export(uri: Uri) {
        busy = true
        viewModelScope.launch {
            message = try {
                val r = app.backup.export(uri)
                app.settings.setLastBackup(System.currentTimeMillis())
                "Sicherung erstellt: ${summary(r)}."
            } catch (e: Exception) {
                "Sicherung fehlgeschlagen: ${e.message}"
            }
            busy = false
        }
    }

    fun import(uri: Uri) {
        busy = true
        viewModelScope.launch {
            message = try {
                val r = app.backup.import(uri)
                "Wiederhergestellt: ${summary(r)}."
            } catch (e: Exception) {
                "Wiederherstellen fehlgeschlagen: ${e.message}"
            }
            busy = false
        }
    }
}
