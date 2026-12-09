package dev.danoglez.stockify.datos

// Categoría del inventario; numProductos solo cuenta los no borrados
data class Categoria(
    val id: Long,
    val nombre: String,
    val numProductos: Int
)
