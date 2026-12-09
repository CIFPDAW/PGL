package dev.danoglez.stockify.datos

// Totales del dashboard para un usuario
data class Resumen(
    val productos: Int,
    val unidades: Long,
    val bajos: Int,
    val agotados: Int,
    val valorCentimos: Long
)

// Unidades agrupadas por categoría (nombre null = sin categoría)
data class UnidadesCategoria(
    val nombre: String?,
    val unidades: Long
)
