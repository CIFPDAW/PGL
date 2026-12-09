# Estructura del proyecto

## Arquitectura

El código se divide en tres paquetes: `ui` (pantallas, adaptadores y vistas), `datos` (base de datos, DAO y modelos) y `util` (reglas y herramientas compartidas). Las pantallas piden datos a los DAO y estos usan `DatabaseHelper`.

## Árbol de archivos

@@ARBOL

## Clases Kotlin

@@CLASES

## Layouts

@@LAYOUTS

`EscanerActivity` no tiene layout propio: usa el de la librería ZXing.

## Configuración de Gradle

@@F app/build.gradle.kts

@@F libs.versions.toml

- **`viewBinding = true`:** genera una clase por cada layout para acceder a las vistas sin `findViewById`.
- **`minSdk = 26`:** la app funciona desde Android 8.0.
- **`zxing-android-embedded`:** única librería externa a Google/AndroidX; es la del escáner.
- **`constraintlayout`:** está declarada, pero ningún layout la usa.
- **Espresso y `androidx.junit`:** dependencias declaradas sin tests instrumentados.

## Recursos por defecto de Android Studio

El icono de la app (`ic_launcher` en drawable y mipmap) y `rules.keep` son los que crea Android Studio. No hace falta reproducirlos.

