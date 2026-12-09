package dev.danoglez.stockify.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.LruCache
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID

object Fotos {

    private const val CARPETA = "fotos"
    private const val LADO_MAX = 1024
    private const val CALIDAD_JPEG = 85

    // Cache pequeña: el nombre del archivo no se reutiliza, así no queda obsoleta
    private val cache = LruCache<String, Bitmap>(50)

    // Guarda la imagen en filesDir/fotos como UUID.jpg; null si falla
    fun guardar(context: Context, uri: Uri): String? {
        return try {
            val resolver = context.contentResolver
            // inSampleSize: lee menos píxeles en memoria (potencia de 2) antes de escalar
            val opcionesBounds = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            // Aquí decodeStream siempre devuelve null: solo rellena las medidas
            resolver.openInputStream(uri)?.use { entrada ->
                BitmapFactory.decodeStream(entrada, null, opcionesBounds)
            }

            // Sin medidas: no se pudo abrir o no era una imagen
            if (opcionesBounds.outWidth <= 0 || opcionesBounds.outHeight <= 0) {
                return null
            }

            val sample = calcularInSampleSize(
                opcionesBounds.outWidth,
                opcionesBounds.outHeight,
                LADO_MAX
            )
            val opciones = BitmapFactory.Options().apply {
                inSampleSize = sample
            }
            val bitmapOriginal = resolver.openInputStream(uri)?.use { entrada ->
                BitmapFactory.decodeStream(entrada, null, opciones)
            } ?: return null

            val orientacion = resolver.openInputStream(uri)?.use { entrada ->
                ExifInterface(entrada).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL

            val rotado = rotarSegunExif(bitmapOriginal, orientacion)
            if (rotado != bitmapOriginal) {
                bitmapOriginal.recycle()
            }

            val escalado = escalarLadoMaximo(rotado, LADO_MAX)
            if (escalado != rotado) {
                rotado.recycle()
            }

            val carpeta = File(context.filesDir, CARPETA)
            if (!carpeta.exists() && !carpeta.mkdirs()) {
                escalado.recycle()
                return null
            }

            val nombre = UUID.randomUUID().toString() + ".jpg"
            val destino = File(carpeta, nombre)
            FileOutputStream(destino).use { salida ->
                if (!escalado.compress(Bitmap.CompressFormat.JPEG, CALIDAD_JPEG, salida)) {
                    escalado.recycle()
                    destino.delete()
                    return null
                }
            }
            escalado.recycle()
            nombre
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            null
        }
    }

    fun borrar(context: Context, nombre: String?) {
        if (nombre.isNullOrEmpty()) return
        File(File(context.filesDir, CARPETA), nombre).delete()
        // Quitamos del cache cualquier tamaño de ese archivo
        val claves = cache.snapshot().keys.filter { it.startsWith("$nombre|") }
        for (clave in claves) {
            cache.remove(clave)
        }
    }

    fun cargar(context: Context, nombre: String?, lado: Int): Bitmap? {
        if (nombre.isNullOrEmpty() || lado <= 0) return null
        val clave = "$nombre|$lado"
        cache.get(clave)?.let { return it }

        val archivo = File(File(context.filesDir, CARPETA), nombre)
        if (!archivo.exists()) return null

        return try {
            val opcionesBounds = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(archivo.absolutePath, opcionesBounds)
            val opciones = BitmapFactory.Options().apply {
                inSampleSize = calcularInSampleSize(
                    opcionesBounds.outWidth,
                    opcionesBounds.outHeight,
                    lado
                )
            }
            val bitmap = BitmapFactory.decodeFile(archivo.absolutePath, opciones) ?: return null
            cache.put(clave, bitmap)
            bitmap
        } catch (_: OutOfMemoryError) {
            null
        }
    }

    private fun calcularInSampleSize(ancho: Int, alto: Int, ladoMax: Int): Int {
        var sample = 1
        val mitadAncho = ancho / 2
        val mitadAlto = alto / 2
        while (mitadAncho / sample >= ladoMax && mitadAlto / sample >= ladoMax) {
            sample *= 2
        }
        return sample
    }

    private fun rotarSegunExif(bitmap: Bitmap, orientacion: Int): Bitmap {
        val grados = when (orientacion) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> return bitmap
        }
        val matriz = Matrix().apply { postRotate(grados) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matriz, true)
    }

    private fun escalarLadoMaximo(bitmap: Bitmap, ladoMax: Int): Bitmap {
        val mayor = maxOf(bitmap.width, bitmap.height)
        if (mayor <= ladoMax) return bitmap
        val factor = ladoMax.toFloat() / mayor.toFloat()
        val nuevoAncho = (bitmap.width * factor).toInt().coerceAtLeast(1)
        val nuevoAlto = (bitmap.height * factor).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, nuevoAncho, nuevoAlto, true)
    }
}
