package dev.danoglez.stockify.ui

import android.Manifest
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import dev.danoglez.stockify.R
import dev.danoglez.stockify.datos.MovimientoDao
import dev.danoglez.stockify.datos.ProductoDao
import dev.danoglez.stockify.datos.TipoMovimiento
import dev.danoglez.stockify.datos.Usuario
import dev.danoglez.stockify.databinding.ActivityMovimientoFormBinding
import dev.danoglez.stockify.util.Avisos
import dev.danoglez.stockify.util.Stock
import dev.danoglez.stockify.util.ajustarBarras
import dev.danoglez.stockify.util.usuarioLogueado

class MovimientoFormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PRODUCTO_ID = "producto_id"
    }

    private lateinit var binding: ActivityMovimientoFormBinding
    private lateinit var productoDao: ProductoDao
    private lateinit var movimientoDao: MovimientoDao
    private var usuario: Usuario? = null
    private var productoId: Long = -1L

    // Ignoramos la respuesta: el movimiento se puede guardar igual.
    // Android deja de preguntar tras dos denegaciones.
    private val pedirPermisoAvisos = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* sin acción */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMovimientoFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.ajustarBarras()

        usuario = usuarioLogueado() ?: return
        productoDao = ProductoDao(this)
        movimientoDao = MovimientoDao(this)

        productoId = intent.getLongExtra(EXTRA_PRODUCTO_ID, -1L)
        val producto = productoDao.obtener(usuario!!.id, productoId)
        if (producto == null) {
            finish()
            return
        }

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.tvNombre.text = producto.nombre
        binding.tvStock.text = getString(R.string.producto_stock, producto.stock)

        binding.rgTipo.setOnCheckedChangeListener { _, _ ->
            binding.tilCantidad.error = null
            actualizarHintCantidad()
        }

        binding.btnGuardar.setOnClickListener { guardar() }

        // Solo la primera vez: si quiere avisos y falta el permiso, lo pedimos
        if (savedInstanceState == null &&
            usuario!!.avisos &&
            !Avisos.tienePermiso(this)
        ) {
            pedirPermisoAvisos.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        // RadioGroup restaura su selección en onRestoreInstanceState;
        // el hint se aplica aquí para que quede bien tras rotar
        actualizarHintCantidad()
    }

    private fun actualizarHintCantidad() {
        binding.tilCantidad.hint = getString(
            if (tipoSeleccionado() == TipoMovimiento.AJUSTE) {
                R.string.hint_stock_real
            } else {
                R.string.hint_cantidad
            }
        )
    }

    private fun tipoSeleccionado(): TipoMovimiento {
        return when (binding.rgTipo.checkedRadioButtonId) {
            R.id.rbSalida -> TipoMovimiento.SALIDA
            R.id.rbAjuste -> TipoMovimiento.AJUSTE
            else -> TipoMovimiento.ENTRADA
        }
    }

    private fun guardar() {
        val user = usuario ?: return
        binding.tilCantidad.error = null

        val texto = binding.etCantidad.text?.toString().orEmpty().trim()
        if (texto.isEmpty()) {
            binding.tilCantidad.error = getString(R.string.error_campo_obligatorio)
            return
        }

        val cantidad = texto.toIntOrNull()
        if (cantidad == null) {
            binding.tilCantidad.error = getString(R.string.error_cantidad)
            return
        }

        val tipo = tipoSeleccionado()
        // Stock fresco por si cambió mientras la pantalla estaba abierta
        val producto = productoDao.obtener(user.id, productoId)
        if (producto == null) {
            finish()
            return
        }

        val error = Stock.comprobar(tipo, producto.stock, cantidad)
        if (error != null) {
            binding.tilCantidad.error = mensajeError(error, producto.stock)
            return
        }

        val motivo = binding.etMotivo.text?.toString().orEmpty().trim()
            .ifEmpty { null }

        val ok = movimientoDao.registrar(
            usuarioId = user.id,
            productoId = productoId,
            tipo = tipo,
            cantidad = cantidad,
            motivo = motivo
        )
        if (!ok) {
            Toast.makeText(this, R.string.error_guardar, Toast.LENGTH_LONG).show()
            return
        }

        val posterior = Stock.resultado(tipo, producto.stock, cantidad)
        if (posterior > producto.stock) {
            // Se ha repuesto: el aviso anterior ya no dice la verdad
            Avisos.cancelar(this, productoId)
        } else if (user.avisos) {
            val aviso = Stock.aviso(producto.stock, posterior, producto.stockMinimo)
            if (aviso != null) {
                Avisos.mostrar(this, productoId, producto.nombre, aviso, posterior)
            }
        }

        Toast.makeText(this, R.string.movimiento_guardado, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun mensajeError(error: Stock.Error, stockActual: Int): String {
        return when (error) {
            Stock.Error.CANTIDAD -> {
                if (tipoSeleccionado() == TipoMovimiento.AJUSTE) {
                    getString(R.string.error_cantidad)
                } else {
                    getString(R.string.error_cantidad_positiva)
                }
            }
            Stock.Error.SIN_EXISTENCIAS ->
                getString(R.string.error_sin_existencias, stockActual)
            Stock.Error.MAXIMO_SUPERADO ->
                getString(R.string.error_stock_maximo, Stock.MAXIMO)
            Stock.Error.AJUSTE_IGUAL ->
                getString(R.string.error_ajuste_igual)
        }
    }
}
