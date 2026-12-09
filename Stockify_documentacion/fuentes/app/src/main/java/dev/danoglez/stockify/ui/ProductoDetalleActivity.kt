package dev.danoglez.stockify.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dev.danoglez.stockify.R
import dev.danoglez.stockify.datos.ProductoDao
import dev.danoglez.stockify.datos.Usuario
import dev.danoglez.stockify.databinding.ActivityProductoDetalleBinding
import dev.danoglez.stockify.util.Avisos
import dev.danoglez.stockify.util.Dinero
import dev.danoglez.stockify.util.ajustarBarras
import dev.danoglez.stockify.util.usuarioLogueado

class ProductoDetalleActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PRODUCTO_ID = "producto_id"
    }

    private lateinit var binding: ActivityProductoDetalleBinding
    private lateinit var dao: ProductoDao
    private var usuario: Usuario? = null
    private var productoId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityProductoDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.ajustarBarras()

        usuario = usuarioLogueado() ?: return
        dao = ProductoDao(this)
        productoId = intent.getLongExtra(EXTRA_PRODUCTO_ID, -1L)
        if (productoId < 0) {
            finish()
            return
        }

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnMovimiento.setOnClickListener {
            val intent = Intent(this, MovimientoFormActivity::class.java)
            intent.putExtra(MovimientoFormActivity.EXTRA_PRODUCTO_ID, productoId)
            startActivity(intent)
        }
        binding.btnHistorial.setOnClickListener {
            val user = usuario ?: return@setOnClickListener
            val producto = dao.obtener(user.id, productoId) ?: return@setOnClickListener
            val intent = Intent(this, MovimientosActivity::class.java)
            intent.putExtra(MovimientosActivity.EXTRA_PRODUCTO_ID, productoId)
            intent.putExtra(MovimientosActivity.EXTRA_PRODUCTO_NOMBRE, producto.nombre)
            startActivity(intent)
        }
        binding.btnEditar.setOnClickListener {
            val intent = Intent(this, ProductoFormActivity::class.java)
            intent.putExtra(ProductoFormActivity.EXTRA_PRODUCTO_ID, productoId)
            startActivity(intent)
        }
        // Soft-delete: la foto se conserva por si se restaura
        binding.btnEliminar.setOnClickListener { confirmarPapelera() }
    }

    private fun confirmarPapelera() {
        val user = usuario ?: return
        val producto = dao.obtener(user.id, productoId) ?: return
        MaterialAlertDialogBuilder(this)
            .setMessage(getString(R.string.confirmar_papelera, producto.nombre))
            .setPositiveButton(R.string.eliminar) { _, _ ->
                if (dao.moverAPapelera(user.id, productoId)) {
                    Avisos.cancelar(this, productoId)
                    Toast.makeText(this, R.string.producto_en_papelera, Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, R.string.error_guardar, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        val user = usuario ?: return
        val producto = dao.obtener(user.id, productoId)
        if (producto == null) {
            finish()
            return
        }

        binding.ivFoto.mostrarFoto(producto.foto, 512)
        binding.tvNombre.text = producto.nombre
        binding.tvEstado.mostrarEstado(producto)
        binding.tvPrecio.text = Dinero.conMoneda(producto.precioCentimos, user.moneda)
        binding.tvStock.text = getString(R.string.producto_stock, producto.stock)
        binding.tvStockMinimo.text =
            getString(R.string.producto_stock_minimo, producto.stockMinimo)
        binding.tvSku.text = getString(R.string.producto_sku, producto.sku)
        binding.tvCodigo.text = getString(
            R.string.producto_codigo,
            producto.codigoBarras ?: getString(R.string.sin_codigo)
        )
        binding.tvCategoria.text = getString(
            R.string.producto_categoria,
            producto.categoriaNombre ?: getString(R.string.sin_categoria)
        )
        binding.tvProveedor.text = getString(
            R.string.producto_proveedor,
            producto.proveedorNombre ?: getString(R.string.sin_proveedor)
        )
    }
}
