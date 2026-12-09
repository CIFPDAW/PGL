package dev.danoglez.stockify.ui

import android.Manifest
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import dev.danoglez.stockify.R
import dev.danoglez.stockify.datos.Usuario
import dev.danoglez.stockify.datos.UsuarioDao
import dev.danoglez.stockify.databinding.ActivityPerfilBinding
import dev.danoglez.stockify.util.Avisos
import dev.danoglez.stockify.util.Tema
import dev.danoglez.stockify.util.Validaciones
import dev.danoglez.stockify.util.ajustarBarras
import dev.danoglez.stockify.util.cerrarSesion
import dev.danoglez.stockify.util.usuarioLogueado
import kotlin.concurrent.thread

class PerfilActivity : AppCompatActivity() {

    // Mismo orden que opciones_moneda en arrays.xml
    private val codigosMoneda = listOf("EUR", "USD", "GBP")

    private lateinit var binding: ActivityPerfilBinding
    private lateinit var dao: UsuarioDao
    private lateinit var usuario: Usuario

    private val pedirPermisoAvisos = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (!concedido) {
            Toast.makeText(this, R.string.error_permiso_avisos, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPerfilBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.ajustarBarras()

        // Sin sesión válida no cableamos nada
        usuario = usuarioLogueado() ?: run { return }
        dao = UsuarioDao(this)

        binding.toolbar.setNavigationOnClickListener { finish() }

        // Solo en onCreate: tras rotación Android restaura ediciones no guardadas
        rellenarCampos()

        binding.btnGuardar.setOnClickListener { guardarPerfil() }
        binding.btnCambiarContrasena.setOnClickListener { cambiarContrasena() }
        binding.btnCerrarSesion.setOnClickListener { cerrarSesion() }
    }

    private fun rellenarCampos() {
        binding.tvUsername.text = getString(R.string.perfil_username, usuario.username)
        binding.etNombre.setText(usuario.nombre)

        when (usuario.tema) {
            Tema.CLARO -> binding.rbTemaClaro.isChecked = true
            Tema.OSCURO -> binding.rbTemaOscuro.isChecked = true
            else -> binding.rbTemaSistema.isChecked = true
        }

        binding.spMoneda.setSelection(
            codigosMoneda.indexOf(usuario.moneda).coerceAtLeast(0)
        )
        binding.swAvisos.isChecked = usuario.avisos
    }

    private fun temaSeleccionado(): String {
        return when (binding.rgTema.checkedRadioButtonId) {
            binding.rbTemaClaro.id -> Tema.CLARO
            binding.rbTemaOscuro.id -> Tema.OSCURO
            else -> Tema.SISTEMA
        }
    }

    private fun guardarPerfil() {
        binding.tilNombre.error = null

        val nombre = binding.etNombre.text?.toString()?.trim().orEmpty()
        if (nombre.isEmpty()) {
            binding.tilNombre.error = getString(R.string.error_campo_obligatorio)
            return
        }

        val moneda = codigosMoneda[binding.spMoneda.selectedItemPosition]
        val tema = temaSeleccionado()
        val avisos = binding.swAvisos.isChecked

        dao.actualizarPerfil(usuario.id, nombre, moneda, tema, avisos)
        Toast.makeText(this, R.string.perfil_guardado, Toast.LENGTH_SHORT).show()

        if (!avisos) {
            Avisos.cancelarTodos(this)
        }
        // Pedimos el permiso antes de aplicar el tema: si recreate, el launcher ya está registrado
        if (avisos && !Avisos.tienePermiso(this)) {
            pedirPermisoAvisos.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        Tema.aplicar(tema)
    }

    private fun cambiarContrasena() {
        binding.tilActual.error = null
        binding.tilNueva.error = null
        binding.tilRepetir.error = null

        // Contraseñas sin trim: los espacios cuentan
        val actual = binding.etActual.text?.toString().orEmpty()
        val nueva = binding.etNueva.text?.toString().orEmpty()
        val repetir = binding.etRepetir.text?.toString().orEmpty()

        var hayError = false

        if (actual.isEmpty()) {
            binding.tilActual.error = getString(R.string.error_campo_obligatorio)
            hayError = true
        }
        if (nueva.isEmpty()) {
            binding.tilNueva.error = getString(R.string.error_campo_obligatorio)
            hayError = true
        } else if (!Validaciones.contrasenaValida(nueva)) {
            binding.tilNueva.error = getString(R.string.error_contrasena_formato)
            hayError = true
        } else if (nueva == actual) {
            binding.tilNueva.error = getString(R.string.error_contrasena_igual)
            hayError = true
        }
        if (repetir.isEmpty()) {
            binding.tilRepetir.error = getString(R.string.error_campo_obligatorio)
            hayError = true
        } else if (nueva != repetir) {
            binding.tilRepetir.error = getString(R.string.error_contrasenas_distintas)
            hayError = true
        }

        if (hayError) return

        mostrarCargaContrasena(true)
        thread {
            val ok = dao.cambiarContrasena(usuario.id, actual, nueva)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                mostrarCargaContrasena(false)
                if (ok) {
                    binding.etActual.text = null
                    binding.etNueva.text = null
                    binding.etRepetir.text = null
                    Toast.makeText(this, R.string.contrasena_cambiada, Toast.LENGTH_SHORT).show()
                } else {
                    binding.tilActual.error = getString(R.string.error_contrasena_actual)
                }
            }
        }
    }

    private fun mostrarCargaContrasena(cargando: Boolean) {
        binding.pbCargando.visibility = if (cargando) View.VISIBLE else View.GONE
        binding.btnCambiarContrasena.isEnabled = !cargando
    }
}
