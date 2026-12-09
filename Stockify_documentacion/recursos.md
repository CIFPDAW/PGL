# 3.12. Recursos de Valores

## strings.xml

Contiene todos los textos en español. `%1$s` y `%1$d` son huecos que se rellenan desde Kotlin, y `plurals` distingue singular y plural.

**Fuente:** `app/src/main/res/values/strings.xml` (líneas 1–195)
```xml
<resources>
    <string name="app_name">Stockify</string>
    <string name="escaner_mensaje">Apunta al código de barras</string>

    <!-- Pantalla de inicio de sesión -->
    <string name="subtitulo_login">Inicia sesión para gestionar tu inventario</string>
    <string name="hint_usuario">Usuario</string>
    <string name="hint_contrasena">Contraseña</string>
    <string name="btn_entrar">Entrar</string>
    <string name="btn_ir_registro">¿No tienes cuenta? Regístrate</string>

    <!-- Pantalla de registro -->
    <string name="titulo_registro">Crear cuenta</string>
    <string name="subtitulo_registro">Regístrate para empezar con Stockify</string>
    <string name="hint_nombre">Nombre</string>
    <string name="hint_repetir_contrasena">Repetir contraseña</string>
    <string name="btn_registrar">Registrarse</string>
    <string name="btn_volver">Ya tengo cuenta</string>

    <!-- Pantalla principal -->
    <string name="saludo">Hola, %1$s</string>
    <string name="resumen_valor_inventario">Valor del inventario</string>
    <string name="resumen_productos">Productos</string>
    <string name="resumen_unidades">Unidades</string>
    <string name="resumen_stock_bajo">Stock bajo</string>
    <string name="resumen_agotados">Agotados</string>
    <string name="titulo_unidades_categoria">Unidades por categoría</string>
    <string name="grafico_vacio">Añade productos para ver el gráfico</string>
    <string name="grafico_dato">%1$s: %2$d unidades</string>
    <string name="titulo_ultimos_movimientos">Últimos movimientos</string>
    <string name="btn_escanear">Escanear código</string>
    <string name="cd_escanear">Escanear código de barras</string>
    <string name="btn_productos">Productos</string>
    <string name="btn_movimientos">Movimientos</string>
    <string name="btn_categorias">Categorías</string>
    <string name="btn_proveedores">Proveedores</string>
    <string name="btn_papelera">Papelera</string>
    <string name="btn_mi_perfil">Mi perfil</string>
    <string name="btn_cerrar_sesion">Cerrar sesión</string>
    <string name="error_permiso_escaner">Necesitas conceder el permiso de cámara para escanear</string>
    <string name="codigo_no_encontrado">Ningún producto tiene el código %1$s. ¿Quieres crearlo?</string>
    <string name="crear_producto">Crear producto</string>
    <string name="codigo_en_papelera">El producto con ese código está en la papelera.</string>
    <string name="ver_papelera">Ver papelera</string>

    <!-- Pantalla de perfil -->
    <string name="titulo_perfil">Mi perfil</string>
    <string name="cd_volver">Volver</string>
    <string name="titulo_mis_datos">Mis datos</string>
    <string name="perfil_username">Usuario: %1$s</string>
    <string name="titulo_preferencias">Preferencias</string>
    <string name="label_tema">Tema</string>
    <string name="tema_sistema">Sistema</string>
    <string name="tema_claro">Claro</string>
    <string name="tema_oscuro">Oscuro</string>
    <string name="label_moneda">Moneda</string>
    <string name="switch_avisos_stock">Avisarme cuando un producto tenga poco stock</string>
    <string name="btn_guardar">Guardar cambios</string>
    <string name="titulo_cambiar_contrasena">Cambiar contraseña</string>
    <string name="hint_contrasena_actual">Contraseña actual</string>
    <string name="hint_contrasena_nueva">Nueva contraseña</string>
    <string name="btn_cambiar_contrasena">Cambiar contraseña</string>
    <string name="perfil_guardado">Cambios guardados</string>
    <string name="contrasena_cambiada">Contraseña cambiada</string>

    <!-- Mensajes de validación y resultado -->
    <string name="error_campo_obligatorio">Campo obligatorio</string>
    <string name="error_usuario_formato">De 3 a 20 letras o números, sin tildes ni espacios</string>
    <string name="error_contrasena_formato">Mínimo 8 caracteres, con mayúscula, minúscula y número</string>
    <string name="error_contrasenas_distintas">Las contraseñas no coinciden</string>
    <string name="error_contrasena_actual">La contraseña actual no es correcta</string>
    <string name="error_contrasena_igual">La nueva contraseña debe ser distinta de la actual</string>
    <string name="error_usuario_existe">Ese usuario ya existe</string>
    <string name="error_login">Usuario o contraseña incorrectos</string>
    <string name="registro_correcto">Cuenta creada. Ya puedes entrar</string>

    <!-- Categorías y proveedores -->
    <string name="titulo_categorias">Categorías</string>
    <string name="titulo_proveedores">Proveedores</string>
    <string name="categorias_vacio">Todavía no tienes categorías. Pulsa + para crear la primera.</string>
    <string name="proveedores_vacio">Todavía no tienes proveedores. Pulsa + para crear el primero.</string>
    <string name="cd_anadir">Añadir</string>
    <string name="nueva_categoria">Nueva categoría</string>
    <string name="editar_categoria">Editar categoría</string>
    <string name="nuevo_proveedor">Nuevo proveedor</string>
    <string name="editar_proveedor">Editar proveedor</string>
    <string name="hint_telefono">Teléfono (opcional)</string>
    <string name="hint_email">Email (opcional)</string>
    <string name="guardar">Guardar</string>
    <string name="cancelar">Cancelar</string>
    <string name="eliminar">Eliminar</string>
    <string name="confirmar_eliminar">¿Eliminar «%1$s»?</string>
    <string name="error_categoria_existe">Ya tienes una categoría con ese nombre</string>
    <string name="error_proveedor_existe">Ya tienes un proveedor con ese nombre</string>
    <string name="error_telefono">Teléfono no válido</string>
    <string name="error_email">Email no válido</string>
    <string name="error_categoria_en_uso">No se puede eliminar: tiene productos asociados, quizá en la papelera</string>
    <string name="error_proveedor_en_uso">No se puede eliminar: tiene productos asociados, quizá en la papelera</string>
    <string name="error_guardar">No se han podido guardar los cambios</string>

    <plurals name="numero_productos">
        <item quantity="one">%d producto</item>
        <item quantity="other">%d productos</item>
    </plurals>

    <!-- Productos -->
    <string name="titulo_productos">Productos</string>
    <string name="titulo_producto">Producto</string>
    <string name="productos_vacio">Todavía no tienes productos. Pulsa + para crear el primero.</string>
    <string name="productos_sin_resultados">Ningún producto coincide con la búsqueda</string>
    <string name="productos_proveedor_vacio">Este proveedor no tiene productos</string>
    <string name="hint_buscar_productos">Buscar por nombre, SKU o código</string>
    <string name="todas_categorias">Todas las categorías</string>
    <string name="sin_categoria">Sin categoría</string>
    <string name="sin_proveedor">Sin proveedor</string>
    <string name="nuevo_producto">Nuevo producto</string>
    <string name="editar_producto">Editar producto</string>
    <string name="producto_sku">SKU: %1$s</string>
    <string name="producto_stock">Stock: %1$d</string>
    <string name="producto_stock_minimo">Stock mínimo: %1$d</string>
    <string name="producto_codigo">Código de barras: %1$s</string>
    <string name="producto_categoria">Categoría: %1$s</string>
    <string name="producto_proveedor">Proveedor: %1$s</string>
    <string name="sin_codigo">sin código</string>
    <string name="estado_agotado">Agotado</string>
    <string name="estado_bajo">Stock bajo</string>
    <string name="editar">Editar</string>
    <string name="ver_productos">Ver productos</string>
    <string name="cd_foto_producto">Foto del producto</string>
    <string name="btn_galeria">Galería</string>
    <string name="btn_camara">Cámara</string>
    <string name="btn_quitar_foto">Quitar foto</string>
    <string name="hint_sku">SKU</string>
    <string name="hint_codigo_barras">Código de barras (opcional)</string>
    <string name="label_categoria">Categoría</string>
    <string name="label_proveedor">Proveedor</string>
    <string name="hint_precio">Precio</string>
    <string name="stock_inicial">Stock inicial</string>
    <string name="hint_stock_minimo">Stock mínimo</string>
    <string name="producto_guardado">Producto guardado</string>
    <string name="error_sku_existe">Ya tienes un producto con ese SKU, quizá en la papelera</string>
    <string name="error_codigo_existe">Ya tienes un producto con ese código, quizá en la papelera</string>
    <string name="error_precio">Precio no válido. Ejemplo: 12,50</string>
    <string name="error_cantidad">Escribe un número entero, 0 o mayor</string>
    <string name="error_foto">No se ha podido cargar la foto</string>
    <string name="error_permiso_camara">Necesitas conceder el permiso de cámara para hacer fotos</string>
    <string name="error_sin_camara">No hay ninguna aplicación de cámara</string>

    <!-- Movimientos de stock -->
    <string name="titulo_movimientos">Movimientos</string>
    <string name="titulo_registrar_movimiento">Registrar movimiento</string>
    <string name="btn_registrar_movimiento">Registrar movimiento</string>
    <string name="btn_ver_historial">Ver historial</string>
    <string name="label_tipo_movimiento">Tipo de movimiento</string>
    <string name="tipo_entrada">Entrada</string>
    <string name="tipo_salida">Salida</string>
    <string name="tipo_ajuste">Ajuste</string>
    <string name="tipo_entrada_opcion">Entrada (llega mercancía)</string>
    <string name="tipo_salida_opcion">Salida (se vende o se retira)</string>
    <string name="tipo_ajuste_opcion">Ajuste (corregir tras un recuento)</string>
    <string name="hint_cantidad">Cantidad</string>
    <string name="hint_stock_real">Stock real contado</string>
    <string name="hint_motivo">Motivo (opcional)</string>
    <string name="error_cantidad_positiva">Escribe un número entero mayor que 0</string>
    <string name="error_sin_existencias">Solo quedan %1$d unidades</string>
    <string name="error_stock_maximo">El stock no puede pasar de %1$d</string>
    <string name="error_ajuste_igual">Ya es el stock actual</string>
    <string name="movimiento_guardado">Movimiento registrado</string>
    <string name="movimientos_vacio">Todavía no hay movimientos.</string>
    <string name="movimientos_sin_resultados">No hay movimientos de ese tipo</string>
    <string name="cambio_stock">%1$d → %2$d</string>

    <!-- Papelera de productos -->
    <string name="titulo_papelera">Papelera</string>
    <string name="papelera_vacio">La papelera está vacía.</string>
    <string name="papelera_detalle">SKU: %1$s\nEliminado el %2$s\nToca para restaurar</string>
    <string name="confirmar_papelera">¿Mover «%1$s» a la papelera? Podrás restaurarlo.</string>
    <string name="confirmar_restaurar">¿Restaurar «%1$s»?</string>
    <string name="confirmar_eliminar_definitivo">¿Eliminar «%1$s» para siempre? No se puede deshacer. Su historial de movimientos se conserva.</string>
    <string name="restaurar">Restaurar</string>
    <string name="producto_en_papelera">Producto movido a la papelera</string>
    <string name="producto_restaurado">Producto restaurado</string>
    <string name="producto_eliminado">Producto eliminado</string>

    <!-- Avisos de stock bajo / agotado -->
    <string name="canal_stock">Avisos de stock</string>
    <string name="aviso_titulo_bajo">Stock bajo: %1$s</string>
    <string name="aviso_titulo_agotado">Agotado: %1$s</string>
    <plurals name="aviso_texto_bajo">
        <item quantity="one">Queda %d unidad</item>
        <item quantity="other">Quedan %d unidades</item>
    </plurals>
    <string name="aviso_texto_agotado">No quedan unidades</string>
    <string name="error_permiso_avisos">Para recibir avisos, activa las notificaciones de Stockify en los ajustes del teléfono</string>
</resources>
```

## arrays.xml

Opciones de los tres `Spinner` fijos. Su orden debe coincidir con el que usa el código Kotlin.

**Fuente:** `app/src/main/res/values/arrays.xml` (líneas 1–24)
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Opciones de moneda para el selector del perfil -->
    <string-array name="opciones_moneda">
        <item>Euro (€)</item>
        <item>Dólar ($)</item>
        <item>Libra (£)</item>
    </string-array>

    <!-- Opciones de filtro por estado de stock en productos -->
    <string-array name="opciones_estado">
        <item>Todo el stock</item>
        <item>Stock bajo</item>
        <item>Agotados</item>
    </string-array>

    <!-- Opciones de filtro por tipo en el historial de movimientos -->
    <string-array name="opciones_tipo">
        <item>Todos los movimientos</item>
        <item>Entradas</item>
        <item>Salidas</item>
        <item>Ajustes</item>
    </string-array>
</resources>
```

## colors.xml

Paleta en tonos verde azulado. `aviso_stock` y `movimiento_entrada` tienen otra versión para el modo oscuro.

**Fuente:** `app/src/main/res/values/colors.xml` (líneas 1–29)
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Paleta Material 3 en tonos verde azulado con contraste AA -->
    <color name="verde_primario_claro">#006A60</color>
    <color name="sobre_primario_claro">#FFFFFF</color>
    <color name="contenedor_primario_claro">#9CF2E4</color>
    <color name="sobre_contenedor_primario_claro">#00201C</color>

    <color name="verde_secundario_claro">#4A635E</color>
    <color name="sobre_secundario_claro">#FFFFFF</color>
    <color name="contenedor_secundario_claro">#CCE8E2</color>
    <color name="sobre_contenedor_secundario_claro">#05201C</color>

    <color name="verde_primario_oscuro">#53DBC9</color>
    <color name="sobre_primario_oscuro">#003731</color>
    <color name="contenedor_primario_oscuro">#005048</color>
    <color name="sobre_contenedor_primario_oscuro">#74F8E5</color>

    <color name="verde_secundario_oscuro">#B1CCC6</color>
    <color name="sobre_secundario_oscuro">#1C3530</color>
    <color name="contenedor_secundario_oscuro">#334B47</color>
    <color name="sobre_contenedor_secundario_oscuro">#CCE8E2</color>

    <!-- Color de aviso para stock bajo en modo claro con contraste AA -->
    <color name="aviso_stock">#A64B00</color>

    <!-- Color para entradas de stock en modo claro con contraste AA -->
    <color name="movimiento_entrada">#146C2E</color>
</resources>
```

**Fuente:** `app/src/main/res/values-night/colors.xml` (líneas 1–8)
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Color de aviso para stock bajo en modo oscuro con contraste AA -->
    <color name="aviso_stock">#FFB74D</color>

    <!-- Color para entradas de stock en modo oscuro con contraste AA -->
    <color name="movimiento_entrada">#81C784</color>
</resources>
```

## themes.xml

El tema hereda de `Theme.Material3.DayNight.NoActionBar`: cambia entre claro y oscuro y no trae barra superior, porque cada pantalla pone su `MaterialToolbar`. También define los estilos propios del panel principal.

**Fuente:** `app/src/main/res/values/themes.xml` (líneas 1–48)
```xml
<resources xmlns:tools="http://schemas.android.com/tools">
    <!-- Tema base claro de Stockify -->
    <style name="Base.Theme.Stockify" parent="Theme.Material3.DayNight.NoActionBar">
        <item name="colorPrimary">@color/verde_primario_claro</item>
        <item name="colorOnPrimary">@color/sobre_primario_claro</item>
        <item name="colorPrimaryContainer">@color/contenedor_primario_claro</item>
        <item name="colorOnPrimaryContainer">@color/sobre_contenedor_primario_claro</item>
        <item name="colorSecondary">@color/verde_secundario_claro</item>
        <item name="colorOnSecondary">@color/sobre_secundario_claro</item>
        <item name="colorSecondaryContainer">@color/contenedor_secundario_claro</item>
        <item name="colorOnSecondaryContainer">@color/sobre_contenedor_secundario_claro</item>
    </style>

    <style name="Theme.Stockify" parent="Base.Theme.Stockify" />

    <!-- Esquinas redondeadas para las miniaturas y fotos de producto -->
    <style name="ShapeAppearanceOverlay.Stockify.FotoProducto" parent="">
        <item name="cornerFamily">rounded</item>
        <item name="cornerSize">12dp</item>
    </style>

    <!-- Estilos compartidos del panel principal para evitar repetir atributos -->
    <style name="Widget.Stockify.TarjetaResumen" parent="Widget.Material3.CardView.Outlined">
        <item name="android:focusable">true</item>
    </style>

    <style name="Widget.Stockify.ResumenCifra" parent="Widget.AppCompat.TextView">
        <item name="android:textAppearance">?attr/textAppearanceTitleLarge</item>
        <item name="android:textColor">?attr/colorOnSurface</item>
    </style>

    <style name="Widget.Stockify.ResumenEtiqueta" parent="Widget.AppCompat.TextView">
        <item name="android:layout_marginTop">4dp</item>
        <item name="android:textAppearance">?attr/textAppearanceBodyMedium</item>
        <item name="android:textColor">?attr/colorOnSurfaceVariant</item>
    </style>

    <style name="Widget.Stockify.BotonMenu" parent="Widget.Material3.Button.TonalButton">
        <item name="android:minHeight">48dp</item>
    </style>

    <style name="Widget.Stockify.TituloSeccion" parent="Widget.AppCompat.TextView">
        <item name="android:layout_marginHorizontal">16dp</item>
        <item name="android:layout_marginTop">24dp</item>
        <item name="android:textAppearance">?attr/textAppearanceTitleMedium</item>
        <item name="android:textColor">?attr/colorOnSurface</item>
    </style>
</resources>
```

**Fuente:** `app/src/main/res/values-night/themes.xml` (líneas 1–13)
```xml
<resources xmlns:tools="http://schemas.android.com/tools">
    <!-- Tema base oscuro de Stockify -->
    <style name="Base.Theme.Stockify" parent="Theme.Material3.DayNight.NoActionBar">
        <item name="colorPrimary">@color/verde_primario_oscuro</item>
        <item name="colorOnPrimary">@color/sobre_primario_oscuro</item>
        <item name="colorPrimaryContainer">@color/contenedor_primario_oscuro</item>
        <item name="colorOnPrimaryContainer">@color/sobre_contenedor_primario_oscuro</item>
        <item name="colorSecondary">@color/verde_secundario_oscuro</item>
        <item name="colorOnSecondary">@color/sobre_secundario_oscuro</item>
        <item name="colorSecondaryContainer">@color/contenedor_secundario_oscuro</item>
        <item name="colorOnSecondaryContainer">@color/sobre_contenedor_secundario_oscuro</item>
    </style>
</resources>
```

## rutas_fotos.xml

Indica al `FileProvider` la única carpeta que puede compartir: la de la foto temporal de la cámara.

**Fuente:** `app/src/main/res/xml/rutas_fotos.xml` (líneas 1–7)
```xml
<?xml version="1.0" encoding="utf-8"?>
<paths>
    <!-- Carpeta temporal en caché para guardar las fotos hechas con la cámara -->
    <cache-path
        name="camara"
        path="camara/" />
</paths>
```

## Drawables

Hay 15 iconos vectoriales propios del proyecto (`ic_anadir`, `ic_atras`, `ic_aviso`, `ic_buscar`, `ic_camara`, `ic_categoria`, `ic_editar`, `ic_eliminar`, `ic_escanear`, `ic_galeria`, `ic_historial`, `ic_movimiento`, `ic_persona`, `ic_producto` e `ic_proveedor`). Ejemplo, el icono de las notificaciones:

**Fuente:** `app/src/main/res/drawable/ic_aviso.xml` (líneas 1–11)
```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- Sin tint de tema: el sistema pinta el icono fuera del tema de la app -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M12,22c1.1,0 2,-0.9 2,-2h-4c0,1.1 0.89,2 2,2zM18,16v-5c0,-3.07 -1.64,-5.64 -4.5,-6.32V4c0,-0.83 -0.67,-1.5 -1.5,-1.5s-1.5,0.67 -1.5,1.5v0.68C7.63,5.36 6,7.92 6,11v5l-2,2v1h16v-1l-2,-2z" />
</vector>
```

## Recursos por defecto de Android Studio

No se reproducen: `ic_launcher_background.xml`, `ic_launcher_foreground.xml`, los iconos `mipmap` de la app y `rules.keep`. El proyecto no tiene carpetas de menús, audio, animaciones ni navegación.

