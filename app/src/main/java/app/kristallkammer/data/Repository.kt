package app.kristallkammer.data

import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class Repository(
    private val db: AppDatabase,
    val photos: PhotoStorage,
) {
    private val dao = db.dao()

    fun categoriesWithStats(): Flow<List<CategoryWithStats>> = dao.observeCategoriesWithStats()
    fun categories(): Flow<List<Category>> = dao.observeCategories()
    fun category(id: Long): Flow<Category?> = dao.observeCategory(id)
    fun stones(): Flow<List<StoneWithPhotos>> = dao.observeStones()
    fun stone(id: Long): Flow<StoneWithPhotos?> = dao.observeStone(id)
    fun storageLocations(): Flow<List<String>> = dao.observeStorageLocations()

    suspend fun getStone(id: Long) = dao.getStone(id)
    suspend fun getCategory(id: Long) = dao.getCategory(id)

    suspend fun setFavorite(id: Long, fav: Boolean) = dao.setFavorite(id, fav)

    /**
     * Speichert eine Kategorie. Ein altes Titelbild, das ersetzt wurde, wird gelöscht.
     * Gibt die ID zurück.
     */
    suspend fun saveCategory(category: Category): Long {
        return if (category.id == 0L) {
            dao.insertCategory(category)
        } else {
            val old = dao.getCategory(category.id)
            dao.updateCategory(category)
            if (old?.coverPhoto != null && old.coverPhoto != category.coverPhoto) {
                photos.delete(old.coverPhoto)
            }
            category.id
        }
    }

    /** Löscht die Kategorie. Steine bleiben erhalten und sind danach "ohne Kategorie". */
    suspend fun deleteCategory(category: Category) {
        dao.deleteCategory(category)
        photos.delete(category.coverPhoto)
    }

    /**
     * Speichert einen Stein mitsamt Fotoliste (Reihenfolge = Position, erstes = Hauptfoto).
     * Fotos, die nicht mehr in der Liste sind, werden gelöscht.
     */
    suspend fun saveStone(stone: Stone, photoFiles: List<String>): Long {
        var removed: List<String> = emptyList()
        val id = db.withTransaction {
            val now = System.currentTimeMillis()
            val stoneId = if (stone.id == 0L) {
                val nr = dao.maxInventoryNumber() + 1
                dao.insertStone(stone.copy(inventoryNumber = nr, createdAt = now, updatedAt = now))
            } else {
                dao.updateStone(stone.copy(updatedAt = now))
                stone.id
            }
            val oldFiles = dao.getPhotos(stoneId).map { it.fileName }
            dao.deletePhotosOfStone(stoneId)
            dao.insertPhotos(photoFiles.mapIndexed { i, f -> StonePhoto(stoneId = stoneId, fileName = f, position = i) })
            removed = oldFiles.filter { it !in photoFiles }
            stoneId
        }
        withContext(Dispatchers.IO) { photos.deleteAll(removed) }
        return id
    }

    suspend fun deleteStone(id: Long) {
        val files = dao.getPhotos(id).map { it.fileName }
        dao.deleteStone(id) // Fotos-Zeilen werden per CASCADE gelöscht
        withContext(Dispatchers.IO) { photos.deleteAll(files) }
    }

    /** Räumt Fotodateien auf, die keinem Stein / keiner Kategorie mehr gehören. */
    suspend fun cleanupOrphanPhotos() = withContext(Dispatchers.IO) {
        val used = HashSet<String>()
        dao.getAllPhotos().mapTo(used) { it.fileName }
        dao.getAllCategories().mapNotNullTo(used) { it.coverPhoto }
        photos.cleanupOrphans(used)
        photos.clearCameraCache()
    }

    // ---------- für Backup ----------

    suspend fun snapshot(): Triple<List<Category>, List<Stone>, List<StonePhoto>> =
        Triple(dao.getAllCategories(), dao.getAllStones(), dao.getAllPhotos())

    suspend fun replaceAll(categories: List<Category>, stones: List<Stone>, photoRows: List<StonePhoto>) {
        db.withTransaction {
            dao.clearPhotos()
            dao.clearStones()
            dao.clearCategories()
            dao.insertCategoriesRaw(categories)
            dao.insertStonesRaw(stones)
            dao.insertPhotos(photoRows)
        }
    }
}
