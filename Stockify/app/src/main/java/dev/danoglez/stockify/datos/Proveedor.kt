package dev.danoglez.stockify.datos

// Proveedor del inventario; telefono/email pueden ser null
data class Proveedor(
    val id: Long,
    val nombre: String,
    val telefono: String?,
    val email: String?,
    val numProductos: Int
)
