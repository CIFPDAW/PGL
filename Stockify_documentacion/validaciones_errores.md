# Verificaciones y control de errores

Alimenta los apartados 4 y 6. Los mensajes son los textos literales de `strings.xml`.

## Validaciones de formularios

| Pantalla | Comprobación | Mensaje | Ubicación |
|---|---|---|---|
| Login | Usuario o contraseña vacíos | Campo obligatorio | `LoginActivity.kt:79` |
| Login | Credenciales incorrectas | Usuario o contraseña incorrectos | `LoginActivity.kt:101` |
| Registro | Campos vacíos | Campo obligatorio | `RegistroActivity.kt:52` |
| Registro | Formato de usuario | De 3 a 20 letras o números, sin tildes ni espacios | `RegistroActivity.kt:60` |
| Registro | Contraseña débil | Mínimo 8 caracteres, con mayúscula, minúscula y número | `RegistroActivity.kt:68` |
| Registro | No coinciden | Las contraseñas no coinciden | `RegistroActivity.kt:76` |
| Registro | Usuario duplicado | Ese usuario ya existe | `RegistroActivity.kt:89` |
| Perfil | Nombre vacío | Campo obligatorio | `PerfilActivity.kt:89` |
| Perfil | Nueva contraseña débil | Mínimo 8 caracteres, con mayúscula, minúscula y número | `PerfilActivity.kt:130` |
| Perfil | Nueva igual a la actual | La nueva contraseña debe ser distinta de la actual | `PerfilActivity.kt:133` |
| Perfil | No coinciden | Las contraseñas no coinciden | `PerfilActivity.kt:140` |
| Perfil | Actual incorrecta | La contraseña actual no es correcta | `PerfilActivity.kt:158` |
| Categorías | Nombre vacío | Campo obligatorio | `CategoriasActivity.kt:105` |
| Categorías | Nombre repetido | Ya tienes una categoría con ese nombre | `CategoriasActivity.kt:116` |
| Proveedores | Nombre vacío | Campo obligatorio | `ProveedoresActivity.kt:135` |
| Proveedores | Teléfono | Teléfono no válido | `ProveedoresActivity.kt:139` |
| Proveedores | Email | Email no válido | `ProveedoresActivity.kt:143` |
| Proveedores | Nombre repetido | Ya tienes un proveedor con ese nombre | `ProveedoresActivity.kt:158` |
| Producto | Nombre, SKU o precio vacíos | Campo obligatorio | `ProductoFormActivity.kt:299` |
| Producto | Precio | Precio no válido. Ejemplo: 12,50 | `ProductoFormActivity.kt:312` |
| Producto | Stock o mínimo | Escribe un número entero, 0 o mayor | `ProductoFormActivity.kt:324` |
| Producto | SKU repetido | Ya tienes un producto con ese SKU, quizá en la papelera | `ProductoFormActivity.kt:347` |
| Producto | Código repetido | Ya tienes un producto con ese código, quizá en la papelera | `ProductoFormActivity.kt:414` |
| Movimiento | Cantidad vacía | Campo obligatorio | `MovimientoFormActivity.kt:107` |
| Movimiento | Cantidad 0 | Escribe un número entero mayor que 0 | `MovimientoFormActivity.kt:167` |
| Movimiento | Salida mayor que el stock | Solo quedan N unidades | `MovimientoFormActivity.kt:171` |
| Movimiento | Más de 999999 | El stock no puede pasar de 999999 | `MovimientoFormActivity.kt:173` |
| Movimiento | Ajuste igual al actual | Ya es el stock actual | `MovimientoFormActivity.kt:175` |

## Restricciones desde el XML

| Campo | Restricción | Ubicación |
|---|---|---|
| Precio | Solo números, punto y coma | `activity_producto_form.xml:194` |
| Stock inicial y mínimo | Numérico, 6 cifras | `activity_producto_form.xml:216` |
| Cantidad de movimiento | Numérico, 6 cifras | `activity_movimiento_form.xml:103` |
| Contraseñas | Ocultas y sin guardar en el estado | `activity_login.xml:71` |

## Confirmaciones

| Acción | Mensaje | Ubicación |
|---|---|---|
| Eliminar categoría | ¿Eliminar «…»? | `CategoriasActivity.kt:128` |
| Eliminar proveedor | ¿Eliminar «…»? | `ProveedoresActivity.kt:170` |
| Mover a la papelera | ¿Mover «…» a la papelera? Podrás restaurarlo. | `ProductoDetalleActivity.kt:71` |
| Restaurar | ¿Restaurar «…»? | `PapeleraActivity.kt:79` |
| Eliminar para siempre | ¿Eliminar «…» para siempre? No se puede deshacer. Su historial de movimientos se conserva. | `PapeleraActivity.kt:95` |
| Código no encontrado | Ningún producto tiene el código N. ¿Quieres crearlo? | `MainActivity.kt:98` |
| Código en la papelera | El producto con ese código está en la papelera. | `MainActivity.kt:89` |

## Excepciones y errores del sistema

| Situación | Tratamiento | Ubicación |
|---|---|---|
| Categoría en uso | `SQLiteConstraintException` y Toast | `CategoriaDao.kt:68` y `CategoriasActivity.kt:133` |
| Proveedor en uso | `SQLiteConstraintException` y Toast | `ProveedorDao.kt:88` y `ProveedoresActivity.kt:175` |
| Fallo al crear producto | Se deshace la transacción | `ProductoDao.kt:196` |
| Fallo al registrar movimiento | Se deshace y Toast «No se han podido guardar los cambios» | `MovimientoDao.kt:66` y `MovimientoFormActivity.kt:142` |
| Foto ilegible | `IOException` o `SecurityException`; Toast «No se ha podido cargar la foto» | `Fotos.kt:88` y `ProductoFormActivity.kt:243` |
| Memoria insuficiente | Se muestra el icono por defecto | `Fotos.kt:128` |
| Sin app de cámara | Toast «No hay ninguna aplicación de cámara» | `ProductoFormActivity.kt:226` |
| Permiso de cámara denegado (foto) | Toast | `ProductoFormActivity.kt:70` |
| Permiso de cámara denegado (escáner) | Toast | `Escaner.kt:34` |
| Permiso de avisos denegado | Toast (solo desde el perfil) | `PerfilActivity.kt:35` |
| Precio imposible de convertir | Devuelve nulo | `Dinero.kt:27` |

## Seguridad y coherencia

| Medida | Ubicación |
|---|---|
| Contraseñas con PBKDF2 y sal | `Contrasenas.kt:22` |
| Consultas con parámetros (sin inyección SQL) | `UsuarioDao.kt:28` |
| Comodines escapados en la búsqueda | `ProductoDao.kt:327` |
| Cada consulta filtra por usuario | `ProductoDao.kt:28` |
| Sesión no válida: vuelve al login | `Navegacion.kt:13` |
| Producto inexistente: se cierra la pantalla | `ProductoDetalleActivity.kt:89` |
| Pantalla cerrada durante un hilo | `LoginActivity.kt:92` |
| Botones bloqueados durante la carga | `LoginActivity.kt:109` |
| Stock releído dentro de la transacción | `MovimientoDao.kt:24` |
| Foto nueva borrada si se sale sin guardar | `ProductoFormActivity.kt:151` |

## Comprobación del código

**Fuente:** `app/src/main/java/dev/danoglez/stockify/util/Validaciones.kt` (líneas 1–35)
```kotlin
package dev.danoglez.stockify.util

object Validaciones {

    // Solo letras y números, sin tildes ni espacios (3-20)
    fun usuarioValido(texto: String): Boolean {
        return texto.matches(Regex("[A-Za-z0-9]{3,20}"))
    }

    // Mínimo 8 caracteres, con mayúscula, minúscula y número
    fun contrasenaValida(texto: String): Boolean {
        if (texto.length < 8) return false
        var mayuscula = false
        var minuscula = false
        var digito = false
        for (c in texto) {
            if (c.isUpperCase()) mayuscula = true
            if (c.isLowerCase()) minuscula = true
            if (c.isDigit()) digito = true
        }
        return mayuscula && minuscula && digito
    }

    // + opcional, luego dígitos y espacios; 6-20 caracteres y al menos 6 dígitos
    fun telefonoValido(texto: String): Boolean {
        if (texto.length !in 6..20) return false
        if (!texto.matches(Regex("""\+?[0-9 ]+"""))) return false
        return texto.count { it.isDigit() } >= 6
    }

    // Regex simple en JVM; no usamos Patterns de Android (no disponible en tests unitarios)
    fun emailValido(texto: String): Boolean {
        return texto.matches(Regex("""[^@\s]+@[^@\s]+\.[^@\s]+"""))
    }
}
```

**Fuente:** `app/src/main/java/dev/danoglez/stockify/util/Stock.kt` (líneas 34–58)
```kotlin
    // null = la operación es válida
    fun comprobar(tipo: TipoMovimiento, stockActual: Int, cantidad: Int): Error? {
        return when (tipo) {
            TipoMovimiento.ENTRADA -> {
                if (cantidad < 1) Error.CANTIDAD
                // Long evita que stock + cantidad desborde Int y pase el tope
                else if (stockActual.toLong() + cantidad.toLong() > MAXIMO) {
                    Error.MAXIMO_SUPERADO
                } else {
                    null
                }
            }
            TipoMovimiento.SALIDA -> {
                if (cantidad < 1) Error.CANTIDAD
                else if (cantidad > stockActual) Error.SIN_EXISTENCIAS
                else null
            }
            TipoMovimiento.AJUSTE -> {
                if (cantidad < 0) Error.CANTIDAD
                else if (cantidad > MAXIMO) Error.MAXIMO_SUPERADO
                else if (cantidad == stockActual) Error.AJUSTE_IGUAL
                else null
            }
        }
    }
```
