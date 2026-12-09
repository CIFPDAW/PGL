package dev.danoglez.stockify.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Locale

// Guardar dinero en céntimos evita errores de redondeo con Double
object Dinero {

    private val localeEs = Locale.forLanguageTag("es-ES")
    private val patronPrecio = Regex("""^\d{1,7}([.,]\d{1,2})?$""")

    // Acepta "12", "12,5", "12.50"; null si el formato no es válido
    fun aCentimos(texto: String): Long? {
        val limpio = texto.trim()
        if (!limpio.matches(patronPrecio)) return null

        val normalizado = limpio.replace(',', '.')
        return try {
            BigDecimal(normalizado)
                .movePointRight(2)
                .setScale(0, RoundingMode.UNNECESSARY)
                .longValueExact()
        } catch (_: ArithmeticException) {
            null
        } catch (_: NumberFormatException) {
            null
        }
    }

    // Texto para el campo de edición: siempre dos decimales con coma
    fun paraEditar(centimos: Long): String {
        val euros = BigDecimal(centimos).movePointLeft(2).setScale(2, RoundingMode.UNNECESSARY)
        return euros.toPlainString().replace('.', ',')
    }

    // Formato español con símbolo según la moneda del usuario
    fun conMoneda(centimos: Long, codigo: String): String {
        val valor = BigDecimal(centimos).movePointLeft(2)
        // NumberFormat/DecimalFormat con Locale("es","ES") y separadores españoles
        val formato = NumberFormat.getNumberInstance(localeEs) as DecimalFormat
        formato.applyPattern("#,##0.00")
        formato.decimalFormatSymbols = DecimalFormatSymbols(localeEs).apply {
            groupingSeparator = '.'
            decimalSeparator = ','
        }
        val numero = formato.format(valor)
        val simbolo = when (codigo) {
            "USD" -> "$"
            "GBP" -> "£"
            else -> "€"
        }
        return "$numero $simbolo"
    }
}
