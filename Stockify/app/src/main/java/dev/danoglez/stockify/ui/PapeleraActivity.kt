package dev.danoglez.stockify.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dev.danoglez.stockify.R
import dev.danoglez.stockify.datos.ProductoBorrado
import dev.danoglez.stockify.datos.ProductoDao
import dev.danoglez.stockify.datos.Usuario
import dev.danoglez.stockify.databinding.ActivityListaBinding
import dev.danoglez.stockify.util.Fechas
import dev.danoglez.stockify.util.Fotos
import dev.danoglez.stockify.util.ajustarBarras
import dev.danoglez.stockify.util.usuarioLogueado

class PapeleraActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListaBinding
    private lateinit var dao: ProductoDao
    private lateinit var adapter: FilaAdapter
    // Nullable: si onCreate sale sin sesión, onResume no debe usar lateinit a medias
    private var usuario: Usuario? = null
    // Guardamos la lista para poder borrar la foto al eliminar definitivo
    private var borrados: List<ProductoBorrado> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityListaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.ajustarBarras()

        usuario = usuarioLogueado() ?: return
        dao = ProductoDao(this)

        binding.toolbar.title = getString(R.string.titulo_papelera)
        binding.toolbar.setNavigationOnClickListener { finish() }
        // En papelera no se añaden productos
        binding.fabAnadir.visibility = View.GONE

        adapter = FilaAdapter(
            alPulsar = { fila -> confirmarRestaurar(fila) },
            alEliminar = { fila -> confirmarEliminarDefinitivo(fila) }
        )
        binding.rvLista.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        if (usuario == null) return
        cargar()
    }

    private fun cargar() {
        val user = usuario ?: return
        borrados = dao.listarPapelera(user.id)
        val filas = borrados.map { producto ->
            Fila(
                id = producto.id,
                titulo = producto.nombre,
                detalle = getString(
                    R.string.papelera_detalle,
                    producto.sku,
                    Fechas.conHora(producto.fechaBorrado)
                )
            )
        }
        adapter.actualizar(filas)
        binding.tvVacio.setText(R.string.papelera_vacio)
        binding.tvVacio.visibility = if (filas.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun confirmarRestaurar(fila: Fila) {
        val user = usuario ?: return
        MaterialAlertDialogBuilder(this)
            .setMessage(getString(R.string.confirmar_restaurar, fila.titulo))
            .setPositiveButton(R.string.restaurar) { _, _ ->
                if (dao.restaurar(user.id, fila.id)) {
                    Toast.makeText(this, R.string.producto_restaurado, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, R.string.error_guardar, Toast.LENGTH_SHORT).show()
                }
                cargar()
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    private fun confirmarEliminarDefinitivo(fila: Fila) {
        val user = usuario ?: return
        MaterialAlertDialogBuilder(this)
            .setMessage(getString(R.string.confirmar_eliminar_definitivo, fila.titulo))
            .setPositiveButton(R.string.eliminar) { _, _ ->
                // Foto antes del delete: si falla el DAO no tocamos el archivo
                val foto = borrados.find { it.id == fila.id }?.foto
                if (dao.eliminarDefinitivo(user.id, fila.id)) {
                    Fotos.borrar(this, foto)
                    Toast.makeText(this, R.string.producto_eliminado, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, R.string.error_guardar, Toast.LENGTH_SHORT).show()
                }
                cargar()
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }
}
