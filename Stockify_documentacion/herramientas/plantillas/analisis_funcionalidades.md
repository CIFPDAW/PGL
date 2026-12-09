# Funcionalidades

Alimenta el apartado 1. Los mensajes literales y sus líneas están en `validaciones_errores.md`.

## Objetivos técnicos principales (propuesta)

- **Autenticación segura:** registro e inicio de sesión con contraseñas protegidas con hash y sal, y sesión persistente.
- **Persistencia relacional:** base de datos SQLite con cinco tablas relacionadas, claves foráneas y transacciones.
- **Personalización:** perfil con datos y preferencias de tema, moneda y avisos.
- **Comunicación entre pantallas:** envío de datos mediante extras y recepción de resultados.
- **Multimedia:** fotos de galería y cámara, escáner de códigos de barras y gráfico dibujado con Canvas.
- **Robustez:** validación de los formularios y control de errores sin cierres inesperados.
- **Interfaz moderna:** Material 3 con modo claro y oscuro.

## Obligatorias

### F1. Registro (R3)
- **Qué hace:** crea una cuenta.
- **Pantalla:** Registro (`activity_registro.xml`).
- **Código:** `RegistroActivity.registrar`, `UsuarioDao.registrar`, `Contrasenas`, `Validaciones`.
- **Tablas:** `usuarios`.
- **Validaciones:** campos obligatorios, formato de usuario, contraseña segura, repetición y usuario duplicado.
- **Mensajes:** «Ese usuario ya existe», «Las contraseñas no coinciden», «Cuenta creada. Ya puedes entrar».

### F2. Inicio y cierre de sesión (R3)
- **Qué hace:** comprueba las credenciales y mantiene la sesión hasta que se cierra.
- **Pantalla:** Login (`activity_login.xml`); el cierre está en el Perfil.
- **Código:** `LoginActivity.entrar`, `UsuarioDao.comprobarLogin`, `Sesion`, `cerrarSesion`.
- **Tablas:** `usuarios`.
- **Validaciones:** campos obligatorios y credenciales.
- **Mensajes:** «Campo obligatorio», «Usuario o contraseña incorrectos».

### F3. Perfil: datos y preferencias (R4)
- **Qué hace:** cambia nombre, tema, moneda, avisos y contraseña.
- **Pantalla:** Mi perfil (`activity_perfil.xml`).
- **Código:** `PerfilActivity.guardarPerfil`, `PerfilActivity.cambiarContrasena`, `UsuarioDao.actualizarPerfil`, `Tema`.
- **Tablas:** `usuarios`.
- **Validaciones:** nombre obligatorio; contraseña actual correcta, nueva segura y distinta.
- **Mensajes:** «Cambios guardados», «Contraseña cambiada», «La contraseña actual no es correcta».
- **A tener en cuenta:** la moneda cambia el símbolo, pero no convierte los importes.

## Adicionales

### F4. Panel principal
- **Qué hace:** muestra valor del inventario, cifras, gráfico y los 3 últimos movimientos.
- **Pantalla:** `activity_main.xml`.
- **Código:** `MainActivity`, `ProductoDao.resumen`, `ProductoDao.unidadesPorCategoria`, `GraficoCategoriasView`.
- **Tablas:** `productos`, `categorias`, `movimientos`.
- **Mensajes:** «Añade productos para ver el gráfico», «Todavía no hay movimientos.».

### F5. Categorías
- **Qué hace:** crear, editar, listar y eliminar.
- **Pantalla:** `activity_lista.xml` y `dialogo_categoria.xml`.
- **Código:** `CategoriasActivity`, `CategoriaDao`, `FilaAdapter`.
- **Tablas:** `categorias` (y cuenta de `productos`).
- **Validaciones:** nombre obligatorio y no repetido; no se borra si está en uso.
- **Mensajes:** «Ya tienes una categoría con ese nombre», «No se puede eliminar: tiene productos asociados, quizá en la papelera».

### F6. Proveedores
- **Qué hace:** lo mismo, con teléfono y email, y acceso a sus productos.
- **Pantalla:** `activity_lista.xml` y `dialogo_proveedor.xml`.
- **Código:** `ProveedoresActivity`, `ProveedorDao`.
- **Tablas:** `proveedores`.
- **Validaciones:** nombre, teléfono y email.
- **Mensajes:** «Teléfono no válido», «Email no válido», «Ya tienes un proveedor con ese nombre».

### F7. Listado, búsqueda y filtros de productos
- **Qué hace:** busca por nombre, SKU o código y filtra por categoría y estado.
- **Pantalla:** `activity_productos.xml`.
- **Código:** `ProductosActivity.cargar`, `ProductoDao.listar`, `ProductoAdapter`.
- **Tablas:** `productos`, `categorias`, `proveedores`.
- **Mensajes:** «Ningún producto coincide con la búsqueda», «Este proveedor no tiene productos».

### F8. Crear y editar productos
- **Qué hace:** guarda los datos del producto y su foto.
- **Pantalla:** `activity_producto_form.xml`.
- **Código:** `ProductoFormActivity.guardar`, `ProductoDao.insertar`, `ProductoDao.actualizar`, `Dinero`.
- **Tablas:** `productos`, y `movimientos` si hay stock inicial.
- **Validaciones:** obligatorios, precio, cantidades, SKU y código únicos.
- **Mensajes:** «Precio no válido. Ejemplo: 12,50», «Producto guardado».

### F9. Fotos de producto (V2)
- **Qué hace:** elegir de la galería, hacer con la cámara o quitar.
- **Pantalla:** `activity_producto_form.xml`.
- **Código:** `ProductoFormActivity.procesarUriFoto`, `Fotos`.
- **Tablas:** `productos` (columna `foto`).
- **Mensajes:** «No se ha podido cargar la foto», «Necesitas conceder el permiso de cámara para hacer fotos».
- ⚠️ NO VERIFICADO: la corrección de fotos giradas no se ha probado con fotos reales de un móvil.

### F10. Escáner de códigos de barras (V2)
- **Qué hace:** desde el panel busca el producto; desde el formulario rellena el código.
- **Pantalla:** `EscanerActivity` (pantalla de la librería).
- **Código:** `Escaner`, `MainActivity.buscarCodigo`.
- **Tablas:** `productos`.
- **Mensajes:** «Ningún producto tiene el código N. ¿Quieres crearlo?», «El producto con ese código está en la papelera.».
- ⚠️ NO VERIFICADO en un teléfono físico.

### F11. Movimientos de stock e historial
- **Qué hace:** registra entradas, salidas y ajustes, y los consulta filtrados por tipo o producto.
- **Pantalla:** `activity_movimiento_form.xml` y `activity_movimientos.xml`.
- **Código:** `MovimientoFormActivity.guardar`, `MovimientoDao.registrar`, `Stock`, `MovimientosActivity`.
- **Tablas:** `movimientos` y `productos`.
- **Validaciones:** cantidad positiva, existencias suficientes, máximo y ajuste distinto.
- **Mensajes:** «Solo quedan N unidades», «Ya es el stock actual», «Movimiento registrado».

### F12. Avisos de stock bajo
- **Qué hace:** muestra una notificación cuando un movimiento deja el producto en el mínimo o agotado. Al pulsarla se abre la ficha.
- **Código:** `Avisos`, `Stock.aviso`.
- **Tablas:** usa `avisos` de `usuarios` y `stock_minimo` de `productos`.
- **Mensajes:** «Stock bajo: …», «Agotado: …», «No quedan unidades».

### F13. Papelera
- **Qué hace:** conserva los productos eliminados para restaurarlos o borrarlos para siempre.
- **Pantalla:** `activity_lista.xml`.
- **Código:** `PapeleraActivity`, `ProductoDao.restaurar`, `ProductoDao.eliminarDefinitivo`.
- **Tablas:** `productos` (columna `fecha_borrado`).
- **Mensajes:** «Producto restaurado», «Producto eliminado», «La papelera está vacía.».

