package dev.danoglez.stockify.datos

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteConstraintException

// Mismo orden que opciones_estado en arrays.xml
enum class EstadoStock {
    TODOS,
    BAJO,
    AGOTADO
}

class ProductoDao(context: Context) {

    private val dbHelper = DatabaseHelper.obtener(context)

    // Lista del usuario (sin papelera), con nombre de categoría y proveedor
    fun listar(
        usuarioId: Long,
        texto: String = "",
        categoriaId: Long? = null,
        proveedorId: Long? = null,
        estado: EstadoStock = EstadoStock.TODOS
    ): List<Producto> {
        val condiciones = mutableListOf(
            "p.usuario_id = ?",
            "p.fecha_borrado is null"
        )
        val args = mutableListOf(usuarioId.toString())

        val busqueda = texto.trim()
        if (busqueda.isNotEmpty()) {
            // escape '\\' evita que % y _ del usuario actúen como comodines
            val escapado = escaparLike(busqueda)
            condiciones.add(
                "(p.nombre like ? escape '\\' " +
                    "or p.sku like ? escape '\\' " +
                    "or p.codigo_barras like ? escape '\\')"
            )
            val patron = "%$escapado%"
            args.add(patron)
            args.add(patron)
            args.add(patron)
        }

        if (categoriaId != null) {
            condiciones.add("p.categoria_id = ?")
            args.add(categoriaId.toString())
        }

        if (proveedorId != null) {
            condiciones.add("p.proveedor_id = ?")
            args.add(proveedorId.toString())
        }

        when (estado) {
            EstadoStock.BAJO -> condiciones.add(CONDICION_BAJO)
            EstadoStock.AGOTADO -> condiciones.add(CONDICION_AGOTADO)
            EstadoStock.TODOS -> Unit
        }

        val sql =
            "$SELECT_PRODUCTO where " + condiciones.joinToString(" and ") + " " +
                "order by p.nombre collate nocase"

        val lista = mutableListOf<Producto>()
        dbHelper.readableDatabase.rawQuery(sql, args.toTypedArray()).use { cursor ->
            while (cursor.moveToNext()) {
                lista.add(leerProducto(cursor))
            }
        }
        return lista
    }

    fun obtener(usuarioId: Long, id: Long): Producto? {
        return obtenerActivo(usuarioId, "p.id = ?", id.toString())
    }

    // Producto activo del usuario por código de barras (no busca en papelera)
    fun obtenerPorCodigo(usuarioId: Long, codigo: String): Producto? {
        return obtenerActivo(usuarioId, "p.codigo_barras = ?", codigo)
    }

    // Misma consulta/cursor que obtener y obtenerPorCodigo
    private fun obtenerActivo(
        usuarioId: Long,
        condicionExtra: String,
        argExtra: String
    ): Producto? {
        val sql =
            "$SELECT_PRODUCTO where p.usuario_id = ? and $condicionExtra and p.fecha_borrado is null"
        dbHelper.readableDatabase.rawQuery(
            sql,
            arrayOf(usuarioId.toString(), argExtra)
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            return leerProducto(cursor)
        }
    }

    // Una sola consulta para las cifras del dashboard
    fun resumen(usuarioId: Long): Resumen {
        val sql =
            "select count(*) as productos, " +
                "sum(p.stock) as unidades, " +
                "sum(case when $CONDICION_BAJO then 1 else 0 end) as bajos, " +
                "sum(case when $CONDICION_AGOTADO then 1 else 0 end) as agotados, " +
                "sum(p.stock * p.precio_centimos) as valor_centimos " +
                "from productos p " +
                "where p.usuario_id = ? and p.fecha_borrado is null"
        dbHelper.readableDatabase.rawQuery(
            sql,
            arrayOf(usuarioId.toString())
        ).use { cursor ->
            cursor.moveToFirst()
            // sum sobre 0 filas da null: getLong de una columna null devuelve 0
            return Resumen(
                productos = cursor.getInt(cursor.getColumnIndexOrThrow("productos")),
                unidades = cursor.getLong(cursor.getColumnIndexOrThrow("unidades")),
                bajos = cursor.getInt(cursor.getColumnIndexOrThrow("bajos")),
                agotados = cursor.getInt(cursor.getColumnIndexOrThrow("agotados")),
                valorCentimos = cursor.getLong(cursor.getColumnIndexOrThrow("valor_centimos"))
            )
        }
    }

    // Unidades por categoría (incluye productos sin categoría, nombre null)
    fun unidadesPorCategoria(usuarioId: Long): List<UnidadesCategoria> {
        val sql =
            "select c.nombre as nombre, sum(p.stock) as unidades " +
                "from productos p " +
                "left join categorias c on c.id = p.categoria_id " +
                "where p.usuario_id = ? and p.fecha_borrado is null " +
                "group by p.categoria_id " +
                "order by unidades desc, c.nombre collate nocase"
        val lista = mutableListOf<UnidadesCategoria>()
        dbHelper.readableDatabase.rawQuery(
            sql,
            arrayOf(usuarioId.toString())
        ).use { cursor ->
            val colNombre = cursor.getColumnIndexOrThrow("nombre")
            while (cursor.moveToNext()) {
                lista.add(
                    UnidadesCategoria(
                        nombre = if (cursor.isNull(colNombre)) {
                            null
                        } else {
                            cursor.getString(colNombre)
                        },
                        unidades = cursor.getLong(cursor.getColumnIndexOrThrow("unidades"))
                    )
                )
            }
        }
        return lista
    }

    // Incluye papelera: unique(usuario_id, sku) también cuenta los borrados
    fun existeSku(usuarioId: Long, sku: String, exceptoId: Long = -1): Boolean {
        dbHelper.readableDatabase.rawQuery(
            "select 1 from productos " +
                "where usuario_id = ? and sku = ? collate nocase and id != ? " +
                "limit 1",
            arrayOf(usuarioId.toString(), sku, exceptoId.toString())
        ).use { cursor ->
            return cursor.moveToFirst()
        }
    }

    // Incluye papelera: unique(usuario_id, codigo_barras) también cuenta los borrados
    fun existeCodigo(usuarioId: Long, codigo: String, exceptoId: Long = -1): Boolean {
        dbHelper.readableDatabase.rawQuery(
            "select 1 from productos " +
                "where usuario_id = ? and codigo_barras = ? and id != ? " +
                "limit 1",
            arrayOf(usuarioId.toString(), codigo, exceptoId.toString())
        ).use { cursor ->
            return cursor.moveToFirst()
        }
    }

    // Producto y movimiento inicial se guardan ambos o ninguno
    fun insertar(usuarioId: Long, producto: Producto, motivoInicial: String): Long {
        val bd = dbHelper.writableDatabase
        bd.beginTransaction()
        try {
            val valores = valoresDe(producto).apply {
                put("usuario_id", usuarioId)
                put("stock", producto.stock)
            }

            val id = try {
                bd.insertOrThrow("productos", null, valores)
            } catch (_: SQLiteConstraintException) {
                return -1L
            }

            if (producto.stock > 0) {
                try {
                    MovimientoDao.insertarFila(
                        bd = bd,
                        usuarioId = usuarioId,
                        productoId = id,
                        productoNombre = producto.nombre,
                        tipo = TipoMovimiento.ENTRADA,
                        stockAnterior = 0,
                        stockPosterior = producto.stock,
                        motivo = motivoInicial
                    )
                } catch (_: SQLiteConstraintException) {
                    return -1L
                }
            }

            bd.setTransactionSuccessful()
            return id
        } finally {
            bd.endTransaction()
        }
    }

    // El stock solo cambia a través de movimientos
    fun actualizar(usuarioId: Long, producto: Producto): Boolean {
        val valores = valoresDe(producto)
        return try {
            val filas = dbHelper.writableDatabase.update(
                "productos",
                valores,
                "id = ? and usuario_id = ? and fecha_borrado is null",
                arrayOf(producto.id.toString(), usuarioId.toString())
            )
            filas == 1
        } catch (_: SQLiteConstraintException) {
            false
        }
    }

    // Soft-delete: solo si aún está activo (fecha_borrado null)
    fun moverAPapelera(usuarioId: Long, id: Long): Boolean {
        return marcarBorrado(usuarioId, id, System.currentTimeMillis())
    }

    // Productos en papelera, los más recientes primero
    fun listarPapelera(usuarioId: Long): List<ProductoBorrado> {
        val sql =
            "select id, nombre, sku, foto, fecha_borrado from productos " +
                "where usuario_id = ? and fecha_borrado is not null " +
                "order by fecha_borrado desc"
        val lista = mutableListOf<ProductoBorrado>()
        dbHelper.readableDatabase.rawQuery(
            sql,
            arrayOf(usuarioId.toString())
        ).use { cursor ->
            val colFoto = cursor.getColumnIndexOrThrow("foto")
            while (cursor.moveToNext()) {
                lista.add(
                    ProductoBorrado(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                        sku = cursor.getString(cursor.getColumnIndexOrThrow("sku")),
                        foto = if (cursor.isNull(colFoto)) null else cursor.getString(colFoto),
                        fechaBorrado = cursor.getLong(
                            cursor.getColumnIndexOrThrow("fecha_borrado")
                        )
                    )
                )
            }
        }
        return lista
    }

    // Vuelve a activo solo si estaba en la papelera
    fun restaurar(usuarioId: Long, id: Long): Boolean {
        return marcarBorrado(usuarioId, id, null)
    }

    // Borrado real solo desde la papelera
    fun eliminarDefinitivo(usuarioId: Long, id: Long): Boolean {
        // Los movimientos se quedan: producto_id pasa a null y conservan producto_nombre
        val filas = dbHelper.writableDatabase.delete(
            "productos",
            "id = ? and usuario_id = ? and fecha_borrado is not null",
            arrayOf(id.toString(), usuarioId.toString())
        )
        return filas == 1
    }

    // Una sola update para entrar (millis) o salir (null) de la papelera
    private fun marcarBorrado(usuarioId: Long, id: Long, fechaBorrado: Long?): Boolean {
        val valores = ContentValues().apply {
            if (fechaBorrado == null) {
                putNull("fecha_borrado")
            } else {
                put("fecha_borrado", fechaBorrado)
            }
        }
        // Solo actúa si el estado actual coincide (activo ↔ papelera)
        val condicionFecha = if (fechaBorrado == null) {
            "fecha_borrado is not null"
        } else {
            "fecha_borrado is null"
        }
        val filas = dbHelper.writableDatabase.update(
            "productos",
            valores,
            "id = ? and usuario_id = ? and $condicionFecha",
            arrayOf(id.toString(), usuarioId.toString())
        )
        return filas == 1
    }

    private fun valoresDe(producto: Producto): ContentValues {
        return ContentValues().apply {
            put("nombre", producto.nombre)
            put("sku", producto.sku)
            put("codigo_barras", producto.codigoBarras?.ifEmpty { null })
            put("precio_centimos", producto.precioCentimos)
            put("stock_minimo", producto.stockMinimo)
            put("foto", producto.foto?.ifEmpty { null })
            put("categoria_id", producto.categoriaId)
            put("proveedor_id", producto.proveedorId)
        }
    }

    private fun escaparLike(texto: String): String {
        return texto
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
    }

    private fun leerProducto(cursor: Cursor): Producto {
        val colCodigo = cursor.getColumnIndexOrThrow("codigo_barras")
        val colFoto = cursor.getColumnIndexOrThrow("foto")
        val colCategoriaId = cursor.getColumnIndexOrThrow("categoria_id")
        val colCategoriaNombre = cursor.getColumnIndexOrThrow("categoria_nombre")
        val colProveedorId = cursor.getColumnIndexOrThrow("proveedor_id")
        val colProveedorNombre = cursor.getColumnIndexOrThrow("proveedor_nombre")
        return Producto(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
            sku = cursor.getString(cursor.getColumnIndexOrThrow("sku")),
            codigoBarras = if (cursor.isNull(colCodigo)) null else cursor.getString(colCodigo),
            precioCentimos = cursor.getLong(cursor.getColumnIndexOrThrow("precio_centimos")),
            stock = cursor.getInt(cursor.getColumnIndexOrThrow("stock")),
            stockMinimo = cursor.getInt(cursor.getColumnIndexOrThrow("stock_minimo")),
            foto = if (cursor.isNull(colFoto)) null else cursor.getString(colFoto),
            categoriaId = if (cursor.isNull(colCategoriaId)) null else cursor.getLong(colCategoriaId),
            categoriaNombre = if (cursor.isNull(colCategoriaNombre)) {
                null
            } else {
                cursor.getString(colCategoriaNombre)
            },
            proveedorId = if (cursor.isNull(colProveedorId)) null else cursor.getLong(colProveedorId),
            proveedorNombre = if (cursor.isNull(colProveedorNombre)) {
                null
            } else {
                cursor.getString(colProveedorNombre)
            }
        )
    }

    companion object {
        // Misma condición en listar y en resumen: no duplicar el SQL
        private const val CONDICION_BAJO = "p.stock > 0 and p.stock <= p.stock_minimo"
        private const val CONDICION_AGOTADO = "p.stock = 0"

        private const val SELECT_PRODUCTO =
            "select p.id, p.nombre, p.sku, p.codigo_barras, p.precio_centimos, " +
                "p.stock, p.stock_minimo, p.foto, " +
                "p.categoria_id, c.nombre as categoria_nombre, " +
                "p.proveedor_id, pr.nombre as proveedor_nombre " +
                "from productos p " +
                "left join categorias c on c.id = p.categoria_id " +
                "left join proveedores pr on pr.id = p.proveedor_id"
    }
}
