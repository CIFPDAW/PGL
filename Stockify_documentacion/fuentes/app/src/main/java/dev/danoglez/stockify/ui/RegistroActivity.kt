package dev.danoglez.stockify.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import dev.danoglez.stockify.R
import dev.danoglez.stockify.datos.UsuarioDao
import dev.danoglez.stockify.databinding.ActivityRegistroBinding
import dev.danoglez.stockify.util.Validaciones
import dev.danoglez.stockify.util.ajustarBarras
import kotlin.concurrent.thread

class RegistroActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_USERNAME = "USERNAME"
    }

    private lateinit var binding: ActivityRegistroBinding
    private lateinit var dao: UsuarioDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegistroBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.ajustarBarras()

        dao = UsuarioDao(this)

        binding.btnRegistrar.setOnClickListener { registrar() }
        binding.btnVolver.setOnClickListener { finish() }
    }

    private fun registrar() {
        binding.tilNombre.error = null
        binding.tilUsuario.error = null
        binding.tilContrasena.error = null
        binding.tilRepetir.error = null

        val nombre = binding.etNombre.text?.toString()?.trim().orEmpty()
        val usuario = binding.etUsuario.text?.toString()?.trim().orEmpty()
        // Contraseñas sin trim: un espacio al final cuenta
        val contrasena = binding.etContrasena.text?.toString().orEmpty()
        val repetir = binding.etRepetir.text?.toString().orEmpty()

        var hayError = false

        if (nombre.isEmpty()) {
            binding.tilNombre.error = getString(R.string.error_campo_obligatorio)
            hayError = true
        }

        if (usuario.isEmpty()) {
            binding.tilUsuario.error = getString(R.string.error_campo_obligatorio)
            hayError = true
        } else if (!Validaciones.usuarioValido(usuario)) {
            binding.tilUsuario.error = getString(R.string.error_usuario_formato)
            hayError = true
        }

        if (contrasena.isEmpty()) {
            binding.tilContrasena.error = getString(R.string.error_campo_obligatorio)
            hayError = true
        } else if (!Validaciones.contrasenaValida(contrasena)) {
            binding.tilContrasena.error = getString(R.string.error_contrasena_formato)
            hayError = true
        }

        if (repetir.isEmpty()) {
            binding.tilRepetir.error = getString(R.string.error_campo_obligatorio)
            hayError = true
        } else if (contrasena != repetir) {
            binding.tilRepetir.error = getString(R.string.error_contrasenas_distintas)
            hayError = true
        }

        if (hayError) return

        mostrarCarga(true)
        thread {
            val id = dao.registrar(usuario, nombre, contrasena)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                mostrarCarga(false)
                if (id == -1L) {
                    binding.tilUsuario.error = getString(R.string.error_usuario_existe)
                } else {
                    val datos = Intent().putExtra(EXTRA_USERNAME, usuario)
                    setResult(RESULT_OK, datos)
                    finish()
                }
            }
        }
    }

    private fun mostrarCarga(cargando: Boolean) {
        binding.pbCargando.visibility = if (cargando) View.VISIBLE else View.GONE
        binding.btnRegistrar.isEnabled = !cargando
        binding.btnVolver.isEnabled = !cargando
    }
}
