package dev.danoglez.stockify.datos

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// Una sola instancia compartida: nadie cierra la BD a mano
class DatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, NOMBRE_BD, null, VERSION) {

    companion object {
        private const val NOMBRE_BD = "stockify.db"
        private const val VERSION = 1

        @Volatile
        private var instancia: DatabaseHelper? = null

        fun obtener(context: Context): DatabaseHelper {
            return instancia ?: synchronized(this) {
                instancia ?: DatabaseHelper(context.applicationContext).also { instancia = it }
            }
        }
    }

    // SQLite no comprueba las claves foráneas si no se activan expresamente
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Usuarios: username único sin distinguir mayúsculas (collate nocase)
        db.execSQL(
            "create table usuarios(" +
                "id integer primary key autoincrement, " +
                "username text not null unique collate nocase, " +
                "nombre text not null, " +
                "password_hash text not null, " +
                "password_salt text not null, " +
                "moneda text not null default 'EUR', " +
                "tema text not null default 'SISTEMA', " +
                "avisos integer not null default 1)"
        )

        // Categorías propias de cada usuario
        db.execSQL(
            "create table categorias(" +
                "id integer primary key autoincrement, " +
                "usuario_id integer not null, " +
                "nombre text not null collate nocase, " +
                "unique(usuario_id, nombre), " +
                "foreign key(usuario_id) references usuarios(id) on delete cascade)"
        )

        // Proveedores propios de cada usuario
        db.execSQL(
            "create table proveedores(" +
                "id integer primary key autoincrement, " +
                "usuario_id integer not null, " +
                "nombre text not null collate nocase, " +
                "telefono text, " +
                "email text, " +
                "unique(usuario_id, nombre), " +
                "foreign key(usuario_id) references usuarios(id) on delete cascade)"
        )

        // Productos: categoria/proveedor sin on delete para no borrar si están en uso
        db.execSQL(
            "create table productos(" +
                "id integer primary key autoincrement, " +
                "usuario_id integer not null, " +
                "categoria_id integer, " +
                "proveedor_id integer, " +
                "nombre text not null, " +
                "sku text not null collate nocase, " +
                "codigo_barras text, " +
                "precio_centimos integer not null default 0 check(precio_centimos >= 0), " +
                "stock integer not null default 0 check(stock >= 0), " +
                "stock_minimo integer not null default 0 check(stock_minimo >= 0), " +
                "foto text, " +
                "fecha_borrado integer, " +
                "unique(usuario_id, sku), " +
                "unique(usuario_id, codigo_barras), " +
                "foreign key(usuario_id) references usuarios(id) on delete cascade, " +
                "foreign key(categoria_id) references categorias(id), " +
                "foreign key(proveedor_id) references proveedores(id))"
        )

        // Historial de movimientos de stock
        db.execSQL(
            "create table movimientos(" +
                "id integer primary key autoincrement, " +
                "usuario_id integer not null, " +
                "producto_id integer, " +
                "producto_nombre text not null, " +
                "tipo text not null check(tipo in ('ENTRADA','SALIDA','AJUSTE')), " +
                "stock_anterior integer not null check(stock_anterior >= 0), " +
                "stock_posterior integer not null check(stock_posterior >= 0), " +
                "motivo text, " +
                "fecha integer not null, " +
                "foreign key(usuario_id) references usuarios(id) on delete cascade, " +
                "foreign key(producto_id) references productos(id) on delete set null)"
        )
    }

    // Nunca borrar tablas aquí: las migraciones reales irán en futuras versiones
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
    }
}
