package com.treno.app.data.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/**
 * Guarda la foto de perfil elegida por el usuario dentro del almacenamiento privado de la
 * app (files/avatar_perfil.jpg), reescalada a un tamaño razonable para no ocupar de más.
 * El backup JSON guarda solo la ruta; los datos de la app no salen del teléfono.
 */
object AvatarStorage {
    private const val FILE_NAME = "avatar_perfil.jpg"
    private const val MAX_SIDE = 900

    fun file(context: Context): File = File(context.filesDir, FILE_NAME)

    fun saveFromUri(context: Context, uri: Uri): String? = runCatching {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        var maxSide = maxOf(bounds.outWidth, bounds.outHeight)
        while (maxSide / sample > MAX_SIDE) sample *= 2
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bitmap = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        } ?: return null
        val destino = file(context)
        FileOutputStream(destino).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
        }
        bitmap.recycle()
        destino.absolutePath
    }.getOrNull()

    fun delete(context: Context) {
        runCatching { file(context).delete() }
    }
}
