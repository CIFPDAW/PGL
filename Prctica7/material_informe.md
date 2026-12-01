# Material para el informe - Práctica 7

> Recopilado del proyecto `Prctica7/` para que otra IA redacte el informe. El código de la sección 4 está copiado literalmente de los ficheros, sin recortes ni cambios.

## 1. Datos de la práctica

- **Número:** 7
- **Título:** Notas de voz (encabezado del enunciado: "Práctica 7 - Notas de voz")
- **Asignatura (según el enunciado):** 2º DAM - Programación Multimedia y Dispositivos Móviles
- **applicationId:** `dev.danoglez.prctica7`
- **namespace:** `dev.danoglez.prctica7`
- **minSdk:** 24
- **targetSdk:** 37
- **compileSdk:** `release(37)`
- **Lenguaje:** Kotlin (sin dependencias de Jetpack Compose; interfaz con layouts XML)

Fuente: `app/build.gradle.kts`.

## 2. Enunciado

Ruta: `Recursos/14.5 - P7 Notas de voz.pdf` (copia en `Prctica7/docs/enunciado.pdf`).

Texto extraído del PDF con `pdftotext`. Solo se han quitado los caracteres invisibles de la extracción (espacios de anchura cero) y el pie de página institucional que se repite en cada página ("CIFP César Manrique / Avda. Príncipes de España... / Tfno... / web"); el resto es literal, con los saltos de línea del PDF. El bloque "Código de ayuda" está partido entre las páginas 1 y 2 en el original.

```text
2º DAM - Programación Multimedia y Dispositivos Móviles
Práctica 7 - Notas de voz

Partiendo del código de la actividad guiada se busca crear una aplicación de grabación de audio para
que los usuarios puedan asignar un nombre personalizado a cada grabación antes de iniciarla. Este
nombre se usará como parte de la ruta donde se almacenará la nota de voz.
Instrucciones:
1. Asignar Nombre a la Grabación:
○ Añadir un EditText en la interfaz para que el usuario escriba el nombre de la grabación
antes de iniciar. Una vez escrito el nombre de la nota el usuario podrá pulsar el botón
Grabar, para comenzar con la grabación.
○ Antes de comenzar la grabación, toma el texto introducido en el EditText y usarlo para
nombrar el archivo de audio, asignando este nombre a la variable audioFilePath.
○ Cuando se pulse el botón Detener, se grabará el audio en la ruta correspondiente.
○ Ejemplo: si el usuario escribe "Reunión", el archivo de audio podría guardarse en la ruta
"/storage/emulated/0/Android/data/tuapp/files/Reunion.3gp".
2. Reproducir Grabación por nombre:
○ Añadir un botón Reproducir que cogerá el nombre introducido en el EditText y
reproducirá la nota cuyo nombre coincida con el nombre proporcionado.
○ Ejemplo: si el usuario escribe "Reunión", el archivo de audio que se reproducirá será
"/storage/emulated/0/Android/data/tuapp/files/Reunion.3gp".
3. Borrar Grabación por nombre:
○ Añadir un botón Borrar grabación que permita al usuario eliminar una grabación cuyo
nombre coincida con lo que se haya escrito en el EditText, borrando el archivo de audio
correspondiente del almacenamiento.
Código de ayuda:

val archivoAudio = File(audioFilePath)
// Verificar si el archivo existe
if (archivoAudio.exists()) {

// Intentar borrar el archivo
val eliminado = archivoAudio.delete()

4. Login y Base de datos:
○ Añade una pantalla de Login, de modo que cada usuario pueda tener acceso a sus notas
de voz.
○ Guarda en una tabla los usuarios dados de alta, y en otra tabla la relación de Usuario y
Nombre de nota.
○ Se recomienda que al guardar las notas se guarden con el nombre introducido en el
EditText + el nombre de usuario, para que distintos usuarios puedan dar el mismo
nombre a sus notas.
○ Ejemplo: si el usuario Alejandro escribe "Reunión", el archivo de audio que se guardará
podría ser "/storage/emulated/0/Android/data/tuapp/files/AlejandroReunion.3gp".

INFORME A REALIZAR:
Documento en PDF que incluya:
- Código fuente completo del ejercicio.
- Añadir una explicación de cada una de las secciones del código, tanto del fichero Java
como del fichero XML.

NOTA: Para la evaluación de la práctica se tendrán en cuenta 2 factores: código de la práctica
+ informe de la práctica.
```

El enunciado dice "Partiendo del código de la actividad guiada". Esa actividad guiada es `Recursos/14 - Captura de audio.pdf` (MediaRecorder/MediaPlayer con los botones "Grabar", "Detener Grabación" y "Reproducir Grabación", un TextView de estado y la ruta `${externalCacheDir?.absolutePath}/grabacion.3gp`).

## 3. Estructura del proyecto

Se omiten `mipmap-*/` y `drawable/` (solo contienen los iconos por defecto `ic_launcher*`).

```text
app/src/main
├── AndroidManifest.xml
├── java
│   └── dev
│       └── danoglez
│           └── prctica7
│               ├── DatabaseHelper.kt
│               ├── MainActivity.kt
│               └── NotasActivity.kt
├── keepRules
│   └── rules.keep
└── res
    ├── layout
    │   ├── activity_main.xml
    │   └── activity_notas.xml
    ├── values
    │   ├── colors.xml
    │   ├── strings.xml
    │   └── themes.xml
    ├── values-night
    │   └── themes.xml
    └── xml
        ├── backup_rules.xml
        └── data_extraction_rules.xml
```

## 4. Código fuente completo

### Kotlin (`app/src/main/java`)

### `app/src/main/java/dev/danoglez/prctica7/DatabaseHelper.kt`

```kotlin
package dev.danoglez.prctica7

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(
    context: Context,
    name: String,
    factory: SQLiteDatabase.CursorFactory?,
    version: Int
) : SQLiteOpenHelper(context, name, factory, version) {

    // SQLite no comprueba las claves foráneas si no se activan expresamente
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Tabla de usuarios dados de alta.
        // "collate nocase" hace que "Ana" y "ana" se consideren el mismo usuario
        db.execSQL(
            "create table usuarios(" +
                "id integer primary key autoincrement, " +
                "username text not null unique collate nocase, " +
                "password text not null)"
        )

        // Tabla que relaciona cada usuario con el nombre de sus notas de voz.
        // - nombre: el nombre tal y como lo escribió el usuario (ej: "Reunión")
        // - archivo: el nombre del fichero .3gp en el almacenamiento (ej: "Alejandro_Reunion.3gp")
        // Un mismo usuario no puede tener dos notas que apunten al mismo fichero
        db.execSQL(
            "create table notas(" +
                "id integer primary key autoincrement, " +
                "usuario text not null, " +
                "nombre text not null, " +
                "archivo text not null collate nocase, " +
                "unique(usuario, archivo), " +
                "foreign key(usuario) references usuarios(username) on delete cascade)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("drop table if exists notas")
        db.execSQL("drop table if exists usuarios")
        onCreate(db)
    }
}
```

### `app/src/main/java/dev/danoglez/prctica7/MainActivity.kt`

```kotlin
package dev.danoglez.prctica7

import android.content.ContentValues
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    // Referencias a los elementos de la interfaz
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        // Deja hueco para la barra de estado y la de navegación
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnRegister.setOnClickListener { registrarUsuario() }
        btnLogin.setOnClickListener { iniciarSesion() }
    }

    // Da de alta un usuario nuevo en la tabla "usuarios"
    private fun registrarUsuario() {
        val usuario = etUsername.text.toString().trim()
        val contra = etPassword.text.toString()

        if (usuario.isEmpty() || contra.isEmpty()) {
            Toast.makeText(this, "Por favor, rellena usuario y contraseña", Toast.LENGTH_SHORT).show()
            return
        }
        // El nombre de usuario forma parte del nombre del fichero de audio,
        // por eso solo se permiten letras y números sin tildes
        if (!usuario.matches(Regex("[A-Za-z0-9]{3,20}"))) {
            Toast.makeText(
                this,
                "El usuario debe tener de 3 a 20 letras o números (sin tildes ni espacios)",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val admin = DatabaseHelper(this, "NotasVozBD", null, 1)
        val bd = admin.writableDatabase
        val registro = ContentValues()
        registro.put("username", usuario)
        registro.put("password", contra)
        // insert devuelve -1 si falla (por ejemplo, si el usuario ya existe: columna unique)
        val resultado = bd.insert("usuarios", null, registro)
        bd.close()

        if (resultado != -1L) {
            Toast.makeText(
                this,
                "Usuario registrado correctamente. Ya puedes hacer login",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(this, "Error: el usuario ya existe", Toast.LENGTH_SHORT).show()
        }
    }

    // Comprueba usuario y contraseña y, si son correctos, abre la pantalla de notas
    private fun iniciarSesion() {
        val usuario = etUsername.text.toString().trim()
        val contra = etPassword.text.toString()

        if (usuario.isEmpty() || contra.isEmpty()) {
            Toast.makeText(this, "Por favor, rellena usuario y contraseña", Toast.LENGTH_SHORT).show()
            return
        }

        val admin = DatabaseHelper(this, "NotasVozBD", null, 1)
        val bd = admin.readableDatabase
        // Los "?" se sustituyen por los valores del array: así evitamos inyección SQL
        val fila = bd.rawQuery(
            "select username from usuarios where username = ? and password = ?",
            arrayOf(usuario, contra)
        )

        if (fila.moveToFirst()) {
            // Usamos el nombre tal y como está guardado en la BD (respeta mayúsculas)
            val usernameBD = fila.getString(0)
            fila.close()
            bd.close()

            val intent = Intent(this, NotasActivity::class.java)
            intent.putExtra("USERNAME", usernameBD)
            startActivity(intent)
            finish()
        } else {
            fila.close()
            bd.close()
            Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
        }
    }
}
```

### `app/src/main/java/dev/danoglez/prctica7/NotasActivity.kt`

```kotlin
package dev.danoglez.prctica7

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.database.sqlite.SQLiteDatabase
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File
import java.io.IOException
import java.text.Normalizer

class NotasActivity : AppCompatActivity() {

    // Declaración de variables para MediaRecorder y MediaPlayer
    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var audioFilePath: String = ""

    // Usuario que ha hecho login (llega desde MainActivity)
    private var username: String = ""

    // Datos de la nota que se está grabando: se guardan en la BD al pulsar Detener
    private var nombreNotaGrabando: String = ""
    private var archivoGrabando: String = ""

    // Referencias a los elementos de la interfaz
    private lateinit var etNombreNota: EditText
    private lateinit var grabarButton: Button
    private lateinit var detenerButton: Button
    private lateinit var reproducirButton: Button
    private lateinit var borrarButton: Button
    private lateinit var cerrarSesionButton: Button
    private lateinit var estadoTextView: TextView
    private lateinit var tvListaTitulo: TextView
    private lateinit var lvNotas: ListView

    // Datos que muestra el ListView y su adaptador
    private val nombresNotas = ArrayList<String>()
    private lateinit var adaptador: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notas)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Si no llega el usuario (no debería pasar) volvemos al login
        username = intent.getStringExtra("USERNAME") ?: ""
        if (username.isEmpty()) {
            cerrarSesion()
            return
        }

        // Inicializa las referencias a los elementos de la interfaz
        etNombreNota = findViewById(R.id.etNombreNota)
        grabarButton = findViewById(R.id.btnGrabar)
        detenerButton = findViewById(R.id.btnDetener)
        reproducirButton = findViewById(R.id.btnReproducir)
        borrarButton = findViewById(R.id.btnBorrar)
        cerrarSesionButton = findViewById(R.id.btnCerrarSesion)
        estadoTextView = findViewById(R.id.tvEstado)
        tvListaTitulo = findViewById(R.id.tvListaTitulo)
        lvNotas = findViewById(R.id.lvNotas)

        findViewById<TextView>(R.id.tvUsuario).text = "Notas de voz de $username"

        // El ListView muestra los nombres de las notas del usuario.
        // Al pulsar una, su nombre se copia en el EditText para reproducirla o borrarla
        adaptador = ArrayAdapter(this, android.R.layout.simple_list_item_1, nombresNotas)
        lvNotas.adapter = adaptador
        lvNotas.setOnItemClickListener { _, _, position, _ ->
            etNombreNota.setText(nombresNotas[position])
        }

        // Al principio no se está grabando: solo "Detener" está desactivado
        modoGrabando(false)

        // Verifica los permisos necesarios y carga las notas guardadas
        solicitarPermisos()
        cargarNotas()

        // Eventos onClick de los botones
        grabarButton.setOnClickListener { iniciarGrabacion() }
        detenerButton.setOnClickListener { detenerGrabacion() }
        reproducirButton.setOnClickListener { reproducirGrabacion() }
        borrarButton.setOnClickListener { borrarGrabacion() }
        cerrarSesionButton.setOnClickListener { cerrarSesion() }
    }

    // ---------------------------------------------------------------------
    // Permisos
    // ---------------------------------------------------------------------

    // Pide el permiso de micrófono si todavía no está concedido
    private fun solicitarPermisos() {
        if (!tienePermisoMicrofono()) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 0)
        }
    }

    private fun tienePermisoMicrofono(): Boolean {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
    }

    // ---------------------------------------------------------------------
    // Nombre y ruta del fichero de audio
    // ---------------------------------------------------------------------

    // Lee el nombre escrito en el EditText. Devuelve null (y avisa) si no es válido
    private fun leerNombreNota(): String? {
        val nombre = etNombreNota.text.toString().trim()
        if (nombre.isEmpty()) {
            Toast.makeText(this, "Escribe primero el nombre de la nota", Toast.LENGTH_SHORT).show()
            return null
        }
        if (limpiarNombre(nombre).isEmpty()) {
            Toast.makeText(
                this,
                "El nombre debe contener alguna letra o número",
                Toast.LENGTH_SHORT
            ).show()
            return null
        }
        return nombre
    }

    // Convierte el texto del EditText en un nombre de fichero seguro:
    // "Reunión" -> "Reunion"   |   "Lista compra" -> "Lista-compra"
    private fun limpiarNombre(texto: String): String {
        val sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}"), "")          // quita tildes, diéresis y la virgulilla de la ñ
        return sinTildes
            .replace(Regex("\\s+"), "-")           // los espacios pasan a ser guiones
            .replace(Regex("[^A-Za-z0-9-]"), "")   // se elimina cualquier otro símbolo
    }

    // Nombre del fichero: usuario + "_" + nombre de la nota. Ej: "Alejandro_Reunion.3gp"
    // Así dos usuarios distintos pueden tener una nota con el mismo nombre
    private fun archivoDeNota(nombre: String): String {
        return "${username}_${limpiarNombre(nombre)}.3gp"
    }

    // Ruta completa: /storage/emulated/0/Android/data/dev.danoglez.prctica7/files/<archivo>
    private fun rutaDeArchivo(archivo: String): String {
        val carpeta = getExternalFilesDir(null) ?: filesDir
        return File(carpeta, archivo).absolutePath
    }

    // ---------------------------------------------------------------------
    // 1. Grabar / Detener
    // ---------------------------------------------------------------------

    private fun iniciarGrabacion() {
        val nombre = leerNombreNota() ?: return

        if (!tienePermisoMicrofono()) {
            Toast.makeText(
                this,
                "Necesitas conceder el permiso de micrófono para grabar",
                Toast.LENGTH_LONG
            ).show()
            solicitarPermisos()
            return
        }

        // Si estaba sonando otra nota, la paramos antes de grabar
        detenerReproduccion()

        // Antes de grabar se calcula la ruta a partir del nombre escrito
        nombreNotaGrabando = nombre
        archivoGrabando = archivoDeNota(nombre)
        audioFilePath = rutaDeArchivo(archivoGrabando)

        // Si ya existía una nota con ese nombre se sustituye por la nueva
        val archivoAudio = File(audioFilePath)
        val sobrescribe = archivoAudio.exists()
        if (sobrescribe) {
            archivoAudio.delete()
        }

        mediaRecorder = crearMediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)           // Fuente de audio
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)   // Formato de salida
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)      // Codificador de audio
            setOutputFile(audioFilePath)                            // Ruta del archivo de salida
        }

        try {
            mediaRecorder?.prepare()   // Prepara el MediaRecorder
            mediaRecorder?.start()     // Inicia la grabación
            estadoTextView.text = if (sobrescribe) {
                "Grabando \"$nombre\"... (sustituye a la anterior)"
            } else {
                "Grabando \"$nombre\"..."
            }
            modoGrabando(true)
        } catch (e: Exception) {
            // IOException si no se puede crear el fichero,
            // IllegalStateException / RuntimeException si el micrófono está ocupado
            e.printStackTrace()
            mediaRecorder?.release()
            mediaRecorder = null
            estadoTextView.text = "No se ha podido iniciar la grabación"
        }
    }

    // Desde Android 12 (API 31) el constructor sin parámetros está obsoleto
    private fun crearMediaRecorder(): MediaRecorder {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(this)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
    }

    private fun detenerGrabacion() {
        val recorder = mediaRecorder ?: return

        // stop() lanza RuntimeException si se pulsa justo después de empezar (no hay audio)
        val grabacionCorrecta = try {
            recorder.stop()   // Detiene la grabación: el audio queda escrito en audioFilePath
            true
        } catch (e: RuntimeException) {
            false
        }
        recorder.release()    // Libera los recursos
        mediaRecorder = null
        modoGrabando(false)

        if (grabacionCorrecta) {
            guardarNotaEnBD(nombreNotaGrabando, archivoGrabando)
            cargarNotas()
            estadoTextView.text = "Nota \"$nombreNotaGrabando\" guardada en:\n$audioFilePath"
        } else {
            File(audioFilePath).delete()
            estadoTextView.text = "Grabación demasiado corta, no se ha guardado"
        }
    }

    // Activa / desactiva los controles según se esté grabando o no
    private fun modoGrabando(grabando: Boolean) {
        grabarButton.isEnabled = !grabando
        detenerButton.isEnabled = grabando
        reproducirButton.isEnabled = !grabando
        borrarButton.isEnabled = !grabando
        cerrarSesionButton.isEnabled = !grabando
        etNombreNota.isEnabled = !grabando
        lvNotas.isEnabled = !grabando
    }

    // ---------------------------------------------------------------------
    // 2. Reproducir grabación por nombre
    // ---------------------------------------------------------------------

    private fun reproducirGrabacion() {
        val nombre = leerNombreNota() ?: return
        audioFilePath = rutaDeArchivo(archivoDeNota(nombre))

        // Verificar si el archivo existe
        if (!File(audioFilePath).exists()) {
            estadoTextView.text = "No existe ninguna nota llamada \"$nombre\""
            return
        }

        // Si ya estaba sonando algo, se para antes de empezar
        detenerReproduccion()

        val player = MediaPlayer()
        try {
            player.setDataSource(audioFilePath)   // Configura la fuente de datos (archivo de audio)
            player.prepare()                      // Prepara el MediaPlayer
            // Cambia el estado del TextView cuando finaliza la reproducción
            player.setOnCompletionListener {
                estadoTextView.text = "Reproducción finalizada."
                detenerReproduccion()
            }
            player.start()                        // Inicia la reproducción
            mediaPlayer = player
            estadoTextView.text = "Reproduciendo \"$nombre\"..."
        } catch (e: IOException) {
            e.printStackTrace()
            player.release()
            estadoTextView.text = "No se ha podido reproducir \"$nombre\""
        }
    }

    // Para la reproducción (si la hay) y libera el MediaPlayer
    private fun detenerReproduccion() {
        mediaPlayer?.release()
        mediaPlayer = null
    }

    // ---------------------------------------------------------------------
    // 3. Borrar grabación por nombre
    // ---------------------------------------------------------------------

    private fun borrarGrabacion() {
        val nombre = leerNombreNota() ?: return
        val archivo = archivoDeNota(nombre)
        audioFilePath = rutaDeArchivo(archivo)

        val archivoAudio = File(audioFilePath)
        // Verificar si el archivo existe
        if (!archivoAudio.exists()) {
            // Por si quedara un registro huérfano en la BD, también se limpia
            borrarNotaDeBD(archivo)
            cargarNotas()
            estadoTextView.text = "No existe ninguna nota llamada \"$nombre\""
            return
        }

        // No borramos un audio mientras se está reproduciendo
        detenerReproduccion()

        // Intentar borrar el archivo
        val eliminado = archivoAudio.delete()
        if (eliminado) {
            borrarNotaDeBD(archivo)
            cargarNotas()
            etNombreNota.setText("")
            estadoTextView.text = "Nota \"$nombre\" borrada"
        } else {
            estadoTextView.text = "No se ha podido borrar \"$nombre\""
        }
    }

    // ---------------------------------------------------------------------
    // 4. Base de datos: relación usuario - nombre de nota
    // ---------------------------------------------------------------------

    private fun guardarNotaEnBD(nombre: String, archivo: String) {
        val admin = DatabaseHelper(this, "NotasVozBD", null, 1)
        val bd = admin.writableDatabase
        val registro = ContentValues()
        registro.put("usuario", username)
        registro.put("nombre", nombre)
        registro.put("archivo", archivo)
        // Si el usuario ya tenía esa nota (mismo fichero) se reemplaza la fila
        bd.insertWithOnConflict("notas", null, registro, SQLiteDatabase.CONFLICT_REPLACE)
        bd.close()
    }

    private fun borrarNotaDeBD(archivo: String) {
        val admin = DatabaseHelper(this, "NotasVozBD", null, 1)
        val bd = admin.writableDatabase
        bd.delete("notas", "usuario = ? and archivo = ?", arrayOf(username, archivo))
        bd.close()
    }

    // Carga en el ListView las notas del usuario logueado
    private fun cargarNotas() {
        nombresNotas.clear()
        val admin = DatabaseHelper(this, "NotasVozBD", null, 1)
        val bd = admin.readableDatabase
        val fila = bd.rawQuery(
            "select nombre from notas where usuario = ? order by nombre collate nocase",
            arrayOf(username)
        )
        while (fila.moveToNext()) {
            nombresNotas.add(fila.getString(0))
        }
        fila.close()
        bd.close()

        adaptador.notifyDataSetChanged()
        tvListaTitulo.text = if (nombresNotas.isEmpty()) {
            "Mis notas (todavía no tienes ninguna)"
        } else {
            "Mis notas (${nombresNotas.size})"
        }
    }

    // ---------------------------------------------------------------------
    // Sesión y ciclo de vida
    // ---------------------------------------------------------------------

    // Vuelve al login borrando la pila de actividades
    private fun cerrarSesion() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    // Si la app pasa a segundo plano (o se gira la pantalla) mientras se graba,
    // se detiene la grabación y se guarda lo grabado hasta ese momento
    override fun onStop() {
        super.onStop()
        if (mediaRecorder != null) {
            detenerGrabacion()
        }
        detenerReproduccion()
    }

    // Función para liberar recursos cuando la actividad se destruye
    override fun onDestroy() {
        super.onDestroy()
        mediaRecorder?.release()
        mediaRecorder = null
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
```

### Layouts (`res/layout`)

### `app/src/main/res/layout/activity_main.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    tools:context=".MainActivity">

    <TextView
        android:id="@+id/tvTitulo"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginBottom="48dp"
        android:text="Notas de voz"
        android:textSize="28sp"
        android:textStyle="bold"
        app:layout_constraintBottom_toTopOf="@+id/etUsername"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent" />

    <EditText
        android:id="@+id/etUsername"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:ems="10"
        android:hint="Usuario"
        android:inputType="text"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintVertical_bias="0.4" />

    <EditText
        android:id="@+id/etPassword"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="24dp"
        android:ems="10"
        android:hint="Contraseña"
        android:inputType="textPassword"
        app:layout_constraintEnd_toEndOf="@+id/etUsername"
        app:layout_constraintStart_toStartOf="@+id/etUsername"
        app:layout_constraintTop_toBottomOf="@+id/etUsername" />

    <Button
        android:id="@+id/btnLogin"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="32dp"
        android:text="Login"
        app:layout_constraintEnd_toStartOf="@+id/btnRegister"
        app:layout_constraintHorizontal_bias="0.5"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@+id/etPassword" />

    <Button
        android:id="@+id/btnRegister"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Registro"
        app:layout_constraintBottom_toBottomOf="@+id/btnLogin"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintHorizontal_bias="0.5"
        app:layout_constraintStart_toEndOf="@+id/btnLogin"
        app:layout_constraintTop_toTopOf="@+id/btnLogin" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### `app/src/main/res/layout/activity_notas.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<!-- Contenedor exterior: recibe desde Kotlin el hueco de las barras del sistema -->
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    tools:context=".NotasActivity">

    <!-- Contenedor interior: margen visual de 24dp alrededor de todo el contenido -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical"
        android:padding="24dp">

        <TextView
            android:id="@+id/tvUsuario"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center"
            android:text="Notas de voz"
            android:textSize="22sp"
            android:textStyle="bold" />

        <!-- 1. Nombre de la grabación -->
        <EditText
            android:id="@+id/etNombreNota"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:hint="Nombre de la nota (ej: Reunión)"
            android:inputType="text"
            android:maxLength="40"
            android:singleLine="true" />

        <!-- Fila 1: Grabar / Detener -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:orientation="horizontal">

            <Button
                android:id="@+id/btnGrabar"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginEnd="8dp"
                android:layout_weight="1"
                android:text="Grabar" />

            <Button
                android:id="@+id/btnDetener"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="8dp"
                android:layout_weight="1"
                android:text="Detener" />
        </LinearLayout>

        <!-- Fila 2: Reproducir / Borrar grabación -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal">

            <Button
                android:id="@+id/btnReproducir"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginEnd="8dp"
                android:layout_weight="1"
                android:text="Reproducir" />

            <Button
                android:id="@+id/btnBorrar"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="8dp"
                android:layout_weight="1"
                android:text="Borrar grabación" />
        </LinearLayout>

        <!-- Estado actual (grabando, reproduciendo, errores...) -->
        <TextView
            android:id="@+id/tvEstado"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:gravity="center"
            android:text="Escribe un nombre y pulsa Grabar"
            android:textSize="16sp" />

        <TextView
            android:id="@+id/tvListaTitulo"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="24dp"
            android:text="Mis notas"
            android:textSize="18sp"
            android:textStyle="bold" />

        <!-- Lista de notas del usuario (ocupa todo el espacio que sobra) -->
        <ListView
            android:id="@+id/lvNotas"
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1" />

        <Button
            android:id="@+id/btnCerrarSesion"
            style="@style/Widget.Material3.Button.OutlinedButton"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="Cerrar sesión" />
    </LinearLayout>

</LinearLayout>
```

### Recursos de `res/values`

Se incluye `strings.xml` (contiene el nombre de la aplicación, "Práctica 7"). Se omiten, por ser los generados por defecto por Android Studio: `values/themes.xml` y `values-night/themes.xml` (tema `Theme.Material3.DayNight.NoActionBar` sin personalizar, solo renombrado a `Theme.Práctica7`) y `values/colors.xml` (solo `black` y `white`, que no se usan en ninguna parte; lint los marca como `UnusedResources`). No existen `arrays.xml` ni `dimens.xml`.

### `app/src/main/res/values/strings.xml`

```xml
<resources>
    <string name="app_name">Práctica 7</string>
</resources>
```

### Otras carpetas de recursos (`res/xml`)

No existe `res/menu`. `res/xml` contiene los dos ficheros generados por Android Studio, sin modificar; se referencian desde el `<application>` del manifiesto.

### `app/src/main/res/xml/backup_rules.xml`

```xml
<?xml version="1.0" encoding="utf-8"?><!--
   Sample backup rules file; uncomment and customize as necessary.
   See https://developer.android.com/guide/topics/data/autobackup
   for details.
   Note: This file is ignored for devices older than API 31
   See https://developer.android.com/about/versions/12/backup-restore
-->
<full-backup-content>
    <!--
   <include domain="sharedpref" path="."/>
   <exclude domain="sharedpref" path="device.xml"/>
-->
</full-backup-content>
```

### `app/src/main/res/xml/data_extraction_rules.xml`

```xml
<?xml version="1.0" encoding="utf-8"?><!--
   Sample data extraction rules file; uncomment and customize as necessary.
   See https://developer.android.com/about/versions/12/backup-restore#xml-changes
   for details.
-->
<data-extraction-rules>
    <cloud-backup>
        <!-- TODO: Use <include> and <exclude> to control what is backed up.
        <include .../>
        <exclude .../>
        -->
    </cloud-backup>
    <!--
    <device-transfer>
        <include .../>
        <exclude .../>
    </device-transfer>
    -->
</data-extraction-rules>
```

### Manifiesto

### `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <!-- Permiso para acceder al micrófono (se pide también en tiempo de ejecución) -->
    <uses-permission android:name="android.permission.RECORD_AUDIO" />
    <!-- Solo hace falta en Android 9 o anterior; desde Android 10 la carpeta
         privada de la app (Android/data/<paquete>/files) no necesita permiso -->
    <uses-permission
        android:name="android.permission.WRITE_EXTERNAL_STORAGE"
        android:maxSdkVersion="28" />

    <application
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.Práctica7">

        <!-- Pantalla de Login: es la que se abre al lanzar la app -->
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />

                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <!-- Pantalla de grabación de notas de voz del usuario logueado -->
        <activity
            android:name=".NotasActivity"
            android:exported="false"
            android:windowSoftInputMode="adjustResize" />
    </application>

</manifest>
```

### Dependencias (`app/build.gradle.kts`, bloque `dependencies`)

```kotlin
dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
```

No se ha añadido ninguna dependencia aparte de las que crea la plantilla de Android Studio. Las versiones están en `gradle/libs.versions.toml`:

```toml
[versions]
agp = "9.4.1"
coreKtx = "1.19.1"
junit = "4.13.2"
junitVersion = "1.3.0"
espressoCore = "3.7.0"
appcompat = "1.8.0"
material = "1.14.0"
activityKtx = "1.13.0"
constraintlayout = "2.2.2"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }
androidx-appcompat = { group = "androidx.appcompat", name = "appcompat", version.ref = "appcompat" }
material = { group = "com.google.android.material", name = "material", version.ref = "material" }
androidx-activity-ktx = { group = "androidx.activity", name = "activity-ktx", version.ref = "activityKtx" }
androidx-constraintlayout = { group = "androidx.constraintlayout", name = "constraintlayout", version.ref = "constraintlayout" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
```

## 5. Análisis técnico

Rutas relativas a `app/src/main/`. Los números de línea corresponden al código de la sección 4.

### 5.1 Requisitos del enunciado y dónde se cumplen

1. **EditText para escribir el nombre de la grabación antes de iniciarla; después se pulsa Grabar.**
   - `res/layout/activity_notas.xml`: `EditText` `@+id/etNombreNota` (línea 29) y `Button` `@+id/btnGrabar` con texto "Grabar" (línea 46).
   - `NotasActivity.onCreate()`: `grabarButton.setOnClickListener { iniciarGrabacion() }` (línea 103).
   - `NotasActivity.leerNombreNota()` (línea 131): lee el texto, hace `trim()` y muestra un Toast si está vacío o no tiene letras ni números.
   - **Cubierto.**
2. **Antes de grabar, tomar el texto del EditText para nombrar el archivo y asignarlo a la variable `audioFilePath`.**
   - `NotasActivity.iniciarGrabacion()` (línea 174): `archivoGrabando = archivoDeNota(nombre)` y `audioFilePath = rutaDeArchivo(archivoGrabando)` (línea 193), antes de `prepare()`/`start()`.
   - Funciones auxiliares: `limpiarNombre()` (línea 150), `archivoDeNota()` (línea 160) y `rutaDeArchivo()` (línea 165).
   - **Cubierto.**
3. **Al pulsar Detener, el audio se graba en la ruta correspondiente.**
   - `activity_notas.xml`: `@+id/btnDetener`, con texto "Detener" (línea 54).
   - `NotasActivity.detenerGrabacion()` (línea 238): `recorder.stop()` (línea 243) y `release()`. Si va bien, llama a `guardarNotaEnBD()` y `cargarNotas()`.
   - **Cubierto.**
4. **Ejemplo de ruta: "Reunión" → `/storage/emulated/0/Android/data/tuapp/files/Reunion.3gp`.**
   - `rutaDeArchivo()` usa `getExternalFilesDir(null) ?: filesDir`. Ruta real comprobada en el emulador: `/storage/emulated/0/Android/data/dev.danoglez.prctica7/files/`.
   - `limpiarNombre()` quita las tildes con `Normalizer` y `\p{M}`, de modo que "Reunión" pasa a `Reunion`.
   - **Cubierto**, pero el nombre del fichero lleva el prefijo del usuario (ver requisito 10 y la incoherencia 5.3.d).
5. **Botón Reproducir que reproduce la nota cuyo nombre coincide con el escrito en el EditText.**
   - `activity_notas.xml`: `@+id/btnReproducir`, con texto "Reproducir" (línea 69).
   - `NotasActivity.reproducirGrabacion()` (línea 277): calcula `audioFilePath` (línea 279), comprueba `File(audioFilePath).exists()` (línea 282) y reproduce con `MediaPlayer` (`setDataSource`, `prepare`, `start`, `setOnCompletionListener`).
   - `detenerReproduccion()` (línea 310) libera el reproductor anterior.
   - **Cubierto.**
6. **Botón Borrar grabación que elimina el archivo de audio cuyo nombre coincide con el del EditText (código de ayuda: `File(audioFilePath)`, `exists()`, `delete()`).**
   - `activity_notas.xml`: `@+id/btnBorrar`, con texto "Borrar grabación" (línea 77).
   - `NotasActivity.borrarGrabacion()` (línea 319): `val archivoAudio = File(audioFilePath)`, `archivoAudio.exists()` (línea 326) y `val eliminado = archivoAudio.delete()` (línea 338). Después llama a `borrarNotaDeBD()` y `cargarNotas()`.
   - **Cubierto.**
7. **Pantalla de Login para que cada usuario acceda a sus notas de voz.**
   - `res/layout/activity_main.xml`: campos `etUsername` y `etPassword`, botones `btnLogin` y `btnRegister`.
   - `MainActivity.registrarUsuario()` (línea 41) y `MainActivity.iniciarSesion()` (línea 81).
   - Cada usuario solo accede a sus notas por dos vías: `NotasActivity.cargarNotas()` (línea 373) filtra con `where usuario = ?`, y `archivoDeNota()` antepone el usuario al nombre del fichero.
   - **Cubierto.**
8. **Tabla con los usuarios dados de alta.**
   - `DatabaseHelper.onCreate()` (línea 20): `create table usuarios(id, username unique collate nocase, password)` (línea 24).
   - Se inserta en `MainActivity.registrarUsuario()` con `bd.insert("usuarios", ...)`.
   - **Cubierto.**
9. **Tabla con la relación Usuario - Nombre de nota.**
   - `DatabaseHelper.onCreate()`: `create table notas(id, usuario, nombre, archivo, unique(usuario, archivo), foreign key(usuario) references usuarios(username) on delete cascade)` (línea 35). `onConfigure()` (línea 15) activa las claves foráneas.
   - Escritura: `NotasActivity.guardarNotaEnBD()` (línea 353) con `insertWithOnConflict(..., CONFLICT_REPLACE)` (línea 361).
   - Borrado y lectura: `borrarNotaDeBD()` (línea 365) y `cargarNotas()` (línea 373).
   - **Cubierto.**
10. **(Recomendación) Guardar las notas con nombre del EditText + nombre de usuario, para que distintos usuarios puedan usar el mismo nombre. Ejemplo: `.../files/AlejandroReunion.3gp`.**
    - `NotasActivity.archivoDeNota()`: `"${username}_${limpiarNombre(nombre)}.3gp"`, que produce `Alejandro_Reunion.3gp` (con guion bajo).
    - **Cubierto, con diferencia en el formato** (ver 5.3.d).
11. **Informe en PDF con el código fuente completo y la explicación de cada sección del código (fichero "Java" y XML).**
    - No es código, así que no lo cumple ningún fichero.
    - En el proyecto ya existen dos informes generados en esta sesión: `Práctica 7 - Notas de voz.pdf` (raíz de `Prctica7/`, creado con `generate_pdf.py`) y `docs/Practica7_NotasDeVoz.docx` (creado con `generate_docx.py` a partir de la plantilla de la Práctica 6; pendiente de revisión final).

### 5.2 Flujo de navegación

- **Actividad de arranque (LAUNCHER):** `MainActivity`. El `AndroidManifest.xml` le asigna el `intent-filter` con `android.intent.action.MAIN` y `android.intent.category.LAUNCHER`, y `android:exported="true"`.
- **`NotasActivity`:** `android:exported="false"`, sin `intent-filter`.
- **Intent 1, login correcto:** `MainActivity.iniciarSesion()`, líneas 104-107.
  - Crea `Intent(this, NotasActivity::class.java)`.
  - Añade el extra `intent.putExtra("USERNAME", usernameBD)`, donde `usernameBD` es un `String` leído de la BD con `fila.getString(0)`, es decir, el nombre con las mayúsculas tal y como se registró.
  - Después llama a `startActivity(intent)` y `finish()`.
- **Recepción:** `NotasActivity.onCreate()`, línea 68: `username = intent.getStringExtra("USERNAME") ?: ""`. Si queda vacío, llama a `cerrarSesion()` y sale.
- **Intent 2, cerrar sesión:** `NotasActivity.cerrarSesion()`, líneas 401-404.
  - Crea `Intent(this, MainActivity::class.java)` con `intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK`.
  - Llama a `startActivity(intent)` y `finish()`. No lleva extras.
  - Se dispara desde `btnCerrarSesion` y, como salvaguarda, desde `onCreate` si no llega el usuario.
- **Única clave de extra en la app:** `"USERNAME"` (tipo `String`).
- **Permisos:** `NotasActivity.solicitarPermisos()` (línea 117) llama a `ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 0)`.
  - No se sobrescribe `onRequestPermissionsResult`.
  - El permiso se vuelve a comprobar en `iniciarGrabacion()` con `tienePermisoMicrofono()`.
- **Botón Atrás en `NotasActivity`:** como el login se cerró con `finish()`, la pila solo contiene `NotasActivity` y Atrás sale de la aplicación. No hay código propio para Atrás.

### 5.3 Errores, avisos, código no usado e incoherencias

**Compilación:** sin errores y sin avisos del compilador de Kotlin (ver 5.4).

**Lint (`./gradlew lintDebug`)**: 0 errores. Avisos:

| Regla | Fichero | Nº | Detalle |
|---|---|---|---|
| `SetTextI18n` | `NotasActivity.kt` | 21 | Textos concatenados asignados a `TextView.text` sin recursos de cadena. |
| `HardcodedText` | `activity_main.xml` / `activity_notas.xml` | 5 / 9 | Textos escritos directamente en el XML en lugar de `@string/...`. |
| `ButtonStyle` | `activity_notas.xml` líneas 45, 53, 68, 76 | 4 | Sugiere botones sin borde en barras de botones (las dos filas de botones). |
| `UselessParent` | `activity_notas.xml` línea 12 | 1 | El `LinearLayout` interior se considera innecesario. Está puesto a propósito: el exterior recibe el padding de las barras del sistema y el interior el `padding="24dp"` (lo explica el comentario de la línea 10). |
| `Autofill` | `activity_main.xml` líneas 22 y 35; `activity_notas.xml` línea 28 | 3 | Falta `android:autofillHints` en los `EditText`. |
| `UnusedResources` | `res/values/colors.xml` líneas 3-4 | 2 | `R.color.black` y `R.color.white` no se usan. |
| `AndroidGradlePluginVersion` | `gradle-wrapper.properties`, `libs.versions.toml` | 2 | Hay versiones más nuevas de Gradle (9.9.2) y del AGP (9.5.2). |

**Código y recursos no usados:**

- Todas las funciones declaradas se llaman desde algún punto. `DatabaseHelper.onUpgrade()` no se invoca directamente: es un callback del sistema que solo se ejecutaría si cambiara la versión de la BD, que siempre es `1`.
- Todos los `R.id` usados en Kotlin existen en los layouts. El único id de layout que no se referencia desde Kotlin es `@+id/tvTitulo` (`activity_main.xml`, línea 11), el título estático "Notas de voz"; no es un error.
- `values/colors.xml` (`black`, `white`) no se usa.
- El nombre y la versión de la BD (`DatabaseHelper(this, "NotasVozBD", null, 1)`) están repetidos en 5 sitios, sin constante: `MainActivity.kt` líneas 60 y 90, y `NotasActivity.kt` líneas 354, 366 y 375.

**Incoherencias o diferencias respecto al enunciado y a la actividad guiada:**

- **a.** El enunciado habla del "fichero Java"; el proyecto está en Kotlin, igual que el código de la actividad guiada.
- **b.** La actividad guiada declara y pide en tiempo de ejecución `WRITE_EXTERNAL_STORAGE`. Aquí:
  - el manifiesto lo declara con `android:maxSdkVersion="28"`;
  - en tiempo de ejecución solo se pide `RECORD_AUDIO`;
  - los ficheros se guardan en la carpeta propia de la app (`getExternalFilesDir`), que no necesita ese permiso.
- **c.** La actividad guiada guardaba en `externalCacheDir` (`grabacion.3gp`). Aquí se usa `getExternalFilesDir(null)`, que coincide con la ruta `.../Android/data/<app>/files/` del enunciado.
- **d.** Nombre del fichero:
  - El enunciado propone `AlejandroReunion.3gp` (usuario + nombre, sin separador, con "podría ser" / "Se recomienda").
  - El código genera `Alejandro_Reunion.3gp`. El comentario de `archivoDeNota()` explica: "Así dos usuarios distintos pueden tener una nota con el mismo nombre".
  - Los ejemplos de los requisitos 1 y 2 del enunciado (`.../files/Reunion.3gp`) no llevan prefijo de usuario. En la app todas las notas lo llevan, porque se aplica el requisito 4.
- **e.** Textos de los botones:
  - El texto de la actividad guiada da las etiquetas "Grabar", "Detener Grabación" y "Reproducir Grabación"; su captura muestra "GRABAR AUDIO", "DETENER GRABACION" y "REPRODUCIR GRABACION".
  - La práctica usa "Grabar", "Detener", "Reproducir" y "Borrar grabación", que son los nombres del enunciado de la P7.
- **f.** Comportamientos que el enunciado no pide (no son errores, pero un informe no debería presentarlos como requisitos):
  - Validación del nombre de usuario con `Regex("[A-Za-z0-9]{3,20}")`.
  - `ListView` con las notas del usuario; al pulsar una se copia su nombre en el `EditText`.
  - Botón "Cerrar sesión".
  - Si se graba con un nombre que ya existe, se borra el fichero anterior y se sustituye; el estado muestra "(sustituye a la anterior)".
  - Si `stop()` falla porque la grabación es demasiado corta, se borra el fichero y se muestra "Grabación demasiado corta, no se ha guardado".
  - `onStop()` detiene y guarda una grabación en curso (al salir de la app o girar la pantalla).
  - Desactivación de botones durante la grabación (`modoGrabando()`).
  - `MediaRecorder(this)` en API 31+ y `MediaRecorder()` en versiones anteriores.
- **g.** Las contraseñas se guardan en texto plano en la tabla `usuarios`, columna `password`. El enunciado no dice nada al respecto.

### 5.4 Compilación

- Comando: `./gradlew assembleDebug --rerun-tasks` desde `Prctica7/`, con el JDK de Android Studio (`JAVA_HOME=/Applications/Android Studio.app/Contents/jbr/Contents/Home`) y `--rerun-tasks` para forzar la recompilación y que salgan todos los avisos.
- Resultado: **`BUILD SUCCESSFUL`**, 34 tareas ejecutadas, incluida `:app:compileDebugKotlin`, con 0 errores y 0 avisos (`w:`) del compilador.
- APK generado: `app/build/outputs/apk/debug/app-debug.apk`.
- Prueba en el emulador (Medium Phone, API 37), hecha antes en esta sesión: registro, login, grabar, detener, reproducir, borrar, segundo usuario con el mismo nombre de nota y giro de pantalla durante la grabación. Todo funcionó; ficheros y filas de BD comprobados con `adb`.

## 6. Capturas

Ya existen en `Prctica7/docs/capturas/` (tomadas en el emulador con el usuario "Maria"):

- `01_login.png`: login con el usuario escrito.
- `02_grabando.png`: grabando "Lista compra".
- `03_guardada.png`: nota guardada, con la ruta `Maria_Lista-compra.3gp`.
- `04_reproduciendo.png`: reproduciendo "Reunion".
- `05_no_existe.png`: "No existe ninguna nota llamada "Vacaciones"".
- `06_borrada.png`: "Nota "Giro" borrada".

Lista completa de capturas sugeridas para demostrar cada funcionalidad (una por línea; las marcadas con ✔ ya están cubiertas por las existentes):

- `01_login_inicial.png`: pantalla de login vacía al abrir la app (título "Notas de voz", Usuario, Contraseña, Login, Registro).
- `02_registro_usuario_invalido.png`: Toast "El usuario debe tener de 3 a 20 letras o números (sin tildes ni espacios)" al registrar, por ejemplo, "Al".
- `03_registro_correcto.png`: Toast "Usuario registrado correctamente. Ya puedes hacer login".
- `04_registro_duplicado.png`: Toast "Error: el usuario ya existe" al repetir el registro.
- `05_login_incorrecto.png`: Toast "Usuario o contraseña incorrectos".
- `06_permiso_microfono.png`: diálogo del sistema pidiendo el permiso de micrófono al entrar por primera vez en la pantalla de notas.
- `07_notas_sin_grabaciones.png`: pantalla de notas recién iniciada la sesión, con "Notas de voz de <usuario>" y "Mis notas (todavía no tienes ninguna)".
- `08_grabar_sin_nombre.png`: Toast "Escribe primero el nombre de la nota" al pulsar Grabar con el campo vacío.
- `09_grabando.png` ✔ (`02_grabando.png`): estado "Grabando "<nombre>"..." con solo Detener activo.
- `10_nota_guardada.png` ✔ (`03_guardada.png`): estado "Nota "<nombre>" guardada en: ..." con la ruta del `.3gp` y la nota en la lista.
- `11_ficheros_en_almacenamiento.png`: Device Explorer de Android Studio en `/storage/emulated/0/Android/data/dev.danoglez.prctica7/files/`, con los `.3gp` y el prefijo del usuario. Demuestra la ruta del enunciado.
- `12_reproduciendo.png` ✔ (`04_reproduciendo.png`): estado "Reproduciendo "<nombre>"...".
- `13_reproduccion_finalizada.png`: estado "Reproducción finalizada." al acabar el audio.
- `14_reproducir_inexistente.png` ✔ (`05_no_existe.png`): estado "No existe ninguna nota llamada "<nombre>"".
- `15_borrar_grabacion.png` ✔ (`06_borrada.png`): estado "Nota "<nombre>" borrada" y lista actualizada.
- `16_sobrescribir_nota.png`: estado "Grabando "<nombre>"... (sustituye a la anterior)" al grabar con un nombre existente.
- `17_mismo_nombre_otro_usuario.png`: un segundo usuario graba una nota con el mismo nombre que otro. Estado con la ruta `<usuario2>_<nombre>.3gp`; se puede combinar con la captura 11 mostrando los dos ficheros.
- `18_seleccion_desde_lista.png`: al pulsar una nota de "Mis notas", su nombre aparece en el campo de texto.
- `19_cerrar_sesion.png`: vuelta a la pantalla de login tras pulsar "Cerrar sesión".
- `20_base_de_datos.png` (opcional): App Inspection, Database Inspector de Android Studio, con las tablas `usuarios` y `notas` de `NotasVozBD`.
