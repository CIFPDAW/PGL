# Práctica 7 - Notas de voz (Android / Kotlin)

**Asignatura:** Programación Multimedia y Dispositivos Móviles (PGL)  
**Centro:** CIFP César Manrique · 2º DAM B  
**Alumno:** Francisco Daniel Darias González

Aplicación de grabación de notas de voz construida a partir de la actividad guiada
*Captura de audio* (`MediaRecorder` + `MediaPlayer`). Cada usuario inicia sesión, da un
nombre a sus grabaciones y puede reproducirlas o borrarlas escribiendo ese nombre.

El informe completo (código + explicación de cada sección) está en
**`Práctica 7 - Notas de voz.pdf`**.

## Requisitos del enunciado

| # | Requisito | Dónde |
|---|-----------|-------|
| 1 | Nombre de la grabación en un `EditText`; se usa para `audioFilePath` antes de grabar | `NotasActivity.iniciarGrabacion()` |
| 2 | Botón **Reproducir** por nombre | `NotasActivity.reproducirGrabacion()` |
| 3 | Botón **Borrar grabación** por nombre (`File.exists()` / `File.delete()`) | `NotasActivity.borrarGrabacion()` |
| 4 | Login + tablas `usuarios` y `notas` (usuario - nombre de nota) | `MainActivity`, `DatabaseHelper` |

Extras: lista de notas del usuario (pulsar una rellena el `EditText`), nombres de fichero sin
tildes ni símbolos, botones bloqueados mientras se graba y grabación que se guarda si la app pasa
a segundo plano o se gira la pantalla.

## Dónde se guardan las notas

```
/storage/emulated/0/Android/data/dev.danoglez.prctica7/files/<usuario>_<nota>.3gp
```

Ejemplo: el usuario `Alejandro` escribe "Reunión" → `Alejandro_Reunion.3gp`.
Se usa `_` como separador para que dos combinaciones distintas (p. ej. `Ana` + `Reunion` y
`AnaR` + `eunion`) no generen el mismo fichero.

## Estructura

```
app/src/main/
├── AndroidManifest.xml          Permiso RECORD_AUDIO y las dos activities
├── java/dev/danoglez/prctica7/
│   ├── DatabaseHelper.kt        Base de datos NotasVozBD (usuarios, notas)
│   ├── MainActivity.kt          Login y registro
│   └── NotasActivity.kt         Grabar / Detener / Reproducir / Borrar / lista
└── res/layout/
    ├── activity_main.xml        Interfaz del login
    └── activity_notas.xml       Interfaz de las notas
docs/                            Enunciado, capturas e informes (PDF/DOCX)
generate_pdf.py                  Genera el informe PDF a partir del código
```

## Ejecutar

Abrir la carpeta `Prctica7` en Android Studio y ejecutar la configuración `app`.
La primera vez la app pide permiso para usar el micrófono.

## Regenerar el informe

El script lee el código directamente de los ficheros del proyecto, así que el PDF siempre
coincide con el código. Necesita `reportlab` (con Python 3.9 usar `pip install "reportlab==4.0.9"`):

```bash
python3 generate_pdf.py
```
