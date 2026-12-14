package eu.belgium.perevoznyk.home.clean.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

/**
 * Room pictures chosen from the gallery are copied (scaled down) into the app's private
 * storage, so they never depend on gallery permissions and can be exported inside the JSON backup.
 */
object RoomPhotos {
    private const val DIR = "room_icons"
    private const val MAX_SIZE = 256

    private fun dir(context: Context): File = File(context.filesDir, DIR).also { it.mkdirs() }

    /** Decodes a file path or content:// URI into a bitmap no larger than [maxSize] px. */
    fun loadBitmap(context: Context, source: String, maxSize: Int = MAX_SIZE): Bitmap? = runCatching {
        fun open() = if (source.startsWith("content://")) {
            context.contentResolver.openInputStream(Uri.parse(source))
        } else {
            File(source).inputStream()
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open()?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxSize && bounds.outHeight / (sample * 2) >= maxSize) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = open()?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return@runCatching null
        val longest = maxOf(decoded.width, decoded.height)
        if (longest <= maxSize) {
            decoded
        } else {
            val scale = maxSize.toFloat() / longest
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * scale).toInt().coerceAtLeast(1),
                (decoded.height * scale).toInt().coerceAtLeast(1),
                true
            )
        }
    }.getOrNull()

    /** Copies a picked gallery image into private storage. Returns the file path or null. */
    fun savePicked(context: Context, uri: Uri): String? {
        val bitmap = loadBitmap(context, uri.toString()) ?: return null
        val file = File(dir(context), "room_${System.currentTimeMillis()}.jpg")
        return runCatching {
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) }
            file.absolutePath
        }.getOrNull()
    }

    fun encodeBase64(context: Context, source: String): String? {
        val bitmap = loadBitmap(context, source) ?: return null
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }

    fun saveFromBase64(context: Context, base64: String, tag: Long): String? = runCatching {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        val file = File(dir(context), "room_${System.currentTimeMillis()}_$tag.jpg")
        FileOutputStream(file).use { it.write(bytes) }
        file.absolutePath
    }.getOrNull()

    /** Removes stored pictures that no room uses any more. */
    fun deleteUnused(context: Context, rooms: List<RoomEntity>) {
        val used = rooms.mapNotNull { it.galleryPhotoUri }.toSet()
        dir(context).listFiles()?.forEach { file ->
            if (file.absolutePath !in used) file.delete()
        }
    }
}
