# Capturas necesarias

Son **32 capturas** verticales, en el orden del apartado 6. Se colocan de dos en dos (la 1 con la 2, la 3 con la 4…) y debajo va un párrafo que empieza por «En esta vista, podemos ver…».

## Preparación

Usar una instalación limpia (o borrar los datos de la app) y el tema claro. Si Android pide permisos, **aceptarlos**.

| Dato | Valor |
|---|---|
| Nombre / Usuario / Contraseña | Daniel / `daniel` / `Stockify1` |
| Categorías | Bebidas, Alimentación |
| Proveedor | Distribuciones Sur, 922123456, `sur@ejemplo.com` |

| Producto | SKU | Código | Categoría | Proveedor | Precio | Stock inicial | Mínimo | Foto |
|---|---|---|---|---|---|---|---|---|
| Agua 1,5L | AGU-001 | 8412345678905 | Bebidas | Distribuciones Sur | 0,75 | 50 | 10 | Sí |
| Zumo de naranja | ZUM-001 | (vacío) | Bebidas | Distribuciones Sur | 1,80 | 20 | 5 | Sí |
| Arroz 1kg | ARR-001 | (vacío) | Alimentación | Distribuciones Sur | 1,50 | 4 | 10 | Sí |
| Galletas | GAL-001 | (vacío) | Alimentación | Sin proveedor | 2,10 | 0 | 5 | No |

Los datos de esta tabla se crean **cuando lo indica la lista**, no antes. Hay que seguir el orden, porque cada captura parte de la anterior.

## Lista

| ID | Pantalla (apartado) | Estado previo y datos | Acción exacta | Qué tiene que verse | Demuestra |
|---|---|---|---|---|---|
| `cap_01_login.png` | Login (6, 3.1) | App recién instalada | Abrir la app | Formulario vacío | R3 |
| `cap_02_login_vacio.png` | Login (6, 4.2) | Campos vacíos | Pulsar Entrar | «Campo obligatorio» en los dos campos | R3, errores |
| `cap_03_registro_errores.png` | Registro (6, 4.3) | Pulsar «¿No tienes cuenta? Regístrate» | Nombre vacío, usuario `da`, contraseña `abc`, repetir `abd`; pulsar Registrarse | «Campo obligatorio», «De 3 a 20 letras o números…», «Mínimo 8 caracteres…» y «Las contraseñas no coinciden» | R3, errores |
| `cap_04_registro_relleno.png` | Registro (6, 3.2) | Registro abierto | Rellenar con los datos de Daniel, sin pulsar aún | Formulario completo sin errores | R3 |
| `cap_05_registro_correcto.png` | Login (6, 4.2) | El anterior | Pulsar Registrarse y capturar enseguida | Usuario ya escrito y Toast «Cuenta creada. Ya puedes entrar» | R3, V1 |
| `cap_06_usuario_duplicado.png` | Registro (6, 4.3) | Cuenta creada | Volver a Registro, repetir los mismos datos y pulsar Registrarse | «Ese usuario ya existe» | R3, errores |
| `cap_07_login_incorrecto.png` | Login (6, 4.2) | Pulsar «Ya tengo cuenta» | Usuario `daniel`, contraseña `Mala1234`; pulsar Entrar | «Usuario o contraseña incorrectos» | R3, errores |
| `cap_08_panel_vacio.png` | Panel (6, 3.3) | Cuenta sin datos | Contraseña `Stockify1`; pulsar Entrar | «Hola, Daniel», cifras a 0 y menú | R3 |
| `cap_09_categoria_dialogo.png` | Categorías (6, 4.6) | Ya creada «Bebidas» | Pulsar +, escribir «bebidas» y Guardar | Diálogo con «Ya tienes una categoría con ese nombre» | Errores |
| `cap_10_categorias.png` | Categorías (6, 3.5) | Cancelar el diálogo y crear «Alimentación» | Ver la lista | Alimentación y Bebidas con «0 productos» | R1 |
| `cap_11_proveedor_error.png` | Proveedores (6, 4.7) | Sin proveedores | Pulsar +, nombre Distribuciones Sur, teléfono `123`, email `sur`; Guardar | «Teléfono no válido» y «Email no válido» | Errores |
| `cap_12_proveedores.png` | Proveedores (6, 3.5) | El anterior | Corregir con los datos de la tabla y Guardar | Proveedor con teléfono, email y «0 productos» | R1 |
| `cap_13_producto_errores.png` | Formulario de producto (6, 4.10) | Sin productos: Productos y + | Sin rellenar nada, pulsar Guardar y bajar hasta ver los campos | «Campo obligatorio» en Nombre, SKU y Precio (si no caben, lo que entre) | Errores |
| `cap_14_producto_form.png` | Formulario de producto (6, 3.8) | El mismo formulario | Rellenar Agua 1,5L con foto; volver arriba | Foto, botones Galería y Cámara y primeros campos | V2 |
| `cap_15_sku_repetido.png` | Formulario de producto (6, 4.10) | Agua ya guardada | +, nombre Prueba, SKU `AGU-001`, precio 1; Guardar | «Ya tienes un producto con ese SKU, quizá en la papelera» | Errores |
| `cap_16_productos.png` | Productos (6, 3.6) | Volver y crear los otros 3 productos | Ver la lista | 4 productos; Arroz «Stock bajo» y Galletas «Agotado» | V2, V3 |
| `cap_17_buscar.png` | Productos (6, 4.8) | Los 4 productos | Escribir `zum` | Solo Zumo de naranja | V3 |
| `cap_18_filtro.png` | Productos (6, 4.8) | Borrar la búsqueda | Elegir «Stock bajo» en el segundo desplegable | Solo Arroz 1kg | V3 |
| `cap_19_ficha.png` | Ficha (6, 3.7) | Quitar el filtro | Pulsar Agua 1,5L | Foto, precio, stock 50 y resto de datos | V1, V2 |
| `cap_20_movimiento_error.png` | Movimiento (6, 4.11) | Ficha de Agua | Registrar movimiento, Salida, cantidad `60`; Guardar | «Solo quedan 50 unidades» | Errores |
| `cap_21_movimiento.png` | Movimiento (6, 3.9) | El mismo formulario | Cambiar a `42`, motivo «Venta», sin guardar | Formulario relleno sin error (al tocar otro tipo y volver a Salida se borra el error) | V3 |
| `cap_22_notificacion.png` | Panel de notificaciones (6, 4.18) | El anterior | Pulsar Guardar y desplegar las notificaciones | «Stock bajo: Agua 1,5L» y «Quedan 8 unidades» | V3, preferencia de avisos |
| `cap_23_historial.png` | Historial (6, 3.10) | Cerrar el panel, ficha de Agua | Pulsar Ver historial | Salida −42 (50 → 8) y Entrada +50 «Stock inicial», con título Agua 1,5L | V1 |
| `cap_24_proveedor_productos.png` | Productos (6, 4.8) | Volver al panel | Proveedores, Distribuciones Sur, Ver productos | Título «Distribuciones Sur» y sus 3 productos | V1 |
| `cap_25_panel.png` | Panel (6, 3.3) | Volver al panel | Parte superior | Valor 48,00 €, 4 productos, 32 unidades, 2 con stock bajo y 1 agotado | R1, V3 |
| `cap_26_grafico.png` | Panel (6, 4.15) | El mismo panel | Bajar del todo | Gráfico: Bebidas 28, Alimentación 4; últimos movimientos | V2 |
| `cap_27_escaner.png` | Escáner (6, 4.14) | Panel | Pulsar Escanear código | Cámara y «Apunta al código de barras» | V2 |
| `cap_28_categoria_en_uso.png` | Categorías (6, 4.6) | Cerrar el escáner | Categorías, eliminar Bebidas y confirmar; capturar enseguida | Toast «No se puede eliminar: tiene productos asociados, quizá en la papelera» | Errores |
| `cap_29_papelera.png` | Papelera (6, 4.13) | Eliminar Galletas desde su ficha | Panel, Papelera | Galletas con su SKU, fecha y «Toca para restaurar» | V3 |
| `cap_30_perfil.png` | Perfil (6, 3.4) | Restaurar Galletas | Mi perfil | Mis datos y Preferencias: tema, moneda y avisos | R4 |
| `cap_31_perfil_oscuro.png` | Perfil (6, 4.5) | El anterior | Tema Oscuro, moneda Dólar; Guardar cambios | Perfil en oscuro (el Toast «Cambios guardados» puede verse o no) | R4 |
| `cap_32_panel_oscuro.png` | Panel (6, 4.5) | El anterior | Volver al panel | Panel oscuro y «48,00 $» (mismo importe, sin convertir) | R4 |

## Avisos

- En `cap_05` y `cap_28` el Toast dura pocos segundos: conviene tener lista la combinación de captura.
- Al terminar, dejar el tema en Sistema y la moneda en Euro para el vídeo.
- `cap_27` conviene hacerla en un teléfono real; en el emulador la cámara muestra una escena simulada.

