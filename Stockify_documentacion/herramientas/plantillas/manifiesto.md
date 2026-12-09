# 5. Configuración del Manifiesto

## Código completo

@@F AndroidManifest.xml

## 5.1. Permisos

@@R AndroidManifest.xml 4-9

- **`CAMERA`:** para las fotos y el escáner. Se pide al usarlo, no al abrir la app.
- **`POST_NOTIFICATIONS`:** necesario desde Android 13 para mostrar notificaciones.
- **`uses-feature` con `required="false"`:** la app se puede instalar en dispositivos sin cámara.
- ⚠️ El comentario sobre ZXing está desactualizado: quien pide el permiso es `Escaner.kt`. Ver `pendientes_y_dudas.md`.

## 5.2. Etiqueta application

@@R AndroidManifest.xml 11-18

- **`.StockifyApp`:** clase que se ejecuta al iniciar la app.
- **`allowBackup="false"`:** los datos no se incluyen en las copias de seguridad de Android.
- **`Theme.Stockify`:** tema general.

## 5.3. Actividad de inicio

@@R AndroidManifest.xml 20-29

- **`MAIN` y `LAUNCHER`:** `LoginActivity` es la pantalla de entrada.
- **`exported="true"`:** solo la tiene esta Activity, porque la abre el sistema. Las demás usan `false` y no se pueden abrir desde otras apps.
- **`adjustResize`:** la pantalla se encoge al salir el teclado. Se usa en todas las que tienen formulario.

## 5.4. Resto de Actividades

@@R AndroidManifest.xml 31-85

- **Total:** 13 Activities declaradas, todas alcanzables (ver `navegacion.md`).
- **`EscanerActivity`:** usa `fullSensor` para girar libremente y el tema propio de la librería.

## 5.5. Proveedor de archivos

@@R AndroidManifest.xml 87-95

- **`FileProvider`:** comparte con la cámara, de forma segura, el archivo donde debe guardar la foto.

