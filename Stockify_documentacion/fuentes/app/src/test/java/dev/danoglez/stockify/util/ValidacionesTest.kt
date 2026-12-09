package dev.danoglez.stockify.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun usuarioValido_aceptaCasosCorrectos() {
        assertTrue(Validaciones.usuarioValido("ana"))
        assertTrue(Validaciones.usuarioValido("Usuario123"))
        assertTrue(Validaciones.usuarioValido("abcDEF0123456789xy"))
    }

    @Test
    fun usuarioValido_rechazaCasosIncorrectos() {
        assertFalse(Validaciones.usuarioValido("ab"))
        assertFalse(Validaciones.usuarioValido("usuario con espacios"))
        assertFalse(Validaciones.usuarioValido("José"))
        assertFalse(Validaciones.usuarioValido("abcdefghijklmnopqrstu"))
    }

    @Test
    fun contrasenaValida_aceptaCasosCorrectos() {
        assertTrue(Validaciones.contrasenaValida("Abcdefg1"))
        assertTrue(Validaciones.contrasenaValida("Password9"))
    }

    @Test
    fun contrasenaValida_rechazaCasosIncorrectos() {
        assertFalse(Validaciones.contrasenaValida("Abc1"))
        assertFalse(Validaciones.contrasenaValida("abcdefgh1"))
        assertFalse(Validaciones.contrasenaValida("ABCDEFGH1"))
        assertFalse(Validaciones.contrasenaValida("Abcdefgh"))
    }

    @Test
    fun telefonoValido_aceptaCasosCorrectos() {
        assertTrue(Validaciones.telefonoValido("612345678"))
        assertTrue(Validaciones.telefonoValido("+34 612 345 678"))
        assertTrue(Validaciones.telefonoValido("123456"))
    }

    @Test
    fun telefonoValido_rechazaCasosIncorrectos() {
        assertFalse(Validaciones.telefonoValido("12345"))
        assertFalse(Validaciones.telefonoValido("12 34 5"))
        assertFalse(Validaciones.telefonoValido("612-345-678"))
        assertFalse(Validaciones.telefonoValido("abc612345"))
        assertFalse(Validaciones.telefonoValido("+34 612 345 678 901 23"))
    }

    @Test
    fun emailValido_aceptaCasosCorrectos() {
        assertTrue(Validaciones.emailValido("ana@ejemplo.com"))
        assertTrue(Validaciones.emailValido("a.b@x.co"))
    }

    @Test
    fun emailValido_rechazaCasosIncorrectos() {
        assertFalse(Validaciones.emailValido("sin-arroba"))
        assertFalse(Validaciones.emailValido("a@b"))
        assertFalse(Validaciones.emailValido("a @b.com"))
        assertFalse(Validaciones.emailValido("@dominio.com"))
    }
}
