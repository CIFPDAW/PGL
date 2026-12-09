# Requisitos del enunciado

Estado: ✅ cumple, ⚠️ parcial, ❌ no encontrado. La comprobación se ha hecho leyendo el código, sin ejecutar la app.

| ID | Requisito | Estado | Evidencia | Apartado |
|---|---|---|---|---|
| R1 | Base de datos con 2 tablas o más | ✅ | 5 tablas: {{DatabaseHelper.kt|create table usuarios}}, {{DatabaseHelper.kt|create table categorias}}, {{DatabaseHelper.kt|create table proveedores}}, {{DatabaseHelper.kt|create table productos}}, {{DatabaseHelper.kt|create table movimientos}} | 4.1 |
| R2 | Mínimo 4 Activities | ✅ | 13 declaradas en `AndroidManifest.xml:21–85` y todas alcanzables (`navegacion.md`). 12 tienen código propio; `EscanerActivity` hereda la de ZXing | 2.1 y 5 |
| R3 | Registro y Login plenamente funcional | ✅ | Registro {{RegistroActivity.kt|fun registrar}}; login {{LoginActivity.kt|fun entrar}}; duplicados {{RegistroActivity.kt|id == -1L}}; hash y sal {{Contrasenas.kt|fun derivar}}; sesión {{Sesion.kt|fun guardar}}; cierre {{Navegacion.kt|fun AppCompatActivity.cerrarSesion}} | 4.2 y 4.3 |
| R4 | Perfil: datos | ✅ | Nombre editable, usuario visible y cambio de contraseña: {{PerfilActivity.kt|fun rellenarCampos}} y {{PerfilActivity.kt|fun cambiarContrasena}} | 4.5 |
| R4 | Perfil: preferencias | ✅ | Tema, moneda y avisos: se eligen en {{activity_perfil.xml|rgTema}}, {{activity_perfil.xml|spMoneda}} y {{activity_perfil.xml|swAvisos}}; se guardan en {{UsuarioDao.kt|fun actualizarPerfil}}; se aplican en {{PerfilActivity.kt|Tema.aplicar}}, {{MainActivity.kt|Dinero.conMoneda}} y {{MovimientoFormActivity.kt|else if (user.avisos)}} | 4.5 |
| V1 | Envío de información entre Activities | ✅ | Extras `producto_id`, `producto_nombre`, `proveedor_id`, `proveedor_nombre`, `codigo` y `USERNAME` (este, de vuelta). Ejemplos: {{ProveedoresActivity.kt|putExtra}} y {{RegistroActivity.kt|putExtra}} | 2.1 |
| V2 | Elementos multimedia | ✅ | Fotos de galería y cámara ({{ProductoFormActivity.kt|PickVisualMedia()}}, {{ProductoFormActivity.kt|TakePicture}}); dibujo en Canvas ({{GraficoCategoriasView.kt|override fun onDraw}}); escáner ({{Escaner.kt|ScanContract()}}). **No hay audio ni vídeo** | 4.10, 4.14 y 4.15 |
| V3 | Elementos adicionales | ✅ | Ver la lista siguiente | Varios |

## V3: elementos adicionales

| Elemento | ¿Existe? | Ubicación |
|---|---|---|
| RecyclerView con adaptadores propios | Sí, 3 | {{FilaAdapter.kt|class FilaAdapter}}, {{ProductoAdapter.kt|class ProductoAdapter}}, {{MovimientoAdapter.kt|class MovimientoAdapter}} |
| Diálogos | Sí | {{CategoriasActivity.kt|fun mostrarDialogo}} |
| SharedPreferences | Sí | {{Sesion.kt|getSharedPreferences}} |
| Permisos en ejecución | Sí | {{Escaner.kt|RequestPermission}} |
| Cámara y escáner | Sí | {{ProductoFormActivity.kt|TakePicture}}, {{Escaner.kt|ScanContract()}} |
| Notificaciones | Sí | {{Avisos.kt|NotificationCompat.Builder}} |
| Gráfico propio | Sí | {{GraficoCategoriasView.kt|class GraficoCategoriasView}} |
| Búsqueda y filtros | Sí | {{ProductosActivity.kt|doAfterTextChanged}} |
| Tema claro y oscuro | Sí | {{Tema.kt|fun aplicar}} |
| Transacciones | Sí | {{MovimientoDao.kt|beginTransaction}} |
| Papelera | Sí | {{ProductoDao.kt|fun moverAPapelera}} |
| Hilos secundarios | Sí | {{LoginActivity.kt|thread {}} |
| Tests unitarios | Sí, 33 | {{StockTest.kt|class StockTest}} |
| Fragments, menús, exportación, animaciones | No | No existen en el proyecto |

## Aspectos evaluados

| Aspecto | Estado | Evidencia | Apartado |
|---|---|---|---|
| Funcionalidades | ✅ | `analisis_funcionalidades.md` | 1 y 4 |
| Complejidad | ✅ | 5 tablas relacionadas, transacciones, vista propia, cámara y notificaciones | 4 |
| Interfaz y usabilidad | ✅ | Material 3, modo oscuro, mensajes de lista vacía y botones de 48dp (`layouts.md`) | 3 y 6 |
| Verificaciones y control de errores | ✅ | `validaciones_errores.md` | 4 y 6 |
| Código en el informe | ✅ preparado | `layouts.md`, `recursos.md`, `manifiesto.md` y `codigo/` | 3 a 5 |
| Vídeo de 5 minutos | Pendiente del alumno | Fuera de esta tarea | 6 |

