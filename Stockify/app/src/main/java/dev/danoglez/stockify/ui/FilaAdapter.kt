package dev.danoglez.stockify.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dev.danoglez.stockify.R
import dev.danoglez.stockify.databinding.ItemListaBinding

// Una fila genérica de lista (categoría o proveedor)
data class Fila(
    val id: Long,
    val titulo: String,
    val detalle: String
)

// Primer RecyclerView del curso: sustituye al ArrayAdapter de ListView
class FilaAdapter(
    private val alPulsar: (Fila) -> Unit,
    private val alEliminar: (Fila) -> Unit
) : RecyclerView.Adapter<FilaAdapter.VistaHolder>() {

    private var filas: List<Fila> = emptyList()

    fun actualizar(nuevas: List<Fila>) {
        filas = nuevas
        // Lista corta: notifyDataSetChanged basta y es más simple que DiffUtil
        notifyDataSetChanged()
    }

    // Crea la vista de una fila (se llama pocas veces: Android reutiliza las vistas)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VistaHolder {
        val binding = ItemListaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VistaHolder(binding)
    }

    // Rellena la fila con los datos de la posición (como getView del ArrayAdapter)
    override fun onBindViewHolder(holder: VistaHolder, position: Int) {
        holder.enlazar(filas[position])
    }

    // Cuántas filas hay ahora (el RecyclerView lo pregunta a menudo)
    override fun getItemCount(): Int = filas.size

    inner class VistaHolder(
        private val binding: ItemListaBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun enlazar(fila: Fila) {
            binding.tvTitulo.text = fila.titulo
            binding.tvDetalle.text = fila.detalle
            binding.btnEliminar.contentDescription =
                binding.root.context.getString(R.string.eliminar) + " " + fila.titulo

            binding.root.setOnClickListener { alPulsar(fila) }
            binding.btnEliminar.setOnClickListener { alEliminar(fila) }
        }
    }
}
