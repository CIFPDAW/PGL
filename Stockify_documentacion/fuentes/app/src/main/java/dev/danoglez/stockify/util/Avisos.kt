package dev.danoglez.stockify.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.TaskStackBuilder
import androidx.core.content.ContextCompat
import dev.danoglez.stockify.R
import dev.danoglez.stockify.ui.MainActivity
import dev.danoglez.stockify.ui.ProductoDetalleActivity

object Avisos {

    private const val CANAL_ID = "stock"

    // Desde Android 8 cada aviso va en un canal que el usuario puede silenciar
    fun crearCanal(context: Context) {
        val canal = NotificationChannel(
            CANAL_ID,
            context.getString(R.string.canal_stock),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(canal)
    }

    fun tienePermiso(context: Context): Boolean {
        // POST_NOTIFICATIONS solo existe desde API 33; antes no hacía falta
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun mostrar(
        context: Context,
        productoId: Long,
        nombre: String,
        aviso: Stock.Aviso,
        stock: Int
    ) {
        if (!tienePermiso(context)) return

        val titulo = when (aviso) {
            Stock.Aviso.BAJO ->
                context.getString(R.string.aviso_titulo_bajo, nombre)
            Stock.Aviso.AGOTADO ->
                context.getString(R.string.aviso_titulo_agotado, nombre)
        }
        val texto = when (aviso) {
            Stock.Aviso.BAJO ->
                context.resources.getQuantityString(
                    R.plurals.aviso_texto_bajo,
                    stock,
                    stock
                )
            Stock.Aviso.AGOTADO ->
                context.getString(R.string.aviso_texto_agotado)
        }

        // Back vuelve a la pantalla principal, no sale de la app
        val detalle = Intent(context, ProductoDetalleActivity::class.java).apply {
            putExtra(ProductoDetalleActivity.EXTRA_PRODUCTO_ID, productoId)
        }
        val pendiente = TaskStackBuilder.create(context)
            .addNextIntent(Intent(context, MainActivity::class.java))
            .addNextIntent(detalle)
            .getPendingIntent(
                productoId.toInt(),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(R.drawable.ic_aviso)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setAutoCancel(true)
            .setContentIntent(pendiente)
            .build()

        NotificationManagerCompat.from(context)
            .notify(productoId.toInt(), notificacion)
    }

    fun cancelar(context: Context, productoId: Long) {
        NotificationManagerCompat.from(context).cancel(productoId.toInt())
    }

    fun cancelarTodos(context: Context) {
        NotificationManagerCompat.from(context).cancelAll()
    }
}
