package dev.danoglez.stockify.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dev.danoglez.stockify.R
import dev.danoglez.stockify.datos.MovimientoDao
import dev.danoglez.stockify.datos.ProductoDao
import dev.danoglez.stockify.databinding.ActivityMainBinding
import dev.danoglez.stockify.util.Dinero
import dev.danoglez.stockify.util.Escaner
import dev.danoglez.stockify.util.ajustarBarras
import dev.danoglez.stockify.util.usuarioLogueado

class MainActivity : AppCompatActivity() {

    companion object {
        private const val ULTIMOS_MOVIMIENTOS = 3
    }

    private lateinit var binding: ActivityMainBinding
    private lateinit var productoDao: ProductoDao
    private lateinit var movimientoDao: MovimientoDao
    private lateinit var adapterUltimos: MovimientoAdapter

    private val escaner = Escaner(this) { codigo ->
        buscarCodigo(codigo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.ajustarBarras()

        productoDao = ProductoDao(this)
        movimientoDao = MovimientoDao(this)
        adapterUltimos = MovimientoAdapter()
        binding.rvUltimos.adapter = adapterUltimos

        binding.btnEscanear.setOnClickListener {
            escaner.escanear()
        }
        binding.btnProductos.setOnClickListener {
            startActivity(Intent(this, ProductosActivity::class.java))
        }
        binding.btnMovimientos.setOnClickListener {
            startActivity(Intent(this, MovimientosActivity::class.java))
        }
        binding.btnCategorias.setOnClickListener {
            startActivity(Intent(this, CategoriasActivity::class.java))
        }
        binding.btnProveedores.setOnClickListener {
            startActivity(Intent(this, ProveedoresActivity::class.java))
        }
        binding.btnPapelera.setOnClickListener {
            startActivity(Intent(this, PapeleraActivity::class.java))
        }
        binding.btnPerfil.setOnClickListener {
            startActivity(Intent(this, PerfilActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // En onResume: el nombre puede haber cambiado en el perfil
        val usuario = usuarioLogueado() ?: return
        binding.tvSaludo.text = getString(R.string.saludo, usuario.nombre)
        mostrarResumen(usuario.id, usuario.moneda)
        mostrarGrafico(usuario.id)
        mostrarUltimos(usuario.id)
    }

    private fun buscarCodigo(codigo: String) {
        val usuario = usuarioLogueado() ?: return
        val activo = productoDao.obtenerPorCodigo(usuario.id, codigo)
        if (activo != null) {
            val intent = Intent(this, ProductoDetalleActivity::class.java)
            intent.putExtra(ProductoDetalleActivity.EXTRA_PRODUCTO_ID, activo.id)
            startActivity(intent)
            return
        }
        if (productoDao.existeCodigo(usuario.id, codigo)) {
            MaterialAlertDialogBuilder(this)
                .setMessage(R.string.codigo_en_papelera)
                .setPositiveButton(R.string.ver_papelera) { _, _ ->
                    startActivity(Intent(this, PapeleraActivity::class.java))
                }
                .setNegativeButton(R.string.cancelar, null)
                .show()
            return
        }
        MaterialAlertDialogBuilder(this)
            .setMessage(getString(R.string.codigo_no_encontrado, codigo))
            .setPositiveButton(R.string.crear_producto) { _, _ ->
                val intent = Intent(this, ProductoFormActivity::class.java)
                intent.putExtra(ProductoFormActivity.EXTRA_CODIGO, codigo)
                startActivity(intent)
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    private fun mostrarResumen(usuarioId: Long, moneda: String) {
        val resumen = productoDao.resumen(usuarioId)
        binding.tvValor.text = Dinero.conMoneda(resumen.valorCentimos, moneda)
        binding.tvProductos.text = resumen.productos.toString()
        binding.tvUnidades.text = resumen.unidades.toString()
        binding.tvBajo.text = resumen.bajos.toString()
        binding.tvAgotados.text = resumen.agotados.toString()
    }

    private fun mostrarGrafico(usuarioId: Long) {
        val categorias = productoDao.unidadesPorCategoria(usuarioId)
        if (categorias.isEmpty()) {
            binding.grafico.visibility = View.GONE
            binding.tvGraficoVacio.visibility = View.VISIBLE
            return
        }
        binding.grafico.visibility = View.VISIBLE
        binding.tvGraficoVacio.visibility = View.GONE
        val datos = categorias.map { fila ->
            val nombre = fila.nombre ?: getString(R.string.sin_categoria)
            nombre to fila.unidades
        }
        binding.grafico.mostrar(datos)
    }

    private fun mostrarUltimos(usuarioId: Long) {
        val lista = movimientoDao.listar(
            usuarioId = usuarioId,
            limite = ULTIMOS_MOVIMIENTOS
        )
        adapterUltimos.actualizar(lista)
        binding.tvUltimosVacio.visibility = if (lista.isEmpty()) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }
}
