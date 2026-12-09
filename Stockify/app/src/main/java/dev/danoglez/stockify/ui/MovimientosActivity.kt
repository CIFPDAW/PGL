package dev.danoglez.stockify.ui

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import dev.danoglez.stockify.R
import dev.danoglez.stockify.datos.MovimientoDao
import dev.danoglez.stockify.datos.TipoMovimiento
import dev.danoglez.stockify.datos.Usuario
import dev.danoglez.stockify.databinding.ActivityMovimientosBinding
import dev.danoglez.stockify.util.ajustarBarras
import dev.danoglez.stockify.util.usuarioLogueado

class MovimientosActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PRODUCTO_ID = "producto_id"
        const val EXTRA_PRODUCTO_NOMBRE = "producto_nombre"
    }

    private lateinit var binding: ActivityMovimientosBinding
    private lateinit var dao: MovimientoDao
    private lateinit var adapter: MovimientoAdapter
    private var usuario: Usuario? = null

    private var productoIdFiltro: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMovimientosBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.ajustarBarras()

        usuario = usuarioLogueado() ?: return
        dao = MovimientoDao(this)

        if (intent.hasExtra(EXTRA_PRODUCTO_ID)) {
            productoIdFiltro = intent.getLongExtra(EXTRA_PRODUCTO_ID, -1L)
                .takeIf { it >= 0 }
        }
        val nombreProducto = intent.getStringExtra(EXTRA_PRODUCTO_NOMBRE)

        binding.toolbar.title = nombreProducto
            ?: getString(R.string.titulo_movimientos)
        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = MovimientoAdapter()
        binding.rvMovimientos.adapter = adapter

        // spTipo ya tiene android:entries="@array/opciones_tipo"
        binding.spTipo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                cargar()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    override fun onResume() {
        super.onResume()
        if (usuario == null) return
        cargar()
    }

    private fun cargar() {
        val user = usuario ?: return

        // Posición 0 = todos; luego el mismo orden que TipoMovimiento
        val tipo = when (binding.spTipo.selectedItemPosition) {
            1 -> TipoMovimiento.ENTRADA
            2 -> TipoMovimiento.SALIDA
            3 -> TipoMovimiento.AJUSTE
            else -> null
        }

        val lista = dao.listar(
            usuarioId = user.id,
            productoId = productoIdFiltro,
            tipo = tipo
        )
        adapter.actualizar(lista)

        if (lista.isEmpty()) {
            binding.tvVacio.visibility = View.VISIBLE
            binding.tvVacio.setText(
                if (tipo != null) {
                    R.string.movimientos_sin_resultados
                } else {
                    R.string.movimientos_vacio
                }
            )
        } else {
            binding.tvVacio.visibility = View.GONE
        }
    }
}
