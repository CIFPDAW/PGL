# 4.1 (resumen). Base de datos

Código y explicación por funciones: `codigo/4.01_base_de_datos.md`.

| Dato | Valor |
|---|---|
| Archivo | `stockify.db` |
| Versión | 1 |
| Clase | `DatabaseHelper` (hereda de `SQLiteOpenHelper`) |
| Tablas | 5: `usuarios`, `categorias`, `proveedores`, `productos`, `movimientos` |
| Claves foráneas | Activadas en `onConfigure` (`DatabaseHelper.kt:28`) |
| Migraciones | Ninguna: `onUpgrade` está vacío |
| Datos iniciales | Ninguno: la app empieza vacía |

## Diagrama entidad-relación

```mermaid
erDiagram
    usuarios ||--o{ categorias : "tiene"
    usuarios ||--o{ proveedores : "tiene"
    usuarios ||--o{ productos : "tiene"
    usuarios ||--o{ movimientos : "registra"
    categorias |o--o{ productos : "clasifica"
    proveedores |o--o{ productos : "suministra"
    productos |o--o{ movimientos : "genera"
    usuarios {
        integer id PK
        text username UK
        text nombre
        text password_hash
        text password_salt
        text moneda
        text tema
        integer avisos
    }
    categorias {
        integer id PK
        integer usuario_id FK
        text nombre
    }
    proveedores {
        integer id PK
        integer usuario_id FK
        text nombre
        text telefono
        text email
    }
    productos {
        integer id PK
        integer usuario_id FK
        integer categoria_id FK
        integer proveedor_id FK
        text nombre
        text sku
        text codigo_barras
        integer precio_centimos
        integer stock
        integer stock_minimo
        text foto
        integer fecha_borrado
    }
    movimientos {
        integer id PK
        integer usuario_id FK
        integer producto_id FK
        text producto_nombre
        text tipo
        integer stock_anterior
        integer stock_posterior
        text motivo
        integer fecha
    }
```

## Sentencias CREATE TABLE

**Fuente:** `app/src/main/java/dev/danoglez/stockify/datos/DatabaseHelper.kt` (líneas 31–104)
```kotlin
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
```

## Tablas y columnas

### usuarios

| Columna | Tipo | Restricciones | Contenido |
|---|---|---|---|
| `id` | integer | PK autoincrement | Identificador |
| `username` | text | not null, unique, collate nocase | Nombre de acceso |
| `nombre` | text | not null | Nombre visible |
| `password_hash` | text | not null | Hash PBKDF2 en Base64 |
| `password_salt` | text | not null | Sal en Base64 |
| `moneda` | text | not null, por defecto 'EUR' | Preferencia: EUR, USD o GBP |
| `tema` | text | not null, por defecto 'SISTEMA' | Preferencia: SISTEMA, CLARO u OSCURO |
| `avisos` | integer | not null, por defecto 1 | Preferencia: 1 sí, 0 no |

### categorias

| Columna | Tipo | Restricciones |
|---|---|---|
| `id` | integer | PK autoincrement |
| `usuario_id` | integer | not null, FK a usuarios, on delete cascade |
| `nombre` | text | not null, collate nocase; único por usuario |

### proveedores

Igual que `categorias`, y además `telefono` y `email` (text, opcionales).

### productos

| Columna | Tipo | Restricciones | Contenido |
|---|---|---|---|
| `id` | integer | PK autoincrement | Identificador |
| `usuario_id` | integer | not null, FK, on delete cascade | Dueño |
| `categoria_id` | integer | FK sin on delete, opcional | Impide borrar una categoría en uso |
| `proveedor_id` | integer | FK sin on delete, opcional | Impide borrar un proveedor en uso |
| `nombre` | text | not null | Nombre |
| `sku` | text | not null, collate nocase; único por usuario | Referencia interna |
| `codigo_barras` | text | único por usuario, opcional | Código escaneado |
| `precio_centimos` | integer | not null, >= 0 | Precio en céntimos |
| `stock` | integer | not null, >= 0 | Existencias |
| `stock_minimo` | integer | not null, >= 0 | Umbral de aviso |
| `foto` | text | opcional | Nombre del archivo |
| `fecha_borrado` | integer | opcional | Nula si está activo; con fecha si está en la papelera |

### movimientos

| Columna | Tipo | Restricciones | Contenido |
|---|---|---|---|
| `id` | integer | PK autoincrement | Identificador |
| `usuario_id` | integer | not null, FK, on delete cascade | Dueño |
| `producto_id` | integer | FK, on delete set null | Nulo si se eliminó el producto |
| `producto_nombre` | text | not null | Nombre en ese momento |
| `tipo` | text | check: ENTRADA, SALIDA o AJUSTE | Tipo |
| `stock_anterior` | integer | not null, >= 0 | Antes |
| `stock_posterior` | integer | not null, >= 0 | Después |
| `motivo` | text | opcional | Texto libre |
| `fecha` | integer | not null | Milisegundos |

## Operaciones CRUD

| Tabla | Operación | Función | Ubicación |
|---|---|---|---|
| usuarios | Crear | `registrar` | `UsuarioDao.kt:13` |
| usuarios | Leer | `comprobarLogin` | `UsuarioDao.kt:26` |
| usuarios | Leer | `buscarPorId` | `UsuarioDao.kt:42` |
| usuarios | Actualizar | `actualizarPerfil` | `UsuarioDao.kt:55` |
| usuarios | Actualizar | `cambiarContrasena` | `UsuarioDao.kt:78` |
| categorias | Leer | `listar` | `CategoriaDao.kt:12` |
| categorias | Crear | `insertar` | `CategoriaDao.kt:38` |
| categorias | Actualizar | `actualizar` | `CategoriaDao.kt:47` |
| categorias | Borrar | `eliminar` | `CategoriaDao.kt:66` |
| proveedores | Leer | `listar` | `ProveedorDao.kt:12` |
| proveedores | Crear | `insertar` | `ProveedorDao.kt:42` |
| proveedores | Actualizar | `actualizar` | `ProveedorDao.kt:59` |
| proveedores | Borrar | `eliminar` | `ProveedorDao.kt:86` |
| productos | Leer (filtros) | `listar` | `ProductoDao.kt:20` |
| productos | Leer uno | `obtener` | `ProductoDao.kt:77` |
| productos | Leer uno | `obtenerPorCodigo` | `ProductoDao.kt:82` |
| productos | Leer (cifras) | `resumen` | `ProductoDao.kt:104` |
| productos | Leer (gráfico) | `unidadesPorCategoria` | `ProductoDao.kt:130` |
| productos | Leer (papelera) | `listarPapelera` | `ProductoDao.kt:246` |
| productos | Comprobar | `existeSku` | `ProductoDao.kt:161` |
| productos | Comprobar | `existeCodigo` | `ProductoDao.kt:173` |
| productos | Crear | `insertar` | `ProductoDao.kt:185` |
| productos | Actualizar | `actualizar` | `ProductoDao.kt:225` |
| productos | Actualizar (papelera) | `moverAPapelera` | `ProductoDao.kt:241` |
| productos | Actualizar (papelera) | `restaurar` | `ProductoDao.kt:275` |
| productos | Borrar | `eliminarDefinitivo` | `ProductoDao.kt:280` |
| productos y movimientos | Actualizar stock y crear | `registrar` | `MovimientoDao.kt:14` |
| movimientos | Leer | `listar` | `MovimientoDao.kt:74` |
| movimientos | Crear | `insertarFila` | `MovimientoDao.kt:136` |

No existe borrado de usuarios, ni edición o borrado de movimientos (el historial es inalterable desde la app).

