package dev.danoglez.stockify.util

object Validaciones {

    // Solo letras y números, sin tildes ni espacios (3-20)
    fun usuarioValido(texto: String): Boolean {
        return texto.matches(Regex("[A-Za-z0-9]{3,20}"))
    }

    // Mínimo 8 caracteres, con mayúscula, minúscula y número
    fun contrasenaValida(texto: String): Boolean {
        if (texto.length < 8) return false
        var mayuscula = false
        var minuscula = false
        var digito = false
        for (c in texto) {
            if (c.isUpperCase()) mayuscula = true
            if (c.isLowerCase()) minuscula = true
            if (c.isDigit()) digito = true
        }
        return mayuscula && minuscula && digito
    }

    // + opcional, luego dígitos y espacios; 6-20 caracteres y al menos 6 dígitos
    fun telefonoValido(texto: String): Boolean {
        if (texto.length !in 6..20) return false
        if (!texto.matches(Regex("""\+?[0-9 ]+"""))) return false
        return texto.count { it.isDigit() } >= 6
    }

    // Regex simple en JVM; no usamos Patterns de Android (no disponible en tests unitarios)
    fun emailValido(texto: String): Boolean {
        return texto.matches(Regex("""[^@\s]+@[^@\s]+\.[^@\s]+"""))
    }
}
