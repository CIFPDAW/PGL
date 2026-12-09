package dev.danoglez.stockify.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import dev.danoglez.stockify.R
import dev.danoglez.stockify.datos.CategoriaDao
import dev.danoglez.stockify.datos.EstadoStock
import dev.danoglez.stockify.datos.ProductoDao
import dev.danoglez.stockify.datos.Usuario
import dev.danoglez.stockify.databinding.ActivityProductosBinding
import dev.danoglez.stockify.util.ajustarBarras
import dev.danoglez.stockify.util.usuarioLogueado

class ProductosActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PROVEEDOR_ID = "proveedor_id"
        const val EXTRA_PROVEEDOR_NOMBRE = "proveedor_nombre"
    }

    private lateinit var binding: ActivityProductosBinding
    private lateinit var dao: ProductoDao
    private lateinit var categoriaDao: CategoriaDao
    private lateinit var adapter: ProductoAdapter
    private var usuario: Usuario? = null

    private var proveedorIdFiltro: Long? = null
    private var proveedorNombreFiltro: String? = null

    // Paralelo a las opciones del spinner (null = todas)
    private val idsCategoria = mutableListOf<Long?>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityProductosBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.ajustarBarras()

        usuario = usuarioLogueado() ?: return
        dao = ProductoDao(this)
        categoriaDao = CategoriaDao(this)

        if (intent.hasExtra(EXTRA_PROVEEDOR_ID)) {
            proveedorIdFiltro = intent.getLongExtra(EXTRA_PROVEEDOR_ID, -1L).takeIf { it >= 0 }
            proveedorNombreFiltro = intent.getStringExtra(EXTRA_PROVEEDOR_NOMBRE)
        }

        binding.toolbar.title = proveedorNombreFiltro
            ?: getString(R.string.titulo_productos)
        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = ProductoAdapter(usuario!!.moneda) { producto ->
            val intent = Intent(this, ProductoDetalleActivity::class.java)
            intent.putExtra(ProductoDetalleActivity.EXTRA_PRODUCTO_ID, producto.id)
            startActivity(intent)
        }
        binding.rvProductos.adapter = adapter

        prepararSpinners()

        binding.etBuscar.doAfterTextChanged { cargar() }

        binding.fabAnadir.setOnClickListener {
            startActivity(Intent(this, ProductoFormActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        if (usuario == null) return
        cargar()
    }

    private fun prepararSpinners() {
        val user = usuario ?: return

        val nombresCategoria = mutableListOf(getString(R.string.todas_categorias))
        idsCategoria.clear()
        idsCategoria.add(null)
        for (cat in categoriaDao.listar(user.id)) {
            nombresCategoria.add(cat.nombre)
            idsCategoria.add(cat.id)
        }
        binding.spCategoria.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            nombresCategoria
        )

        // spEstado ya tiene android:entries="@array/opciones_estado"
        val listener = object : AdapterView.OnItemSelectedListener {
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
        binding.spCategoria.onItemSelectedListener = listener
        binding.spEstado.onItemSelectedListener = listener
    }

    private fun cargar() {
        val user = usuario ?: return

        val texto = binding.etBuscar.text?.toString().orEmpty()
        val posCategoria = binding.spCategoria.selectedItemPosition.coerceAtLeast(0)
        val categoriaId = idsCategoria.getOrNull(posCategoria)
        val estado = when (binding.spEstado.selectedItemPosition) {
            1 -> EstadoStock.BAJO
            2 -> EstadoStock.AGOTADO
            else -> EstadoStock.TODOS
        }

        val lista = dao.listar(
            usuarioId = user.id,
            texto = texto,
            categoriaId = categoriaId,
            proveedorId = proveedorIdFiltro,
            estado = estado
        )
        adapter.actualizar(lista)

        if (lista.isEmpty()) {
            binding.tvVacio.visibility = View.VISIBLE
            binding.tvVacio.setText(mensajeVacio(texto, categoriaId, estado))
        } else {
            binding.tvVacio.visibility = View.GONE
        }
    }

    private fun mensajeVacio(
        texto: String,
        categoriaId: Long?,
        estado: EstadoStock
    ): Int {
        val hayBusqueda = texto.trim().isNotEmpty()
        val hayCategoria = categoriaId != null
        val hayEstado = estado != EstadoStock.TODOS
        val soloProveedor = proveedorIdFiltro != null &&
            !hayBusqueda && !hayCategoria && !hayEstado

        return when {
            !hayBusqueda && !hayCategoria && !hayEstado && proveedorIdFiltro == null ->
                R.string.productos_vacio
            soloProveedor -> R.string.productos_proveedor_vacio
            else -> R.string.productos_sin_resultados
        }
    }
}
