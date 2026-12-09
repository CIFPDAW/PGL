package dev.danoglez.stockify.datos

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteConstraintException

class CategoriaDao(context: Context) {

    private val dbHelper = DatabaseHelper.obtener(context)

    // Lista del usuario ordenada por nombre; el conteo ignora la papelera
    fun listar(usuarioId: Long): List<Categoria> {
        val bd = dbHelper.readableDatabase
        val lista = mutableListOf<Categoria>()
        bd.rawQuery(
            "select c.id, c.nombre, " +
                "(select count(*) from productos p " +
                "where p.categoria_id = c.id and p.fecha_borrado is null) as num_productos " +
                "from categorias c " +
                "where c.usuario_id = ? " +
                "order by c.nombre collate nocase",
            arrayOf(usuarioId.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                lista.add(
                    Categoria(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                        numProductos = cursor.getInt(cursor.getColumnIndexOrThrow("num_productos"))
                    )
                )
            }
        }
        return lista
    }

    // -1 si ya existe una categoría con ese nombre para el usuario
    fun insertar(usuarioId: Long, nombre: String): Long {
        val valores = ContentValues().apply {
            put("usuario_id", usuarioId)
            put("nombre", nombre)
        }
        return dbHelper.writableDatabase.insert("categorias", null, valores)
    }

    // false si el nombre choca con otra categoría del mismo usuario
    fun actualizar(usuarioId: Long, id: Long, nombre: String): Boolean {
        val valores = ContentValues().apply {
            put("nombre", nombre)
        }
        return try {
            // unique(usuario_id, nombre) lanza si el nombre ya está cogido
            val filas = dbHelper.writableDatabase.update(
                "categorias",
                valores,
                "id = ? and usuario_id = ?",
                arrayOf(id.toString(), usuarioId.toString())
            )
            filas == 1
        } catch (_: SQLiteConstraintException) {
            false
        }
    }

    // false si hay productos (también en papelera) que la usan
    fun eliminar(usuarioId: Long, id: Long): Boolean {
        return try {
            // La FK de productos impide borrar si sigue referenciada
            val filas = dbHelper.writableDatabase.delete(
                "categorias",
                "id = ? and usuario_id = ?",
                arrayOf(id.toString(), usuarioId.toString())
            )
            filas == 1
        } catch (_: SQLiteConstraintException) {
            false
        }
    }
}
