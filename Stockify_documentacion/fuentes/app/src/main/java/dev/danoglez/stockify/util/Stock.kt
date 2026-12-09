package dev.danoglez.stockify.util

import dev.danoglez.stockify.datos.TipoMovimiento

// Reglas de stock compartidas por el formulario y el DAO
object Stock {

    const val MAXIMO = 999_999

    enum class Error {
        CANTIDAD,
        SIN_EXISTENCIAS,
        MAXIMO_SUPERADO,
        AJUSTE_IGUAL
    }

    // Solo al cruzar un umbral a la baja; seguir bajando ya en stock bajo no avisa
    enum class Aviso {
        BAJO,
        AGOTADO
    }

    // null = no hay que mostrar aviso
    fun aviso(anterior: Int, posterior: Int, minimo: Int): Aviso? {
        // Solo interesa cuando el stock baja
        if (posterior >= anterior) return null
        // Llegar a 0 siempre avisa, aunque ya estuviera bajo
        if (posterior == 0) return Aviso.AGOTADO
        // Cruce desde por encima del mínimo hacia 1..mínimo
        if (anterior > minimo && posterior <= minimo) return Aviso.BAJO
        return null
    }

    // null = la operación es válida
    fun comprobar(tipo: TipoMovimiento, stockActual: Int, cantidad: Int): Error? {
        return when (tipo) {
            TipoMovimiento.ENTRADA -> {
                if (cantidad < 1) Error.CANTIDAD
                // Long evita que stock + cantidad desborde Int y pase el tope
                else if (stockActual.toLong() + cantidad.toLong() > MAXIMO) {
                    Error.MAXIMO_SUPERADO
                } else {
                    null
                }
            }
            TipoMovimiento.SALIDA -> {
                if (cantidad < 1) Error.CANTIDAD
                else if (cantidad > stockActual) Error.SIN_EXISTENCIAS
                else null
            }
            TipoMovimiento.AJUSTE -> {
                if (cantidad < 0) Error.CANTIDAD
                else if (cantidad > MAXIMO) Error.MAXIMO_SUPERADO
                else if (cantidad == stockActual) Error.AJUSTE_IGUAL
                else null
            }
        }
    }

    fun resultado(tipo: TipoMovimiento, stockActual: Int, cantidad: Int): Int {
        return when (tipo) {
            TipoMovimiento.ENTRADA -> stockActual + cantidad
            TipoMovimiento.SALIDA -> stockActual - cantidad
            TipoMovimiento.AJUSTE -> cantidad
        }
    }
}
