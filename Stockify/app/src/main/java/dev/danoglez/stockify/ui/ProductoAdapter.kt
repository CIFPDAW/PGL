package dev.danoglez.stockify.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dev.danoglez.stockify.R
import dev.danoglez.stockify.datos.Producto
import dev.danoglez.stockify.databinding.ItemProductoBinding
import dev.danoglez.stockify.util.Dinero

class ProductoAdapter(
    private val moneda: String,
    private val alPulsar: (Producto) -> Unit
) : RecyclerView.Adapter<ProductoAdapter.VistaHolder>() {

    private var productos: List<Producto> = emptyList()

    fun actualizar(nuevos: List<Producto>) {
        productos = nuevos
        // Lista corta: notifyDataSetChanged basta y es más simple que DiffUtil
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VistaHolder {
        val binding = ItemProductoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VistaHolder(binding)
    }

    override fun onBindViewHolder(holder: VistaHolder, position: Int) {
        holder.enlazar(productos[position])
    }

    override fun getItemCount(): Int = productos.size

    inner class VistaHolder(
        private val binding: ItemProductoBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun enlazar(producto: Producto) {
            val ctx = binding.root.context
            binding.tvNombre.text = producto.nombre
            binding.tvSku.text = ctx.getString(R.string.producto_sku, producto.sku)
            binding.tvStock.text = ctx.getString(R.string.producto_stock, producto.stock)
            binding.tvPrecio.text = Dinero.conMoneda(producto.precioCentimos, moneda)
            binding.tvEstado.mostrarEstado(producto)
            // 96 px aprox. para la miniatura de la lista
            binding.ivFoto.mostrarFoto(producto.foto, 96)
            binding.root.setOnClickListener { alPulsar(producto) }
        }
    }
}
