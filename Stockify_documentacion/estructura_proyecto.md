# Estructura del proyecto

## Arquitectura

El código se divide en tres paquetes: `ui` (pantallas, adaptadores y vistas), `datos` (base de datos, DAO y modelos) y `util` (reglas y herramientas compartidas). Las pantallas piden datos a los DAO y estos usan `DatabaseHelper`.

## Árbol de archivos

```text
Stockify/
  .gitignore
  app/
    .gitignore
    build.gradle.kts
    src/
      main/
        AndroidManifest.xml
        java/
          dev/
            danoglez/
              stockify/
                StockifyApp.kt
                datos/
                  Categoria.kt
                  CategoriaDao.kt
                  DatabaseHelper.kt
                  Movimiento.kt
                  MovimientoDao.kt
                  Producto.kt
                  ProductoBorrado.kt
                  ProductoDao.kt
                  Proveedor.kt
                  ProveedorDao.kt
                  Resumen.kt
                  Usuario.kt
                  UsuarioDao.kt
                ui/
                  CategoriasActivity.kt
                  EscanerActivity.kt
                  EstadoStockVista.kt
                  FilaAdapter.kt
                  GraficoCategoriasView.kt
                  LoginActivity.kt
                  MainActivity.kt
                  MovimientoAdapter.kt
                  MovimientoFormActivity.kt
                  MovimientosActivity.kt
                  PapeleraActivity.kt
                  PerfilActivity.kt
                  ProductoAdapter.kt
                  ProductoDetalleActivity.kt
                  ProductoFormActivity.kt
                  ProductosActivity.kt
                  ProveedoresActivity.kt
                  RegistroActivity.kt
                util/
                  Avisos.kt
                  Contrasenas.kt
                  Dinero.kt
                  Escaner.kt
                  Fechas.kt
                  Fotos.kt
                  Navegacion.kt
                  Sesion.kt
                  Stock.kt
                  Tema.kt
                  Validaciones.kt
                  Vistas.kt
        keepRules/
          rules.keep
        res/
          drawable/
            ic_anadir.xml
            ic_atras.xml
            ic_aviso.xml
            ic_buscar.xml
            ic_camara.xml
            ic_categoria.xml
            ic_editar.xml
            ic_eliminar.xml
            ic_escanear.xml
            ic_galeria.xml
            ic_historial.xml
            ic_launcher_background.xml
            ic_launcher_foreground.xml
            ic_movimiento.xml
            ic_persona.xml
            ic_producto.xml
            ic_proveedor.xml
          layout/
            activity_lista.xml
            activity_login.xml
            activity_main.xml
            activity_movimiento_form.xml
            activity_movimientos.xml
            activity_perfil.xml
            activity_producto_detalle.xml
            activity_producto_form.xml
            activity_productos.xml
            activity_registro.xml
            dialogo_categoria.xml
            dialogo_proveedor.xml
            item_lista.xml
            item_movimiento.xml
            item_producto.xml
          mipmap-anydpi-v26/
            ic_launcher.xml
            ic_launcher_round.xml
          values-night/
            colors.xml
            themes.xml
          values/
            arrays.xml
            colors.xml
            strings.xml
            themes.xml
          xml/
            rutas_fotos.xml
      test/
        java/
          dev/
            danoglez/
              stockify/
                util/
                  ContrasenasTest.kt
                  DineroTest.kt
                  StockTest.kt
                  ValidacionesTest.kt
  build.gradle.kts
  gradle.properties
  gradle/
    gradle-daemon-jvm.properties
    libs.versions.toml
    wrapper/
      gradle-wrapper.properties
  gradlew
  gradlew.bat
  settings.gradle.kts
```

(Se omiten `build/`, `.gradle/`, `.idea/`, `.kotlin/`, `local.properties` y los iconos binarios `.webp`.)

## Clases Kotlin

| Archivo | Tipo | Líneas | Responsabilidad |
|---|---|---:|---|
| `StockifyApp.kt` | Application | 24 | Crea el canal de avisos y aplica el tema al arrancar |
| `datos/Categoria.kt` | Modelo | 8 | Categoría |
| `datos/CategoriaDao.kt` | DAO | 79 | CRUD de categorías |
| `datos/DatabaseHelper.kt` | Base de datos | 109 | Crea el esquema SQLite |
| `datos/Movimiento.kt` | Modelo | 21 | Movimiento y tipos |
| `datos/MovimientoDao.kt` | DAO | 159 | Registro e historial |
| `datos/Producto.kt` | Modelo | 23 | Producto y estado de stock |
| `datos/ProductoBorrado.kt` | Modelo | 10 | Producto en la papelera |
| `datos/ProductoDao.kt` | DAO | 379 | CRUD, filtros, resumen y papelera |
| `datos/Proveedor.kt` | Modelo | 10 | Proveedor |
| `datos/ProveedorDao.kt` | DAO | 99 | CRUD de proveedores |
| `datos/Resumen.kt` | Modelo | 16 | Cifras del panel |
| `datos/Usuario.kt` | Modelo | 11 | Usuario y preferencias |
| `datos/UsuarioDao.kt` | DAO | 115 | Registro, login y perfil |
| `ui/CategoriasActivity.kt` | Activity | 143 | Gestión de categorías |
| `ui/EscanerActivity.kt` | Activity | 6 | Pantalla del escáner (ZXing) |
| `ui/EstadoStockVista.kt` | Funciones de vista | 42 | Etiqueta de estado y foto |
| `ui/FilaAdapter.kt` | Adapter | 62 | Filas genéricas |
| `ui/GraficoCategoriasView.kt` | Vista propia | 163 | Gráfico de barras en Canvas |
| `ui/LoginActivity.kt` | Activity | 112 | Inicio de sesión (entrada) |
| `ui/MainActivity.kt` | Activity | 145 | Panel principal y menú |
| `ui/MovimientoAdapter.kt` | Adapter | 89 | Filas de movimientos |
| `ui/MovimientoFormActivity.kt` | Activity | 178 | Registrar un movimiento |
| `ui/MovimientosActivity.kt` | Activity | 105 | Historial |
| `ui/PapeleraActivity.kt` | Activity | 110 | Papelera |
| `ui/PerfilActivity.kt` | Activity | 168 | Datos y preferencias |
| `ui/ProductoAdapter.kt` | Adapter | 55 | Filas de productos |
| `ui/ProductoDetalleActivity.kt` | Activity | 115 | Ficha de producto |
| `ui/ProductoFormActivity.kt` | Activity | 420 | Crear y editar producto |
| `ui/ProductosActivity.kt` | Activity | 161 | Listado y búsqueda |
| `ui/ProveedoresActivity.kt` | Activity | 185 | Gestión de proveedores |
| `ui/RegistroActivity.kt` | Activity | 104 | Crear cuenta |
| `util/Avisos.kt` | Utilidad | 100 | Notificaciones |
| `util/Contrasenas.kt` | Utilidad | 43 | Hash de contraseñas |
| `util/Dinero.kt` | Utilidad | 58 | Importes en céntimos |
| `util/Escaner.kt` | Utilidad | 57 | Lanza el escáner y pide permiso |
| `util/Fechas.kt` | Utilidad | 14 | Formato de fecha |
| `util/Fotos.kt` | Utilidad | 162 | Guardar y cargar fotos |
| `util/Navegacion.kt` | Utilidad | 30 | Usuario actual y cierre de sesión |
| `util/Sesion.kt` | Utilidad | 26 | Sesión en SharedPreferences |
| `util/Stock.kt` | Utilidad | 67 | Reglas de stock |
| `util/Tema.kt` | Utilidad | 20 | Tema claro u oscuro |
| `util/Validaciones.kt` | Utilidad | 35 | Validación de textos |
| `util/Vistas.kt` | Utilidad | 16 | Márgenes de las barras del sistema |
| `test/util/ContrasenasTest.kt` | Test | 33 | Prueba Contrasenas |
| `test/util/DineroTest.kt` | Test | 43 | Prueba Dinero |
| `test/util/StockTest.kt` | Test | 163 | Prueba Stock |
| `test/util/ValidacionesTest.kt` | Test | 67 | Prueba Validaciones |

**Totales:** 44 archivos Kotlin de aplicación (4054 líneas) y 4 de tests (306 líneas).

## Layouts

| Layout | Líneas | Clase que lo infla | Clase de ViewBinding |
|---|---:|---|---|
| `activity_lista.xml` | 58 | `CategoriasActivity.kt`, `PapeleraActivity.kt`, `ProveedoresActivity.kt` | `ActivityListaBinding` |
| `activity_login.xml` | 100 | `LoginActivity.kt` | `ActivityLoginBinding` |
| `activity_main.xml` | 342 | `MainActivity.kt` | `ActivityMainBinding` |
| `activity_movimiento_form.xml` | 139 | `MovimientoFormActivity.kt` | `ActivityMovimientoFormBinding` |
| `activity_movimientos.xml` | 58 | `MovimientosActivity.kt` | `ActivityMovimientosBinding` |
| `activity_perfil.xml` | 294 | `PerfilActivity.kt` | `ActivityPerfilBinding` |
| `activity_producto_detalle.xml` | 184 | `ProductoDetalleActivity.kt` | `ActivityProductoDetalleBinding` |
| `activity_producto_form.xml` | 252 | `ProductoFormActivity.kt` | `ActivityProductoFormBinding` |
| `activity_productos.xml` | 106 | `ProductosActivity.kt` | `ActivityProductosBinding` |
| `activity_registro.xml` | 139 | `RegistroActivity.kt` | `ActivityRegistroBinding` |
| `dialogo_categoria.xml` | 28 | `CategoriasActivity.kt` | `DialogoCategoriaBinding` |
| `dialogo_proveedor.xml` | 66 | `ProveedoresActivity.kt` | `DialogoProveedorBinding` |
| `item_lista.xml` | 58 | `FilaAdapter.kt` | `ItemListaBinding` |
| `item_movimiento.xml` | 94 | `MovimientoAdapter.kt` | `ItemMovimientoBinding` |
| `item_producto.xml` | 99 | `ProductoAdapter.kt` | `ItemProductoBinding` |

`EscanerActivity` no tiene layout propio: usa el de la librería ZXing.

## Configuración de Gradle

**Fuente:** `app/build.gradle.kts` (líneas 1–48)
```kotlin
plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "dev.danoglez.stockify"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "dev.danoglez.stockify"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    buildFeatures {
        viewBinding = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    implementation(libs.zxing.android.embedded)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
```

**Fuente:** `gradle/libs.versions.toml` (líneas 1–26)
```toml
[versions]
agp = "9.5.1"
coreKtx = "1.19.1"
junit = "4.13.2"
junitVersion = "1.3.0"
espressoCore = "3.7.0"
appcompat = "1.8.0"
material = "1.14.0"
activityKtx = "1.13.0"
constraintlayout = "2.2.2"
zxingAndroidEmbedded = "4.3.0"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }
androidx-appcompat = { group = "androidx.appcompat", name = "appcompat", version.ref = "appcompat" }
material = { group = "com.google.android.material", name = "material", version.ref = "material" }
androidx-activity-ktx = { group = "androidx.activity", name = "activity-ktx", version.ref = "activityKtx" }
androidx-constraintlayout = { group = "androidx.constraintlayout", name = "constraintlayout", version.ref = "constraintlayout" }
zxing-android-embedded = { group = "com.journeyapps", name = "zxing-android-embedded", version.ref = "zxingAndroidEmbedded" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }

```

- **`viewBinding = true`:** genera una clase por cada layout para acceder a las vistas sin `findViewById`.
- **`minSdk = 26`:** la app funciona desde Android 8.0.
- **`zxing-android-embedded`:** única librería externa a Google/AndroidX; es la del escáner.
- **`constraintlayout`:** está declarada, pero ningún layout la usa.
- **Espresso y `androidx.junit`:** dependencias declaradas sin tests instrumentados.

## Recursos por defecto de Android Studio

El icono de la app (`ic_launcher` en drawable y mipmap) y `rules.keep` son los que crea Android Studio. No hace falta reproducirlos.

