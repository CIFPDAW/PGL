package dev.danoglez.stockify.util

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import dev.danoglez.stockify.datos.Usuario
import dev.danoglez.stockify.datos.UsuarioDao
import dev.danoglez.stockify.ui.LoginActivity

// Evita repetir la misma lógica de sesión en varias Activities
fun AppCompatActivity.usuarioLogueado(): Usuario? {
    val sesion = Sesion(this)
    val usuario = UsuarioDao(this).buscarPorId(sesion.idUsuario())
    if (usuario == null) {
        cerrarSesion()
        return null
    }
    return usuario
}

fun AppCompatActivity.cerrarSesion() {
    // El siguiente usuario no debe ver avisos del anterior
    Avisos.cancelarTodos(this)
    Sesion(this).cerrar()
    val intent = Intent(this, LoginActivity::class.java)
    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    startActivity(intent)
    finish()
    // Al final: restauramos el tema del sistema al salir
    Tema.aplicar(Tema.SISTEMA)
}
