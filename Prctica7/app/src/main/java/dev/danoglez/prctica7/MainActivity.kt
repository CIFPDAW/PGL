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
