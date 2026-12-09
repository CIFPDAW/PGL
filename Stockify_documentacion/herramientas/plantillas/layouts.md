# 3. Diseño de la Capa de Presentación

Todos los layouts usan Material 3, ViewBinding y textos de `strings.xml`. Los colores y tamaños de letra se toman del tema (`?attr/`), de modo que cambian solos en modo oscuro. El contenedor raíz de cada pantalla tiene el id `main`, porque `ajustarBarras()` le añade el hueco de las barras del sistema.

## 3.1. Layout de Inicio de Sesión (activity_login.xml)

Lo infla `LoginActivity`.

@@F activity_login.xml

@@IDS activity_login.xml

El contenedor raíz es un `ScrollView` con `fillViewport="true"`, que permite desplazarse si el teclado reduce el espacio. Dentro hay un `LinearLayout` vertical con `gravity="center"` y `padding` de 24dp, que centra el formulario.

Cada campo es un `TextInputLayout` con estilo `OutlinedBox` que envuelve un `TextInputEditText`. El primero muestra la etiqueta flotante y, con `errorEnabled="true"`, reserva sitio para el mensaje de error. El campo `etContrasena` usa `inputType="textPassword"` para ocultar el texto, `password_toggle` para añadir el icono del ojo y `saveEnabled="false"` para que la contraseña no se guarde en el estado de la vista.

`btnEntrar` ocupa todo el ancho y `btnIrRegistro` es un botón de texto, menos llamativo por ser secundario. Ambos miden al menos 48dp de alto, el tamaño táctil recomendado. El `ProgressBar` `pbCargando` empieza oculto con `visibility="gone"`.

## 3.2. Layout de Registro (activity_registro.xml)

Lo infla `RegistroActivity`.

@@F activity_registro.xml

@@IDS activity_registro.xml

Sigue el mismo esquema que el login, con cuatro campos: nombre, usuario, contraseña y repetir contraseña. El campo `etNombre` usa `textCapWords` para poner en mayúscula cada palabra, y `etUsuario` usa `textNoSuggestions` para desactivar las sugerencias del teclado.

Con `imeOptions` el teclado muestra «Siguiente» (`actionNext`) en todos los campos menos en el último, que muestra «Hecho» (`actionDone`). `btnVolver` regresa al login.

## 3.3. Layout de la Pantalla Principal (activity_main.xml)

Lo infla `MainActivity`.

@@F activity_main.xml

@@IDS activity_main.xml

La raíz es un `ScrollView`, porque el contenido no cabe en una pantalla. El `LinearLayout` interior solo tiene relleno vertical (`paddingVertical`), ya que cada bloque define su margen lateral de 16dp.

Debajo del saludo `tvSaludo` hay una tarjeta rellena con el valor del inventario (`tvValor`) y dos filas de dos tarjetas con las cifras. Para que midan lo mismo se usa `layout_width="0dp"` y `layout_weight="1"`. Los estilos `TarjetaResumen`, `ResumenCifra` y `ResumenEtiqueta` evitan repetir atributos.

A continuación está el menú: `btnEscanear` destaca con el estilo relleno y los otros seis botones usan `BotonMenu`, cada uno con su icono.

Al final se incluye la vista propia `GraficoCategoriasView`, que se escribe en el XML con su nombre completo de paquete, y el `RecyclerView` `rvUltimos`. Este tiene `nestedScrollingEnabled="false"` para desplazarse junto con el resto de la pantalla.

## 3.4. Layout del Perfil (activity_perfil.xml)

Lo infla `PerfilActivity`.

@@F activity_perfil.xml

@@IDS activity_perfil.xml

La raíz es un `LinearLayout` vertical con una `MaterialToolbar` arriba y un `ScrollView` que ocupa el resto mediante `layout_height="0dp"` y `layout_weight="1"`. Así la barra siempre queda visible.

El contenido se divide en tres `MaterialCardView`. La primera, «Mis datos», muestra el usuario en un `TextView` (no editable) y el nombre en un campo. La segunda, «Preferencias», contiene un `RadioGroup` para el tema, un `Spinner` para la moneda (con las opciones de `@array/opciones_moneda`) y un `MaterialSwitch` para los avisos. La tercera sirve para cambiar la contraseña.

`btnCerrarSesion` usa `?attr/colorError` en el texto y el borde para indicar que es una acción delicada.

## 3.5. Layout de Listas (activity_lista.xml)

Lo inflan `CategoriasActivity`, `ProveedoresActivity` y `PapeleraActivity`.

@@F activity_lista.xml

@@IDS activity_lista.xml

Un mismo layout sirve para tres pantallas; el título se asigna desde Kotlin. El `FrameLayout` permite superponer tres elementos: el `RecyclerView`, el mensaje de lista vacía `tvVacio` (centrado y oculto al inicio) y el botón flotante `fabAnadir`, colocado con `layout_gravity="bottom|end"`.

El `paddingBottom` de 88dp, junto a `clipToPadding="false"`, evita que el botón flotante tape la última fila.

## 3.6. Layout del Listado de Productos (activity_productos.xml)

Lo infla `ProductosActivity`.

@@F activity_productos.xml

@@IDS activity_productos.xml

Encima de la lista hay un buscador con icono de lupa (`startIconDrawable`) y botón para borrar el texto (`clear_text`). Debajo, dos `Spinner` con el mismo peso reparten el ancho: `spCategoria`, que se rellena desde Kotlin, y `spEstado`, que toma sus opciones de `@array/opciones_estado`. La zona inferior es igual a la de `activity_lista.xml`.

## 3.7. Layout de la Ficha de Producto (activity_producto_detalle.xml)

Lo infla `ProductoDetalleActivity`.

@@F activity_producto_detalle.xml

@@IDS activity_producto_detalle.xml

La foto es un `ShapeableImageView` de 220dp de alto con esquinas redondeadas (`ShapeAppearanceOverlay.Stockify.FotoProducto`) y `scaleType="centerCrop"`. La etiqueta `tvEstado` empieza oculta y solo aparece si el producto está bajo mínimos o agotado. Los datos se agrupan en una tarjeta.

Los cuatro botones muestran su importancia con el estilo: relleno para registrar movimiento, tonal para el historial, con borde para editar y de texto rojo para eliminar. Los textos de ejemplo `tools:text` solo se ven en el editor de Android Studio.

## 3.8. Layout del Formulario de Producto (activity_producto_form.xml)

Lo infla `ProductoFormActivity`.

@@F activity_producto_form.xml

@@IDS activity_producto_form.xml

Empieza con la foto, dos botones de igual ancho (galería y cámara), `btnQuitarFoto` y el indicador `pbFoto`, ocultos al inicio.

Cada campo limita lo que se puede escribir: `etSku` usa `textCapCharacters` y 30 caracteres; `etPrecio` solo admite números, punto y coma mediante `digits`; `etStock` y `etStockMinimo` usan `inputType="number"` y un máximo de 6 cifras. El campo del código de barras tiene un icono propio (`endIconMode="custom"`) que abre el escáner.

`tilStock` se oculta desde Kotlin al editar.

## 3.9. Layout del Registro de Movimientos (activity_movimiento_form.xml)

Lo infla `MovimientoFormActivity`.

@@F activity_movimiento_form.xml

@@IDS activity_movimiento_form.xml

Muestra el nombre y el stock actual del producto. El `RadioGroup` `rgTipo` permite elegir entrada, salida o ajuste, con `rbEntrada` marcado por defecto. `etCantidad` solo acepta números y su etiqueta se asigna desde Kotlin, porque cambia en los ajustes. `etMotivo` es opcional, con 80 caracteres como máximo.

## 3.10. Layout del Historial (activity_movimientos.xml)

Lo infla `MovimientosActivity`.

@@F activity_movimientos.xml

@@IDS activity_movimientos.xml

Es una lista de solo lectura: barra, `Spinner` `spTipo` para filtrar (con `@array/opciones_tipo`) y un `FrameLayout` con el `RecyclerView` y el mensaje de lista vacía. No tiene botón flotante, porque los movimientos se registran desde la ficha de cada producto.

## 3.11. Ítems de lista y diálogos

### 3.11.1. Fila genérica (item_lista.xml)

Lo infla `FilaAdapter`.

@@F item_lista.xml

@@IDS item_lista.xml

Es una tarjeta con `clickable` y `focusable`. El bloque de textos tiene `layout_weight="1"` y empuja el botón de eliminar, de 48dp, hacia la derecha.

### 3.11.2. Fila de producto (item_producto.xml)

Lo infla `ProductoAdapter`.

@@F item_producto.xml

@@IDS item_producto.xml

Tiene tres zonas: miniatura de 64dp, datos (con `layout_weight="1"`) y precio con estado. Los nombres largos se cortan con `ellipsize="end"`. La imagen tiene `contentDescription="@null"` por ser decorativa.

### 3.11.3. Fila de movimiento (item_movimiento.xml)

Lo infla `MovimientoAdapter`.

@@F item_movimiento.xml

@@IDS item_movimiento.xml

A la izquierda muestra producto, tipo, motivo y fecha; a la derecha, la diferencia en negrita y el cambio de stock. No es pulsable.

### 3.11.4. Diálogo de categoría (dialogo_categoria.xml)

Lo infla `CategoriasActivity` en `mostrarDialogo`.

@@F dialogo_categoria.xml

@@IDS dialogo_categoria.xml

Contiene solo el campo del nombre, con 40 caracteres como máximo. El título y los botones los añade `MaterialAlertDialogBuilder`.

### 3.11.5. Diálogo de proveedor (dialogo_proveedor.xml)

Lo infla `ProveedoresActivity` en `mostrarDialogo`.

@@F dialogo_proveedor.xml

@@IDS dialogo_proveedor.xml

Añade teléfono (`inputType="phone"`) y email (`textEmailAddress`), que muestran el teclado adecuado.

