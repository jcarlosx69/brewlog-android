package es.juancarlos.brewlog.core.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Gestiona el almacenamiento interno y persistente de las fotos de bolsas de café.
 * Al copiar y redimensionar la imagen dentro de `filesDir/coffee_photos/`, se evita
 * que la foto desaparezca si el usuario borra la imagen original de su galería.
 */
object PhotoStorageHelper {

    private const val PHOTOS_DIR = "coffee_photos"
    private const val MAX_DIMENSION_PX = 1280
    private const val JPEG_QUALITY = 85

    /**
     * Copia una imagen seleccionada desde [sourceUri] al almacenamiento interno de la app,
     * redimensionándola a un máximo de 1280 px por lado para ahorrar espacio.
     *
     * @return Ruta absoluta del archivo guardado, o `null` si ocurrió algún error.
     */
    fun copyPhotoToInternalStorage(context: Context, sourceUri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, PHOTOS_DIR).apply { if (!exists()) mkdirs() }
            val targetFile = File(dir, "coffee_${System.currentTimeMillis()}.jpg")

            // 1. Leer solo dimensiones para calcular un inSampleSize eficiente en memoria
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, boundsOpts)
            }
            val origW = boundsOpts.outWidth
            val origH = boundsOpts.outHeight
            if (origW <= 0 || origH <= 0) return null

            var sampleSize = 1
            val maxSide = max(origW, origH)
            while (maxSide / sampleSize > MAX_DIMENSION_PX * 2) {
                sampleSize *= 2
            }

            // 2. Decodificar con muestreo y escalar exactamente si aún supera el límite
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, decodeOpts)
            } ?: return null

            val finalBitmap = scaleDownIfNeeded(decoded, MAX_DIMENSION_PX)
            FileOutputStream(targetFile).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
            }
            if (finalBitmap !== decoded) decoded.recycle()
            finalBitmap.recycle()

            targetFile.absolutePath
        }.getOrNull()
    }

    /** Elimina una foto interna previa si ya no se utiliza (ignora URIs externos). */
    fun deleteInternalPhotoIfOwned(context: Context, path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val photosRoot = File(context.filesDir, PHOTOS_DIR).canonicalPath
            val candidate = File(path)
            if (candidate.exists() && candidate.canonicalPath.startsWith(photosRoot)) {
                candidate.delete()
            }
        }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val largest = max(w, h)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val newW = (w * ratio).roundToInt().coerceAtLeast(1)
        val newH = (h * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }
}
