package app.kristallkammer.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Sicherung der kompletten Sammlung als ZIP-Datei:
 *  - kristallkammer.json  (alle Daten)
 *  - photos/…             (alle Fotos)
 */
class BackupManager(
    private val context: Context,
    private val repo: Repository,
) {
    data class Result(val categories: Int, val stones: Int, val photos: Int)

    suspend fun export(target: Uri): Result = withContext(Dispatchers.IO) {
        val (cats, stones, photoRows) = repo.snapshot()
        val json = JSONObject().apply {
            put("format", FORMAT_VERSION)
            put("app", "Kristallkammer")
            put("exportedAt", System.currentTimeMillis())
            put("categories", JSONArray().apply { cats.forEach { put(it.toJson()) } })
            put("stones", JSONArray().apply { stones.forEach { put(it.toJson()) } })
            put("photos", JSONArray().apply { photoRows.forEach { put(it.toJson()) } })
        }
        val files = (photoRows.map { it.fileName } + cats.mapNotNull { it.coverPhoto }).toSet()
        var photoCount = 0
        val out = context.contentResolver.openOutputStream(target, "w")
            ?: error("Datei konnte nicht geschrieben werden")
        ZipOutputStream(out.buffered()).use { zip ->
            zip.putNextEntry(ZipEntry(JSON_NAME))
            zip.write(json.toString(1).toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            for (name in files) {
                val f = repo.photos.file(name)
                if (!f.exists()) continue
                zip.putNextEntry(ZipEntry("photos/$name"))
                f.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
                photoCount++
            }
        }
        Result(cats.size, stones.size, photoCount)
    }

    /** Ersetzt die komplette Sammlung durch den Inhalt der Sicherung. */
    suspend fun import(source: Uri): Result = withContext(Dispatchers.IO) {
        val staging = File(context.filesDir, "restore_tmp")
        staging.deleteRecursively()
        staging.mkdirs()
        try {
            var jsonText: String? = null
            val input = context.contentResolver.openInputStream(source)
                ?: error("Datei konnte nicht geöffnet werden")
            ZipInputStream(input.buffered()).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    val name = entry.name
                    when {
                        entry.isDirectory -> Unit
                        name == JSON_NAME -> jsonText = zip.readBytes().toString(Charsets.UTF_8)
                        name.startsWith("photos/") -> {
                            val fileName = name.removePrefix("photos/")
                            // Nur einfache Dateinamen zulassen (Schutz vor Pfad-Tricks)
                            if (SAFE_NAME.matches(fileName)) {
                                File(staging, fileName).outputStream().use { zip.copyTo(it) }
                            }
                        }
                    }
                    zip.closeEntry()
                }
            }
            val root = JSONObject(jsonText ?: error("Keine gültige Kristallkammer-Sicherung"))
            if (root.optInt("format", -1) !in 1..FORMAT_VERSION) {
                error("Unbekanntes Sicherungsformat")
            }
            val available = staging.listFiles()?.map { it.name }?.toSet() ?: emptySet()

            val cats = root.getJSONArray("categories").objects().map { it.toCategory() }
                .map { if (it.coverPhoto != null && it.coverPhoto !in available) it.copy(coverPhoto = null) else it }
            val catIds = cats.map { it.id }.toSet()
            val stones = root.getJSONArray("stones").objects().map { it.toStone() }
                .map { if (it.categoryId != null && it.categoryId !in catIds) it.copy(categoryId = null) else it }
            val stoneIds = stones.map { it.id }.toSet()
            val photoRows = root.getJSONArray("photos").objects().map { it.toPhoto() }
                .filter { it.stoneId in stoneIds && it.fileName in available }

            // Fotos an ihren Platz verschieben
            val used = (photoRows.map { it.fileName } + cats.mapNotNull { it.coverPhoto }).toSet()
            for (name in used) {
                val src = File(staging, name)
                val dst = repo.photos.file(name)
                if (!src.renameTo(dst)) {
                    src.copyTo(dst, overwrite = true)
                }
            }
            repo.replaceAll(cats, stones, photoRows)

            // Alte Fotos, die nicht zur Sicherung gehören, entfernen
            repo.photos.dir.listFiles()?.forEach { if (it.name !in used) it.delete() }

            Result(cats.size, stones.size, used.size)
        } finally {
            staging.deleteRecursively()
        }
    }

    companion object {
        const val FORMAT_VERSION = 1
        const val JSON_NAME = "kristallkammer.json"
        private val SAFE_NAME = Regex("^[A-Za-z0-9._-]{1,128}$")
    }
}

// ---------- JSON-Helfer ----------

private fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }

private fun JSONObject.str(key: String): String? =
    if (!has(key) || isNull(key)) null else getString(key)

private fun JSONObject.dbl(key: String): Double? =
    if (!has(key) || isNull(key)) null else getDouble(key)

private fun JSONObject.lng(key: String): Long? =
    if (!has(key) || isNull(key)) null else getLong(key)

private fun JSONObject.putOpt2(key: String, v: Any?): JSONObject = put(key, v ?: JSONObject.NULL)

private fun Category.toJson() = JSONObject()
    .put("id", id)
    .putOpt2("name", name)
    .putOpt2("description", description)
    .putOpt2("coverPhoto", coverPhoto)
    .put("createdAt", createdAt)

private fun JSONObject.toCategory() = Category(
    id = getLong("id"),
    name = str("name") ?: "Ohne Namen",
    description = str("description"),
    coverPhoto = str("coverPhoto"),
    createdAt = lng("createdAt") ?: System.currentTimeMillis(),
)

private fun Stone.toJson() = JSONObject()
    .put("id", id)
    .putOpt2("categoryId", categoryId)
    .put("inventoryNumber", inventoryNumber)
    .putOpt2("name", name)
    .putOpt2("mineral", mineral)
    .putOpt2("form", form)
    .putOpt2("color", color)
    .putOpt2("weightGrams", weightGrams)
    .putOpt2("lengthMm", lengthMm)
    .putOpt2("widthMm", widthMm)
    .putOpt2("heightMm", heightMm)
    .putOpt2("purity", purity)
    .putOpt2("transparency", transparency)
    .put("quality", quality)
    .putOpt2("mohsHardness", mohsHardness)
    .putOpt2("crystalSystem", crystalSystem)
    .putOpt2("value", value)
    .putOpt2("purchasePrice", purchasePrice)
    .putOpt2("acquisition", acquisition)
    .putOpt2("acquiredFrom", acquiredFrom)
    .putOpt2("acquiredDate", acquiredDate)
    .putOpt2("locality", locality)
    .putOpt2("country", country)
    .putOpt2("storageLocation", storageLocation)
    .put("favorite", favorite)
    .putOpt2("notes", notes)
    .put("createdAt", createdAt)
    .put("updatedAt", updatedAt)

private fun JSONObject.toStone() = Stone(
    id = getLong("id"),
    categoryId = lng("categoryId"),
    inventoryNumber = optInt("inventoryNumber", 0),
    name = str("name") ?: "Ohne Namen",
    mineral = str("mineral"),
    form = str("form"),
    color = str("color"),
    weightGrams = dbl("weightGrams"),
    lengthMm = dbl("lengthMm"),
    widthMm = dbl("widthMm"),
    heightMm = dbl("heightMm"),
    purity = str("purity"),
    transparency = str("transparency"),
    quality = optInt("quality", 0),
    mohsHardness = str("mohsHardness"),
    crystalSystem = str("crystalSystem"),
    value = dbl("value"),
    purchasePrice = dbl("purchasePrice"),
    acquisition = str("acquisition"),
    acquiredFrom = str("acquiredFrom"),
    acquiredDate = lng("acquiredDate"),
    locality = str("locality"),
    country = str("country"),
    storageLocation = str("storageLocation"),
    favorite = optBoolean("favorite", false),
    notes = str("notes"),
    createdAt = lng("createdAt") ?: System.currentTimeMillis(),
    updatedAt = lng("updatedAt") ?: System.currentTimeMillis(),
)

private fun StonePhoto.toJson() = JSONObject()
    .put("id", id)
    .put("stoneId", stoneId)
    .put("fileName", fileName)
    .put("position", position)

private fun JSONObject.toPhoto() = StonePhoto(
    id = getLong("id"),
    stoneId = getLong("stoneId"),
    fileName = getString("fileName"),
    position = optInt("position", 0),
)
