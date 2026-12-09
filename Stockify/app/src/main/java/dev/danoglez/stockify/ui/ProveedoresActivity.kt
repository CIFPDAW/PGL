package dev.danoglez.stockify.ui

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dev.danoglez.stockify.R
import dev.danoglez.stockify.datos.Proveedor
import dev.danoglez.stockify.datos.ProveedorDao
import dev.danoglez.stockify.datos.Usuario
import dev.danoglez.stockify.databinding.ActivityListaBinding
import dev.danoglez.stockify.databinding.DialogoProveedorBinding
import dev.danoglez.stockify.util.Validaciones
import dev.danoglez.stockify.util.ajustarBarras
import dev.danoglez.stockify.util.usuarioLogueado

class ProveedoresActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListaBinding
    private lateinit var dao: ProveedorDao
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
        dao = ProveedorDao(this)

        binding.toolbar.title = getString(R.string.titulo_proveedores)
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
        val proveedores = dao.listar(user.id)
        val filas = proveedores.map { prov ->
            Fila(
                id = prov.id,
                titulo = prov.nombre,
                detalle = detalleProveedor(prov)
            )
        }
        adapter.actualizar(filas)
        binding.tvVacio.setText(R.string.proveedores_vacio)
        binding.tvVacio.visibility = if (filas.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun detalleProveedor(prov: Proveedor): String {
        val partes = mutableListOf<String>()
        if (!prov.telefono.isNullOrEmpty()) partes.add(prov.telefono)
        if (!prov.email.isNullOrEmpty()) partes.add(prov.email)
        partes.add(
            resources.getQuantityString(
                R.plurals.numero_productos,
                prov.numProductos,
                prov.numProductos
            )
        )
        return partes.joinToString(" · ")
    }

    private fun buscar(id: Long): Proveedor? {
        val user = usuario ?: return null
        return dao.listar(user.id).find { it.id == id }
    }

    private fun mostrarDialogo(proveedor: Proveedor?) {
        val user = usuario ?: return
        val dialogBinding = DialogoProveedorBinding.inflate(layoutInflater)
        val esEdicion = proveedor != null

        if (esEdicion) {
            dialogBinding.etNombre.setText(proveedor.nombre)
            dialogBinding.etTelefono.setText(proveedor.telefono.orEmpty())
            dialogBinding.etEmail.setText(proveedor.email.orEmpty())
        }

        val builder = MaterialAlertDialogBuilder(this)
            .setTitle(
                if (esEdicion) R.string.editar_proveedor else R.string.nuevo_proveedor
            )
            .setView(dialogBinding.root)
            // Listener null: si validamos en el click del botón, el diálogo no se cierra solo
            .setPositiveButton(R.string.guardar, null)
            .setNegativeButton(R.string.cancelar, null)

        if (esEdicion) {
            builder.setNeutralButton(R.string.ver_productos) { _, _ ->
                val intent = Intent(this, ProductosActivity::class.java)
                intent.putExtra(ProductosActivity.EXTRA_PROVEEDOR_ID, proveedor.id)
                intent.putExtra(ProductosActivity.EXTRA_PROVEEDOR_NOMBRE, proveedor.nombre)
                startActivity(intent)
            }
        }

        val dialogo = builder.create()

        dialogo.show()
        dialogo.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            dialogBinding.tilNombre.error = null
            dialogBinding.tilTelefono.error = null
            dialogBinding.tilEmail.error = null

            val nombre = dialogBinding.etNombre.text?.toString()?.trim().orEmpty()
            val telefono = dialogBinding.etTelefono.text?.toString()?.trim().orEmpty()
            val email = dialogBinding.etEmail.text?.toString()?.trim().orEmpty()

            var hayError = false
            if (nombre.isEmpty()) {
                dialogBinding.tilNombre.error = getString(R.string.error_campo_obligatorio)
                hayError = true
            }
            if (telefono.isNotEmpty() && !Validaciones.telefonoValido(telefono)) {
                dialogBinding.tilTelefono.error = getString(R.string.error_telefono)
                hayError = true
            }
            if (email.isNotEmpty() && !Validaciones.emailValido(email)) {
                dialogBinding.tilEmail.error = getString(R.string.error_email)
                hayError = true
            }
            if (hayError) return@setOnClickListener

            val telefonoGuardar = telefono.ifEmpty { null }
            val emailGuardar = email.ifEmpty { null }

            val ok = if (proveedor != null) {
                dao.actualizar(user.id, proveedor.id, nombre, telefonoGuardar, emailGuardar)
            } else {
                dao.insertar(user.id, nombre, telefonoGuardar, emailGuardar) != -1L
            }

            if (!ok) {
                dialogBinding.tilNombre.error = getString(R.string.error_proveedor_existe)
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
                        R.string.error_proveedor_en_uso,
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
