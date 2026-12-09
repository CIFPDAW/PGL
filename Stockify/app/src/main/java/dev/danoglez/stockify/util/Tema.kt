package dev.danoglez.stockify.util

import androidx.appcompat.app.AppCompatDelegate

// Valores guardados en BD y aplicadas con AppCompatDelegate
object Tema {

    const val SISTEMA = "SISTEMA"
    const val CLARO = "CLARO"
    const val OSCURO = "OSCURO"

    fun aplicar(tema: String) {
        val modo = when (tema) {
            CLARO -> AppCompatDelegate.MODE_NIGHT_NO
            OSCURO -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(modo)
    }
}
