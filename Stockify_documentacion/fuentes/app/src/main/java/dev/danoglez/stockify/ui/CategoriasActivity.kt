package dev.danoglez.stockify.ui

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dev.danoglez.stockify.R
import dev.danoglez.stockify.datos.Categoria
import dev.danoglez.stockify.datos.CategoriaDao
import dev.danoglez.stockify.datos.Usuario
import dev.danoglez.stockify.databinding.ActivityListaBinding
import dev.danoglez.stockify.databinding.DialogoCategoriaBinding
import dev.danoglez.stockify.util.ajustarBarras
import dev.danoglez.stockify.util.usuarioLogueado

class CategoriasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListaBinding
    private lateinit var dao: CategoriaDao
    private lateinit var adapter: FilaAdapter
    // Nullable: si onCreate sale sin sesión, onResume no debe usar lateinit a medias
    private var usuario: Usuario? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityListaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.ajustarBarras()

        usuario = usuarioLogueado() ?: return
        dao = CategoriaDao(this)

        binding.toolbar.title = getString(R.string.titulo_categorias)
        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = FilaAdapter(
            alPulsar = { fila -> buscar(fila.id)?.let { mostrarDialogo(it) } },
            alEliminar = { fila -> confirmarEliminar(fila) }
        )
        binding.rvLista.adapter = adapter

        binding.fabAnadir.setOnClickListener { mostrarDialogo(null) }
    }

    override fun onResume() {
        super.onResume()
        // Sin usuario no hay dao/adapter: evitamos el crash tras el return de onCreate
        if (usuario == null) return
        cargar()
    }

    private fun cargar() {
        val user = usuario ?: return
        val categorias = dao.listar(user.id)
        val filas = categorias.map { cat ->
            Fila(
                id = cat.id,
                titulo = cat.nombre,
                detalle = resources.getQuantityString(
                    R.plurals.numero_productos,
                    cat.numProductos,
                    cat.numProductos
                )
            )
        }
        adapter.actualizar(filas)
        binding.tvVacio.setText(R.string.categorias_vacio)
        binding.tvVacio.visibility = if (filas.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun buscar(id: Long): Categoria? {
        val user = usuario ?: return null
        return dao.listar(user.id).find { it.id == id }
    }

    private fun mostrarDialogo(categoria: Categoria?) {
        val user = usuario ?: return
        val dialogBinding = DialogoCategoriaBinding.inflate(layoutInflater)
        val esEdicion = categoria != null

        if (esEdicion) {
            dialogBinding.etNombre.setText(categoria.nombre)
        }

        val dialogo = MaterialAlertDialogBuilder(this)
            .setTitle(
                if (esEdicion) R.string.editar_categoria else R.string.nueva_categoria
            )
            .setView(dialogBinding.root)
            // Listener null: si validamos en el click del botón, el diálogo no se cierra solo
            .setPositiveButton(R.string.guardar, null)
            .setNegativeButton(R.string.cancelar, null)
            .create()

        dialogo.show()
        dialogo.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            dialogBinding.tilNombre.error = null

            val nombre = dialogBinding.etNombre.text?.toString()?.trim().orEmpty()
            if (nombre.isEmpty()) {
                dialogBinding.tilNombre.error = getString(R.string.error_campo_obligatorio)
                return@setOnClickListener
            }

            val ok = if (categoria != null) {
                dao.actualizar(user.id, categoria.id, nombre)
            } else {
                dao.insertar(user.id, nombre) != -1L
            }

            if (!ok) {
                dialogBinding.tilNombre.error = getString(R.string.error_categoria_existe)
                return@setOnClickListener
            }

            dialogo.dismiss()
            cargar()
        }
    }

    private fun confirmarEliminar(fila: Fila) {
        val user = usuario ?: return
        MaterialAlertDialogBuilder(this)
            .setMessage(getString(R.string.confirmar_eliminar, fila.titulo))
            .setPositiveButton(R.string.eliminar) { _, _ ->
                if (!dao.eliminar(user.id, fila.id)) {
                    Toast.makeText(
                        this,
                        R.string.error_categoria_en_uso,
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    cargar()
                }
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }
}
