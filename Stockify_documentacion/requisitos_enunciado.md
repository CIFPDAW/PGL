# Requisitos del enunciado

Estado: ✅ cumple, ⚠️ parcial, ❌ no encontrado. La comprobación se ha hecho leyendo el código, sin ejecutar la app.

| ID | Requisito | Estado | Evidencia | Apartado |
|---|---|---|---|---|
| R1 | Base de datos con 2 tablas o más | ✅ | 5 tablas: `DatabaseHelper.kt:34`, `DatabaseHelper.kt:47`, `DatabaseHelper.kt:57`, `DatabaseHelper.kt:69`, `DatabaseHelper.kt:91` | 4.1 |
| R2 | Mínimo 4 Activities | ✅ | 13 declaradas en `AndroidManifest.xml:21–85` y todas alcanzables (`navegacion.md`). 12 tienen código propio; `EscanerActivity` hereda la de ZXing | 2.1 y 5 |
| R3 | Registro y Login plenamente funcional | ✅ | Registro `RegistroActivity.kt:37`; login `LoginActivity.kt:68`; duplicados `RegistroActivity.kt:88`; hash y sal `Contrasenas.kt:22`; sesión `Sesion.kt:10`; cierre `Navegacion.kt:20` | 4.2 y 4.3 |
| R4 | Perfil: datos | ✅ | Nombre editable, usuario visible y cambio de contraseña: `PerfilActivity.kt:60` y `PerfilActivity.kt:110` | 4.5 |
| R4 | Perfil: preferencias | ✅ | Tema, moneda y avisos: se eligen en `activity_perfil.xml:111`, `activity_perfil.xml:148` y `activity_perfil.xml:156`; se guardan en `UsuarioDao.kt:55`; se aplican en `PerfilActivity.kt:107`, `MainActivity.kt:110` y `MovimientoFormActivity.kt:150` | 4.5 |
| V1 | Envío de información entre Activities | ✅ | Extras `producto_id`, `producto_nombre`, `proveedor_id`, `proveedor_nombre`, `codigo` y `USERNAME` (este, de vuelta). Ejemplos: `ProveedoresActivity.kt:115` y `RegistroActivity.kt:91` | 2.1 |
| V2 | Elementos multimedia | ✅ | Fotos de galería y cámara (`ProductoFormActivity.kt:59`, `ProductoFormActivity.kt:75`); dibujo en Canvas (`GraficoCategoriasView.kt:76`); escáner (`Escaner.kt:21`). **No hay audio ni vídeo** | 4.10, 4.14 y 4.15 |
| V3 | Elementos adicionales | ✅ | Ver la lista siguiente | Varios |

## V3: elementos adicionales

| Elemento | ¿Existe? | Ubicación |
|---|---|---|
| RecyclerView con adaptadores propios | Sí, 3 | `FilaAdapter.kt:17`, `ProductoAdapter.kt:11`, `MovimientoAdapter.kt:15` |
| Diálogos | Sí | `CategoriasActivity.kt:80` |
| SharedPreferences | Sí | `Sesion.kt:8` |
| Permisos en ejecución | Sí | `Escaner.kt:29` |
| Cámara y escáner | Sí | `ProductoFormActivity.kt:75`, `Escaner.kt:21` |
| Notificaciones | Sí | `Avisos.kt:81` |
| Gráfico propio | Sí | `GraficoCategoriasView.kt:17` |
| Búsqueda y filtros | Sí | `ProductosActivity.kt:10` |
| Tema claro y oscuro | Sí | `Tema.kt:12` |
| Transacciones | Sí | `MovimientoDao.kt:22` |
| Papelera | Sí | `ProductoDao.kt:241` |
| Hilos secundarios | Sí | `LoginActivity.kt:89` |
| Tests unitarios | Sí, 33 | `StockTest.kt:8` |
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

