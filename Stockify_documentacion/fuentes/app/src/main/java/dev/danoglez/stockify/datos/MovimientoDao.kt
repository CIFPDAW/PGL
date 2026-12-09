package dev.danoglez.stockify.datos

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import dev.danoglez.stockify.util.Stock

class MovimientoDao(context: Context) {

    private val dbHelper = DatabaseHelper.obtener(context)

    // Una transacción: actualizar stock e insertar movimiento, o ninguno
    fun registrar(
        usuarioId: Long,
        productoId: Long,
        tipo: TipoMovimiento,
        cantidad: Int,
        motivo: String?
    ): Boolean {
        val bd = dbHelper.writableDatabase
        bd.beginTransaction()
        try {
            // Releer dentro de la transacción: el stock puede haber cambiado
            // desde que se mostró en pantalla
            var nombre: String? = null
            var stockActual = 0
            bd.rawQuery(
                "select nombre, stock from productos " +
                    "where id = ? and usuario_id = ? and fecha_borrado is null",
                arrayOf(productoId.toString(), usuarioId.toString())
            ).use { cursor ->
                if (!cursor.moveToFirst()) return false
                nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"))
                stockActual = cursor.getInt(cursor.getColumnIndexOrThrow("stock"))
            }

            val productoNombre = nombre ?: return false
            if (Stock.comprobar(tipo, stockActual, cantidad) != null) return false

            val stockPosterior = Stock.resultado(tipo, stockActual, cantidad)
            val valoresStock = ContentValues().apply {
                put("stock", stockPosterior)
            }
            val filas = bd.update(
                "productos",
                valoresStock,
                "id = ? and usuario_id = ? and fecha_borrado is null",
                arrayOf(productoId.toString(), usuarioId.toString())
            )
            if (filas != 1) return false

            insertarFila(
                bd = bd,
                usuarioId = usuarioId,
                productoId = productoId,
                productoNombre = productoNombre,
                tipo = tipo,
                stockAnterior = stockActual,
                stockPosterior = stockPosterior,
                motivo = motivo
            )

            bd.setTransactionSuccessful()
            return true
        } catch (_: SQLiteConstraintException) {
            return false
        } finally {
            bd.endTransaction()
        }
    }

    // producto_nombre viene del movimiento: el historial sobrevive al borrado del producto
    fun listar(
        usuarioId: Long,
        productoId: Long? = null,
        tipo: TipoMovimiento? = null,
        limite: Int? = null
    ): List<Movimiento> {
        val condiciones = mutableListOf("usuario_id = ?")
        val args = mutableListOf(usuarioId.toString())

        if (productoId != null) {
            condiciones.add("producto_id = ?")
            args.add(productoId.toString())
        }
        if (tipo != null) {
            condiciones.add("tipo = ?")
            args.add(tipo.name)
        }

        var sql =
            "select id, producto_nombre, tipo, stock_anterior, stock_posterior, " +
                "motivo, fecha from movimientos where " +
                condiciones.joinToString(" and ") +
                " order by fecha desc, id desc"
        if (limite != null) {
            sql += " limit ?"
            args.add(limite.toString())
        }

        val lista = mutableListOf<Movimiento>()
        dbHelper.readableDatabase.rawQuery(sql, args.toTypedArray()).use { cursor ->
            while (cursor.moveToNext()) {
                val colMotivo = cursor.getColumnIndexOrThrow("motivo")
                lista.add(
                    Movimiento(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        productoNombre = cursor.getString(
                            cursor.getColumnIndexOrThrow("producto_nombre")
                        ),
                        tipo = TipoMovimiento.valueOf(
                            cursor.getString(cursor.getColumnIndexOrThrow("tipo"))
                        ),
                        stockAnterior = cursor.getInt(
                            cursor.getColumnIndexOrThrow("stock_anterior")
                        ),
                        stockPosterior = cursor.getInt(
                            cursor.getColumnIndexOrThrow("stock_posterior")
                        ),
                        motivo = if (cursor.isNull(colMotivo)) {
                            null
                        } else {
                            cursor.getString(colMotivo)
                        },
                        fecha = cursor.getLong(cursor.getColumnIndexOrThrow("fecha"))
                    )
                )
            }
        }
        return lista
    }

    companion object {
        // Un solo sitio para el insert del movimiento (también lo usa ProductoDao)
        fun insertarFila(
            bd: SQLiteDatabase,
            usuarioId: Long,
            productoId: Long,
            productoNombre: String,
            tipo: TipoMovimiento,
            stockAnterior: Int,
            stockPosterior: Int,
            motivo: String?
        ) {
            val valores = ContentValues().apply {
                put("usuario_id", usuarioId)
                put("producto_id", productoId)
                put("producto_nombre", productoNombre)
                put("tipo", tipo.name)
                put("stock_anterior", stockAnterior)
                put("stock_posterior", stockPosterior)
                put("motivo", motivo)
                put("fecha", System.currentTimeMillis())
            }
            bd.insertOrThrow("movimientos", null, valores)
        }
    }
}
