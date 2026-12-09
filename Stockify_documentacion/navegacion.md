# 2.1. Flujo de Navegación entre Actividades

La entrada es `LoginActivity` (`LAUNCHER`). No hay Fragments, menús de opciones ni Navigation Component: la navegación usa `Intent`, botones y diálogos.

## Mapa de pantallas

```mermaid
flowchart TD
    Login[LoginActivity] -->|Regístrate| Registro[RegistroActivity]
    Registro -.->|USERNAME| Login
    Login -->|Entrar o sesión guardada| Main[MainActivity]
    Main --> Productos[ProductosActivity]
    Main --> Movs[MovimientosActivity]
    Main --> Cat[CategoriasActivity]
    Main --> Prov[ProveedoresActivity]
    Main --> Pap[PapeleraActivity]
    Main --> Perfil[PerfilActivity]
    Main --> Esc[EscanerActivity]
    Esc -.->|código| Main
    Main -->|código conocido| Detalle[ProductoDetalleActivity]
    Main -->|código nuevo| Form[ProductoFormActivity]
    Prov -->|Ver productos| Productos
    Productos -->|fila| Detalle
    Productos -->|botón +| Form
    Detalle -->|Editar| Form
    Detalle -->|Registrar movimiento| MovForm[MovimientoFormActivity]
    Detalle -->|Ver historial| Movs
    Form --> Esc
    Notif([Notificación]) --> Detalle
    Perfil -->|Cerrar sesión| Login
```

## Detalle de cada Intent

| Origen | Destino | Acción | Extras (clave, tipo, valor) | finish / flags | Ubicación |
|---|---|---|---|---|---|
| `LoginActivity` | `MainActivity` | Sesión guardada | Ninguno | `finish()` | `LoginActivity.kt:54` |
| `LoginActivity` | `MainActivity` | `btnEntrar` correcto | Ninguno | `finish()` | `LoginActivity.kt:95` |
| `LoginActivity` | `RegistroActivity` | `btnIrRegistro` | Ninguno | Activity Result | `LoginActivity.kt:64` |
| `RegistroActivity` | vuelve a `LoginActivity` | `btnRegistrar` correcto | `USERNAME`, String, usuario creado | `RESULT_OK` y `finish()` | `RegistroActivity.kt:91` |
| `MainActivity` | `ProductosActivity` | `btnProductos` | Ninguno | No | `MainActivity.kt:49` |
| `MainActivity` | `MovimientosActivity` | `btnMovimientos` | Ninguno | No | `MainActivity.kt:52` |
| `MainActivity` | `CategoriasActivity` | `btnCategorias` | Ninguno | No | `MainActivity.kt:55` |
| `MainActivity` | `ProveedoresActivity` | `btnProveedores` | Ninguno | No | `MainActivity.kt:58` |
| `MainActivity` | `PapeleraActivity` | `btnPapelera`, o diálogo tras escanear | Ninguno | No | `MainActivity.kt:61` |
| `MainActivity` | `PerfilActivity` | `btnPerfil` | Ninguno | No | `MainActivity.kt:64` |
| `MainActivity` | `ProductoDetalleActivity` | Código escaneado conocido | `producto_id`, Long, id | No | `MainActivity.kt:82` |
| `MainActivity` | `ProductoFormActivity` | Código desconocido, «Crear producto» | `codigo`, String, código leído | No | `MainActivity.kt:100` |
| `ProveedoresActivity` | `ProductosActivity` | Diálogo, «Ver productos» | `proveedor_id`, Long; `proveedor_nombre`, String | No | `ProveedoresActivity.kt:114` |
| `ProductosActivity` | `ProductoDetalleActivity` | Pulsar una fila | `producto_id`, Long, id | No | `ProductosActivity.kt:60` |
| `ProductosActivity` | `ProductoFormActivity` | `fabAnadir` | Ninguno (crear) | No | `ProductosActivity.kt:71` |
| `ProductoDetalleActivity` | `MovimientoFormActivity` | `btnMovimiento` | `producto_id`, Long, id | No | `ProductoDetalleActivity.kt:46` |
| `ProductoDetalleActivity` | `MovimientosActivity` | `btnHistorial` | `producto_id`, Long; `producto_nombre`, String | No | `ProductoDetalleActivity.kt:53` |
| `ProductoDetalleActivity` | `ProductoFormActivity` | `btnEditar` | `producto_id`, Long (editar) | No | `ProductoDetalleActivity.kt:59` |
| Notificación | `ProductoDetalleActivity` | Pulsar el aviso | `producto_id`, Long | Pila con `MainActivity` debajo | `Avisos.kt:73` |
| Cualquiera con sesión | `LoginActivity` | Cerrar sesión o sesión no válida | Ninguno | `NEW_TASK` y `CLEAR_TASK`, `finish()` | `Navegacion.kt:25` |

Además, todas las pantallas secundarias con `MaterialToolbar` se cierran con `finish()` desde la flecha Volver, y los formularios se cierran al guardar.

## Activity Result API

| Contrato | Dónde | Para qué | Ubicación |
|---|---|---|---|
| `StartActivityForResult` | `LoginActivity` | Recibir el usuario registrado | `LoginActivity.kt:26` |
| `PickVisualMedia` | `ProductoFormActivity` | Elegir foto | `ProductoFormActivity.kt:59` |
| `TakePicture` | `ProductoFormActivity` | Hacer foto | `ProductoFormActivity.kt:75` |
| `RequestPermission` | `ProductoFormActivity` | Permiso de cámara | `ProductoFormActivity.kt:65` |
| `RequestPermission` | `PerfilActivity` | Permiso de notificaciones | `PerfilActivity.kt:32` |
| `RequestPermission` | `MovimientoFormActivity` | Permiso de notificaciones | `MovimientoFormActivity.kt:35` |
| `RequestPermission` | `Escaner` | Permiso de cámara | `Escaner.kt:29` |
| `ScanContract` | `Escaner` | Leer un código de barras | `Escaner.kt:21` |

## Cómo se conserva el usuario

El usuario **no** se pasa por extras. Al entrar, `Sesion` guarda su id en `SharedPreferences` (archivo `sesion`, clave `id_usuario`) y cada pantalla lo recupera con `usuarioLogueado()`.

**Fuente:** `app/src/main/java/dev/danoglez/stockify/util/Sesion.kt` (líneas 1–26)
```kotlin
package dev.danoglez.stockify.util

import android.content.Context

// Guarda el id del usuario logueado en SharedPreferences
class Sesion(context: Context) {

    private val prefs = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    fun guardar(id: Long) {
        prefs.edit().putLong(CLAVE_ID, id).apply()
    }

    // -1 si no hay sesión
    fun idUsuario(): Long {
        return prefs.getLong(CLAVE_ID, -1L)
    }

    fun cerrar() {
        prefs.edit().remove(CLAVE_ID).apply()
    }

    companion object {
        private const val CLAVE_ID = "id_usuario"
    }
}
```

**Fuente:** `app/src/main/java/dev/danoglez/stockify/util/Navegacion.kt` (líneas 9–18)
```kotlin
// Evita repetir la misma lógica de sesión en varias Activities
fun AppCompatActivity.usuarioLogueado(): Usuario? {
    val sesion = Sesion(this)
    val usuario = UsuarioDao(this).buscarPorId(sesion.idUsuario())
    if (usuario == null) {
        cerrarSesion()
        return null
    }
    return usuario
}
```

# 2.2. Almacenamiento de los Datos y Flujo de Datos

| Dato | Dónde se guarda |
|---|---|
| Usuarios, preferencias e inventario | SQLite (`stockify.db`) |
| Sesión iniciada | `SharedPreferences` |
| Fotos | Archivos en `filesDir/fotos`; en la base de datos solo el nombre |
| Foto temporal de la cámara | `cacheDir/camara` |

**Fase 1. Registro.** `RegistroActivity` valida los campos, `UsuarioDao.registrar` calcula el hash y guarda la fila en `usuarios`. El nombre de usuario vuelve al login como extra.

**Fase 2. Inicio de sesión.** `UsuarioDao.comprobarLogin` compara la contraseña, `Sesion.guardar` almacena el id y se abre `MainActivity`.

**Fase 3. Creación del inventario.** Se crean categorías, proveedores y productos, siempre con el `usuario_id` de la sesión. Si el producto tiene stock inicial, se crea también un movimiento.

**Fase 4. Movimientos.** `MovimientoDao.registrar` modifica el stock y añade el movimiento en una transacción. Si procede, se lanza la notificación.

**Fase 5. Consulta.** Al volver a cada pantalla, `onResume` relee la base de datos y actualiza las listas, las cifras y el gráfico.

**Fase 6. Eliminación.** El producto va primero a la papelera (`fecha_borrado`); desde ahí se restaura o se elimina con su foto. El historial se conserva.

## Relaciones entre clases

```mermaid
flowchart LR
    subgraph ui [Paquete ui]
        A[Activities]
        AD[Adaptadores]
        G[GraficoCategoriasView]
    end
    subgraph util [Paquete util]
        S[Sesion y Navegacion]
        V[Validaciones, Stock, Dinero]
        M[Fotos, Escaner, Avisos, Tema]
        C[Contrasenas]
    end
    subgraph datos [Paquete datos]
        D[DAO]
        H[DatabaseHelper]
        MO[Modelos]
    end
    A --> AD
    A --> G
    A --> S
    A --> V
    A --> M
    A --> D
    S --> D
    D --> H
    D --> MO
    D --> C
    D --> V
    AD --> MO
```

