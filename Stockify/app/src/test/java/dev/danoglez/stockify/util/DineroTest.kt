package dev.danoglez.stockify.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DineroTest {

    @Test
    fun aCentimos_aceptaFormatosValidos() {
        assertEquals(1200L, Dinero.aCentimos("12"))
        assertEquals(1250L, Dinero.aCentimos("12,5"))
        assertEquals(1250L, Dinero.aCentimos("12.50"))
        assertEquals(0L, Dinero.aCentimos("0"))
        assertEquals(1L, Dinero.aCentimos("0,01"))
        assertEquals(999999999L, Dinero.aCentimos("9999999,99"))
    }

    @Test
    fun aCentimos_rechazaFormatosInvalidos() {
        assertNull(Dinero.aCentimos(""))
        assertNull(Dinero.aCentimos("12,345"))
        assertNull(Dinero.aCentimos("12345678"))
        assertNull(Dinero.aCentimos("abc"))
        assertNull(Dinero.aCentimos("12,5,0"))
        assertNull(Dinero.aCentimos("-1"))
    }

    @Test
    fun paraEditar_formateaConComa() {
        assertEquals("12,50", Dinero.paraEditar(1250L))
        assertEquals("0,00", Dinero.paraEditar(0L))
        assertEquals("1,00", Dinero.paraEditar(100L))
    }

    @Test
    fun conMoneda_usaSeparadoresEspanolesYSimbolo() {
        assertEquals("1.234,50 €", Dinero.conMoneda(123450L, "EUR"))
        assertEquals("1.234,50 $", Dinero.conMoneda(123450L, "USD"))
        assertEquals("1.234,50 £", Dinero.conMoneda(123450L, "GBP"))
        assertEquals("12,00 €", Dinero.conMoneda(1200L, "EUR"))
    }
}
