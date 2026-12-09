package dev.danoglez.stockify.datos

// Producto del inventario; precio siempre en céntimos
data class Producto(
    val id: Long,
    val nombre: String,
    val sku: String,
    val codigoBarras: String?,
    val precioCentimos: Long,
    val stock: Int,
    val stockMinimo: Int,
    val foto: String?,
    val categoriaId: Long?,
    val categoriaNombre: String?,
    val proveedorId: Long?,
    val proveedorNombre: String?
) {
    val agotado: Boolean
        get() = stock == 0

    val stockBajo: Boolean
        get() = stock > 0 && stock <= stockMinimo
}
