package dev.danoglez.stockify.util

import dev.danoglez.stockify.datos.TipoMovimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StockTest {

    @Test
    fun entrada_aceptaCantidadValida() {
        assertNull(Stock.comprobar(TipoMovimiento.ENTRADA, 10, 1))
        assertNull(Stock.comprobar(TipoMovimiento.ENTRADA, 0, 5))
        assertEquals(15, Stock.resultado(TipoMovimiento.ENTRADA, 10, 5))
    }

    @Test
    fun entrada_rechazaCantidadInvalida() {
        assertEquals(
            Stock.Error.CANTIDAD,
            Stock.comprobar(TipoMovimiento.ENTRADA, 10, 0)
        )
        assertEquals(
            Stock.Error.CANTIDAD,
            Stock.comprobar(TipoMovimiento.ENTRADA, 10, -1)
        )
    }

    @Test
    fun entrada_rechazaSuperarMaximo() {
        assertEquals(
            Stock.Error.MAXIMO_SUPERADO,
            Stock.comprobar(TipoMovimiento.ENTRADA, Stock.MAXIMO, 1)
        )
        assertEquals(
            Stock.Error.MAXIMO_SUPERADO,
            Stock.comprobar(TipoMovimiento.ENTRADA, Stock.MAXIMO - 1, 2)
        )
        // Caso límite: llega exactamente al máximo
        assertNull(Stock.comprobar(TipoMovimiento.ENTRADA, Stock.MAXIMO - 1, 1))
        assertEquals(
            Stock.MAXIMO,
            Stock.resultado(TipoMovimiento.ENTRADA, Stock.MAXIMO - 1, 1)
        )
    }

    @Test
    fun entrada_detectaDesbordeDeInt() {
        // Sin Long, Int.MAX_VALUE + 1 envolvia y parecia valido
        assertEquals(
            Stock.Error.MAXIMO_SUPERADO,
            Stock.comprobar(TipoMovimiento.ENTRADA, Int.MAX_VALUE, 1)
        )
    }

    @Test
    fun salida_aceptaCantidadValida() {
        assertNull(Stock.comprobar(TipoMovimiento.SALIDA, 10, 1))
        assertNull(Stock.comprobar(TipoMovimiento.SALIDA, 10, 10))
        assertEquals(7, Stock.resultado(TipoMovimiento.SALIDA, 10, 3))
    }

    @Test
    fun salida_rechazaCantidadInvalida() {
        assertEquals(
            Stock.Error.CANTIDAD,
            Stock.comprobar(TipoMovimiento.SALIDA, 10, 0)
        )
        assertEquals(
            Stock.Error.CANTIDAD,
            Stock.comprobar(TipoMovimiento.SALIDA, 10, -3)
        )
    }

    @Test
    fun salida_rechazaSinExistencias() {
        assertEquals(
            Stock.Error.SIN_EXISTENCIAS,
            Stock.comprobar(TipoMovimiento.SALIDA, 5, 6)
        )
        assertEquals(
            Stock.Error.SIN_EXISTENCIAS,
            Stock.comprobar(TipoMovimiento.SALIDA, 0, 1)
        )
    }

    @Test
    fun ajuste_aceptaNuevoStockValido() {
        assertNull(Stock.comprobar(TipoMovimiento.AJUSTE, 10, 0))
        assertNull(Stock.comprobar(TipoMovimiento.AJUSTE, 10, 20))
        assertNull(Stock.comprobar(TipoMovimiento.AJUSTE, 10, Stock.MAXIMO))
        assertEquals(42, Stock.resultado(TipoMovimiento.AJUSTE, 10, 42))
    }

    @Test
    fun ajuste_rechazaCantidadNegativa() {
        assertEquals(
            Stock.Error.CANTIDAD,
            Stock.comprobar(TipoMovimiento.AJUSTE, 10, -1)
        )
    }

    @Test
    fun ajuste_rechazaSuperarMaximo() {
        assertEquals(
            Stock.Error.MAXIMO_SUPERADO,
            Stock.comprobar(TipoMovimiento.AJUSTE, 10, Stock.MAXIMO + 1)
        )
    }

    @Test
    fun ajuste_rechazaSiEsIgualAlActual() {
        assertEquals(
            Stock.Error.AJUSTE_IGUAL,
            Stock.comprobar(TipoMovimiento.AJUSTE, 10, 10)
        )
        assertEquals(
            Stock.Error.AJUSTE_IGUAL,
            Stock.comprobar(TipoMovimiento.AJUSTE, 0, 0)
        )
    }

    @Test
    fun aviso_cruzaElMinimo() {
        assertEquals(Stock.Aviso.BAJO, Stock.aviso(10, 4, 5))
        assertEquals(Stock.Aviso.BAJO, Stock.aviso(6, 3, 5))
    }

    @Test
    fun aviso_exactamenteEnElMinimo() {
        assertEquals(Stock.Aviso.BAJO, Stock.aviso(6, 5, 5))
    }

    @Test
    fun aviso_yaEstabaBajoNoRepite() {
        assertNull(Stock.aviso(4, 2, 5))
        assertNull(Stock.aviso(5, 1, 5))
    }

    @Test
    fun aviso_aCeroDesdeBajo() {
        assertEquals(Stock.Aviso.AGOTADO, Stock.aviso(3, 0, 5))
    }

    @Test
    fun aviso_aCeroDesdeArriba() {
        assertEquals(Stock.Aviso.AGOTADO, Stock.aviso(10, 0, 5))
    }

    @Test
    fun aviso_subidaNoAvisa() {
        assertNull(Stock.aviso(2, 10, 5))
        assertNull(Stock.aviso(0, 3, 5))
    }

    @Test
    fun aviso_minimoCero() {
        // Con mínimo 0 no hay rango 1..mínimo; solo avisa al llegar a 0
        assertNull(Stock.aviso(5, 1, 0))
        assertEquals(Stock.Aviso.AGOTADO, Stock.aviso(5, 0, 0))
        assertEquals(Stock.Aviso.AGOTADO, Stock.aviso(1, 0, 0))
    }
}
