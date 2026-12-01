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
