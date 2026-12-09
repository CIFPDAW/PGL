package dev.danoglez.stockify.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import dev.danoglez.stockify.R
import dev.danoglez.stockify.datos.UsuarioDao
import dev.danoglez.stockify.databinding.ActivityLoginBinding
import dev.danoglez.stockify.util.Sesion
import dev.danoglez.stockify.util.Tema
import dev.danoglez.stockify.util.ajustarBarras
import kotlin.concurrent.thread

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var dao: UsuarioDao
    private lateinit var sesion: Sesion

    // Si el registro va bien, rellenamos el usuario y avisamos
    private val lanzarRegistro = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == RESULT_OK) {
            val username = resultado.data?.getStringExtra(RegistroActivity.EXTRA_USERNAME)
            if (!username.isNullOrEmpty()) {
                binding.etUsuario.setText(username)
            }
            binding.tilUsuario.error = null
            binding.tilContrasena.error = null
            Toast.makeText(this, R.string.registro_correcto, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.ajustarBarras()

        dao = UsuarioDao(this)
        sesion = Sesion(this)

        // Si ya hay sesión válida, saltamos al inventario
        val idGuardado = sesion.idUsuario()
        if (idGuardado != -1L) {
            val usuario = dao.buscarPorId(idGuardado)
            if (usuario != null) {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
                return
            }
            // Id huérfano: limpiamos la sesión
            sesion.cerrar()
        }

        binding.btnEntrar.setOnClickListener { entrar() }
        binding.btnIrRegistro.setOnClickListener {
            lanzarRegistro.launch(Intent(this, RegistroActivity::class.java))
        }
    }

    private fun entrar() {
        // Limpiamos errores anteriores
        binding.tilUsuario.error = null
        binding.tilContrasena.error = null

        val usuario = binding.etUsuario.text?.toString()?.trim().orEmpty()
        // La contraseña no se recorta: los espacios pueden ser parte de ella
        val contrasena = binding.etContrasena.text?.toString().orEmpty()

        var hayError = false
        if (usuario.isEmpty()) {
            binding.tilUsuario.error = getString(R.string.error_campo_obligatorio)
            hayError = true
        }
        if (contrasena.isEmpty()) {
            binding.tilContrasena.error = getString(R.string.error_campo_obligatorio)
            hayError = true
        }
        if (hayError) return

        mostrarCarga(true)
        thread {
            val resultado = dao.comprobarLogin(usuario, contrasena)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                mostrarCarga(false)
                if (resultado != null) {
                    sesion.guardar(resultado.id)
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    // Tras finish: aplica el tema del usuario sin parpadeo en Login
                    Tema.aplicar(resultado.tema)
                } else {
                    binding.tilContrasena.error = getString(R.string.error_login)
                }
            }
        }
    }

    private fun mostrarCarga(cargando: Boolean) {
        binding.pbCargando.visibility = if (cargando) View.VISIBLE else View.GONE
        binding.btnEntrar.isEnabled = !cargando
        binding.btnIrRegistro.isEnabled = !cargando
    }
}
