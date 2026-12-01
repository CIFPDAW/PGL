package dev.danoglez.prctica7

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(
    context: Context,
    name: String,
    factory: SQLiteDatabase.CursorFactory?,
    version: Int
) : SQLiteOpenHelper(context, name, factory, version) {

    // SQLite no comprueba las claves foráneas si no se activan expresamente
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Tabla de usuarios dados de alta.
        // "collate nocase" hace que "Ana" y "ana" se consideren el mismo usuario
        db.execSQL(
            "create table usuarios(" +
                "id integer primary key autoincrement, " +
                "username text not null unique collate nocase, " +
                "password text not null)"
        )

        // Tabla que relaciona cada usuario con el nombre de sus notas de voz.
        // - nombre: el nombre tal y como lo escribió el usuario (ej: "Reunión")
        // - archivo: el nombre del fichero .3gp en el almacenamiento (ej: "Alejandro_Reunion.3gp")
        // Un mismo usuario no puede tener dos notas que apunten al mismo fichero
        db.execSQL(
            "create table notas(" +
                "id integer primary key autoincrement, " +
                "usuario text not null, " +
                "nombre text not null, " +
                "archivo text not null collate nocase, " +
                "unique(usuario, archivo), " +
                "foreign key(usuario) references usuarios(username) on delete cascade)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("drop table if exists notas")
        db.execSQL("drop table if exists usuarios")
        onCreate(db)
    }
}
