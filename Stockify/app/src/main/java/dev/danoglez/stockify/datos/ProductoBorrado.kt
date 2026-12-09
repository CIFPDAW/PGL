package dev.danoglez.stockify.datos

// Producto en la papelera (fechaBorrado != null en la tabla)
data class ProductoBorrado(
    val id: Long,
    val nombre: String,
    val sku: String,
    val foto: String?,
    val fechaBorrado: Long
)
