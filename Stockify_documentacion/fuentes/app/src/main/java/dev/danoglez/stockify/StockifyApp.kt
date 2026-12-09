package dev.danoglez.stockify

import android.app.Application
import dev.danoglez.stockify.datos.UsuarioDao
import dev.danoglez.stockify.util.Avisos
import dev.danoglez.stockify.util.Sesion
import dev.danoglez.stockify.util.Tema

class StockifyApp : Application() {

    override fun onCreate() {
        super.onCreate()
        Avisos.crearCanal(this)
        // Antes de dibujar Activities: así no parpadea el tema al arrancar
        val sesion = Sesion(this)
        val id = sesion.idUsuario()
        if (id != -1L) {
            val usuario = UsuarioDao(this).buscarPorId(id)
            if (usuario != null) {
                Tema.aplicar(usuario.tema)
            }
        }
    }
}
