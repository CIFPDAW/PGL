# GUÍA PARA LA RECUPERACIÓN – Examen práctico Android (en papel)

> Objetivo: que puedas escribir el examen **de memoria** aunque no sepas Kotlin.
> El truco: el examen **siempre es el mismo** (4 ejercicios iguales), solo cambian los **nombres**.
> Si te aprendes UNA plantilla, solo tienes que "buscar y reemplazar" palabras.

---

## PARTE 1 – Entender el examen (5 minutos)

Todos los modelos tienen esta forma:

| Concierto (tu examen) | Vuelo | Producto gaming | Hotel |
|---|---|---|---|
| tabla `conciertos` | `vuelos` | `productos` | `hoteles` |
| nombre, lugar | destino, compania | nombre, marca | nombre, ciudad |
| aforoTotal | plazasTotales | stockTotal | habTotales |
| aforoDisponible | plazasDisponibles | stockDisponible | habDisponibles |
| lleno (SI/NO) | completo | agotado | lleno |
| Pedir entrada (−1) | Reservar billete | Vender unidad | Reservar habitación |
| Ampliar aforo | Ampliar plazas | Reponer stock | Ampliar habitaciones |

Es decir, siempre hay:
- **2 campos de texto** (nombre, lugar…)
- **un TOTAL** y un **DISPONIBLE** (números)
- **un SI/NO** que significa "disponible == 0"
- Ejercicio 1: **insertar** · Ejercicio 2: **consultar** · Ejercicio 3: **restar 1** · Ejercicio 4: **subir el total**

---

## PARTE 2 – Cómo empezar en el papel (orden fijo)

Escribe SIEMPRE en este orden. Cada bloque es una "hoja":

1. **Clase de la base de datos** (`AdminSQLiteOpenHelper`) → casi te la dan hecha en el enunciado.
2. **MainActivity** → 4 botones que abren 4 pantallas.
3. **Ejercicio 1** → Activity de Añadir.
4. **Ejercicio 2** → Activity de Consultar.
5. **Ejercicio 3** → Activity de Restar 1.
6. **Ejercicio 4** → Activity de Ampliar.
7. (Si da tiempo) los XML y el Manifest.

Señala cada hoja con "EJERCICIO 1", "EJERCICIO 2"… como pide el enunciado.

---

## PARTE 3 – Las 8 "frases" de Kotlin que necesitas (y nada más)

Con esto escribes el examen entero. Apréndelas como si fuesen vocabulario:

```kotlin
// 1. Coger un elemento de la pantalla por su id
val etId = findViewById<EditText>(R.id.etId)          // caja de texto
val btnGuardar = findViewById<Button>(R.id.btnGuardar) // botón
val lblDatos = findViewById<TextView>(R.id.lblDatos)   // etiqueta
val rbSi = findViewById<RadioButton>(R.id.rbSi)       // radio "Sí"

// 2. Hacer algo al pulsar un botón
btnGuardar.setOnClickListener {
    // aquí va todo el código del ejercicio
}

// 3. Leer lo que escribió el usuario
val id = etId.text.toString()

// 4. Mostrar un mensaje emergente
Toast.makeText(this, "Mensaje", Toast.LENGTH_SHORT).show()

// 5. Escribir en una etiqueta
lblDatos.text = "Hola"

// 6. Salir del botón si hay error (como un "return")
return@setOnClickListener

// 7. Abrir la base de datos
val bd = AdminSQLiteOpenHelper(this).writableDatabase

// 8. Buscar por id y mirar si existe
val cursor = bd.rawQuery("SELECT columna1, columna2 FROM tabla WHERE id = $id", null)
if (cursor.moveToFirst()) {
    // existe -> cursor.getString(0) es columna1, cursor.getInt(1) es columna2
} else {
    // no existe
}
cursor.close()
bd.close()
```

Y para **insertar / modificar**:

```kotlin
val registro = ContentValues()
registro.put("columna", valor)
bd.insert("tabla", null, registro)                 // INSERTAR (ejercicio 1)
bd.update("tabla", registro, "id = $id", null)     // MODIFICAR (ejercicios 3 y 4)
```

> ⚠️ `getString(0)`, `getInt(1)`… el número es la **posición en el SELECT**, empezando en 0.

---

## PARTE 4 – La "receta" de cada ejercicio (en español)

Antes de escribir código, escribe estos pasos como comentarios. Ya te dan puntos de claridad
y te guían:

**Ejercicio 1 – Añadir**
1. Leer los campos.
2. Si algún campo está vacío → error.
3. disponible = total (al crear está todo libre). lleno = SI si está marcado "Sí".
4. Si (lleno == SI y disponible > 0) o (lleno == NO y disponible == 0) → error de concordancia.
5. Buscar el id. Si existe → error. Si no → insertar y mensaje OK.

**Ejercicio 2 – Consultar**
1. Leer id. Si vacío → error.
2. SELECT de todo menos el id.
3. Si existe → poner los datos en `lblDatos`. Si no → error.

**Ejercicio 3 – Restar 1**
1. Leer id. Si vacío → error.
2. SELECT disponible.
3. Si no existe → error. Si disponible == 0 → error "aforo máximo".
4. Si no: disponible − 1. Si queda 0 → lleno = SI. UPDATE. Mensaje OK.

**Ejercicio 4 – Ampliar**
1. Leer id y nuevo total. Si vacíos → error.
2. SELECT total, disponible.
3. Si no existe → error. Si nuevo total <= total antiguo → error.
4. Si no: disponible = disponible + (nuevo − antiguo). lleno = SI si disponible == 0, si no NO. UPDATE. Mensaje OK.

---
---

# ✈️ EJEMPLO COMPLETO 1 – Gestión de Vuelos

Datos: **Identificador, Destino, Compañía, Plazas Totales, Plazas Disponibles, Completo (SI/NO)**.
Menú: Añadir vuelo – Consultar vuelo – Reservar billete – Ampliar plazas vuelo.

### Base de datos – `AdminSQLiteOpenHelper.kt`

```kotlin
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AdminSQLiteOpenHelper(context: Context) :
    SQLiteOpenHelper(context, "vuelos.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("create table vuelos(" +
                "id integer primary key, " +
                "destino text, " +
                "compania text, " +
                "plazasTotales integer, " +
                "plazasDisponibles integer, " +
                "completo text)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
}
```

> Esta versión es la más corta: el nombre del fichero (`"vuelos.db"`) y la versión (`1`) van
> dentro. Así luego solo escribes `AdminSQLiteOpenHelper(this)`.

### Menú – `MainActivity.kt`

```kotlin
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnAnadir).setOnClickListener {
            startActivity(Intent(this, AnadirActivity::class.java))
        }
        findViewById<Button>(R.id.btnConsultar).setOnClickListener {
            startActivity(Intent(this, ConsultarActivity::class.java))
        }
        findViewById<Button>(R.id.btnReservar).setOnClickListener {
            startActivity(Intent(this, ReservarActivity::class.java))
        }
        findViewById<Button>(R.id.btnAmpliar).setOnClickListener {
            startActivity(Intent(this, AmpliarActivity::class.java))
        }
    }
}
```

### EJERCICIO 1 – `AnadirActivity.kt`

```kotlin
import android.content.ContentValues
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class AnadirActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_anadir)

        val etId = findViewById<EditText>(R.id.etId)
        val etDestino = findViewById<EditText>(R.id.etDestino)
        val etCompania = findViewById<EditText>(R.id.etCompania)
        val etTotal = findViewById<EditText>(R.id.etTotal)
        val rbSi = findViewById<RadioButton>(R.id.rbSi)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)

        btnGuardar.setOnClickListener {
            // 1. Leer campos
            val id = etId.text.toString()
            val destino = etDestino.text.toString()
            val compania = etCompania.text.toString()
            val total = etTotal.text.toString()

            // 2. Datos correctos
            if (id.isEmpty() || destino.isEmpty() || compania.isEmpty() || total.isEmpty()) {
                Toast.makeText(this, "Error: rellena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 3. Al crear el vuelo, todas las plazas están libres
            val disponibles = total.toInt()
            val completo = if (rbSi.isChecked) "SI" else "NO"

            // 4. Concordancia entre plazas disponibles y el RadioButton
            if ((completo == "SI" && disponibles > 0) || (completo == "NO" && disponibles == 0)) {
                Toast.makeText(this, "Error: 'Completo' no concuerda con las plazas disponibles", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 5. Comprobar si el id ya existe; si no, insertar
            val bd = AdminSQLiteOpenHelper(this).writableDatabase
            val cursor = bd.rawQuery("SELECT id FROM vuelos WHERE id = $id", null)

            if (cursor.moveToFirst()) {
                Toast.makeText(this, "Error: ese identificador ya existe", Toast.LENGTH_SHORT).show()
            } else {
                val registro = ContentValues()
                registro.put("id", id.toInt())
                registro.put("destino", destino)
                registro.put("compania", compania)
                registro.put("plazasTotales", total.toInt())
                registro.put("plazasDisponibles", disponibles)
                registro.put("completo", completo)
                bd.insert("vuelos", null, registro)
                Toast.makeText(this, "Vuelo añadido correctamente", Toast.LENGTH_SHORT).show()
            }
            cursor.close()
            bd.close()
        }
    }
}
```

### EJERCICIO 2 – `ConsultarActivity.kt`

```kotlin
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class ConsultarActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_consultar)

        val etId = findViewById<EditText>(R.id.etId)
        val btnConsultar = findViewById<Button>(R.id.btnConsultar)
        val lblDatos = findViewById<TextView>(R.id.lblDatos)

        btnConsultar.setOnClickListener {
            val id = etId.text.toString()
            if (id.isEmpty()) {
                Toast.makeText(this, "Error: introduce un identificador", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val bd = AdminSQLiteOpenHelper(this).readableDatabase
            val cursor = bd.rawQuery("SELECT destino, compania, plazasTotales, plazasDisponibles, completo " +
                    "FROM vuelos WHERE id = $id", null)

            if (cursor.moveToFirst()) {
                lblDatos.text = "Destino: " + cursor.getString(0) +
                        "\nCompañía: " + cursor.getString(1) +
                        "\nPlazas totales: " + cursor.getInt(2) +
                        "\nPlazas disponibles: " + cursor.getInt(3) +
                        "\nCompleto: " + cursor.getString(4)
            } else {
                lblDatos.text = ""
                Toast.makeText(this, "Error: no existe ningún vuelo con ese identificador", Toast.LENGTH_SHORT).show()
            }
            cursor.close()
            bd.close()
        }
    }
}
```

### EJERCICIO 3 – `ReservarActivity.kt`

```kotlin
import android.content.ContentValues
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class ReservarActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reservar)

        val etId = findViewById<EditText>(R.id.etId)
        val btnReservar = findViewById<Button>(R.id.btnReservar)
        val lblMensaje = findViewById<TextView>(R.id.lblMensaje)

        btnReservar.setOnClickListener {
            val id = etId.text.toString()
            if (id.isEmpty()) {
                lblMensaje.text = "Error: introduce un identificador"
                return@setOnClickListener
            }

            val bd = AdminSQLiteOpenHelper(this).writableDatabase
            val cursor = bd.rawQuery("SELECT plazasDisponibles FROM vuelos WHERE id = $id", null)

            if (!cursor.moveToFirst()) {
                lblMensaje.text = "Error: el vuelo no existe"
            } else if (cursor.getInt(0) == 0) {
                lblMensaje.text = "Error: el vuelo está completo, no quedan plazas"
            } else {
                val disponibles = cursor.getInt(0) - 1
                val registro = ContentValues()
                registro.put("plazasDisponibles", disponibles)
                if (disponibles == 0) {
                    registro.put("completo", "SI")
                }
                bd.update("vuelos", registro, "id = $id", null)
                lblMensaje.text = "Billete reservado. Quedan $disponibles plazas"
            }
            cursor.close()
            bd.close()
        }
    }
}
```

### EJERCICIO 4 – `AmpliarActivity.kt`

```kotlin
import android.content.ContentValues
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class AmpliarActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ampliar)

        val etId = findViewById<EditText>(R.id.etId)
        val etNuevoTotal = findViewById<EditText>(R.id.etNuevoTotal)
        val btnAmpliar = findViewById<Button>(R.id.btnAmpliar)
        val lblMensaje2 = findViewById<TextView>(R.id.lblMensaje2)

        btnAmpliar.setOnClickListener {
            val id = etId.text.toString()
            val nuevo = etNuevoTotal.text.toString()
            if (id.isEmpty() || nuevo.isEmpty()) {
                lblMensaje2.text = "Error: rellena los dos campos"
                return@setOnClickListener
            }
            val nuevoTotal = nuevo.toInt()

            val bd = AdminSQLiteOpenHelper(this).writableDatabase
            val cursor = bd.rawQuery("SELECT plazasTotales, plazasDisponibles FROM vuelos WHERE id = $id", null)

            if (!cursor.moveToFirst()) {
                lblMensaje2.text = "Error: el vuelo no existe"
            } else if (nuevoTotal <= cursor.getInt(0)) {
                lblMensaje2.text = "Error: el nuevo total debe ser mayor que " + cursor.getInt(0)
            } else {
                val disponibles = cursor.getInt(1) + (nuevoTotal - cursor.getInt(0))
                val registro = ContentValues()
                registro.put("plazasTotales", nuevoTotal)
                registro.put("plazasDisponibles", disponibles)
                registro.put("completo", if (disponibles == 0) "SI" else "NO")
                bd.update("vuelos", registro, "id = $id", null)
                lblMensaje2.text = "Plazas ampliadas a $nuevoTotal. Disponibles: $disponibles"
            }
            cursor.close()
            bd.close()
        }
    }
}
```

### Manifest (dentro de `<application>`)

```xml
<activity android:name=".AnadirActivity" />
<activity android:name=".ConsultarActivity" />
<activity android:name=".ReservarActivity" />
<activity android:name=".AmpliarActivity" />
```

### XML de las pantallas (si te los piden)

Todas las pantallas son un `LinearLayout` vertical con cosas una debajo de otra. Plantilla:

```xml
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView  android:layout_width="wrap_content" android:layout_height="wrap_content"
        android:text="Identificador:" />
    <EditText  android:id="@+id/etId" android:layout_width="match_parent"
        android:layout_height="wrap_content" android:inputType="number" />

    <!-- ...repetir TextView + EditText por cada campo... -->

    <!-- Solo en Añadir: el Sí/No -->
    <RadioGroup android:id="@+id/rgCompleto" android:layout_width="wrap_content"
        android:layout_height="wrap_content" android:orientation="horizontal">
        <RadioButton android:id="@+id/rbSi" android:layout_width="wrap_content"
            android:layout_height="wrap_content" android:text="Sí" />
        <RadioButton android:id="@+id/rbNo" android:layout_width="wrap_content"
            android:layout_height="wrap_content" android:text="No" android:checked="true" />
    </RadioGroup>

    <Button android:id="@+id/btnGuardar" android:layout_width="match_parent"
        android:layout_height="wrap_content" android:text="Guardar" />

    <!-- En Consultar/Reservar/Ampliar: la etiqueta de resultado -->
    <TextView android:id="@+id/lblDatos" android:layout_width="match_parent"
        android:layout_height="wrap_content" />
</LinearLayout>
```

| Pantalla | Qué lleva |
|---|---|
| `activity_main` | 4 `Button`: btnAnadir, btnConsultar, btnReservar, btnAmpliar |
| `activity_anadir` | etId, etDestino, etCompania, etTotal, rgCompleto(rbSi, rbNo), btnGuardar |
| `activity_consultar` | etId, btnConsultar, lblDatos |
| `activity_reservar` | etId, btnReservar, lblMensaje |
| `activity_ampliar` | etId, etNuevoTotal, btnAmpliar, lblMensaje2 |

---
---

# 🎮 EJEMPLO COMPLETO 2 – Tienda Gaming

Datos: **Identificador, Nombre, Marca, Stock Total, Stock Disponible, Agotado (SI/NO)**.
Menú: Añadir producto – Consultar producto – Vender unidad – Reponer stock.

Fíjate: es **el mismo código** que el de vuelos. Solo cambian las palabras marcadas:
`vuelos→productos`, `destino→nombre`, `compania→marca`, `plazasTotales→stockTotal`,
`plazasDisponibles→stockDisponible`, `completo→agotado`, `Reservar→Vender`, `Ampliar→Reponer`.

### Base de datos

```kotlin
class AdminSQLiteOpenHelper(context: Context) :
    SQLiteOpenHelper(context, "tienda.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("create table productos(" +
                "id integer primary key, " +
                "nombre text, " +
                "marca text, " +
                "stockTotal integer, " +
                "stockDisponible integer, " +
                "agotado text)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
}
```

### Menú

```kotlin
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnAnadir).setOnClickListener {
            startActivity(Intent(this, AnadirActivity::class.java))
        }
        findViewById<Button>(R.id.btnConsultar).setOnClickListener {
            startActivity(Intent(this, ConsultarActivity::class.java))
        }
        findViewById<Button>(R.id.btnVender).setOnClickListener {
            startActivity(Intent(this, VenderActivity::class.java))
        }
        findViewById<Button>(R.id.btnReponer).setOnClickListener {
            startActivity(Intent(this, ReponerActivity::class.java))
        }
    }
}
```

### EJERCICIO 1 – Añadir producto

```kotlin
class AnadirActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_anadir)

        val etId = findViewById<EditText>(R.id.etId)
        val etNombre = findViewById<EditText>(R.id.etNombre)
        val etMarca = findViewById<EditText>(R.id.etMarca)
        val etTotal = findViewById<EditText>(R.id.etTotal)
        val rbSi = findViewById<RadioButton>(R.id.rbSi)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)

        btnGuardar.setOnClickListener {
            val id = etId.text.toString()
            val nombre = etNombre.text.toString()
            val marca = etMarca.text.toString()
            val total = etTotal.text.toString()

            if (id.isEmpty() || nombre.isEmpty() || marca.isEmpty() || total.isEmpty()) {
                Toast.makeText(this, "Error: rellena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val disponible = total.toInt()
            val agotado = if (rbSi.isChecked) "SI" else "NO"

            if ((agotado == "SI" && disponible > 0) || (agotado == "NO" && disponible == 0)) {
                Toast.makeText(this, "Error: 'Agotado' no concuerda con el stock disponible", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val bd = AdminSQLiteOpenHelper(this).writableDatabase
            val cursor = bd.rawQuery("SELECT id FROM productos WHERE id = $id", null)

            if (cursor.moveToFirst()) {
                Toast.makeText(this, "Error: ese identificador ya existe", Toast.LENGTH_SHORT).show()
            } else {
                val registro = ContentValues()
                registro.put("id", id.toInt())
                registro.put("nombre", nombre)
                registro.put("marca", marca)
                registro.put("stockTotal", total.toInt())
                registro.put("stockDisponible", disponible)
                registro.put("agotado", agotado)
                bd.insert("productos", null, registro)
                Toast.makeText(this, "Producto añadido correctamente", Toast.LENGTH_SHORT).show()
            }
            cursor.close()
            bd.close()
        }
    }
}
```

### EJERCICIO 2 – Consultar producto

```kotlin
class ConsultarActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_consultar)

        val etId = findViewById<EditText>(R.id.etId)
        val btnConsultar = findViewById<Button>(R.id.btnConsultar)
        val lblDatos = findViewById<TextView>(R.id.lblDatos)

        btnConsultar.setOnClickListener {
            val id = etId.text.toString()
            if (id.isEmpty()) {
                Toast.makeText(this, "Error: introduce un identificador", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val bd = AdminSQLiteOpenHelper(this).readableDatabase
            val cursor = bd.rawQuery("SELECT nombre, marca, stockTotal, stockDisponible, agotado " +
                    "FROM productos WHERE id = $id", null)

            if (cursor.moveToFirst()) {
                lblDatos.text = "Nombre: " + cursor.getString(0) +
                        "\nMarca: " + cursor.getString(1) +
                        "\nStock total: " + cursor.getInt(2) +
                        "\nStock disponible: " + cursor.getInt(3) +
                        "\nAgotado: " + cursor.getString(4)
            } else {
                lblDatos.text = ""
                Toast.makeText(this, "Error: no existe ningún producto con ese identificador", Toast.LENGTH_SHORT).show()
            }
            cursor.close()
            bd.close()
        }
    }
}
```

### EJERCICIO 3 – Vender unidad

```kotlin
class VenderActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vender)

        val etId = findViewById<EditText>(R.id.etId)
        val btnVender = findViewById<Button>(R.id.btnVender)
        val lblMensaje = findViewById<TextView>(R.id.lblMensaje)

        btnVender.setOnClickListener {
            val id = etId.text.toString()
            if (id.isEmpty()) {
                lblMensaje.text = "Error: introduce un identificador"
                return@setOnClickListener
            }

            val bd = AdminSQLiteOpenHelper(this).writableDatabase
            val cursor = bd.rawQuery("SELECT stockDisponible FROM productos WHERE id = $id", null)

            if (!cursor.moveToFirst()) {
                lblMensaje.text = "Error: el producto no existe"
            } else if (cursor.getInt(0) == 0) {
                lblMensaje.text = "Error: producto agotado, no se puede vender"
            } else {
                val disponible = cursor.getInt(0) - 1
                val registro = ContentValues()
                registro.put("stockDisponible", disponible)
                if (disponible == 0) {
                    registro.put("agotado", "SI")
                }
                bd.update("productos", registro, "id = $id", null)
                lblMensaje.text = "Unidad vendida. Quedan $disponible unidades"
            }
            cursor.close()
            bd.close()
        }
    }
}
```

### EJERCICIO 4 – Reponer stock

```kotlin
class ReponerActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reponer)

        val etId = findViewById<EditText>(R.id.etId)
        val etNuevoTotal = findViewById<EditText>(R.id.etNuevoTotal)
        val btnReponer = findViewById<Button>(R.id.btnReponer)
        val lblMensaje2 = findViewById<TextView>(R.id.lblMensaje2)

        btnReponer.setOnClickListener {
            val id = etId.text.toString()
            val nuevo = etNuevoTotal.text.toString()
            if (id.isEmpty() || nuevo.isEmpty()) {
                lblMensaje2.text = "Error: rellena los dos campos"
                return@setOnClickListener
            }
            val nuevoTotal = nuevo.toInt()

            val bd = AdminSQLiteOpenHelper(this).writableDatabase
            val cursor = bd.rawQuery("SELECT stockTotal, stockDisponible FROM productos WHERE id = $id", null)

            if (!cursor.moveToFirst()) {
                lblMensaje2.text = "Error: el producto no existe"
            } else if (nuevoTotal <= cursor.getInt(0)) {
                lblMensaje2.text = "Error: el nuevo stock debe ser mayor que " + cursor.getInt(0)
            } else {
                val disponible = cursor.getInt(1) + (nuevoTotal - cursor.getInt(0))
                val registro = ContentValues()
                registro.put("stockTotal", nuevoTotal)
                registro.put("stockDisponible", disponible)
                registro.put("agotado", if (disponible == 0) "SI" else "NO")
                bd.update("productos", registro, "id = $id", null)
                lblMensaje2.text = "Stock repuesto a $nuevoTotal. Disponible: $disponible"
            }
            cursor.close()
            bd.close()
        }
    }
}
```

---
---

# 🎤 EJEMPLO COMPLETO 3 – Conciertos (TU EXAMEN, con los ids del enunciado)

Datos: **Identificador, Nombre Protagonista, Lugar, Aforo Total, Aforo Disponible, Lleno (SI/NO)**.
Menú: Añadir concierto – Consultar concierto – Pedir entrada – Ampliar aforo concierto.

Ids exactos del "Diseño para trabajar":
- Menú: `btnAnadir`, `btnConsultar`, `btnEntrada`, `btnAmpliar`
- Añadir: `etId`, `etNombre`, `etLugar`, `etTotal`, `rgLleno` (`rbSi`, `rbNo`), `btnGuardar`
- Consultar: `etId`, `btnConsultar`, `lblDatos`
- Pedir entrada: `etId`, `btnPedir`, `lblMensaje`
- Ampliar: `etId`, `etNuevoAforo`, `btnAmpliar`, `lblMensaje2`

### Base de datos – `AdminSQLiteOpenHelper.kt`

```kotlin
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AdminSQLiteOpenHelper(context: Context) :
    SQLiteOpenHelper(context, "conciertos.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("create table conciertos(" +
                "id integer primary key, " +
                "nombre text, " +
                "lugar text, " +
                "aforoTotal integer, " +
                "aforoDisponible integer, " +
                "lleno text)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
}
```

### Menú – `MainActivity.kt`

```kotlin
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnAnadir).setOnClickListener {
            startActivity(Intent(this, AnadirActivity::class.java))
        }
        findViewById<Button>(R.id.btnConsultar).setOnClickListener {
            startActivity(Intent(this, ConsultarActivity::class.java))
        }
        findViewById<Button>(R.id.btnEntrada).setOnClickListener {
            startActivity(Intent(this, PedirEntradaActivity::class.java))
        }
        findViewById<Button>(R.id.btnAmpliar).setOnClickListener {
            startActivity(Intent(this, AmpliarActivity::class.java))
        }
    }
}
```

### EJERCICIO 1 – AÑADIR CONCIERTO – `AnadirActivity.kt`

```kotlin
import android.content.ContentValues
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class AnadirActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_anadir)

        val etId = findViewById<EditText>(R.id.etId)
        val etNombre = findViewById<EditText>(R.id.etNombre)
        val etLugar = findViewById<EditText>(R.id.etLugar)
        val etTotal = findViewById<EditText>(R.id.etTotal)
        val rbSi = findViewById<RadioButton>(R.id.rbSi)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)

        btnGuardar.setOnClickListener {
            // 1. Leer campos
            val id = etId.text.toString()
            val nombre = etNombre.text.toString()
            val lugar = etLugar.text.toString()
            val total = etTotal.text.toString()

            // 2. Datos correctos
            if (id.isEmpty() || nombre.isEmpty() || lugar.isEmpty() || total.isEmpty()) {
                Toast.makeText(this, "Error: rellena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 3. Al crear el concierto, todo el aforo está disponible
            val disponible = total.toInt()
            val lleno = if (rbSi.isChecked) "SI" else "NO"

            // 4. Concordancia entre aforo disponible y el RadioButton  (0,5 puntos)
            if ((lleno == "SI" && disponible > 0) || (lleno == "NO" && disponible == 0)) {
                Toast.makeText(this, "Error: 'Lleno' no concuerda con el aforo disponible", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 5. Comprobar si el id ya existe (1 punto); si no, insertar (1 punto)
            val bd = AdminSQLiteOpenHelper(this).writableDatabase
            val cursor = bd.rawQuery("SELECT id FROM conciertos WHERE id = $id", null)

            if (cursor.moveToFirst()) {
                Toast.makeText(this, "Error: ese identificador ya existe", Toast.LENGTH_SHORT).show()
            } else {
                val registro = ContentValues()
                registro.put("id", id.toInt())
                registro.put("nombre", nombre)
                registro.put("lugar", lugar)
                registro.put("aforoTotal", total.toInt())
                registro.put("aforoDisponible", disponible)
                registro.put("lleno", lleno)
                bd.insert("conciertos", null, registro)
                Toast.makeText(this, "Concierto añadido correctamente", Toast.LENGTH_SHORT).show()
            }
            cursor.close()
            bd.close()
        }
    }
}
```

### EJERCICIO 2 – CONSULTAR CONCIERTO – `ConsultarActivity.kt`

```kotlin
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class ConsultarActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_consultar)

        val etId = findViewById<EditText>(R.id.etId)
        val btnConsultar = findViewById<Button>(R.id.btnConsultar)
        val lblDatos = findViewById<TextView>(R.id.lblDatos)

        btnConsultar.setOnClickListener {
            val id = etId.text.toString()
            if (id.isEmpty()) {
                Toast.makeText(this, "Error: introduce un identificador", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val bd = AdminSQLiteOpenHelper(this).readableDatabase
            val cursor = bd.rawQuery("SELECT nombre, lugar, aforoTotal, aforoDisponible, lleno " +
                    "FROM conciertos WHERE id = $id", null)

            if (cursor.moveToFirst()) {
                lblDatos.text = "Nombre: " + cursor.getString(0) +
                        "\nLugar: " + cursor.getString(1) +
                        "\nAforo Total: " + cursor.getInt(2) +
                        "\nAforo Disponible: " + cursor.getInt(3) +
                        "\nLleno: " + cursor.getString(4)
            } else {
                lblDatos.text = ""
                Toast.makeText(this, "Error: no existe ningún concierto con ese identificador", Toast.LENGTH_SHORT).show()
            }
            cursor.close()
            bd.close()
        }
    }
}
```

### EJERCICIO 3 – PEDIR ENTRADA – `PedirEntradaActivity.kt`

```kotlin
import android.content.ContentValues
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class PedirEntradaActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pedir_entrada)

        val etId = findViewById<EditText>(R.id.etId)
        val btnPedir = findViewById<Button>(R.id.btnPedir)
        val lblMensaje = findViewById<TextView>(R.id.lblMensaje)

        btnPedir.setOnClickListener {
            val id = etId.text.toString()
            if (id.isEmpty()) {
                lblMensaje.text = "Error: introduce un identificador"
                return@setOnClickListener
            }

            val bd = AdminSQLiteOpenHelper(this).writableDatabase
            val cursor = bd.rawQuery("SELECT aforoDisponible FROM conciertos WHERE id = $id", null)

            if (!cursor.moveToFirst()) {
                lblMensaje.text = "Error: el concierto no existe"
            } else if (cursor.getInt(0) == 0) {
                lblMensaje.text = "Error: se ha alcanzado el aforo máximo"
            } else {
                val disponible = cursor.getInt(0) - 1
                val registro = ContentValues()
                registro.put("aforoDisponible", disponible)
                if (disponible == 0) {
                    registro.put("lleno", "SI")
                }
                bd.update("conciertos", registro, "id = $id", null)
                lblMensaje.text = "Entrada reservada. Quedan $disponible entradas"
            }
            cursor.close()
            bd.close()
        }
    }
}
```

### EJERCICIO 4 – AMPLIAR AFORO CONCIERTO – `AmpliarActivity.kt`

```kotlin
import android.content.ContentValues
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class AmpliarActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ampliar)

        val etId = findViewById<EditText>(R.id.etId)
        val etNuevoAforo = findViewById<EditText>(R.id.etNuevoAforo)
        val btnAmpliar = findViewById<Button>(R.id.btnAmpliar)
        val lblMensaje2 = findViewById<TextView>(R.id.lblMensaje2)

        btnAmpliar.setOnClickListener {
            val id = etId.text.toString()
            val nuevo = etNuevoAforo.text.toString()
            if (id.isEmpty() || nuevo.isEmpty()) {
                lblMensaje2.text = "Error: rellena los dos campos"
                return@setOnClickListener
            }
            val nuevoTotal = nuevo.toInt()

            val bd = AdminSQLiteOpenHelper(this).writableDatabase
            val cursor = bd.rawQuery("SELECT aforoTotal, aforoDisponible FROM conciertos WHERE id = $id", null)

            if (!cursor.moveToFirst()) {
                lblMensaje2.text = "Error: el concierto no existe"
            } else if (nuevoTotal <= cursor.getInt(0)) {
                lblMensaje2.text = "Error: el nuevo aforo debe ser mayor que " + cursor.getInt(0)
            } else {
                val disponible = cursor.getInt(1) + (nuevoTotal - cursor.getInt(0))
                val registro = ContentValues()
                registro.put("aforoTotal", nuevoTotal)
                registro.put("aforoDisponible", disponible)
                registro.put("lleno", if (disponible == 0) "SI" else "NO")
                bd.update("conciertos", registro, "id = $id", null)
                lblMensaje2.text = "Aforo ampliado a $nuevoTotal. Disponible: $disponible"
            }
            cursor.close()
            bd.close()
        }
    }
}
```

> 💡 En el diseño, "Pedir entrada" y "Ampliar aforo" aparecen en la misma imagen, pero el
> enunciado dice que cada opción del menú lleva a **su propia activity**. Por eso son dos clases.

### Manifest (dentro de `<application>`)

```xml
<activity android:name=".AnadirActivity" />
<activity android:name=".ConsultarActivity" />
<activity android:name=".PedirEntradaActivity" />
<activity android:name=".AmpliarActivity" />
```

### Dónde estaba cada punto del examen

| Criterio | Línea que lo consigue |
|---|---|
| Da de alta el concierto (1) | `bd.insert("conciertos", null, registro)` |
| Error si el id ya existe (1) | `if (cursor.moveToFirst())` en Añadir |
| Error de concordancia Lleno (0,5) | `if ((lleno == "SI" && disponible > 0) \|\| ...)` |
| Muestra los datos (1,5) | `lblDatos.text = "Nombre: " + ...` |
| Error si no existe al consultar (1) | `else` con el Toast en Consultar |
| Resta 1 al aforo (1) | `cursor.getInt(0) - 1` + `bd.update` |
| Actualiza LLENO al llegar a 0 (0,5) | `if (disponible == 0) registro.put("lleno", "SI")` |
| Error si no existe o aforo 0 (1) | `!cursor.moveToFirst()` y `cursor.getInt(0) == 0` |
| Modifica el aforo total (1) | `registro.put("aforoTotal", nuevoTotal)` + `bd.update` |
| Actualiza LLENO tras ampliar (0,5) | `registro.put("lleno", if (disponible == 0) "SI" else "NO")` |
| Error si no existe o no es mayor (1) | `!cursor.moveToFirst()` y `nuevoTotal <= cursor.getInt(0)` |

---
---

## PARTE 5 – Plan de estudio (para que se te quede)

1. **Día 1:** lee el Ejemplo 1 entero con la Parte 4 al lado. Comprueba que cada línea
   corresponde a un paso de la receta.
2. **Día 2:** copia a mano (en papel) el Ejemplo 1 mirando. Sí, copiarlo: el examen es en papel
   y la mano también aprende.
3. **Día 3:** escribe el Ejemplo 2 **sin mirar**, solo con la tabla de traducción de la Parte 1.
   Luego compara y marca en rojo los fallos.
4. **Día 4:** haz el **Modelo C (Hoteles)** de `VARIACION.md` sin mirar nada. Ese es tu simulacro.
5. **Día 5:** repite tu examen real (Conciertos) en papel con cronómetro.

### Errores típicos que quitan puntos
- Olvidar `return@setOnClickListener` después de un error → el código sigue y falla.
- Olvidar `cursor.moveToFirst()` antes de `getInt`/`getString`.
- En Ejercicio 3, no comprobar `== 0` **antes** de restar.
- En Ejercicio 3 y 4, olvidar actualizar el campo SI/NO (son 0,5 puntos cada uno).
- En Ejercicio 4, sumar el nuevo total entero al disponible: hay que sumar **la diferencia**
  (`nuevo − antiguo`).
- Escribir con mala letra: "los textos ilegibles serán considerados inválidos".
