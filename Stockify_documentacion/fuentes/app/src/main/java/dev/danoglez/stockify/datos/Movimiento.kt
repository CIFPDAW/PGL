package dev.danoglez.stockify.datos

// Mismos nombres que el CHECK de la tabla movimientos
enum class TipoMovimiento {
    ENTRADA,
    SALIDA,
    AJUSTE
}

data class Movimiento(
    val id: Long,
    val productoNombre: String,
    val tipo: TipoMovimiento,
    val stockAnterior: Int,
    val stockPosterior: Int,
    val motivo: String?,
    val fecha: Long
) {
    val diferencia: Int
        get() = stockPosterior - stockAnterior
}
