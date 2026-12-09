# 4.1 (resumen). Base de datos

Código y explicación por funciones: `codigo/4.01_base_de_datos.md`.

| Dato | Valor |
|---|---|
| Archivo | `stockify.db` |
| Versión | 1 |
| Clase | `DatabaseHelper` (hereda de `SQLiteOpenHelper`) |
| Tablas | 5: `usuarios`, `categorias`, `proveedores`, `productos`, `movimientos` |
| Claves foráneas | Activadas en `onConfigure` ({{DatabaseHelper.kt|setForeignKeyConstraintsEnabled}}) |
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

@@fn DatabaseHelper.kt onCreate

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
| usuarios | Crear | `registrar` | {{UsuarioDao.kt|fun registrar}} |
| usuarios | Leer | `comprobarLogin` | {{UsuarioDao.kt|fun comprobarLogin}} |
| usuarios | Leer | `buscarPorId` | {{UsuarioDao.kt|fun buscarPorId}} |
| usuarios | Actualizar | `actualizarPerfil` | {{UsuarioDao.kt|fun actualizarPerfil}} |
| usuarios | Actualizar | `cambiarContrasena` | {{UsuarioDao.kt|fun cambiarContrasena}} |
| categorias | Leer | `listar` | {{CategoriaDao.kt|fun listar}} |
| categorias | Crear | `insertar` | {{CategoriaDao.kt|fun insertar}} |
| categorias | Actualizar | `actualizar` | {{CategoriaDao.kt|fun actualizar}} |
| categorias | Borrar | `eliminar` | {{CategoriaDao.kt|fun eliminar}} |
| proveedores | Leer | `listar` | {{ProveedorDao.kt|fun listar}} |
| proveedores | Crear | `insertar` | {{ProveedorDao.kt|fun insertar}} |
| proveedores | Actualizar | `actualizar` | {{ProveedorDao.kt|fun actualizar}} |
| proveedores | Borrar | `eliminar` | {{ProveedorDao.kt|fun eliminar}} |
| productos | Leer (filtros) | `listar` | {{ProductoDao.kt|fun listar(}} |
| productos | Leer uno | `obtener` | {{ProductoDao.kt|fun obtener(}} |
| productos | Leer uno | `obtenerPorCodigo` | {{ProductoDao.kt|fun obtenerPorCodigo}} |
| productos | Leer (cifras) | `resumen` | {{ProductoDao.kt|fun resumen}} |
| productos | Leer (gráfico) | `unidadesPorCategoria` | {{ProductoDao.kt|fun unidadesPorCategoria}} |
| productos | Leer (papelera) | `listarPapelera` | {{ProductoDao.kt|fun listarPapelera}} |
| productos | Comprobar | `existeSku` | {{ProductoDao.kt|fun existeSku}} |
| productos | Comprobar | `existeCodigo` | {{ProductoDao.kt|fun existeCodigo}} |
| productos | Crear | `insertar` | {{ProductoDao.kt|fun insertar}} |
| productos | Actualizar | `actualizar` | {{ProductoDao.kt|fun actualizar}} |
| productos | Actualizar (papelera) | `moverAPapelera` | {{ProductoDao.kt|fun moverAPapelera}} |
| productos | Actualizar (papelera) | `restaurar` | {{ProductoDao.kt|fun restaurar}} |
| productos | Borrar | `eliminarDefinitivo` | {{ProductoDao.kt|fun eliminarDefinitivo}} |
| productos y movimientos | Actualizar stock y crear | `registrar` | {{MovimientoDao.kt|fun registrar}} |
| movimientos | Leer | `listar` | {{MovimientoDao.kt|fun listar}} |
| movimientos | Crear | `insertarFila` | {{MovimientoDao.kt|fun insertarFila}} |

No existe borrado de usuarios, ni edición o borrado de movimientos (el historial es inalterable desde la app).

