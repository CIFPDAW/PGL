# Pendientes y dudas

## Necesito de ti

1. **Nombre del archivo de vídeo**, para el apartado 6.
2. **Fecha de entrega y logotipo del centro**, si van en la portada.
3. **Las 32 capturas** de `capturas_necesarias.md`.
4. **¿El profesor exige todo el código?** El material incluye cada archivo completo y después los fragmentos, como pediste. El informe será muy largo. Si hay límite de páginas, propongo dejar completos layouts y Activities y pasar DAO, modelos y utilidades a un anexo o solo a fragmentos.

## Avisos sobre Git

- Stockify no está en ningún commit: si se pierde el disco, se pierde el proyecto. Conviene guardarlo cuando puedas.
- Esta carpeta de documentación está dentro del repositorio `D:\Clases\PGL`; no la incluyas en un commit por accidente.

## ⚠️ NO VERIFICADO

No se ha ejecutado nada para esta tarea, así que esto no se puede confirmar solo leyendo el código:

- Funcionamiento en un teléfono físico.
- Giro del teléfono con el escáner abierto.
- Fotos giradas de la cámara ({{Fotos.kt|fun rotarSegunExif}}).
- Los 33 tests: se han contado, no ejecutado.

## Limitaciones del código (por si preguntan)

No se ha corregido nada:

- **Moneda:** cambia el símbolo, pero no convierte el importe ({{Dinero.kt|fun conMoneda}}).
- **Diálogos de categoría y proveedor:** no conservan lo escrito al girar la pantalla, porque son diálogos normales ({{CategoriasActivity.kt|fun mostrarDialogo}}).
- **Notificación:** no se actualiza el número mientras el producto sigue bajo mínimos ({{Stock.kt|fun aviso(}}).
- **Perfil:** no se comprueba si `actualizarPerfil` ha fallado; siempre sale «Cambios guardados» ({{PerfilActivity.kt|dao.actualizarPerfil}}).
- **Escáner:** solo códigos de barras lineales, no QR ({{Escaner.kt|ONE_D_CODE_TYPES}}).
- **Usuarios:** no hay forma de borrar una cuenta ni de recuperar la contraseña.
- **Base de datos:** `onUpgrade` vacío; una versión 2 necesitaría migración.

## Detalles menores (decide si los cambias tú)

- El comentario de {{AndroidManifest.xml|La librería ZXing}} dice que ZXing pide el permiso, pero lo pide `Escaner.kt`. Si se copia en el informe, conviene no repetir esa explicación.
- El comentario «Primer RecyclerView del curso» de {{FilaAdapter.kt|Primer RecyclerView}} saldrá en el informe.
- El comentario de {{FilaAdapter.kt|Una fila genérica}} habla de categoría o proveedor, pero también la usa la papelera.
- La dependencia `constraintlayout` no se usa.
- El icono de la app es el de Android Studio.
- La constante `EXTRA_PRODUCTO_ID` está repetida en cuatro Activities con el mismo valor.
