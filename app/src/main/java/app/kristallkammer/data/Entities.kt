package app.kristallkammer.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String? = null,
    /** Dateiname im Foto-Ordner der App */
    val coverPhoto: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "stones",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL,
        )
    ],
    indices = [Index("categoryId")],
)
data class Stone(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long? = null,
    /** Fortlaufende Nummer, z. B. zum Beschriften der Steine/Schachteln */
    val inventoryNumber: Int = 0,
    val name: String,
    val mineral: String? = null,
    val form: String? = null,
    val color: String? = null,
    val weightGrams: Double? = null,
    val lengthMm: Double? = null,
    val widthMm: Double? = null,
    val heightMm: Double? = null,
    val purity: String? = null,
    val transparency: String? = null,
    /** 0 = nicht bewertet, 1..5 Sterne */
    val quality: Int = 0,
    val mohsHardness: String? = null,
    val crystalSystem: String? = null,
    val value: Double? = null,
    val purchasePrice: Double? = null,
    val acquisition: String? = null,
    val acquiredFrom: String? = null,
    val acquiredDate: Long? = null,
    val locality: String? = null,
    val country: String? = null,
    val storageLocation: String? = null,
    val favorite: Boolean = false,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "stone_photos",
    foreignKeys = [
        ForeignKey(
            entity = Stone::class,
            parentColumns = ["id"],
            childColumns = ["stoneId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("stoneId")],
)
data class StonePhoto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val stoneId: Long,
    val fileName: String,
    /** 0 = Hauptfoto */
    val position: Int,
)

/** Stein mit allen Fotos (sortiert nach Position) */
data class StoneWithPhotos(
    @Embedded val stone: Stone,
    @Relation(parentColumn = "id", entityColumn = "stoneId")
    val photosUnsorted: List<StonePhoto>,
) {
    val photos: List<StonePhoto> get() = photosUnsorted.sortedBy { it.position }
    val mainPhoto: String? get() = photosUnsorted.minByOrNull { it.position }?.fileName
}

/** Kategorie mit Anzahl Steine und Summenwerten */
data class CategoryWithStats(
    @Embedded val category: Category,
    @ColumnInfo(name = "stoneCount") val stoneCount: Int,
    @ColumnInfo(name = "totalValue") val totalValue: Double?,
    @ColumnInfo(name = "totalWeight") val totalWeight: Double?,
    /** Erstes Foto eines Steins dieser Kategorie – Ersatz, falls kein Titelbild gesetzt ist */
    @ColumnInfo(name = "fallbackPhoto") val fallbackPhoto: String?,
)
