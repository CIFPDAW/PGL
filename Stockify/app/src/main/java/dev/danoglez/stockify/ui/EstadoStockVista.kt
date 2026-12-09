package dev.danoglez.stockify.ui

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.google.android.material.color.MaterialColors
import dev.danoglez.stockify.R
import dev.danoglez.stockify.datos.Producto
import dev.danoglez.stockify.util.Fotos

// Muestra Agotado / Stock bajo o oculta la etiqueta
fun TextView.mostrarEstado(producto: Producto) {
    when {
        producto.agotado -> {
            visibility = View.VISIBLE
            setText(R.string.estado_agotado)
            setTextColor(
                MaterialColors.getColor(this, androidx.appcompat.R.attr.colorError)
            )
        }
        producto.stockBajo -> {
            visibility = View.VISIBLE
            setText(R.string.estado_bajo)
            setTextColor(ContextCompat.getColor(context, R.color.aviso_stock))
        }
        else -> visibility = View.GONE
    }
}

// Foto del producto o icono caja si no hay imagen
fun ImageView.mostrarFoto(nombre: String?, lado: Int) {
    val bitmap = Fotos.cargar(context, nombre, lado)
    if (bitmap != null) {
        scaleType = ImageView.ScaleType.CENTER_CROP
        imageTintList = null
        setImageBitmap(bitmap)
    } else {
        scaleType = ImageView.ScaleType.CENTER_INSIDE
        setImageResource(R.drawable.ic_producto)
    }
}
