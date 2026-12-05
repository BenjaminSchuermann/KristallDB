package app.kristallkammer.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Speichert alle Fotos im privaten Speicher der App (filesDir/photos).
 * Beim Import werden Bilder gedreht (EXIF), verkleinert und als JPEG gespeichert,
 * damit die Sammlung nicht unnötig viel Speicher frisst.
 */
class PhotoStorage(private val context: Context) {

    val dir: File = File(context.filesDir, "photos").apply { mkdirs() }
    private val cameraDir: File get() = File(context.cacheDir, "camera").apply { mkdirs() }

    fun file(fileName: String): File = File(dir, fileName)

    /** Neue leere Datei + Uri, in die die Kamera-App schreiben darf. */
    fun createCameraTarget(): Pair<File, Uri> {
        val f = File(cameraDir, "cam_${UUID.randomUUID()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
        return f to uri
    }

    /** Importiert ein Bild von einer Uri. Gibt den neuen Dateinamen zurück oder null bei Fehler. */
    suspend fun importFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

            var sample = 1
            while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2

            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            var bmp = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
                ?: return@withContext null

            val orientation = try {
                resolver.openInputStream(uri)?.use {
                    ExifInterface(it).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
                    )
                } ?: ExifInterface.ORIENTATION_NORMAL
            } catch (e: Exception) {
                ExifInterface.ORIENTATION_NORMAL
            }

            bmp = scaleDown(bmp)
            bmp = applyOrientation(bmp, orientation)
            saveBitmap(bmp).also { bmp.recycle() }
        } catch (e: Exception) {
            null
        } catch (e: OutOfMemoryError) {
            null
        }
    }

    /** Kopiert ein vorhandenes App-Foto in eine neue, eigenständige Datei. */
    suspend fun duplicate(fileName: String): String? = withContext(Dispatchers.IO) {
        val src = file(fileName)
        if (!src.exists()) return@withContext null
        val name = newName()
        try {
            src.copyTo(file(name))
            name
        } catch (e: Exception) {
            null
        }
    }

    fun delete(fileName: String?) {
        if (fileName.isNullOrBlank()) return
        file(fileName).delete()
    }

    fun deleteAll(names: Collection<String>) = names.forEach { delete(it) }

    fun clearCameraCache() {
        cameraDir.listFiles()?.forEach { it.delete() }
    }

    /**
     * Löscht Fotodateien, die nirgends mehr verwendet werden.
     * Nur ältere Dateien, damit ein gerade laufender Bearbeitungsvorgang nicht gestört wird.
     */
    fun cleanupOrphans(used: Set<String>) {
        val cutoff = System.currentTimeMillis() - 24L * 60 * 60 * 1000
        dir.listFiles()?.forEach { f ->
            if (f.name !in used && f.lastModified() < cutoff) f.delete()
        }
    }

    private fun newName() = "${UUID.randomUUID()}.jpg"

    private fun saveBitmap(bmp: Bitmap): String {
        val name = newName()
        FileOutputStream(file(name)).use { out ->
            bmp.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
        }
        return name
    }

    private fun scaleDown(bmp: Bitmap): Bitmap {
        val longest = max(bmp.width, bmp.height)
        if (longest <= MAX_SIDE) return bmp
        val f = MAX_SIDE.toFloat() / longest
        val scaled = Bitmap.createScaledBitmap(
            bmp, (bmp.width * f).roundToInt(), (bmp.height * f).roundToInt(), true
        )
        if (scaled !== bmp) bmp.recycle()
        return scaled
    }

    private fun applyOrientation(bmp: Bitmap, orientation: Int): Bitmap {
        val m = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> m.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> m.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> m.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> m.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> m.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { m.postRotate(90f); m.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_TRANSVERSE -> { m.postRotate(270f); m.postScale(-1f, 1f) }
            else -> return bmp
        }
        val rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
        if (rotated !== bmp) bmp.recycle()
        return rotated
    }

    companion object {
        const val MAX_SIDE = 2048
        const val JPEG_QUALITY = 88
    }
}
