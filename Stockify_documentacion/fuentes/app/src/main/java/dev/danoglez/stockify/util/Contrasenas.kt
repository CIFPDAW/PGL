package dev.danoglez.stockify.util

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

// Hash de contraseñas con PBKDF2 (misma lógica en app y tests JVM)
object Contrasenas {

    private const val ITERACIONES = 120_000
    private const val LONGITUD_CLAVE_BITS = 256
    private const val LONGITUD_SALT = 16

    fun generarSalt(): String {
        val bytes = ByteArray(LONGITUD_SALT)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    fun derivar(contrasena: String, salt: String): String {
        val saltBytes = Base64.getDecoder().decode(salt)
        val spec = PBEKeySpec(
            contrasena.toCharArray(),
            saltBytes,
            ITERACIONES,
            LONGITUD_CLAVE_BITS
        )
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        spec.clearPassword()
        return Base64.getEncoder().encodeToString(hash)
    }

    // Comparación a tiempo constante para no filtrar información
    fun coincide(contrasena: String, salt: String, hash: String): Boolean {
        val calculado = derivar(contrasena, salt)
        val a = Base64.getDecoder().decode(calculado)
        val b = Base64.getDecoder().decode(hash)
        return MessageDigest.isEqual(a, b)
    }
}
