package dev.danoglez.stockify.util

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Deja hueco para barras del sistema o teclado (ime) para que no tape los campos
fun View.ajustarBarras() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
        val barras = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
        )
        v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
        insets
    }
}
