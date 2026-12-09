package dev.danoglez.stockify.util

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import dev.danoglez.stockify.R
import dev.danoglez.stockify.ui.EscanerActivity

// Campo de la Activity: Android exige registrar los launchers antes de onStart
class Escaner(
    private val activity: ComponentActivity,
    alLeer: (String) -> Unit
) {

    // Primero el escaneo: el permiso lo usa si se concede
    private val lanzarEscaneo = activity.registerForActivityResult(ScanContract()) { resultado ->
        val contenido = resultado.contents?.trim()
        if (!contenido.isNullOrEmpty()) {
            alLeer(contenido)
        }
    }

    private val pedirPermiso = activity.registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            lanzarEscaneo.launch(opciones())
        } else {
            Toast.makeText(activity, R.string.error_permiso_escaner, Toast.LENGTH_LONG).show()
        }
    }

    fun escanear() {
        val permiso = ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA)
        if (permiso == PackageManager.PERMISSION_GRANTED) {
            lanzarEscaneo.launch(opciones())
        } else {
            pedirPermiso.launch(Manifest.permission.CAMERA)
        }
    }

    private fun opciones(): ScanOptions {
        return ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.ONE_D_CODE_TYPES)
            // Pantalla propia: el manifiesto decide la orientación
            setCaptureActivity(EscanerActivity::class.java)
            setOrientationLocked(false)
            setPrompt(activity.getString(R.string.escaner_mensaje))
            setBeepEnabled(false)
        }
    }
}
