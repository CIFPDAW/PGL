# 3. Diseño de la Capa de Presentación

Todos los layouts usan Material 3, ViewBinding y textos de `strings.xml`. Los colores y tamaños de letra se toman del tema (`?attr/`), de modo que cambian solos en modo oscuro. El contenedor raíz de cada pantalla tiene el id `main`, porque `ajustarBarras()` le añade el hueco de las barras del sistema.

## 3.1. Layout de Inicio de Sesión (activity_login.xml)

Lo infla `LoginActivity`.

**Fuente:** `app/src/main/res/layout/activity_login.xml` (líneas 1–100)
```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fillViewport="true"
    tools:context=".ui.LoginActivity">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center"
        android:orientation="vertical"
        android:padding="24dp">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:gravity="center"
            android:text="@string/app_name"
            android:textAppearance="?attr/textAppearanceHeadlineLarge"
            android:textColor="?attr/colorPrimary" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:gravity="center"
            android:text="@string/subtitulo_login"
            android:textAppearance="?attr/textAppearanceBodyMedium"
            android:textColor="?attr/colorOnSurfaceVariant" />

        <com.google.android.material.textfield.TextInputLayout
            android:id="@+id/tilUsuario"
            style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="32dp"
            android:hint="@string/hint_usuario"
            app:errorEnabled="true">

            <com.google.android.material.textfield.TextInputEditText
                android:id="@+id/etUsuario"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:imeOptions="actionNext"
                android:inputType="text|textNoSuggestions"
                android:maxLines="1" />
        </com.google.android.material.textfield.TextInputLayout>

        <com.google.android.material.textfield.TextInputLayout
            android:id="@+id/tilContrasena"
            style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:hint="@string/hint_contrasena"
            app:endIconMode="password_toggle"
            app:errorEnabled="true">

            <!-- saveEnabled=false evita guardar la contraseña en el estado de la vista -->
            <com.google.android.material.textfield.TextInputEditText
                android:id="@+id/etContrasena"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:imeOptions="actionDone"
                android:inputType="textPassword"
                android:maxLines="1"
                android:saveEnabled="false" />
        </com.google.android.material.textfield.TextInputLayout>

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btnEntrar"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:minHeight="48dp"
            android:text="@string/btn_entrar" />

        <ProgressBar
            android:id="@+id/pbCargando"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:visibility="gone" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btnIrRegistro"
            style="@style/Widget.Material3.Button.TextButton"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:minHeight="48dp"
            android:text="@string/btn_ir_registro" />

    </LinearLayout>

</ScrollView>
```

| ID | Tipo |
|---|---|
| `main` | `ScrollView` |
| `tilUsuario` | `TextInputLayout` |
| `etUsuario` | `TextInputEditText` |
| `tilContrasena` | `TextInputLayout` |
| `etContrasena` | `TextInputEditText` |
| `btnEntrar` | `MaterialButton` |
| `pbCargando` | `ProgressBar` |
| `btnIrRegistro` | `MaterialButton` |

El contenedor raíz es un `ScrollView` con `fillViewport="true"`, que permite desplazarse si el teclado reduce el espacio. Dentro hay un `LinearLayout` vertical con `gravity="center"` y `padding` de 24dp, que centra el formulario.

Cada campo es un `TextInputLayout` con estilo `OutlinedBox` que envuelve un `TextInputEditText`. El primero muestra la etiqueta flotante y, con `errorEnabled="true"`, reserva sitio para el mensaje de error. El campo `etContrasena` usa `inputType="textPassword"` para ocultar el texto, `password_toggle` para añadir el icono del ojo y `saveEnabled="false"` para que la contraseña no se guarde en el estado de la vista.

`btnEntrar` ocupa todo el ancho y `btnIrRegistro` es un botón de texto, menos llamativo por ser secundario. Ambos miden al menos 48dp de alto, el tamaño táctil recomendado. El `ProgressBar` `pbCargando` empieza oculto con `visibility="gone"`.

## 3.2. Layout de Registro (activity_registro.xml)

Lo infla `RegistroActivity`.

**Fuente:** `app/src/main/res/layout/activity_registro.xml` (líneas 1–139)
```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fillViewport="true"
    tools:context=".ui.RegistroActivity">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center"
        android:orientation="vertical"
        android:padding="24dp">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:gravity="center"
            android:text="@string/titulo_registro"
            android:textAppearance="?attr/textAppearanceHeadlineLarge"
            android:textColor="?attr/colorPrimary" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:gravity="center"
            android:text="@string/subtitulo_registro"
            android:textAppearance="?attr/textAppearanceBodyMedium"
            android:textColor="?attr/colorOnSurfaceVariant" />

        <com.google.android.material.textfield.TextInputLayout
            android:id="@+id/tilNombre"
            style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="24dp"
            android:hint="@string/hint_nombre"
            app:errorEnabled="true">

            <com.google.android.material.textfield.TextInputEditText
                android:id="@+id/etNombre"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:imeOptions="actionNext"
                android:inputType="textPersonName|textCapWords"
                android:maxLines="1" />
        </com.google.android.material.textfield.TextInputLayout>

        <com.google.android.material.textfield.TextInputLayout
            android:id="@+id/tilUsuario"
            style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:hint="@string/hint_usuario"
            app:errorEnabled="true">

            <com.google.android.material.textfield.TextInputEditText
                android:id="@+id/etUsuario"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:imeOptions="actionNext"
                android:inputType="text|textNoSuggestions"
                android:maxLines="1" />
        </com.google.android.material.textfield.TextInputLayout>

        <com.google.android.material.textfield.TextInputLayout
            android:id="@+id/tilContrasena"
            style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:hint="@string/hint_contrasena"
            app:endIconMode="password_toggle"
            app:errorEnabled="true">

            <!-- saveEnabled=false evita guardar la contraseña en el estado de la vista -->
            <com.google.android.material.textfield.TextInputEditText
                android:id="@+id/etContrasena"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:imeOptions="actionNext"
                android:inputType="textPassword"
                android:maxLines="1"
                android:saveEnabled="false" />
        </com.google.android.material.textfield.TextInputLayout>

        <com.google.android.material.textfield.TextInputLayout
            android:id="@+id/tilRepetir"
            style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:hint="@string/hint_repetir_contrasena"
            app:endIconMode="password_toggle"
            app:errorEnabled="true">

            <!-- saveEnabled=false evita guardar la contraseña en el estado de la vista -->
            <com.google.android.material.textfield.TextInputEditText
                android:id="@+id/etRepetir"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:imeOptions="actionDone"
                android:inputType="textPassword"
                android:maxLines="1"
                android:saveEnabled="false" />
        </com.google.android.material.textfield.TextInputLayout>

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btnRegistrar"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:minHeight="48dp"
            android:text="@string/btn_registrar" />

        <ProgressBar
            android:id="@+id/pbCargando"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:visibility="gone" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btnVolver"
            style="@style/Widget.Material3.Button.TextButton"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:minHeight="48dp"
            android:text="@string/btn_volver" />

    </LinearLayout>

</ScrollView>
```

| ID | Tipo |
|---|---|
| `main` | `ScrollView` |
| `tilNombre` | `TextInputLayout` |
| `etNombre` | `TextInputEditText` |
| `tilUsuario` | `TextInputLayout` |
| `etUsuario` | `TextInputEditText` |
| `tilContrasena` | `TextInputLayout` |
| `etContrasena` | `TextInputEditText` |
| `tilRepetir` | `TextInputLayout` |
| `etRepetir` | `TextInputEditText` |
| `btnRegistrar` | `MaterialButton` |
| `pbCargando` | `ProgressBar` |
| `btnVolver` | `MaterialButton` |

Sigue el mismo esquema que el login, con cuatro campos: nombre, usuario, contraseña y repetir contraseña. El campo `etNombre` usa `textCapWords` para poner en mayúscula cada palabra, y `etUsuario` usa `textNoSuggestions` para desactivar las sugerencias del teclado.

Con `imeOptions` el teclado muestra «Siguiente» (`actionNext`) en todos los campos menos en el último, que muestra «Hecho» (`actionDone`). `btnVolver` regresa al login.

## 3.3. Layout de la Pantalla Principal (activity_main.xml)

Lo infla `MainActivity`.

**Fuente:** `app/src/main/res/layout/activity_main.xml` (líneas 1–342)
```xml
<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:fillViewport="true"
    tools:context=".ui.MainActivity">

    <!-- Contenedor sin relleno lateral porque las filas de rvUltimos ya traen 16dp de margen -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:paddingVertical="24dp">

        <TextView
            android:id="@+id/tvSaludo"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:textAppearance="?attr/textAppearanceHeadlineMedium"
            android:textColor="?attr/colorOnSurface"
            tools:text="Hola, Ana" />

        <!-- Tarjeta destacada con el valor total del inventario; focusable para lectura agrupada -->
        <com.google.android.material.card.MaterialCardView
            style="@style/Widget.Material3.CardView.Filled"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="16dp"
            android:focusable="true">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:padding="16dp">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/resumen_valor_inventario"
                    android:textAppearance="?attr/textAppearanceLabelLarge"
                    android:textColor="?attr/colorOnSurfaceVariant" />

                <TextView
                    android:id="@+id/tvValor"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="4dp"
                    android:textAppearance="?attr/textAppearanceHeadlineMedium"
                    android:textColor="?attr/colorOnSurface"
                    tools:text="1.250,00 €" />

            </LinearLayout>

        </com.google.android.material.card.MaterialCardView>

        <!-- Primera fila de indicadores: productos y unidades totales -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="8dp"
            android:baselineAligned="false"
            android:orientation="horizontal">

            <com.google.android.material.card.MaterialCardView
                style="@style/Widget.Stockify.TarjetaResumen"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginEnd="8dp"
                android:layout_weight="1">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <TextView
                        android:id="@+id/tvProductos"
                        style="@style/Widget.Stockify.ResumenCifra"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        tools:text="24" />

                    <TextView
                        style="@style/Widget.Stockify.ResumenEtiqueta"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="@string/resumen_productos" />

                </LinearLayout>

            </com.google.android.material.card.MaterialCardView>

            <com.google.android.material.card.MaterialCardView
                style="@style/Widget.Stockify.TarjetaResumen"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <TextView
                        android:id="@+id/tvUnidades"
                        style="@style/Widget.Stockify.ResumenCifra"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        tools:text="310" />

                    <TextView
                        style="@style/Widget.Stockify.ResumenEtiqueta"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="@string/resumen_unidades" />

                </LinearLayout>

            </com.google.android.material.card.MaterialCardView>

        </LinearLayout>

        <!-- Segunda fila de indicadores: productos con stock bajo y agotados -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="8dp"
            android:baselineAligned="false"
            android:orientation="horizontal">

            <com.google.android.material.card.MaterialCardView
                style="@style/Widget.Stockify.TarjetaResumen"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginEnd="8dp"
                android:layout_weight="1">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <TextView
                        android:id="@+id/tvBajo"
                        style="@style/Widget.Stockify.ResumenCifra"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        tools:text="3" />

                    <TextView
                        style="@style/Widget.Stockify.ResumenEtiqueta"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="@string/resumen_stock_bajo" />

                </LinearLayout>

            </com.google.android.material.card.MaterialCardView>

            <com.google.android.material.card.MaterialCardView
                style="@style/Widget.Stockify.TarjetaResumen"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <TextView
                        android:id="@+id/tvAgotados"
                        style="@style/Widget.Stockify.ResumenCifra"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        tools:text="1" />

                    <TextView
                        style="@style/Widget.Stockify.ResumenEtiqueta"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="@string/resumen_agotados" />

                </LinearLayout>

            </com.google.android.material.card.MaterialCardView>

        </LinearLayout>

        <!-- Acción principal del menú: escáner de códigos de barras -->
        <com.google.android.material.button.MaterialButton
            android:id="@+id/btnEscanear"
            style="@style/Widget.Material3.Button"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="16dp"
            android:minHeight="48dp"
            android:text="@string/btn_escanear"
            app:icon="@drawable/ic_escanear" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btnProductos"
            style="@style/Widget.Stockify.BotonMenu"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="4dp"
            android:text="@string/btn_productos"
            app:icon="@drawable/ic_producto" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btnMovimientos"
            style="@style/Widget.Stockify.BotonMenu"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="4dp"
            android:text="@string/btn_movimientos"
            app:icon="@drawable/ic_movimiento" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btnCategorias"
            style="@style/Widget.Stockify.BotonMenu"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="4dp"
            android:text="@string/btn_categorias"
            app:icon="@drawable/ic_categoria" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btnProveedores"
            style="@style/Widget.Stockify.BotonMenu"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="4dp"
            android:text="@string/btn_proveedores"
            app:icon="@drawable/ic_proveedor" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btnPapelera"
            style="@style/Widget.Stockify.BotonMenu"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="4dp"
            android:text="@string/btn_papelera"
            app:icon="@drawable/ic_eliminar" />

        <com.google.android.material.button.MaterialButton
            android:id="@+id/btnPerfil"
            style="@style/Widget.Stockify.BotonMenu"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="4dp"
            android:text="@string/btn_mi_perfil"
            app:icon="@drawable/ic_persona" />

        <TextView
            style="@style/Widget.Stockify.TituloSeccion"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="@string/titulo_unidades_categoria" />

        <com.google.android.material.card.MaterialCardView
            style="@style/Widget.Material3.CardView.Outlined"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="8dp">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:padding="16dp">

                <dev.danoglez.stockify.ui.GraficoCategoriasView
                    android:id="@+id/grafico"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content" />

                <TextView
                    android:id="@+id/tvGraficoVacio"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="center"
                    android:text="@string/grafico_vacio"
                    android:textAppearance="?attr/textAppearanceBodyMedium"
                    android:textColor="?attr/colorOnSurfaceVariant"
                    android:visibility="gone" />

            </LinearLayout>

        </com.google.android.material.card.MaterialCardView>

        <TextView
            style="@style/Widget.Stockify.TituloSeccion"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="@string/titulo_ultimos_movimientos" />

        <!-- Desactivamos el scroll anidado para que todo avance con el ScrollView principal -->
        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvUltimos"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="4dp"
            android:nestedScrollingEnabled="false"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
            tools:itemCount="3"
            tools:listitem="@layout/item_movimiento" />

        <TextView
            android:id="@+id/tvUltimosVacio"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="16dp"
            android:layout_marginTop="8dp"
            android:text="@string/movimientos_vacio"
            android:textAppearance="?attr/textAppearanceBodyMedium"
            android:textColor="?attr/colorOnSurfaceVariant"
            android:visibility="gone" />

    </LinearLayout>

</ScrollView>
```

| ID | Tipo |
|---|---|
| `main` | `ScrollView` |
| `tvSaludo` | `TextView` |
| `tvValor` | `TextView` |
| `tvProductos` | `TextView` |
| `tvUnidades` | `TextView` |
| `tvBajo` | `TextView` |
| `tvAgotados` | `TextView` |
| `btnEscanear` | `MaterialButton` |
| `btnProductos` | `MaterialButton` |
| `btnMovimientos` | `MaterialButton` |
| `btnCategorias` | `MaterialButton` |
| `btnProveedores` | `MaterialButton` |
| `btnPapelera` | `MaterialButton` |
| `btnPerfil` | `MaterialButton` |
| `grafico` | `GraficoCategoriasView` |
| `tvGraficoVacio` | `TextView` |
| `rvUltimos` | `RecyclerView` |
| `tvUltimosVacio` | `TextView` |

La raíz es un `ScrollView`, porque el contenido no cabe en una pantalla. El `LinearLayout` interior solo tiene relleno vertical (`paddingVertical`), ya que cada bloque define su margen lateral de 16dp.

Debajo del saludo `tvSaludo` hay una tarjeta rellena con el valor del inventario (`tvValor`) y dos filas de dos tarjetas con las cifras. Para que midan lo mismo se usa `layout_width="0dp"` y `layout_weight="1"`. Los estilos `TarjetaResumen`, `ResumenCifra` y `ResumenEtiqueta` evitan repetir atributos.

A continuación está el menú: `btnEscanear` destaca con el estilo relleno y los otros seis botones usan `BotonMenu`, cada uno con su icono.

Al final se incluye la vista propia `GraficoCategoriasView`, que se escribe en el XML con su nombre completo de paquete, y el `RecyclerView` `rvUltimos`. Este tiene `nestedScrollingEnabled="false"` para desplazarse junto con el resto de la pantalla.

## 3.4. Layout del Perfil (activity_perfil.xml)

Lo infla `PerfilActivity`.

**Fuente:** `app/src/main/res/layout/activity_perfil.xml` (líneas 1–294)
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    tools:context=".ui.PerfilActivity">

    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        app:navigationContentDescription="@string/cd_volver"
        app:navigationIcon="@drawable/ic_atras"
        app:title="@string/titulo_perfil" />

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:fillViewport="true">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp">

            <!-- Tarjeta 1: Mis datos -->
            <com.google.android.material.card.MaterialCardView
                style="@style/Widget.Material3.CardView.Outlined"
                android:layout_width="match_parent"
                android:layout_height="wrap_content">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="@string/titulo_mis_datos"
                        android:textAppearance="?attr/textAppearanceTitleMedium"
                        android:textColor="?attr/colorOnSurface" />

                    <TextView
                        android:id="@+id/tvUsername"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:textAppearance="?attr/textAppearanceBodyMedium"
                        android:textColor="?attr/colorOnSurfaceVariant"
                        tools:text="Usuario: ana" />

                    <com.google.android.material.textfield.TextInputLayout
                        android:id="@+id/tilNombre"
                        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:hint="@string/hint_nombre"
                        app:errorEnabled="true">

                        <com.google.android.material.textfield.TextInputEditText
                            android:id="@+id/etNombre"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:imeOptions="actionDone"
                            android:inputType="textPersonName|textCapWords"
                            android:maxLength="40"
                            android:maxLines="1" />
                    </com.google.android.material.textfield.TextInputLayout>

                </LinearLayout>

            </com.google.android.material.card.MaterialCardView>

            <!-- Tarjeta 2: Preferencias -->
            <com.google.android.material.card.MaterialCardView
                style="@style/Widget.Material3.CardView.Outlined"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="@string/titulo_preferencias"
                        android:textAppearance="?attr/textAppearanceTitleMedium"
                        android:textColor="?attr/colorOnSurface" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:text="@string/label_tema"
                        android:textAppearance="?attr/textAppearanceLabelLarge"
                        android:textColor="?attr/colorOnSurfaceVariant" />

                    <RadioGroup
                        android:id="@+id/rgTema"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp">

                        <RadioButton
                            android:id="@+id/rbTemaSistema"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:minHeight="48dp"
                            android:text="@string/tema_sistema" />

                        <RadioButton
                            android:id="@+id/rbTemaClaro"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:minHeight="48dp"
                            android:text="@string/tema_claro" />

                        <RadioButton
                            android:id="@+id/rbTemaOscuro"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:minHeight="48dp"
                            android:text="@string/tema_oscuro" />

                    </RadioGroup>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:text="@string/label_moneda"
                        android:textAppearance="?attr/textAppearanceLabelLarge"
                        android:textColor="?attr/colorOnSurfaceVariant" />

                    <Spinner
                        android:id="@+id/spMoneda"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:entries="@array/opciones_moneda"
                        android:minHeight="48dp" />

                    <com.google.android.material.materialswitch.MaterialSwitch
                        android:id="@+id/swAvisos"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:minHeight="48dp"
                        android:text="@string/switch_avisos_stock" />

                </LinearLayout>

            </com.google.android.material.card.MaterialCardView>

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btnGuardar"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:minHeight="48dp"
                android:text="@string/btn_guardar" />

            <!-- Tarjeta 3: Cambiar contraseña -->
            <com.google.android.material.card.MaterialCardView
                style="@style/Widget.Material3.CardView.Outlined"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="@string/titulo_cambiar_contrasena"
                        android:textAppearance="?attr/textAppearanceTitleMedium"
                        android:textColor="?attr/colorOnSurface" />

                    <com.google.android.material.textfield.TextInputLayout
                        android:id="@+id/tilActual"
                        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:hint="@string/hint_contrasena_actual"
                        app:endIconMode="password_toggle"
                        app:errorEnabled="true">

                        <!-- saveEnabled=false evita guardar la contraseña en el estado de la vista -->
                        <com.google.android.material.textfield.TextInputEditText
                            android:id="@+id/etActual"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:imeOptions="actionNext"
                            android:inputType="textPassword"
                            android:maxLines="1"
                            android:saveEnabled="false" />
                    </com.google.android.material.textfield.TextInputLayout>

                    <com.google.android.material.textfield.TextInputLayout
                        android:id="@+id/tilNueva"
                        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:hint="@string/hint_contrasena_nueva"
                        app:endIconMode="password_toggle"
                        app:errorEnabled="true">

                        <!-- saveEnabled=false evita guardar la contraseña en el estado de la vista -->
                        <com.google.android.material.textfield.TextInputEditText
                            android:id="@+id/etNueva"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:imeOptions="actionNext"
                            android:inputType="textPassword"
                            android:maxLines="1"
                            android:saveEnabled="false" />
                    </com.google.android.material.textfield.TextInputLayout>

                    <com.google.android.material.textfield.TextInputLayout
                        android:id="@+id/tilRepetir"
                        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:hint="@string/hint_repetir_contrasena"
                        app:endIconMode="password_toggle"
                        app:errorEnabled="true">

                        <!-- saveEnabled=false evita guardar la contraseña en el estado de la vista -->
                        <com.google.android.material.textfield.TextInputEditText
                            android:id="@+id/etRepetir"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:imeOptions="actionDone"
                            android:inputType="textPassword"
                            android:maxLines="1"
                            android:saveEnabled="false" />
                    </com.google.android.material.textfield.TextInputLayout>

                    <com.google.android.material.button.MaterialButton
                        android:id="@+id/btnCambiarContrasena"
                        style="@style/Widget.Material3.Button.TonalButton"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:minHeight="48dp"
                        android:text="@string/btn_cambiar_contrasena" />

                    <ProgressBar
                        android:id="@+id/pbCargando"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_gravity="center_horizontal"
                        android:layout_marginTop="12dp"
                        android:visibility="gone" />

                </LinearLayout>

            </com.google.android.material.card.MaterialCardView>

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btnCerrarSesion"
                style="@style/Widget.Material3.Button.OutlinedButton"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:minHeight="48dp"
                android:text="@string/btn_cerrar_sesion"
                android:textColor="?attr/colorError"
                app:strokeColor="?attr/colorError" />

        </LinearLayout>

    </ScrollView>

</LinearLayout>
```

| ID | Tipo |
|---|---|
| `main` | `LinearLayout` |
| `toolbar` | `MaterialToolbar` |
| `tvUsername` | `TextView` |
| `tilNombre` | `TextInputLayout` |
| `etNombre` | `TextInputEditText` |
| `rgTema` | `RadioGroup` |
| `rbTemaSistema` | `RadioButton` |
| `rbTemaClaro` | `RadioButton` |
| `rbTemaOscuro` | `RadioButton` |
| `spMoneda` | `Spinner` |
| `swAvisos` | `MaterialSwitch` |
| `btnGuardar` | `MaterialButton` |
| `tilActual` | `TextInputLayout` |
| `etActual` | `TextInputEditText` |
| `tilNueva` | `TextInputLayout` |
| `etNueva` | `TextInputEditText` |
| `tilRepetir` | `TextInputLayout` |
| `etRepetir` | `TextInputEditText` |
| `btnCambiarContrasena` | `MaterialButton` |
| `pbCargando` | `ProgressBar` |
| `btnCerrarSesion` | `MaterialButton` |

La raíz es un `LinearLayout` vertical con una `MaterialToolbar` arriba y un `ScrollView` que ocupa el resto mediante `layout_height="0dp"` y `layout_weight="1"`. Así la barra siempre queda visible.

El contenido se divide en tres `MaterialCardView`. La primera, «Mis datos», muestra el usuario en un `TextView` (no editable) y el nombre en un campo. La segunda, «Preferencias», contiene un `RadioGroup` para el tema, un `Spinner` para la moneda (con las opciones de `@array/opciones_moneda`) y un `MaterialSwitch` para los avisos. La tercera sirve para cambiar la contraseña.

`btnCerrarSesion` usa `?attr/colorError` en el texto y el borde para indicar que es una acción delicada.

## 3.5. Layout de Listas (activity_lista.xml)

Lo inflan `CategoriasActivity`, `ProveedoresActivity` y `PapeleraActivity`.

**Fuente:** `app/src/main/res/layout/activity_lista.xml` (líneas 1–58)
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical">

    <!-- El título se asigna desde Kotlin porque la pantalla se reutiliza -->
    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        app:navigationContentDescription="@string/cd_volver"
        app:navigationIcon="@drawable/ic_atras" />

    <FrameLayout
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">

        <!-- Espacio inferior para que el botón flotante no tape la última fila -->
        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvLista"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:clipToPadding="false"
            android:paddingTop="4dp"
            android:paddingBottom="88dp"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
            tools:listitem="@layout/item_lista" />

        <TextView
            android:id="@+id/tvVacio"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_gravity="center"
            android:gravity="center"
            android:paddingStart="32dp"
            android:paddingEnd="32dp"
            android:textAppearance="?attr/textAppearanceBodyLarge"
            android:textColor="?attr/colorOnSurfaceVariant"
            android:visibility="gone"
            tools:text="@string/categorias_vacio" />

        <com.google.android.material.floatingactionbutton.FloatingActionButton
            android:id="@+id/fabAnadir"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_gravity="bottom|end"
            android:layout_margin="16dp"
            android:contentDescription="@string/cd_anadir"
            app:srcCompat="@drawable/ic_anadir" />

    </FrameLayout>

</LinearLayout>
```

| ID | Tipo |
|---|---|
| `main` | `LinearLayout` |
| `toolbar` | `MaterialToolbar` |
| `rvLista` | `RecyclerView` |
| `tvVacio` | `TextView` |
| `fabAnadir` | `FloatingActionButton` |

Un mismo layout sirve para tres pantallas; el título se asigna desde Kotlin. El `FrameLayout` permite superponer tres elementos: el `RecyclerView`, el mensaje de lista vacía `tvVacio` (centrado y oculto al inicio) y el botón flotante `fabAnadir`, colocado con `layout_gravity="bottom|end"`.

El `paddingBottom` de 88dp, junto a `clipToPadding="false"`, evita que el botón flotante tape la última fila.

## 3.6. Layout del Listado de Productos (activity_productos.xml)

Lo infla `ProductosActivity`.

**Fuente:** `app/src/main/res/layout/activity_productos.xml` (líneas 1–106)
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical">

    <!-- El título cambia desde Kotlin si se filtran los productos de un proveedor -->
    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        app:navigationContentDescription="@string/cd_volver"
        app:navigationIcon="@drawable/ic_atras" />

    <com.google.android.material.textfield.TextInputLayout
        android:id="@+id/tilBuscar"
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="16dp"
        android:layout_marginTop="4dp"
        android:hint="@string/hint_buscar_productos"
        app:endIconMode="clear_text"
        app:startIconDrawable="@drawable/ic_buscar">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etBuscar"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:imeOptions="actionSearch"
            android:inputType="text"
            android:maxLines="1" />
    </com.google.android.material.textfield.TextInputLayout>

    <!-- Filtros en una fila con el mismo ancho -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="16dp"
        android:layout_marginTop="8dp"
        android:layout_marginBottom="4dp"
        android:orientation="horizontal">

        <Spinner
            android:id="@+id/spCategoria"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginEnd="4dp"
            android:layout_weight="1"
            android:minHeight="48dp" />

        <Spinner
            android:id="@+id/spEstado"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="4dp"
            android:layout_weight="1"
            android:entries="@array/opciones_estado"
            android:minHeight="48dp" />

    </LinearLayout>

    <FrameLayout
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">

        <!-- Espacio inferior para que el botón flotante no tape la última fila -->
        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvProductos"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:clipToPadding="false"
            android:paddingTop="4dp"
            android:paddingBottom="88dp"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
            tools:listitem="@layout/item_producto" />

        <TextView
            android:id="@+id/tvVacio"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_gravity="center"
            android:gravity="center"
            android:paddingStart="32dp"
            android:paddingEnd="32dp"
            android:textAppearance="?attr/textAppearanceBodyLarge"
            android:textColor="?attr/colorOnSurfaceVariant"
            android:visibility="gone"
            tools:text="@string/productos_vacio" />

        <com.google.android.material.floatingactionbutton.FloatingActionButton
            android:id="@+id/fabAnadir"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_gravity="bottom|end"
            android:layout_margin="16dp"
            android:contentDescription="@string/cd_anadir"
            app:srcCompat="@drawable/ic_anadir" />

    </FrameLayout>

</LinearLayout>
```

| ID | Tipo |
|---|---|
| `main` | `LinearLayout` |
| `toolbar` | `MaterialToolbar` |
| `tilBuscar` | `TextInputLayout` |
| `etBuscar` | `TextInputEditText` |
| `spCategoria` | `Spinner` |
| `spEstado` | `Spinner` |
| `rvProductos` | `RecyclerView` |
| `tvVacio` | `TextView` |
| `fabAnadir` | `FloatingActionButton` |

Encima de la lista hay un buscador con icono de lupa (`startIconDrawable`) y botón para borrar el texto (`clear_text`). Debajo, dos `Spinner` con el mismo peso reparten el ancho: `spCategoria`, que se rellena desde Kotlin, y `spEstado`, que toma sus opciones de `@array/opciones_estado`. La zona inferior es igual a la de `activity_lista.xml`.

## 3.7. Layout de la Ficha de Producto (activity_producto_detalle.xml)

Lo infla `ProductoDetalleActivity`.

**Fuente:** `app/src/main/res/layout/activity_producto_detalle.xml` (líneas 1–184)
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical">

    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        app:navigationContentDescription="@string/cd_volver"
        app:navigationIcon="@drawable/ic_atras"
        app:title="@string/titulo_producto" />

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:fillViewport="true">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp">

            <com.google.android.material.imageview.ShapeableImageView
                android:id="@+id/ivFoto"
                android:layout_width="match_parent"
                android:layout_height="220dp"
                android:background="?attr/colorSurfaceVariant"
                android:contentDescription="@string/cd_foto_producto"
                android:scaleType="centerCrop"
                app:shapeAppearanceOverlay="@style/ShapeAppearanceOverlay.Stockify.FotoProducto"
                tools:src="@drawable/ic_producto" />

            <TextView
                android:id="@+id/tvNombre"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:textAppearance="?attr/textAppearanceHeadlineSmall"
                android:textColor="?attr/colorOnSurface"
                tools:text="Aceite de oliva virgen extra 1L" />

            <TextView
                android:id="@+id/tvEstado"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:textAppearance="?attr/textAppearanceLabelLarge"
                android:visibility="gone"
                tools:text="Stock bajo"
                tools:textColor="@color/aviso_stock"
                tools:visibility="visible" />

            <TextView
                android:id="@+id/tvPrecio"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:textAppearance="?attr/textAppearanceTitleLarge"
                android:textColor="?attr/colorOnSurface"
                tools:text="6,50 €" />

            <!-- Tarjeta con los datos de inventario y clasificación del producto -->
            <com.google.android.material.card.MaterialCardView
                style="@style/Widget.Material3.CardView.Outlined"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <TextView
                        android:id="@+id/tvStock"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:textAppearance="?attr/textAppearanceBodyLarge"
                        android:textColor="?attr/colorOnSurface"
                        tools:text="Stock: 5" />

                    <TextView
                        android:id="@+id/tvStockMinimo"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:textAppearance="?attr/textAppearanceBodyLarge"
                        android:textColor="?attr/colorOnSurface"
                        tools:text="Stock mínimo: 10" />

                    <TextView
                        android:id="@+id/tvSku"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:textAppearance="?attr/textAppearanceBodyLarge"
                        android:textColor="?attr/colorOnSurface"
                        tools:text="SKU: ACE-001" />

                    <TextView
                        android:id="@+id/tvCodigo"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:textAppearance="?attr/textAppearanceBodyLarge"
                        android:textColor="?attr/colorOnSurface"
                        tools:text="Código de barras: 8412345678901" />

                    <TextView
                        android:id="@+id/tvCategoria"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:textAppearance="?attr/textAppearanceBodyLarge"
                        android:textColor="?attr/colorOnSurface"
                        tools:text="Categoría: Alimentación" />

                    <TextView
                        android:id="@+id/tvProveedor"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:textAppearance="?attr/textAppearanceBodyLarge"
                        android:textColor="?attr/colorOnSurface"
                        tools:text="Proveedor: Distribuciones Sur" />

                </LinearLayout>

            </com.google.android.material.card.MaterialCardView>

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btnMovimiento"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:minHeight="48dp"
                android:text="@string/btn_registrar_movimiento"
                app:icon="@drawable/ic_movimiento" />

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btnHistorial"
                style="@style/Widget.Material3.Button.TonalButton"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:minHeight="48dp"
                android:text="@string/btn_ver_historial"
                app:icon="@drawable/ic_historial" />

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btnEditar"
                style="@style/Widget.Material3.Button.OutlinedButton"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:minHeight="48dp"
                android:text="@string/editar"
                app:icon="@drawable/ic_editar" />

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btnEliminar"
                style="@style/Widget.Material3.Button.TextButton"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:minHeight="48dp"
                android:text="@string/eliminar"
                android:textColor="?attr/colorError"
                app:icon="@drawable/ic_eliminar"
                app:iconTint="?attr/colorError" />

        </LinearLayout>

    </ScrollView>

</LinearLayout>
```

| ID | Tipo |
|---|---|
| `main` | `LinearLayout` |
| `toolbar` | `MaterialToolbar` |
| `ivFoto` | `ShapeableImageView` |
| `tvNombre` | `TextView` |
| `tvEstado` | `TextView` |
| `tvPrecio` | `TextView` |
| `tvStock` | `TextView` |
| `tvStockMinimo` | `TextView` |
| `tvSku` | `TextView` |
| `tvCodigo` | `TextView` |
| `tvCategoria` | `TextView` |
| `tvProveedor` | `TextView` |
| `btnMovimiento` | `MaterialButton` |
| `btnHistorial` | `MaterialButton` |
| `btnEditar` | `MaterialButton` |
| `btnEliminar` | `MaterialButton` |

La foto es un `ShapeableImageView` de 220dp de alto con esquinas redondeadas (`ShapeAppearanceOverlay.Stockify.FotoProducto`) y `scaleType="centerCrop"`. La etiqueta `tvEstado` empieza oculta y solo aparece si el producto está bajo mínimos o agotado. Los datos se agrupan en una tarjeta.

Los cuatro botones muestran su importancia con el estilo: relleno para registrar movimiento, tonal para el historial, con borde para editar y de texto rojo para eliminar. Los textos de ejemplo `tools:text` solo se ven en el editor de Android Studio.

## 3.8. Layout del Formulario de Producto (activity_producto_form.xml)

Lo infla `ProductoFormActivity`.

**Fuente:** `app/src/main/res/layout/activity_producto_form.xml` (líneas 1–252)
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical">

    <!-- El título se asigna desde Kotlin según si se crea o se edita un producto -->
    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        app:navigationContentDescription="@string/cd_volver"
        app:navigationIcon="@drawable/ic_atras" />

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:fillViewport="true">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp">

            <com.google.android.material.imageview.ShapeableImageView
                android:id="@+id/ivFoto"
                android:layout_width="160dp"
                android:layout_height="160dp"
                android:layout_gravity="center_horizontal"
                android:background="?attr/colorSurfaceVariant"
                android:contentDescription="@string/cd_foto_producto"
                android:scaleType="centerCrop"
                app:shapeAppearanceOverlay="@style/ShapeAppearanceOverlay.Stockify.FotoProducto"
                tools:src="@drawable/ic_producto" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:orientation="horizontal">

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnGaleria"
                    style="@style/Widget.Material3.Button.TonalButton"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="4dp"
                    android:layout_weight="1"
                    android:minHeight="48dp"
                    android:text="@string/btn_galeria"
                    app:icon="@drawable/ic_galeria" />

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnCamara"
                    style="@style/Widget.Material3.Button.TonalButton"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="4dp"
                    android:layout_weight="1"
                    android:minHeight="48dp"
                    android:text="@string/btn_camara"
                    app:icon="@drawable/ic_camara" />

            </LinearLayout>

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btnQuitarFoto"
                style="@style/Widget.Material3.Button.TextButton"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="center_horizontal"
                android:layout_marginTop="4dp"
                android:minHeight="48dp"
                android:text="@string/btn_quitar_foto"
                android:visibility="gone" />

            <ProgressBar
                android:id="@+id/pbFoto"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="center_horizontal"
                android:layout_marginTop="8dp"
                android:visibility="gone" />

            <com.google.android.material.textfield.TextInputLayout
                android:id="@+id/tilNombre"
                style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:hint="@string/hint_nombre"
                app:errorEnabled="true">

                <com.google.android.material.textfield.TextInputEditText
                    android:id="@+id/etNombre"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:imeOptions="actionNext"
                    android:inputType="textCapSentences"
                    android:maxLength="60"
                    android:maxLines="1" />
            </com.google.android.material.textfield.TextInputLayout>

            <com.google.android.material.textfield.TextInputLayout
                android:id="@+id/tilSku"
                style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:hint="@string/hint_sku"
                app:errorEnabled="true">

                <com.google.android.material.textfield.TextInputEditText
                    android:id="@+id/etSku"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:imeOptions="actionNext"
                    android:inputType="textCapCharacters|textNoSuggestions"
                    android:maxLength="30"
                    android:maxLines="1" />
            </com.google.android.material.textfield.TextInputLayout>

            <com.google.android.material.textfield.TextInputLayout
                android:id="@+id/tilCodigo"
                style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:hint="@string/hint_codigo_barras"
                app:endIconContentDescription="@string/cd_escanear"
                app:endIconDrawable="@drawable/ic_escanear"
                app:endIconMode="custom"
                app:errorEnabled="true"
                app:errorIconDrawable="@null">

                <com.google.android.material.textfield.TextInputEditText
                    android:id="@+id/etCodigo"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:imeOptions="actionNext"
                    android:inputType="text|textNoSuggestions"
                    android:maxLength="48"
                    android:maxLines="1" />
            </com.google.android.material.textfield.TextInputLayout>

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:text="@string/label_categoria"
                android:textAppearance="?attr/textAppearanceLabelLarge"
                android:textColor="?attr/colorOnSurfaceVariant" />

            <Spinner
                android:id="@+id/spCategoria"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:minHeight="48dp" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:text="@string/label_proveedor"
                android:textAppearance="?attr/textAppearanceLabelLarge"
                android:textColor="?attr/colorOnSurfaceVariant" />

            <Spinner
                android:id="@+id/spProveedor"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:minHeight="48dp" />

            <com.google.android.material.textfield.TextInputLayout
                android:id="@+id/tilPrecio"
                style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:hint="@string/hint_precio"
                app:errorEnabled="true">

                <com.google.android.material.textfield.TextInputEditText
                    android:id="@+id/etPrecio"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:digits="0123456789.,"
                    android:imeOptions="actionNext"
                    android:inputType="numberDecimal"
                    android:maxLength="10"
                    android:maxLines="1" />
            </com.google.android.material.textfield.TextInputLayout>

            <!-- Apilados para que al ocultar tilStock en edición el diseño siga alineado -->
            <com.google.android.material.textfield.TextInputLayout
                android:id="@+id/tilStock"
                style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:hint="@string/stock_inicial"
                app:errorEnabled="true">

                <com.google.android.material.textfield.TextInputEditText
                    android:id="@+id/etStock"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:imeOptions="actionNext"
                    android:inputType="number"
                    android:maxLength="6"
                    android:maxLines="1" />
            </com.google.android.material.textfield.TextInputLayout>

            <com.google.android.material.textfield.TextInputLayout
                android:id="@+id/tilStockMinimo"
                style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:hint="@string/hint_stock_minimo"
                app:errorEnabled="true">

                <com.google.android.material.textfield.TextInputEditText
                    android:id="@+id/etStockMinimo"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:imeOptions="actionDone"
                    android:inputType="number"
                    android:maxLength="6"
                    android:maxLines="1" />
            </com.google.android.material.textfield.TextInputLayout>

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btnGuardar"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:minHeight="48dp"
                android:text="@string/guardar" />

        </LinearLayout>

    </ScrollView>

</LinearLayout>
```

| ID | Tipo |
|---|---|
| `main` | `LinearLayout` |
| `toolbar` | `MaterialToolbar` |
| `ivFoto` | `ShapeableImageView` |
| `btnGaleria` | `MaterialButton` |
| `btnCamara` | `MaterialButton` |
| `btnQuitarFoto` | `MaterialButton` |
| `pbFoto` | `ProgressBar` |
| `tilNombre` | `TextInputLayout` |
| `etNombre` | `TextInputEditText` |
| `tilSku` | `TextInputLayout` |
| `etSku` | `TextInputEditText` |
| `tilCodigo` | `TextInputLayout` |
| `etCodigo` | `TextInputEditText` |
| `spCategoria` | `Spinner` |
| `spProveedor` | `Spinner` |
| `tilPrecio` | `TextInputLayout` |
| `etPrecio` | `TextInputEditText` |
| `tilStock` | `TextInputLayout` |
| `etStock` | `TextInputEditText` |
| `tilStockMinimo` | `TextInputLayout` |
| `etStockMinimo` | `TextInputEditText` |
| `btnGuardar` | `MaterialButton` |

Empieza con la foto, dos botones de igual ancho (galería y cámara), `btnQuitarFoto` y el indicador `pbFoto`, ocultos al inicio.

Cada campo limita lo que se puede escribir: `etSku` usa `textCapCharacters` y 30 caracteres; `etPrecio` solo admite números, punto y coma mediante `digits`; `etStock` y `etStockMinimo` usan `inputType="number"` y un máximo de 6 cifras. El campo del código de barras tiene un icono propio (`endIconMode="custom"`) que abre el escáner.

`tilStock` se oculta desde Kotlin al editar.

## 3.9. Layout del Registro de Movimientos (activity_movimiento_form.xml)

Lo infla `MovimientoFormActivity`.

**Fuente:** `app/src/main/res/layout/activity_movimiento_form.xml` (líneas 1–139)
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical">

    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        app:navigationContentDescription="@string/cd_volver"
        app:navigationIcon="@drawable/ic_atras"
        app:title="@string/titulo_registrar_movimiento" />

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:fillViewport="true">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp">

            <TextView
                android:id="@+id/tvNombre"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:textAppearance="?attr/textAppearanceHeadlineSmall"
                android:textColor="?attr/colorOnSurface"
                tools:text="Aceite de oliva virgen extra 1L" />

            <TextView
                android:id="@+id/tvStock"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:textAppearance="?attr/textAppearanceBodyLarge"
                android:textColor="?attr/colorOnSurfaceVariant"
                tools:text="Stock: 5" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:text="@string/label_tipo_movimiento"
                android:textAppearance="?attr/textAppearanceLabelLarge"
                android:textColor="?attr/colorOnSurfaceVariant" />

            <RadioGroup
                android:id="@+id/rgTipo"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:orientation="vertical">

                <RadioButton
                    android:id="@+id/rbEntrada"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:checked="true"
                    android:minHeight="48dp"
                    android:text="@string/tipo_entrada_opcion"
                    android:textAppearance="?attr/textAppearanceBodyLarge" />

                <RadioButton
                    android:id="@+id/rbSalida"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:minHeight="48dp"
                    android:text="@string/tipo_salida_opcion"
                    android:textAppearance="?attr/textAppearanceBodyLarge" />

                <RadioButton
                    android:id="@+id/rbAjuste"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:minHeight="48dp"
                    android:text="@string/tipo_ajuste_opcion"
                    android:textAppearance="?attr/textAppearanceBodyLarge" />

            </RadioGroup>

            <!-- El hint se asigna desde Kotlin porque cambia entre cantidad y stock real contado -->
            <com.google.android.material.textfield.TextInputLayout
                android:id="@+id/tilCantidad"
                style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                app:errorEnabled="true">

                <com.google.android.material.textfield.TextInputEditText
                    android:id="@+id/etCantidad"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:imeOptions="actionNext"
                    android:inputType="number"
                    android:maxLength="6"
                    android:maxLines="1" />
            </com.google.android.material.textfield.TextInputLayout>

            <com.google.android.material.textfield.TextInputLayout
                android:id="@+id/tilMotivo"
                style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:hint="@string/hint_motivo"
                app:errorEnabled="true">

                <com.google.android.material.textfield.TextInputEditText
                    android:id="@+id/etMotivo"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:imeOptions="actionDone"
                    android:inputType="textCapSentences"
                    android:maxLength="80"
                    android:maxLines="1" />
            </com.google.android.material.textfield.TextInputLayout>

            <com.google.android.material.button.MaterialButton
                android:id="@+id/btnGuardar"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:minHeight="48dp"
                android:text="@string/guardar" />

        </LinearLayout>

    </ScrollView>

</LinearLayout>
```

| ID | Tipo |
|---|---|
| `main` | `LinearLayout` |
| `toolbar` | `MaterialToolbar` |
| `tvNombre` | `TextView` |
| `tvStock` | `TextView` |
| `rgTipo` | `RadioGroup` |
| `rbEntrada` | `RadioButton` |
| `rbSalida` | `RadioButton` |
| `rbAjuste` | `RadioButton` |
| `tilCantidad` | `TextInputLayout` |
| `etCantidad` | `TextInputEditText` |
| `tilMotivo` | `TextInputLayout` |
| `etMotivo` | `TextInputEditText` |
| `btnGuardar` | `MaterialButton` |

Muestra el nombre y el stock actual del producto. El `RadioGroup` `rgTipo` permite elegir entrada, salida o ajuste, con `rbEntrada` marcado por defecto. `etCantidad` solo acepta números y su etiqueta se asigna desde Kotlin, porque cambia en los ajustes. `etMotivo` es opcional, con 80 caracteres como máximo.

## 3.10. Layout del Historial (activity_movimientos.xml)

Lo infla `MovimientosActivity`.

**Fuente:** `app/src/main/res/layout/activity_movimientos.xml` (líneas 1–58)
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical">

    <!-- El título se asigna desde Kotlin según si se muestran todos o los de un producto -->
    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        app:navigationContentDescription="@string/cd_volver"
        app:navigationIcon="@drawable/ic_atras" />

    <Spinner
        android:id="@+id/spTipo"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="16dp"
        android:layout_marginTop="4dp"
        android:layout_marginBottom="4dp"
        android:entries="@array/opciones_tipo"
        android:minHeight="48dp" />

    <FrameLayout
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">

        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/rvMovimientos"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:clipToPadding="false"
            android:paddingTop="4dp"
            android:paddingBottom="16dp"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager"
            tools:listitem="@layout/item_movimiento" />

        <TextView
            android:id="@+id/tvVacio"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_gravity="center"
            android:gravity="center"
            android:paddingStart="32dp"
            android:paddingEnd="32dp"
            android:textAppearance="?attr/textAppearanceBodyLarge"
            android:textColor="?attr/colorOnSurfaceVariant"
            android:visibility="gone"
            tools:text="@string/movimientos_vacio" />

    </FrameLayout>

</LinearLayout>
```

| ID | Tipo |
|---|---|
| `main` | `LinearLayout` |
| `toolbar` | `MaterialToolbar` |
| `spTipo` | `Spinner` |
| `rvMovimientos` | `RecyclerView` |
| `tvVacio` | `TextView` |

Es una lista de solo lectura: barra, `Spinner` `spTipo` para filtrar (con `@array/opciones_tipo`) y un `FrameLayout` con el `RecyclerView` y el mensaje de lista vacía. No tiene botón flotante, porque los movimientos se registran desde la ficha de cada producto.

## 3.11. Ítems de lista y diálogos

### 3.11.1. Fila genérica (item_lista.xml)

Lo infla `FilaAdapter`.

**Fuente:** `app/src/main/res/layout/item_lista.xml` (líneas 1–58)
```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    style="@style/Widget.Material3.CardView.Outlined"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginHorizontal="16dp"
    android:layout_marginVertical="4dp"
    android:clickable="true"
    android:focusable="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="16dp"
        android:paddingTop="12dp"
        android:paddingEnd="4dp"
        android:paddingBottom="12dp">

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginEnd="8dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/tvTitulo"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:textAppearance="?attr/textAppearanceTitleMedium"
                android:textColor="?attr/colorOnSurface"
                tools:text="Bebidas" />

            <TextView
                android:id="@+id/tvDetalle"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:textAppearance="?attr/textAppearanceBodyMedium"
                android:textColor="?attr/colorOnSurfaceVariant"
                tools:text="12 productos" />

        </LinearLayout>

        <ImageButton
            android:id="@+id/btnEliminar"
            android:layout_width="48dp"
            android:layout_height="48dp"
            android:background="?attr/selectableItemBackgroundBorderless"
            android:contentDescription="@string/eliminar"
            android:src="@drawable/ic_eliminar" />

    </LinearLayout>

</com.google.android.material.card.MaterialCardView>
```

| ID | Tipo |
|---|---|
| `tvTitulo` | `TextView` |
| `tvDetalle` | `TextView` |
| `btnEliminar` | `ImageButton` |

Es una tarjeta con `clickable` y `focusable`. El bloque de textos tiene `layout_weight="1"` y empuja el botón de eliminar, de 48dp, hacia la derecha.

### 3.11.2. Fila de producto (item_producto.xml)

Lo infla `ProductoAdapter`.

**Fuente:** `app/src/main/res/layout/item_producto.xml` (líneas 1–99)
```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    style="@style/Widget.Material3.CardView.Outlined"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginHorizontal="16dp"
    android:layout_marginVertical="4dp"
    android:clickable="true"
    android:focusable="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:padding="12dp">

        <!-- Imagen decorativa en la fila; el nombre del producto ya la describe -->
        <com.google.android.material.imageview.ShapeableImageView
            android:id="@+id/ivFoto"
            android:layout_width="64dp"
            android:layout_height="64dp"
            android:background="?attr/colorSurfaceVariant"
            android:contentDescription="@null"
            android:scaleType="centerCrop"
            app:shapeAppearanceOverlay="@style/ShapeAppearanceOverlay.Stockify.FotoProducto"
            tools:src="@drawable/ic_producto" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginHorizontal="12dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/tvNombre"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:ellipsize="end"
                android:maxLines="2"
                android:textAppearance="?attr/textAppearanceTitleMedium"
                android:textColor="?attr/colorOnSurface"
                tools:text="Aceite de oliva 1L" />

            <TextView
                android:id="@+id/tvSku"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:ellipsize="end"
                android:maxLines="1"
                android:textAppearance="?attr/textAppearanceBodyMedium"
                android:textColor="?attr/colorOnSurfaceVariant"
                tools:text="SKU: ACE-001" />

            <TextView
                android:id="@+id/tvStock"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:textAppearance="?attr/textAppearanceBodyMedium"
                android:textColor="?attr/colorOnSurfaceVariant"
                tools:text="Stock: 5" />

        </LinearLayout>

        <LinearLayout
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:gravity="end"
            android:orientation="vertical">

            <TextView
                android:id="@+id/tvPrecio"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textAppearance="?attr/textAppearanceTitleMedium"
                android:textColor="?attr/colorOnSurface"
                tools:text="6,50 €" />

            <TextView
                android:id="@+id/tvEstado"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:textAppearance="?attr/textAppearanceLabelLarge"
                android:visibility="gone"
                tools:text="Stock bajo"
                tools:textColor="@color/aviso_stock"
                tools:visibility="visible" />

        </LinearLayout>

    </LinearLayout>

</com.google.android.material.card.MaterialCardView>
```

| ID | Tipo |
|---|---|
| `ivFoto` | `ShapeableImageView` |
| `tvNombre` | `TextView` |
| `tvSku` | `TextView` |
| `tvStock` | `TextView` |
| `tvPrecio` | `TextView` |
| `tvEstado` | `TextView` |

Tiene tres zonas: miniatura de 64dp, datos (con `layout_weight="1"`) y precio con estado. Los nombres largos se cortan con `ellipsize="end"`. La imagen tiene `contentDescription="@null"` por ser decorativa.

### 3.11.3. Fila de movimiento (item_movimiento.xml)

Lo infla `MovimientoAdapter`.

**Fuente:** `app/src/main/res/layout/item_movimiento.xml` (líneas 1–94)
```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    style="@style/Widget.Material3.CardView.Outlined"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginHorizontal="16dp"
    android:layout_marginVertical="4dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:padding="12dp">

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginEnd="12dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/tvProducto"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:ellipsize="end"
                android:maxLines="2"
                android:textAppearance="?attr/textAppearanceTitleMedium"
                android:textColor="?attr/colorOnSurface"
                tools:text="Aceite de oliva 1L" />

            <TextView
                android:id="@+id/tvTipo"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:textAppearance="?attr/textAppearanceBodyMedium"
                android:textColor="?attr/colorOnSurfaceVariant"
                tools:text="Entrada" />

            <TextView
                android:id="@+id/tvMotivo"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:ellipsize="end"
                android:maxLines="2"
                android:textAppearance="?attr/textAppearanceBodyMedium"
                android:textColor="?attr/colorOnSurfaceVariant"
                tools:text="Reposición semanal" />

            <TextView
                android:id="@+id/tvFecha"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:textAppearance="?attr/textAppearanceBodySmall"
                android:textColor="?attr/colorOnSurfaceVariant"
                tools:text="08/12/2026 10:30" />

        </LinearLayout>

        <LinearLayout
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:gravity="end"
            android:orientation="vertical">

            <TextView
                android:id="@+id/tvDiferencia"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textAppearance="?attr/textAppearanceTitleMedium"
                android:textColor="?attr/colorOnSurface"
                android:textStyle="bold"
                tools:text="+10"
                tools:textColor="@color/movimiento_entrada" />

            <TextView
                android:id="@+id/tvStock"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:textAppearance="?attr/textAppearanceBodyMedium"
                android:textColor="?attr/colorOnSurfaceVariant"
                tools:text="5 → 15" />

        </LinearLayout>

    </LinearLayout>

</com.google.android.material.card.MaterialCardView>
```

| ID | Tipo |
|---|---|
| `tvProducto` | `TextView` |
| `tvTipo` | `TextView` |
| `tvMotivo` | `TextView` |
| `tvFecha` | `TextView` |
| `tvDiferencia` | `TextView` |
| `tvStock` | `TextView` |

A la izquierda muestra producto, tipo, motivo y fecha; a la derecha, la diferencia en negrita y el cambio de stock. No es pulsable.

### 3.11.4. Diálogo de categoría (dialogo_categoria.xml)

Lo infla `CategoriasActivity` en `mostrarDialogo`.

**Fuente:** `app/src/main/res/layout/dialogo_categoria.xml` (líneas 1–28)
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:paddingHorizontal="24dp"
    android:paddingTop="8dp">

    <com.google.android.material.textfield.TextInputLayout
        android:id="@+id/tilNombre"
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="@string/hint_nombre"
        app:errorEnabled="true">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etNombre"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:imeOptions="actionDone"
            android:inputType="textCapSentences"
            android:maxLength="40"
            android:maxLines="1" />
    </com.google.android.material.textfield.TextInputLayout>

</LinearLayout>
```

| ID | Tipo |
|---|---|
| `tilNombre` | `TextInputLayout` |
| `etNombre` | `TextInputEditText` |

Contiene solo el campo del nombre, con 40 caracteres como máximo. El título y los botones los añade `MaterialAlertDialogBuilder`.

### 3.11.5. Diálogo de proveedor (dialogo_proveedor.xml)

Lo infla `ProveedoresActivity` en `mostrarDialogo`.

**Fuente:** `app/src/main/res/layout/dialogo_proveedor.xml` (líneas 1–66)
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:paddingHorizontal="24dp"
    android:paddingTop="8dp">

    <com.google.android.material.textfield.TextInputLayout
        android:id="@+id/tilNombre"
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="@string/hint_nombre"
        app:errorEnabled="true">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etNombre"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:imeOptions="actionNext"
            android:inputType="textCapSentences"
            android:maxLength="40"
            android:maxLines="1" />
    </com.google.android.material.textfield.TextInputLayout>

    <com.google.android.material.textfield.TextInputLayout
        android:id="@+id/tilTelefono"
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:hint="@string/hint_telefono"
        app:errorEnabled="true">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etTelefono"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:imeOptions="actionNext"
            android:inputType="phone"
            android:maxLength="20"
            android:maxLines="1" />
    </com.google.android.material.textfield.TextInputLayout>

    <com.google.android.material.textfield.TextInputLayout
        android:id="@+id/tilEmail"
        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:hint="@string/hint_email"
        app:errorEnabled="true">

        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etEmail"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:imeOptions="actionDone"
            android:inputType="textEmailAddress"
            android:maxLength="80"
            android:maxLines="1" />
    </com.google.android.material.textfield.TextInputLayout>

</LinearLayout>
```

| ID | Tipo |
|---|---|
| `tilNombre` | `TextInputLayout` |
| `etNombre` | `TextInputEditText` |
| `tilTelefono` | `TextInputLayout` |
| `etTelefono` | `TextInputEditText` |
| `tilEmail` | `TextInputLayout` |
| `etEmail` | `TextInputEditText` |

Añade teléfono (`inputType="phone"`) y email (`textEmailAddress`), que muestran el teclado adecuado.

