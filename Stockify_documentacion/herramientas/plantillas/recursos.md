# 3.12. Recursos de Valores

## strings.xml

Contiene todos los textos en español. `%1$s` y `%1$d` son huecos que se rellenan desde Kotlin, y `plurals` distingue singular y plural.

@@F values/strings.xml

## arrays.xml

Opciones de los tres `Spinner` fijos. Su orden debe coincidir con el que usa el código Kotlin.

@@F values/arrays.xml

## colors.xml

Paleta en tonos verde azulado. `aviso_stock` y `movimiento_entrada` tienen otra versión para el modo oscuro.

@@F values/colors.xml

@@F values-night/colors.xml

## themes.xml

El tema hereda de `Theme.Material3.DayNight.NoActionBar`: cambia entre claro y oscuro y no trae barra superior, porque cada pantalla pone su `MaterialToolbar`. También define los estilos propios del panel principal.

@@F values/themes.xml

@@F values-night/themes.xml

## rutas_fotos.xml

Indica al `FileProvider` la única carpeta que puede compartir: la de la foto temporal de la cámara.

@@F xml/rutas_fotos.xml

## Drawables

Hay 15 iconos vectoriales propios del proyecto (`ic_anadir`, `ic_atras`, `ic_aviso`, `ic_buscar`, `ic_camara`, `ic_categoria`, `ic_editar`, `ic_eliminar`, `ic_escanear`, `ic_galeria`, `ic_historial`, `ic_movimiento`, `ic_persona`, `ic_producto` e `ic_proveedor`). Ejemplo, el icono de las notificaciones:

@@F drawable/ic_aviso.xml

## Recursos por defecto de Android Studio

No se reproducen: `ic_launcher_background.xml`, `ic_launcher_foreground.xml`, los iconos `mipmap` de la app y `rules.keep`. El proyecto no tiene carpetas de menús, audio, animaciones ni navegación.

