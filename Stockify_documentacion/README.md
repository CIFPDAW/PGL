# Material para la documentación de Stockify

| | |
|---|---|
| **Proyecto** | Stockify |
| **Asignatura** | Programación Multimedia y Dispositivos Móviles (PGL) |
| **Centro** | CIFP César Manrique |
| **Curso / Grupo** | 2.º DAM B |
| **Alumno** | Francisco Daniel Darias González |

## Resumen del proyecto

Stockify es una aplicación Android para llevar el inventario de un pequeño comercio. Cada usuario se registra, inicia sesión y gestiona sus propios productos, categorías y proveedores, sin ver los de otros usuarios.

Las existencias cambian mediante movimientos (entradas, salidas y ajustes) que quedan en un historial. El panel principal muestra el valor del inventario, los productos con poco stock y un gráfico de unidades por categoría. Los productos admiten foto y código de barras, que se puede escanear con la cámara, y la app avisa con una notificación cuando uno se está agotando.

El perfil permite cambiar el nombre, la contraseña y las preferencias de tema, moneda y avisos. Los productos eliminados pasan a una papelera desde la que se pueden restaurar.

## Tecnologías

| Tecnología | Detalle |
|---|---|
| Lenguaje | Kotlin |
| Interfaz | XML con Material 3 (1.14.0) y ViewBinding |
| Base de datos | SQLite con `SQLiteOpenHelper` |
| Versiones de Android | minSdk 26, targetSdk 37, compileSdk 37 |
| Compilación | Gradle 9.6.0 y plugin de Android 9.5.1 |
| Escáner | ZXing Android Embedded 4.3.0 |
| Tests | JUnit 4.13.2 |

## Estado de Git

- HEAD: `f4f3202070de47ab15e966e166c66a213b3abc8c`, rama `master`.
- ⚠️ La carpeta Stockify está **sin seguimiento**: ningún commit la contiene. Lo documentado es el **código actual del disco**.
- ⚠️ El repositorio empieza en `D:\Clases\PGL`, un nivel por encima del proyecto. Por eso esta carpeta, aunque está donde se pidió, queda dentro del repositorio: no hay que incluirla en un commit por accidente.

## Archivos y apartado que alimentan

| Archivo | Apartado del informe |
|---|---|
| `indice_propuesto.md` | Índice |
| `analisis_funcionalidades.md` | 1 |
| `requisitos_enunciado.md` | 1 (y comprobación del enunciado) |
| `estructura_proyecto.md` | 2 |
| `navegacion.md` | 2.1 y 2.2 |
| `layouts.md` | 3.1 a 3.11 |
| `recursos.md` | 3.12 |
| `base_datos.md` | 2.2 y 4.1 (esquema y diagrama) |
| `codigo/` | 4.1 a 4.18 |
| `validaciones_errores.md` | 4 y 6 |
| `manifiesto.md` | 5 |
| `capturas_necesarias.md` | 6 |
| `verificacion.md` | Comprobación de los fragmentos |
| `pendientes_y_dudas.md` | Lo que falta por aclarar |
| `fuentes/` | Copia literal del código |
| `herramientas/` | Scripts que generan y verifican; no van en el informe |

Los `.md` se generan desde `herramientas/plantillas`. Si se edita uno a mano, no hay que volver a ejecutar `herramientas/generar.mjs`, porque lo sobrescribiría.

