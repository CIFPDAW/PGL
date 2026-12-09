package dev.danoglez.stockify.datos

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import dev.danoglez.stockify.util.Contrasenas

class UsuarioDao(context: Context) {

    private val dbHelper = DatabaseHelper.obtener(context)

    // Inserta un usuario nuevo. Devuelve -1 si el username ya existe
    fun registrar(username: String, nombre: String, contrasena: String): Long {
        val salt = Contrasenas.generarSalt()
        val hash = Contrasenas.derivar(contrasena, salt)
        val valores = ContentValues().apply {
            put("username", username)
            put("nombre", nombre)
            put("password_hash", hash)
            put("password_salt", salt)
        }
        return dbHelper.writableDatabase.insert("usuarios", null, valores)
    }

    // Comprueba usuario y contraseña; si coinciden devuelve el Usuario
    fun comprobarLogin(username: String, contrasena: String): Usuario? {
        val bd = dbHelper.readableDatabase
        // Los "?" evitan inyección SQL
        bd.rawQuery(
            "select id, username, nombre, moneda, tema, avisos, password_hash, password_salt " +
                "from usuarios where username = ?",
            arrayOf(username)
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            val salt = cursor.getString(cursor.getColumnIndexOrThrow("password_salt"))
            val hash = cursor.getString(cursor.getColumnIndexOrThrow("password_hash"))
            if (!Contrasenas.coincide(contrasena, salt, hash)) return null
            return mapearUsuario(cursor)
        }
    }

    fun buscarPorId(id: Long): Usuario? {
        val bd = dbHelper.readableDatabase
        bd.rawQuery(
            "select id, username, nombre, moneda, tema, avisos " +
                "from usuarios where id = ?",
            arrayOf(id.toString())
        ).use { cursor ->
            if (!cursor.moveToFirst()) return null
            return mapearUsuario(cursor)
        }
    }

    // Un solo UPDATE; true si se actualizó exactamente 1 fila
    fun actualizarPerfil(
        id: Long,
        nombre: String,
        moneda: String,
        tema: String,
        avisos: Boolean
    ): Boolean {
        val valores = ContentValues().apply {
            put("nombre", nombre)
            put("moneda", moneda)
            put("tema", tema)
            put("avisos", if (avisos) 1 else 0)
        }
        val filas = dbHelper.writableDatabase.update(
            "usuarios",
            valores,
            "id = ?",
            arrayOf(id.toString())
        )
        return filas == 1
    }

    // Comprueba la actual; si encaja, guarda nueva con salt/hash frescos
    fun cambiarContrasena(id: Long, actual: String, nueva: String): Boolean {
        val bd = dbHelper.readableDatabase
        bd.rawQuery(
            "select password_hash, password_salt from usuarios where id = ?",
            arrayOf(id.toString())
        ).use { cursor ->
            if (!cursor.moveToFirst()) return false
            val hash = cursor.getString(cursor.getColumnIndexOrThrow("password_hash"))
            val salt = cursor.getString(cursor.getColumnIndexOrThrow("password_salt"))
            if (!Contrasenas.coincide(actual, salt, hash)) return false
        }

        val nuevoSalt = Contrasenas.generarSalt()
        val nuevoHash = Contrasenas.derivar(nueva, nuevoSalt)
        val valores = ContentValues().apply {
            put("password_hash", nuevoHash)
            put("password_salt", nuevoSalt)
        }
        val filas = dbHelper.writableDatabase.update(
            "usuarios",
            valores,
            "id = ?",
            arrayOf(id.toString())
        )
        return filas == 1
    }

    private fun mapearUsuario(cursor: Cursor): Usuario {
        return Usuario(
            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
            username = cursor.getString(cursor.getColumnIndexOrThrow("username")),
            nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
            moneda = cursor.getString(cursor.getColumnIndexOrThrow("moneda")),
            tema = cursor.getString(cursor.getColumnIndexOrThrow("tema")),
            avisos = cursor.getInt(cursor.getColumnIndexOrThrow("avisos")) != 0
        )
    }
}
