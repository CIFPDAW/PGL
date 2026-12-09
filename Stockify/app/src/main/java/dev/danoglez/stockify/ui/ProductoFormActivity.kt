package dev.danoglez.stockify.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import dev.danoglez.stockify.R
import dev.danoglez.stockify.datos.CategoriaDao
import dev.danoglez.stockify.datos.Producto
import dev.danoglez.stockify.datos.ProductoDao
import dev.danoglez.stockify.datos.ProveedorDao
import dev.danoglez.stockify.datos.Usuario
import dev.danoglez.stockify.databinding.ActivityProductoFormBinding
import dev.danoglez.stockify.util.Dinero
import dev.danoglez.stockify.util.Escaner
import dev.danoglez.stockify.util.Fotos
import dev.danoglez.stockify.util.ajustarBarras
import dev.danoglez.stockify.util.usuarioLogueado
import java.io.File
import kotlin.concurrent.thread

class ProductoFormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PRODUCTO_ID = "producto_id"
        const val EXTRA_CODIGO = "codigo"
        private const val CLAVE_FOTO_ACTUAL = "foto_actual"
    }

    private lateinit var binding: ActivityProductoFormBinding
    private lateinit var dao: ProductoDao
    private lateinit var categoriaDao: CategoriaDao
    private lateinit var proveedorDao: ProveedorDao
    private var usuario: Usuario? = null

    private var productoId: Long = -1L
    private var esEdicion = false
    private var stockActual = 0
    private var guardado = false

    // fotoOriginal: la de la BD; fotoActual: la que se ve (puede ser nueva)
    private var fotoOriginal: String? = null
    private var fotoActual: String? = null

    private val idsCategoria = mutableListOf<Long?>()
    private val idsProveedor = mutableListOf<Long?>()

    private val elegirGaleria = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) procesarUriFoto(uri)
    }

    private val pedirPermisoCamara = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            lanzarCamara()
        } else {
            Toast.makeText(this, R.string.error_permiso_camara, Toast.LENGTH_LONG).show()
        }
    }

    private val hacerFoto = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { ok ->
        if (ok) {
            procesarUriFoto(uriCamara())
        }
    }

    private val escaner = Escaner(this) { codigo ->
        binding.etCodigo.setText(codigo)
        actualizarErrorCodigo(codigo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityProductoFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.ajustarBarras()

        usuario = usuarioLogueado() ?: return
        dao = ProductoDao(this)
        categoriaDao = CategoriaDao(this)
        proveedorDao = ProveedorDao(this)

        productoId = intent.getLongExtra(EXTRA_PRODUCTO_ID, -1L)
        esEdicion = productoId >= 0

        binding.toolbar.title = getString(
            if (esEdicion) R.string.editar_producto else R.string.nuevo_producto
        )
        binding.toolbar.setNavigationOnClickListener { finish() }

        prepararSpinners()

        if (esEdicion) {
            val producto = dao.obtener(usuario!!.id, productoId)
            if (producto == null) {
                finish()
                return
            }
            rellenarCampos(producto)
            binding.tilStock.visibility = View.GONE
        } else if (savedInstanceState == null) {
            // Solo al crear: rellenamos el código que vino del escáner del menú
            val codigoExtra = intent.getStringExtra(EXTRA_CODIGO)?.trim().orEmpty()
            if (codigoExtra.isNotEmpty()) {
                binding.etCodigo.setText(codigoExtra)
            }
        }

        if (savedInstanceState != null) {
            fotoActual = savedInstanceState.getString(CLAVE_FOTO_ACTUAL)
        }

        actualizarFotoUi()

        binding.tilCodigo.setEndIconOnClickListener {
            escaner.escanear()
        }
        binding.btnGaleria.setOnClickListener {
            elegirGaleria.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        binding.btnCamara.setOnClickListener { comprobarCamara() }
        binding.btnQuitarFoto.setOnClickListener { quitarFoto() }
        binding.btnGuardar.setOnClickListener { guardar() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(CLAVE_FOTO_ACTUAL, fotoActual)
    }

    override fun onDestroy() {
        // Al salir sin guardar, borramos solo la foto nueva no persistida
        if (isFinishing && !guardado) {
            borrarFotoNuevaSiHaceFalta()
        }
        super.onDestroy()
    }

    private fun rellenarCampos(producto: Producto) {
        fotoOriginal = producto.foto
        fotoActual = producto.foto
        stockActual = producto.stock

        binding.etNombre.setText(producto.nombre)
        binding.etSku.setText(producto.sku)
        binding.etCodigo.setText(producto.codigoBarras.orEmpty())
        binding.etPrecio.setText(Dinero.paraEditar(producto.precioCentimos))
        binding.etStockMinimo.setText(producto.stockMinimo.toString())

        val posCat = idsCategoria.indexOf(producto.categoriaId).coerceAtLeast(0)
        binding.spCategoria.setSelection(posCat)
        val posProv = idsProveedor.indexOf(producto.proveedorId).coerceAtLeast(0)
        binding.spProveedor.setSelection(posProv)
    }

    private fun prepararSpinners() {
        val user = usuario ?: return

        val nombresCat = mutableListOf(getString(R.string.sin_categoria))
        idsCategoria.clear()
        idsCategoria.add(null)
        for (cat in categoriaDao.listar(user.id)) {
            nombresCat.add(cat.nombre)
            idsCategoria.add(cat.id)
        }
        binding.spCategoria.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            nombresCat
        )

        val nombresProv = mutableListOf(getString(R.string.sin_proveedor))
        idsProveedor.clear()
        idsProveedor.add(null)
        for (prov in proveedorDao.listar(user.id)) {
            nombresProv.add(prov.nombre)
            idsProveedor.add(prov.id)
        }
        binding.spProveedor.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            nombresProv
        )
    }

    private fun comprobarCamara() {
        // El manifiesto declara CAMERA, así que Android exige el permiso
        // aunque solo abramos la app de cámara del sistema
        val permiso = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
        if (permiso == PackageManager.PERMISSION_GRANTED) {
            lanzarCamara()
        } else {
            pedirPermisoCamara.launch(Manifest.permission.CAMERA)
        }
    }

    // Misma ruta fija: si Android recrea la Activity con la cámara abierta, no perdemos la foto
    private fun uriCamara(): Uri {
        val carpeta = File(cacheDir, "camara")
        if (!carpeta.exists()) carpeta.mkdirs()
        val archivo = File(carpeta, "foto.jpg")
        return FileProvider.getUriForFile(this, "$packageName.fotos", archivo)
    }

    private fun lanzarCamara() {
        try {
            hacerFoto.launch(uriCamara())
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_sin_camara, Toast.LENGTH_LONG).show()
        }
    }

    private fun procesarUriFoto(uri: Uri) {
        mostrarCargaFoto(true)
        thread {
            val nombreNuevo = Fotos.guardar(this, uri)
            runOnUiThread {
                if (isFinishing || isDestroyed) {
                    // La Activity murió: no dejamos el archivo huérfano
                    if (nombreNuevo != null) Fotos.borrar(this, nombreNuevo)
                    return@runOnUiThread
                }
                mostrarCargaFoto(false)
                if (nombreNuevo == null) {
                    Toast.makeText(this, R.string.error_foto, Toast.LENGTH_LONG).show()
                    return@runOnUiThread
                }
                // Si había una foto nueva sin guardar, la sustituimos y borramos la anterior
                if (fotoActual != null && fotoActual != fotoOriginal) {
                    Fotos.borrar(this, fotoActual)
                }
                fotoActual = nombreNuevo
                actualizarFotoUi()
            }
        }
    }

    private fun quitarFoto() {
        if (fotoActual != null && fotoActual != fotoOriginal) {
            Fotos.borrar(this, fotoActual)
        }
        fotoActual = null
        actualizarFotoUi()
    }

    private fun actualizarFotoUi() {
        binding.ivFoto.mostrarFoto(fotoActual, 512)
        binding.btnQuitarFoto.visibility =
            if (fotoActual != null) View.VISIBLE else View.GONE
    }

    private fun mostrarCargaFoto(cargando: Boolean) {
        binding.pbFoto.visibility = if (cargando) View.VISIBLE else View.GONE
        binding.btnGaleria.isEnabled = !cargando
        binding.btnCamara.isEnabled = !cargando
        binding.btnQuitarFoto.isEnabled = !cargando
        binding.btnGuardar.isEnabled = !cargando
    }

    private fun guardar() {
        val user = usuario ?: return

        binding.tilNombre.error = null
        binding.tilSku.error = null
        binding.tilCodigo.error = null
        binding.tilPrecio.error = null
        binding.tilStock.error = null
        binding.tilStockMinimo.error = null

        val nombre = binding.etNombre.text?.toString()?.trim().orEmpty()
        val sku = binding.etSku.text?.toString()?.trim().orEmpty()
        val codigoTexto = binding.etCodigo.text?.toString()?.trim().orEmpty()
        val codigo = codigoTexto.ifEmpty { null }
        val precioTexto = binding.etPrecio.text?.toString()?.trim().orEmpty()
        val stockTexto = binding.etStock.text?.toString()?.trim().orEmpty()
        val stockMinTexto = binding.etStockMinimo.text?.toString()?.trim().orEmpty()

        var hayError = false

        if (nombre.isEmpty()) {
            binding.tilNombre.error = getString(R.string.error_campo_obligatorio)
            hayError = true
        }
        if (sku.isEmpty()) {
            binding.tilSku.error = getString(R.string.error_campo_obligatorio)
            hayError = true
        }

        val precio = Dinero.aCentimos(precioTexto)
        if (precioTexto.isEmpty()) {
            binding.tilPrecio.error = getString(R.string.error_campo_obligatorio)
            hayError = true
        } else if (precio == null) {
            binding.tilPrecio.error = getString(R.string.error_precio)
            hayError = true
        }

        val stock = if (esEdicion) {
            stockActual
        } else {
            if (stockTexto.isEmpty()) {
                0
            } else {
                val valor = stockTexto.toIntOrNull()
                if (valor == null || valor < 0) {
                    binding.tilStock.error = getString(R.string.error_cantidad)
                    hayError = true
                    0
                } else {
                    valor
                }
            }
        }

        val stockMinimo = if (stockMinTexto.isEmpty()) {
            0
        } else {
            val valor = stockMinTexto.toIntOrNull()
            if (valor == null || valor < 0) {
                binding.tilStockMinimo.error = getString(R.string.error_cantidad)
                hayError = true
                0
            } else {
                valor
            }
        }

        if (sku.isNotEmpty() && dao.existeSku(user.id, sku, productoId)) {
            binding.tilSku.error = getString(R.string.error_sku_existe)
            hayError = true
        }
        if (actualizarErrorCodigo(codigo)) {
            hayError = true
        }

        if (hayError || precio == null) return

        val posCat = binding.spCategoria.selectedItemPosition.coerceAtLeast(0)
        val posProv = binding.spProveedor.selectedItemPosition.coerceAtLeast(0)

        val producto = Producto(
            id = if (esEdicion) productoId else 0L,
            nombre = nombre,
            sku = sku,
            codigoBarras = codigo,
            precioCentimos = precio,
            stock = stock,
            stockMinimo = stockMinimo,
            foto = fotoActual,
            categoriaId = idsCategoria.getOrNull(posCat),
            categoriaNombre = null,
            proveedorId = idsProveedor.getOrNull(posProv),
            proveedorNombre = null
        )

        val ok = if (esEdicion) {
            dao.actualizar(user.id, producto)
        } else {
            dao.insertar(
                user.id,
                producto,
                getString(R.string.stock_inicial)
            ) != -1L
        }

        if (!ok) {
            Toast.makeText(this, R.string.error_guardar, Toast.LENGTH_LONG).show()
            return
        }

        // Tras guardar bien, borramos la foto antigua si se sustituyó o quitó
        if (fotoOriginal != null && fotoOriginal != fotoActual) {
            Fotos.borrar(this, fotoOriginal)
        }

        guardado = true
        Toast.makeText(this, R.string.producto_guardado, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun borrarFotoNuevaSiHaceFalta() {
        if (fotoActual != null && fotoActual != fotoOriginal) {
            Fotos.borrar(this, fotoActual)
        }
    }

    // true si el código ya pertenece a otro producto (incluye papelera)
    private fun actualizarErrorCodigo(codigo: String?): Boolean {
        val user = usuario ?: return false
        if (codigo == null) {
            binding.tilCodigo.error = null
            return false
        }
        val existe = dao.existeCodigo(user.id, codigo, productoId)
        binding.tilCodigo.error = if (existe) {
            getString(R.string.error_codigo_existe)
        } else {
            null
        }
        return existe
    }
}
