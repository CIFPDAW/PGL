package dev.danoglez.stockify.datos

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteConstraintException

class ProveedorDao(context: Context) {

    private val dbHelper = DatabaseHelper.obtener(context)

    // Lista del usuario ordenada por nombre; el conteo ignora la papelera
    fun listar(usuarioId: Long): List<Proveedor> {
        val bd = dbHelper.readableDatabase
        val lista = mutableListOf<Proveedor>()
        bd.rawQuery(
            "select p.id, p.nombre, p.telefono, p.email, " +
                "(select count(*) from productos pr " +
                "where pr.proveedor_id = p.id and pr.fecha_borrado is null) as num_productos " +
                "from proveedores p " +
                "where p.usuario_id = ? " +
                "order by p.nombre collate nocase",
            arrayOf(usuarioId.toString())
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val colTelefono = cursor.getColumnIndexOrThrow("telefono")
                val colEmail = cursor.getColumnIndexOrThrow("email")
                lista.add(
                    Proveedor(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                        telefono = if (cursor.isNull(colTelefono)) null else cursor.getString(colTelefono),
                        email = if (cursor.isNull(colEmail)) null else cursor.getString(colEmail),
                        numProductos = cursor.getInt(cursor.getColumnIndexOrThrow("num_productos"))
                    )
                )
            }
        }
        return lista
    }

    // -1 si ya existe un proveedor con ese nombre para el usuario
    fun insertar(
        usuarioId: Long,
        nombre: String,
        telefono: String?,
        email: String?
    ): Long {
        val valores = ContentValues().apply {
            put("usuario_id", usuarioId)
            put("nombre", nombre)
            // Vacío se guarda como null para no mezclar "" y null
            if (telefono.isNullOrEmpty()) putNull("telefono") else put("telefono", telefono)
            if (email.isNullOrEmpty()) putNull("email") else put("email", email)
        }
        return dbHelper.writableDatabase.insert("proveedores", null, valores)
    }

    // false si el nombre choca con otro proveedor del mismo usuario
    fun actualizar(
        usuarioId: Long,
        id: Long,
        nombre: String,
        telefono: String?,
        email: String?
    ): Boolean {
        val valores = ContentValues().apply {
            put("nombre", nombre)
            if (telefono.isNullOrEmpty()) putNull("telefono") else put("telefono", telefono)
            if (email.isNullOrEmpty()) putNull("email") else put("email", email)
        }
        return try {
            // unique(usuario_id, nombre) lanza si el nombre ya está cogido
            val filas = dbHelper.writableDatabase.update(
                "proveedores",
                valores,
                "id = ? and usuario_id = ?",
                arrayOf(id.toString(), usuarioId.toString())
            )
            filas == 1
        } catch (_: SQLiteConstraintException) {
            false
        }
    }

    // false si hay productos (también en papelera) que lo usan
    fun eliminar(usuarioId: Long, id: Long): Boolean {
        return try {
            // La FK de productos impide borrar si sigue referenciado
            val filas = dbHelper.writableDatabase.delete(
                "proveedores",
                "id = ? and usuario_id = ?",
                arrayOf(id.toString(), usuarioId.toString())
            )
            filas == 1
        } catch (_: SQLiteConstraintException) {
            false
        }
    }
}
