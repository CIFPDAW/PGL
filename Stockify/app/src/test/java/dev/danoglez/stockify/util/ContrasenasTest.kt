package dev.danoglez.stockify.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContrasenasTest {

    @Test
    fun mismaContrasenaYSalt_mismoHash() {
        val salt = Contrasenas.generarSalt()
        val hash1 = Contrasenas.derivar("ClaveSegura1", salt)
        val hash2 = Contrasenas.derivar("ClaveSegura1", salt)
        assertEquals(hash1, hash2)
    }

    @Test
    fun contrasenaIncorrecta_noCoincide() {
        val salt = Contrasenas.generarSalt()
        val hash = Contrasenas.derivar("ClaveSegura1", salt)
        assertFalse(Contrasenas.coincide("OtraClave2", salt, hash))
        assertTrue(Contrasenas.coincide("ClaveSegura1", salt, hash))
    }

    @Test
    fun dosSales_sonDistintas() {
        val salt1 = Contrasenas.generarSalt()
        val salt2 = Contrasenas.generarSalt()
        assertNotEquals(salt1, salt2)
    }
}
