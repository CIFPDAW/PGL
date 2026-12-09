package dev.danoglez.stockify.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.text.TextPaint
import android.text.TextUtils
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import com.google.android.material.color.MaterialColors
import dev.danoglez.stockify.R

// Barras horizontales de unidades por categoría (una sola serie)
class GraficoCategoriasView(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    // Paints y Path como campos: onDraw se llama a menudo y crearlos ahí
    // genera basura para el GC y puede provocar tirones
    private val paintNombre = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val paintCifra = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.RIGHT
    }
    private val paintBarra = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pathBarra = Path()
    private val rectBarra = RectF()

    private var datos: List<Pair<String, Long>> = emptyList()

    private val tamanoTextoPx = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_SP,
        14f,
        resources.displayMetrics
    )
    private val grosorBarraPx = dp(12f)
    private val huecoFilasPx = dp(12f)
    private val huecoTextoBarraPx = dp(4f)
    private val radioFinalPx = dp(4f)
    // Cuadrada en el origen; redondeada 4dp solo en el extremo de los datos
    private val radios = floatArrayOf(
        0f, 0f,
        radioFinalPx, radioFinalPx,
        radioFinalPx, radioFinalPx,
        0f, 0f
    )
    private val barraMinimaPx = dp(4f)
    private val huecoNombreCifraPx = dp(8f)

    init {
        paintNombre.textSize = tamanoTextoPx
        paintCifra.textSize = tamanoTextoPx
    }

    fun mostrar(datos: List<Pair<String, Long>>) {
        this.datos = datos
        contentDescription = datos.joinToString(", ") { (nombre, unidades) ->
            context.getString(R.string.grafico_dato, nombre, unidades)
        }
        requestLayout()
        invalidate()
    }

    // La altura depende del número de filas; resolveSize respeta el MeasureSpec
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val alturaDeseada = paddingTop + paddingBottom + alturaContenido().toInt()
        val ancho = resolveSize(suggestedMinimumWidth, widthMeasureSpec)
        val alto = resolveSize(alturaDeseada, heightMeasureSpec)
        setMeasuredDimension(ancho, alto)
    }

    // Dibuja nombre + cifra y la barra de cada categoría
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (datos.isEmpty()) return

        // Colores del tema en cada dibujo: así funciona el modo oscuro
        paintNombre.color = MaterialColors.getColor(
            this,
            com.google.android.material.R.attr.colorOnSurfaceVariant
        )
        paintCifra.color = MaterialColors.getColor(
            this,
            com.google.android.material.R.attr.colorOnSurface
        )
        paintBarra.color = MaterialColors.getColor(
            this,
            androidx.appcompat.R.attr.colorPrimary
        )

        val maximo = datos.maxOf { it.second }
        val izquierda = paddingLeft.toFloat()
        val derecha = (width - paddingRight).toFloat()
        val anchoUtil = derecha - izquierda
        val baselineNombre = -paintNombre.fontMetrics.ascent
        val filaBase = alturaTexto() + huecoTextoBarraPx + grosorBarraPx
        var y = paddingTop.toFloat()

        for ((indice, fila) in datos.withIndex()) {
            val (nombre, unidades) = fila
            val cifra = unidades.toString()
            val anchoCifra = paintCifra.measureText(cifra)
            val anchoNombreMax = (anchoUtil - anchoCifra - huecoNombreCifraPx)
                .coerceAtLeast(0f)
            val nombreVisible = TextUtils.ellipsize(
                nombre,
                paintNombre,
                anchoNombreMax,
                TextUtils.TruncateAt.END
            )

            canvas.drawText(
                nombreVisible.toString(),
                izquierda,
                y + baselineNombre,
                paintNombre
            )
            canvas.drawText(cifra, derecha, y + baselineNombre, paintCifra)

            val yBarra = y + alturaTexto() + huecoTextoBarraPx
            val largo = if (maximo <= 0L || unidades <= 0L) {
                0f
            } else {
                // Un valor no nulo tiene al menos unos pocos dp visibles
                maxOf(barraMinimaPx, anchoUtil * unidades / maximo)
            }

            if (largo > 0f) {
                rectBarra.set(izquierda, yBarra, izquierda + largo, yBarra + grosorBarraPx)
                pathBarra.reset()
                pathBarra.addRoundRect(rectBarra, radios, Path.Direction.CW)
                canvas.drawPath(pathBarra, paintBarra)
            }

            y += filaBase
            if (indice < datos.lastIndex) {
                y += huecoFilasPx
            }
        }
    }

    private fun alturaTexto(): Float {
        val fm = paintNombre.fontMetrics
        return fm.descent - fm.ascent
    }

    private fun alturaContenido(): Float {
        if (datos.isEmpty()) return 0f
        val filaBase = alturaTexto() + huecoTextoBarraPx + grosorBarraPx
        return datos.size * filaBase + (datos.size - 1) * huecoFilasPx
    }

    private fun dp(valor: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            valor,
            resources.displayMetrics
        )
    }
}
