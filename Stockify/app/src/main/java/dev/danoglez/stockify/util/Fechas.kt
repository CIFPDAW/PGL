package dev.danoglez.stockify.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Formato de fecha con hora para listas (movimientos, papelera…)
object Fechas {

    fun conHora(millis: Long): String {
        val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return formato.format(Date(millis))
    }
}
