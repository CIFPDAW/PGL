package dev.danoglez.stockify.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import dev.danoglez.stockify.R
import dev.danoglez.stockify.datos.Movimiento
import dev.danoglez.stockify.datos.TipoMovimiento
import dev.danoglez.stockify.databinding.ItemMovimientoBinding
import dev.danoglez.stockify.util.Fechas

class MovimientoAdapter : RecyclerView.Adapter<MovimientoAdapter.VistaHolder>() {

    private var movimientos: List<Movimiento> = emptyList()

    fun actualizar(nuevos: List<Movimiento>) {
        movimientos = nuevos
        // Lista corta: notifyDataSetChanged basta y es más simple que DiffUtil
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VistaHolder {
        val binding = ItemMovimientoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VistaHolder(binding)
    }

    override fun onBindViewHolder(holder: VistaHolder, position: Int) {
        holder.enlazar(movimientos[position])
    }

    override fun getItemCount(): Int = movimientos.size

    inner class VistaHolder(
        private val binding: ItemMovimientoBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun enlazar(movimiento: Movimiento) {
            val ctx = binding.root.context
            binding.tvProducto.text = movimiento.productoNombre
            binding.tvTipo.setText(
                when (movimiento.tipo) {
                    TipoMovimiento.ENTRADA -> R.string.tipo_entrada
                    TipoMovimiento.SALIDA -> R.string.tipo_salida
                    TipoMovimiento.AJUSTE -> R.string.tipo_ajuste
                }
            )

            if (movimiento.motivo == null) {
                binding.tvMotivo.visibility = View.GONE
            } else {
                binding.tvMotivo.visibility = View.VISIBLE
                binding.tvMotivo.text = movimiento.motivo
            }

            binding.tvFecha.text = Fechas.conHora(movimiento.fecha)

            val diferencia = movimiento.diferencia
            if (diferencia > 0) {
                binding.tvDiferencia.text = "+$diferencia"
                binding.tvDiferencia.setTextColor(
                    ContextCompat.getColor(ctx, R.color.movimiento_entrada)
                )
            } else {
                binding.tvDiferencia.text = diferencia.toString()
                if (diferencia < 0) {
                    binding.tvDiferencia.setTextColor(
                        MaterialColors.getColor(
                            binding.tvDiferencia,
                            androidx.appcompat.R.attr.colorError
                        )
                    )
                }
            }

            binding.tvStock.text = ctx.getString(
                R.string.cambio_stock,
                movimiento.stockAnterior,
                movimiento.stockPosterior
            )
        }
    }
}
