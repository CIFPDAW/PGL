# Verificaciones y control de errores

Alimenta los apartados 4 y 6. Los mensajes son los textos literales de `strings.xml`.

## Validaciones de formularios

| Pantalla | Comprobación | Mensaje | Ubicación |
|---|---|---|---|
| Login | Usuario o contraseña vacíos | Campo obligatorio | {{LoginActivity.kt|error_campo_obligatorio}} |
| Login | Credenciales incorrectas | Usuario o contraseña incorrectos | {{LoginActivity.kt|error_login}} |
| Registro | Campos vacíos | Campo obligatorio | {{RegistroActivity.kt|error_campo_obligatorio}} |
| Registro | Formato de usuario | De 3 a 20 letras o números, sin tildes ni espacios | {{RegistroActivity.kt|error_usuario_formato}} |
| Registro | Contraseña débil | Mínimo 8 caracteres, con mayúscula, minúscula y número | {{RegistroActivity.kt|error_contrasena_formato}} |
| Registro | No coinciden | Las contraseñas no coinciden | {{RegistroActivity.kt|error_contrasenas_distintas}} |
| Registro | Usuario duplicado | Ese usuario ya existe | {{RegistroActivity.kt|error_usuario_existe}} |
| Perfil | Nombre vacío | Campo obligatorio | {{PerfilActivity.kt|error_campo_obligatorio}} |
| Perfil | Nueva contraseña débil | Mínimo 8 caracteres, con mayúscula, minúscula y número | {{PerfilActivity.kt|error_contrasena_formato}} |
| Perfil | Nueva igual a la actual | La nueva contraseña debe ser distinta de la actual | {{PerfilActivity.kt|error_contrasena_igual}} |
| Perfil | No coinciden | Las contraseñas no coinciden | {{PerfilActivity.kt|error_contrasenas_distintas}} |
| Perfil | Actual incorrecta | La contraseña actual no es correcta | {{PerfilActivity.kt|error_contrasena_actual}} |
| Categorías | Nombre vacío | Campo obligatorio | {{CategoriasActivity.kt|error_campo_obligatorio}} |
| Categorías | Nombre repetido | Ya tienes una categoría con ese nombre | {{CategoriasActivity.kt|error_categoria_existe}} |
| Proveedores | Nombre vacío | Campo obligatorio | {{ProveedoresActivity.kt|error_campo_obligatorio}} |
| Proveedores | Teléfono | Teléfono no válido | {{ProveedoresActivity.kt|error_telefono}} |
| Proveedores | Email | Email no válido | {{ProveedoresActivity.kt|error_email}} |
| Proveedores | Nombre repetido | Ya tienes un proveedor con ese nombre | {{ProveedoresActivity.kt|error_proveedor_existe}} |
| Producto | Nombre, SKU o precio vacíos | Campo obligatorio | {{ProductoFormActivity.kt|error_campo_obligatorio}} |
| Producto | Precio | Precio no válido. Ejemplo: 12,50 | {{ProductoFormActivity.kt|error_precio}} |
| Producto | Stock o mínimo | Escribe un número entero, 0 o mayor | {{ProductoFormActivity.kt|error_cantidad}} |
| Producto | SKU repetido | Ya tienes un producto con ese SKU, quizá en la papelera | {{ProductoFormActivity.kt|error_sku_existe}} |
| Producto | Código repetido | Ya tienes un producto con ese código, quizá en la papelera | {{ProductoFormActivity.kt|error_codigo_existe}} |
| Movimiento | Cantidad vacía | Campo obligatorio | {{MovimientoFormActivity.kt|error_campo_obligatorio}} |
| Movimiento | Cantidad 0 | Escribe un número entero mayor que 0 | {{MovimientoFormActivity.kt|error_cantidad_positiva}} |
| Movimiento | Salida mayor que el stock | Solo quedan N unidades | {{MovimientoFormActivity.kt|error_sin_existencias}} |
| Movimiento | Más de 999999 | El stock no puede pasar de 999999 | {{MovimientoFormActivity.kt|error_stock_maximo}} |
| Movimiento | Ajuste igual al actual | Ya es el stock actual | {{MovimientoFormActivity.kt|error_ajuste_igual}} |

## Restricciones desde el XML

| Campo | Restricción | Ubicación |
|---|---|---|
| Precio | Solo números, punto y coma | {{activity_producto_form.xml|android:digits}} |
| Stock inicial y mínimo | Numérico, 6 cifras | {{activity_producto_form.xml|inputType="number"}} |
| Cantidad de movimiento | Numérico, 6 cifras | {{activity_movimiento_form.xml|inputType="number"}} |
| Contraseñas | Ocultas y sin guardar en el estado | {{activity_login.xml|android:saveEnabled}} |

## Confirmaciones

| Acción | Mensaje | Ubicación |
|---|---|---|
| Eliminar categoría | ¿Eliminar «…»? | {{CategoriasActivity.kt|confirmar_eliminar}} |
| Eliminar proveedor | ¿Eliminar «…»? | {{ProveedoresActivity.kt|confirmar_eliminar}} |
| Mover a la papelera | ¿Mover «…» a la papelera? Podrás restaurarlo. | {{ProductoDetalleActivity.kt|confirmar_papelera}} |
| Restaurar | ¿Restaurar «…»? | {{PapeleraActivity.kt|confirmar_restaurar}} |
| Eliminar para siempre | ¿Eliminar «…» para siempre? No se puede deshacer. Su historial de movimientos se conserva. | {{PapeleraActivity.kt|confirmar_eliminar_definitivo}} |
| Código no encontrado | Ningún producto tiene el código N. ¿Quieres crearlo? | {{MainActivity.kt|codigo_no_encontrado}} |
| Código en la papelera | El producto con ese código está en la papelera. | {{MainActivity.kt|codigo_en_papelera}} |

## Excepciones y errores del sistema

| Situación | Tratamiento | Ubicación |
|---|---|---|
| Categoría en uso | `SQLiteConstraintException` y Toast | {{CategoriaDao.kt|La FK de productos}} y {{CategoriasActivity.kt|error_categoria_en_uso}} |
| Proveedor en uso | `SQLiteConstraintException` y Toast | {{ProveedorDao.kt|La FK de productos}} y {{ProveedoresActivity.kt|error_proveedor_en_uso}} |
| Fallo al crear producto | Se deshace la transacción | {{ProductoDao.kt|catch (_: SQLiteConstraintException)}} |
| Fallo al registrar movimiento | Se deshace y Toast «No se han podido guardar los cambios» | {{MovimientoDao.kt|catch (_: SQLiteConstraintException)}} y {{MovimientoFormActivity.kt|error_guardar}} |
| Foto ilegible | `IOException` o `SecurityException`; Toast «No se ha podido cargar la foto» | {{Fotos.kt|catch (_: IOException)}} y {{ProductoFormActivity.kt|error_foto}} |
| Memoria insuficiente | Se muestra el icono por defecto | {{Fotos.kt|OutOfMemoryError}} |
| Sin app de cámara | Toast «No hay ninguna aplicación de cámara» | {{ProductoFormActivity.kt|ActivityNotFoundException) {}} |
| Permiso de cámara denegado (foto) | Toast | {{ProductoFormActivity.kt|error_permiso_camara}} |
| Permiso de cámara denegado (escáner) | Toast | {{Escaner.kt|error_permiso_escaner}} |
| Permiso de avisos denegado | Toast (solo desde el perfil) | {{PerfilActivity.kt|error_permiso_avisos}} |
| Precio imposible de convertir | Devuelve nulo | {{Dinero.kt|catch (_: ArithmeticException)}} |

## Seguridad y coherencia

| Medida | Ubicación |
|---|---|
| Contraseñas con PBKDF2 y sal | {{Contrasenas.kt|fun derivar}} |
| Consultas con parámetros (sin inyección SQL) | {{UsuarioDao.kt|Los "?"}} |
| Comodines escapados en la búsqueda | {{ProductoDao.kt|fun escaparLike}} |
| Cada consulta filtra por usuario | {{ProductoDao.kt|"p.usuario_id = ?"}} |
| Sesión no válida: vuelve al login | {{Navegacion.kt|if (usuario == null)}} |
| Producto inexistente: se cierra la pantalla | {{ProductoDetalleActivity.kt|if (producto == null)}} |
| Pantalla cerrada durante un hilo | {{LoginActivity.kt|isFinishing}} |
| Botones bloqueados durante la carga | {{LoginActivity.kt|binding.btnEntrar.isEnabled}} |
| Stock releído dentro de la transacción | {{MovimientoDao.kt|Releer dentro}} |
| Foto nueva borrada si se sale sin guardar | {{ProductoFormActivity.kt|isFinishing && !guardado}} |

## Comprobación del código

@@F Validaciones.kt

@@fn Stock.kt comprobar
