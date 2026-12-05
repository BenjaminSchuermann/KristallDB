package app.kristallkammer.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KristallDao {

    // ---------- Kategorien ----------

    @Query(
        """
        SELECT c.*,
            (SELECT COUNT(*) FROM stones s WHERE s.categoryId = c.id) AS stoneCount,
            (SELECT SUM(s.value) FROM stones s WHERE s.categoryId = c.id) AS totalValue,
            (SELECT SUM(s.weightGrams) FROM stones s WHERE s.categoryId = c.id) AS totalWeight,
            (SELECT p.fileName FROM stone_photos p INNER JOIN stones s ON p.stoneId = s.id
                WHERE s.categoryId = c.id
                ORDER BY s.favorite DESC, s.createdAt DESC, p.position ASC LIMIT 1) AS fallbackPhoto
        FROM categories c
        ORDER BY c.name COLLATE NOCASE
        """
    )
    fun observeCategoriesWithStats(): Flow<List<CategoryWithStats>>

    @Query("SELECT * FROM categories ORDER BY name COLLATE NOCASE")
    fun observeCategories(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE id = :id")
    fun observeCategory(id: Long): Flow<Category?>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategory(id: Long): Category?

    @Query("SELECT * FROM categories")
    suspend fun getAllCategories(): List<Category>

    @Insert
    suspend fun insertCategory(category: Category): Long

    @Update
    suspend fun updateCategory(category: Category)

    @Delete
    suspend fun deleteCategory(category: Category)

    // ---------- Steine ----------

    @Transaction
    @Query("SELECT * FROM stones ORDER BY createdAt DESC")
    fun observeStones(): Flow<List<StoneWithPhotos>>

    @Transaction
    @Query("SELECT * FROM stones WHERE id = :id")
    fun observeStone(id: Long): Flow<StoneWithPhotos?>

    @Transaction
    @Query("SELECT * FROM stones WHERE id = :id")
    suspend fun getStone(id: Long): StoneWithPhotos?

    @Query("SELECT * FROM stones")
    suspend fun getAllStones(): List<Stone>

    @Query("SELECT COALESCE(MAX(inventoryNumber), 0) FROM stones")
    suspend fun maxInventoryNumber(): Int

    @Query("SELECT DISTINCT storageLocation FROM stones WHERE storageLocation IS NOT NULL AND storageLocation != '' ORDER BY storageLocation COLLATE NOCASE")
    fun observeStorageLocations(): Flow<List<String>>

    @Insert
    suspend fun insertStone(stone: Stone): Long

    @Update
    suspend fun updateStone(stone: Stone)

    @Query("UPDATE stones SET favorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("DELETE FROM stones WHERE id = :id")
    suspend fun deleteStone(id: Long)

    // ---------- Fotos ----------

    @Query("SELECT * FROM stone_photos")
    suspend fun getAllPhotos(): List<StonePhoto>

    @Query("SELECT * FROM stone_photos WHERE stoneId = :stoneId ORDER BY position")
    suspend fun getPhotos(stoneId: Long): List<StonePhoto>

    @Insert
    suspend fun insertPhotos(photos: List<StonePhoto>)

    @Query("DELETE FROM stone_photos WHERE stoneId = :stoneId")
    suspend fun deletePhotosOfStone(stoneId: Long)

    // ---------- Alles löschen (für Backup-Wiederherstellung) ----------

    @Query("DELETE FROM stone_photos")
    suspend fun clearPhotos()

    @Query("DELETE FROM stones")
    suspend fun clearStones()

    @Query("DELETE FROM categories")
    suspend fun clearCategories()

    @Insert
    suspend fun insertCategoriesRaw(list: List<Category>)

    @Insert
    suspend fun insertStonesRaw(list: List<Stone>)
}
