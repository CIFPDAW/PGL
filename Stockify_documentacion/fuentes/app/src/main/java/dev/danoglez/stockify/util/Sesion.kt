package dev.danoglez.stockify.util

import android.content.Context

// Guarda el id del usuario logueado en SharedPreferences
class Sesion(context: Context) {

    private val prefs = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    fun guardar(id: Long) {
        prefs.edit().putLong(CLAVE_ID, id).apply()
    }

    // -1 si no hay sesión
    fun idUsuario(): Long {
        return prefs.getLong(CLAVE_ID, -1L)
    }

    fun cerrar() {
        prefs.edit().remove(CLAVE_ID).apply()
    }

    companion object {
        private const val CLAVE_ID = "id_usuario"
    }
}
