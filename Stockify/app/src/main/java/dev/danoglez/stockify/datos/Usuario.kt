package dev.danoglez.stockify.datos

// Datos públicos del usuario; la contraseña nunca sale de la BD
data class Usuario(
    val id: Long,
    val username: String,
    val nombre: String,
    val moneda: String,
    val tema: String,
    val avisos: Boolean
)
