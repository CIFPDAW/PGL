"""
Genera el informe en PDF de la Práctica 7 - Notas de voz.

El código fuente se lee directamente de los ficheros del proyecto, de modo que
el PDF siempre refleja el código real. Uso (requiere reportlab):

    python3 generate_pdf.py
"""
import os
import re
from xml.sax.saxutils import escape

from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm
from reportlab.platypus import (BaseDocTemplate, Frame, Image, KeepTogether, PageBreak,
                                PageTemplate, Paragraph, Preformatted, Spacer, Table,
                                TableStyle)
from reportlab.platypus.tableofcontents import TableOfContents

BASE = os.path.dirname(os.path.abspath(__file__))
MAIN = os.path.join(BASE, "app", "src", "main")
JAVA = os.path.join(MAIN, "java", "dev", "danoglez", "prctica7")
CAPTURAS = os.path.join(BASE, "docs", "capturas")
SALIDA = os.path.join(BASE, "Práctica 7 - Notas de voz.pdf")

ALUMNO = "Francisco Daniel Darias González"
CABECERA = "Práctica 7 - Notas de voz (MediaRecorder, MediaPlayer y SQLite) | 2º DAM B (PGL)"

AZUL_OSCURO = colors.HexColor("#1A237E")
AZUL = colors.HexColor("#3F51B5")
GRIS_TEXTO = colors.HexColor("#222222")


def leer(ruta):
    with open(ruta, encoding="utf-8") as f:
        return f.read().rstrip("\n")


# ============================================================================
# Estilos
# ============================================================================
ss = getSampleStyleSheet()

st_titulo = ParagraphStyle("Titulo", parent=ss["Normal"], fontName="Helvetica-Bold",
                           fontSize=28, leading=34, alignment=1, textColor=AZUL_OSCURO)
st_subtitulo = ParagraphStyle("Subtitulo", parent=ss["Normal"], fontName="Helvetica",
                              fontSize=17, leading=22, alignment=1, textColor=AZUL)
st_meta = ParagraphStyle("Meta", parent=ss["Normal"], fontName="Helvetica", fontSize=12,
                         leading=18, textColor=colors.HexColor("#333333"))
st_h1 = ParagraphStyle("H1", parent=ss["Normal"], fontName="Helvetica-Bold", fontSize=16,
                       leading=20, textColor=AZUL_OSCURO, spaceBefore=14, spaceAfter=8,
                       keepWithNext=True)
st_h2 = ParagraphStyle("H2", parent=ss["Normal"], fontName="Helvetica-Bold", fontSize=12,
                       leading=15, textColor=AZUL, spaceBefore=10, spaceAfter=5,
                       keepWithNext=True)
st_h3 = ParagraphStyle("H3", parent=ss["Normal"], fontName="Helvetica-Bold", fontSize=10.5,
                       leading=13, textColor=colors.HexColor("#5C6BC0"), spaceBefore=8,
                       spaceAfter=4, keepWithNext=True)
st_expl = ParagraphStyle("Expl", parent=st_h3)  # mismo aspecto que H3 pero fuera del índice
st_body = ParagraphStyle("Body", parent=ss["Normal"], fontName="Helvetica", fontSize=9.5,
                         leading=13.5, textColor=GRIS_TEXTO, spaceAfter=5, alignment=4)
st_bullet = ParagraphStyle("Bullet", parent=st_body, leftIndent=14, firstLineIndent=-9,
                           spaceAfter=3, alignment=0)
st_code = ParagraphStyle("Code", parent=ss["Normal"], fontName="Courier", fontSize=7.5,
                         leading=9.5, textColor=colors.HexColor("#0D47A1"),
                         backColor=colors.HexColor("#F5F5F5"),
                         borderColor=colors.HexColor("#E0E0E0"), borderWidth=0.8,
                         borderPadding=5, spaceBefore=6, spaceAfter=10)
st_celda = ParagraphStyle("Celda", parent=st_body, fontSize=8.5, leading=11, spaceAfter=0,
                          alignment=0)
st_celda_cab = ParagraphStyle("CeldaCab", parent=st_celda, fontName="Helvetica-Bold",
                              textColor=colors.white)
st_pie_img = ParagraphStyle("PieImg", parent=st_body, fontSize=8, leading=10, alignment=1,
                            textColor=colors.HexColor("#555555"))
st_toc1 = ParagraphStyle("TOC1", parent=st_body, fontName="Helvetica-Bold", fontSize=10,
                         leftIndent=0, spaceBefore=4, spaceAfter=0)
st_toc2 = ParagraphStyle("TOC2", parent=st_body, fontSize=9.5, leftIndent=16, spaceAfter=0)
st_toc3 = ParagraphStyle("TOC3", parent=st_body, fontSize=9, leftIndent=32, spaceAfter=0,
                         textColor=colors.HexColor("#444444"))


def md(texto):
    """Mini-markdown: **negrita** y `código` sobre texto escapado para reportlab."""
    t = escape(texto)
    t = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", t)
    t = re.sub(r"`(.+?)`", r'<font face="Courier" color="#0D47A1">\1</font>', t)
    return t


def p(texto):
    return Paragraph(md(texto), st_body)


def bullets(lista):
    return [Paragraph("•  " + md(b), st_bullet) for b in lista]


def codigo(texto):
    # maxLineLength parte las líneas largas para que no se salgan de la página
    return Preformatted(texto, st_code, maxLineLength=104, newLineChars="        ")


def tabla(filas, anchos, cabecera=True):
    datos = []
    for i, fila in enumerate(filas):
        estilo = st_celda_cab if (cabecera and i == 0) else st_celda
        datos.append([Paragraph(md(c), estilo) for c in fila])
    t = Table(datos, colWidths=anchos, repeatRows=1 if cabecera else 0)
    estilo = [
        ("GRID", (0, 0), (-1, -1), 0.5, colors.HexColor("#C5CAE9")),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("TOPPADDING", (0, 0), (-1, -1), 4),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 4),
        ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, colors.HexColor("#F3F4FB")]),
    ]
    if cabecera:
        estilo.append(("BACKGROUND", (0, 0), (-1, 0), AZUL))
    t.setStyle(TableStyle(estilo))
    return t


# ============================================================================
# Plantilla del documento (con índice automático)
# ============================================================================
class Informe(BaseDocTemplate):
    def __init__(self, filename, **kw):
        super().__init__(filename, pagesize=A4, leftMargin=54, rightMargin=54,
                         topMargin=66, bottomMargin=54, title="Práctica 7 - Notas de voz",
                         author=ALUMNO, **kw)
        frame = Frame(self.leftMargin, self.bottomMargin, self.width, self.height, id="f")
        self.addPageTemplates([PageTemplate(id="todas", frames=[frame], onPage=self.decorar)])
        self._num_marcador = 0

    def decorar(self, canv, doc):
        canv.saveState()
        ancho, alto = A4
        canv.setFont("Helvetica", 8.5)
        canv.setFillColor(colors.HexColor("#555555"))
        if doc.page > 1:
            canv.drawString(54, alto - 40, CABECERA)
            canv.setStrokeColor(colors.HexColor("#CCCCCC"))
            canv.setLineWidth(0.5)
            canv.line(54, alto - 46, ancho - 54, alto - 46)
        canv.drawString(54, 30, f"{ALUMNO}    ·    2º DAM B    ·    PGL")
        canv.drawRightString(ancho - 54, 30, str(doc.page))
        canv.restoreState()

    def afterFlowable(self, flowable):
        # Registra los títulos en el índice y como marcadores del PDF
        if isinstance(flowable, Paragraph) and flowable.style.name in ("H1", "H2", "H3"):
            nivel = {"H1": 0, "H2": 1, "H3": 2}[flowable.style.name]
            texto = flowable.getPlainText()
            self._num_marcador += 1
            clave = f"sec{self._num_marcador}"
            self.canv.bookmarkPage(clave)
            self.canv.addOutlineEntry(texto, clave, level=nivel, closed=nivel > 0)
            self.notify("TOCEntry", (nivel, texto, self.page, clave))

    def handle_documentBegin(self):
        self._num_marcador = 0
        super().handle_documentBegin()


# ============================================================================
# Contenido
# ============================================================================
def portada(story):
    story.append(Spacer(1, 60))
    story.append(Paragraph("Práctica 7", st_titulo))
    story.append(Spacer(1, 12))
    story.append(Paragraph("Notas de voz con login y base de datos SQLite", st_subtitulo))
    story.append(Spacer(1, 6))
    story.append(Paragraph("Android (Kotlin) · MediaRecorder · MediaPlayer · SQLiteOpenHelper",
                           ParagraphStyle("s", parent=st_subtitulo, fontSize=11,
                                          textColor=colors.HexColor("#7986CB"))))
    story.append(Spacer(1, 130))
    story.append(Paragraph(
        "<b>Asignatura:</b> Programación Multimedia y Dispositivos Móviles (PGL)<br/><br/>"
        "<b>Centro:</b> CIFP César Manrique<br/><br/>"
        "<b>Curso / Grupo:</b> 2º DAM B<br/><br/>"
        f"<b>Alumno:</b> {ALUMNO}<br/><br/>"
        "<b>Fecha:</b> Noviembre 2026", st_meta))
    story.append(PageBreak())


def indice(story):
    story.append(Paragraph("Índice", ParagraphStyle("IndiceTit", parent=st_h1)))
    toc = TableOfContents()
    toc.levelStyles = [st_toc1, st_toc2, st_toc3]
    toc.dotsMinLevel = 0
    story.append(toc)
    story.append(PageBreak())


def seccion_descripcion(story):
    story.append(Paragraph("1. Descripción de la práctica", st_h1))
    story.append(p(
        "Partiendo de la actividad guiada **Captura de audio** (una pantalla con los botones "
        "Grabar, Detener grabación y Reproducir grabación, un `TextView` de estado, "
        "`MediaRecorder` para grabar y `MediaPlayer` para reproducir), se ha construido una "
        "aplicación de **notas de voz** en la que cada usuario inicia sesión, da un nombre a "
        "cada grabación y puede reproducirla o borrarla escribiendo ese mismo nombre."))
    story.append(p("La siguiente tabla resume cómo se ha resuelto cada punto del enunciado:"))
    story.append(tabla([
        ["Requisito del enunciado", "Solución implementada"],
        ["**1. Asignar nombre a la grabación**",
         "`EditText` `etNombreNota`. Al pulsar **Grabar** se toma el texto, se construye el "
         "nombre del fichero y se asigna a `audioFilePath` antes de llamar a "
         "`MediaRecorder.setOutputFile()`. Al pulsar **Detener** se cierra el fichero y la nota "
         "se registra en la base de datos."],
        ["**2. Reproducir grabación por nombre**",
         "Botón **Reproducir**: calcula la misma ruta a partir del texto del `EditText`, "
         "comprueba con `File.exists()` que la nota existe y la reproduce con `MediaPlayer`."],
        ["**3. Borrar grabación por nombre**",
         "Botón **Borrar grabación**: usa el código de ayuda del enunciado "
         "(`File(audioFilePath)`, `exists()` y `delete()`) y elimina también la fila de la BD."],
        ["**4. Login y base de datos**",
         "Pantalla de login/registro (`MainActivity`). Tabla `usuarios` con las cuentas y tabla "
         "`notas` con la relación usuario - nombre de nota. Los ficheros se guardan como "
         "`<usuario>_<nota>.3gp`, así dos usuarios pueden usar el mismo nombre de nota."],
    ], [150, 337]))
    story.append(Spacer(1, 8))
    story.append(p("Además, se han añadido algunas mejoras que hacen la aplicación más cómoda y robusta:"))
    story.extend(bullets([
        "**Lista de notas del usuario** (`ListView`): muestra las notas guardadas y, al pulsar una, "
        "copia su nombre en el `EditText` para reproducirla o borrarla sin tener que escribirlo.",
        "**Nombres de fichero seguros:** se quitan tildes y símbolos y los espacios pasan a guiones "
        "(\"Reunión\" se guarda como `Reunion`, igual que en el ejemplo del enunciado).",
        "**Control de botones:** mientras se graba solo está activo **Detener**, para que no se pueda "
        "reproducir, borrar ni cerrar sesión a mitad de una grabación.",
        "**Gestión del ciclo de vida:** si la aplicación pasa a segundo plano o se gira la pantalla "
        "mientras se graba, la grabación se detiene y se guarda; los recursos de audio siempre se liberan.",
        "**Seguridad básica:** las consultas SQL usan parámetros (`?`) en lugar de concatenar texto, "
        "lo que evita la inyección SQL.",
    ]))


def seccion_arquitectura(story):
    story.append(Paragraph("2. Estructura y funcionamiento general", st_h1))

    story.append(Paragraph("2.1 Ficheros del proyecto", st_h2))
    story.append(codigo(
        "Prctica7/\n"
        "├── app/src/main/\n"
        "│   ├── AndroidManifest.xml            Permisos y declaración de las dos activities\n"
        "│   ├── java/dev/danoglez/prctica7/\n"
        "│   │   ├── DatabaseHelper.kt          Creación de la BD SQLite (tablas usuarios y notas)\n"
        "│   │   ├── MainActivity.kt            Pantalla de login y registro\n"
        "│   │   └── NotasActivity.kt           Grabar, detener, reproducir, borrar y listar notas\n"
        "│   └── res/layout/\n"
        "│       ├── activity_main.xml          Interfaz del login\n"
        "│       └── activity_notas.xml         Interfaz de las notas de voz\n"
        "├── docs/capturas/                     Capturas de pantalla de las pruebas\n"
        "└── generate_pdf.py                    Script que genera este informe"
        .replace("├──", "|--").replace("└──", "`--").replace("│", "|")))

    story.append(Paragraph("2.2 Flujo entre pantallas", st_h2))
    izq = ["+------------------+", "|   MainActivity   |", "| (Login/Registro) |",
           "|                  |", "|                  |", "+------------------+"]
    med = ["", "  login correcto: putExtra(\"USERNAME\")", "  ------------------------------------>",
           "", "  <------------------------------------", "  Cerrar sesión (CLEAR_TASK)"]
    der = ["+---------------------+", "|    NotasActivity    |", "| Grabar / Detener    |",
           "| Reproducir / Borrar |", "| Lista de notas      |", "+---------------------+"]
    story.append(codigo("\n".join(a + b.ljust(42) + c for a, b, c in zip(izq, med, der))))
    story.append(p(
        "`MainActivity` es la actividad de arranque. Cuando el login es correcto abre "
        "`NotasActivity` pasándole el nombre de usuario en el `Intent` y se cierra con `finish()`, "
        "de modo que el botón Atrás no vuelve al login. El botón **Cerrar sesión** hace el camino "
        "inverso limpiando la pila de actividades."))

    story.append(Paragraph("2.3 Base de datos", st_h2))
    story.append(p("La base de datos `NotasVozBD` tiene dos tablas:"))
    story.append(tabla([
        ["Tabla", "Columna", "Descripción"],
        ["usuarios", "`id`", "Clave primaria autoincremental."],
        ["", "`username`", "Nombre de usuario, único y sin distinguir mayúsculas (`collate nocase`)."],
        ["", "`password`", "Contraseña del usuario."],
        ["notas", "`id`", "Clave primaria autoincremental."],
        ["", "`usuario`", "Usuario propietario de la nota (clave foránea a `usuarios.username`)."],
        ["", "`nombre`", "Nombre de la nota tal y como se escribió (ej: \"Reunión\")."],
        ["", "`archivo`", "Nombre del fichero de audio (ej: `Alejandro_Reunion.3gp`). "
                          "La pareja (`usuario`, `archivo`) es única."],
    ], [70, 75, 342]))

    story.append(Paragraph("2.4 Nombre y ubicación de los ficheros de audio", st_h2))
    story.append(p(
        "Las notas se guardan en la carpeta privada de la aplicación que devuelve "
        "`getExternalFilesDir(null)`, que en el dispositivo es "
        "`/storage/emulated/0/Android/data/dev.danoglez.prctica7/files/`, la misma ruta que propone "
        "el enunciado. A diferencia de `externalCacheDir` (la que usa la actividad guiada), esta "
        "carpeta no la vacía el sistema cuando necesita espacio, por lo que las notas no se pierden. "
        "Algunos ejemplos reales obtenidos en las pruebas:"))
    story.append(tabla([
        ["Usuario", "Texto escrito en el EditText", "Fichero generado"],
        ["Alejandro", "Reunión", "`Alejandro_Reunion.3gp`"],
        ["Maria", "Reunión", "`Maria_Reunion.3gp`"],
        ["Maria", "Lista compra", "`Maria_Lista-compra.3gp`"],
    ], [110, 160, 217]))
    story.append(Spacer(1, 6))
    story.append(p(
        "El enunciado sugiere unir usuario y nota sin separador (`AlejandroReunion.3gp`). Se ha "
        "añadido un guion bajo porque sin él dos combinaciones distintas pueden dar el mismo fichero: "
        "el usuario \"Ana\" con la nota \"Reunion\" y el usuario \"AnaR\" con la nota \"eunion\" "
        "generarían ambos `AnaReunion.3gp`. Como el nombre de usuario solo admite letras y números y "
        "el nombre limpio de la nota nunca contiene `_`, el separador hace que cada fichero "
        "pertenezca a un único usuario."))


def seccion_manifest(story):
    story.append(PageBreak())
    story.append(Paragraph("3. AndroidManifest.xml", st_h1))
    story.append(codigo(leer(os.path.join(MAIN, "AndroidManifest.xml"))))
    story.append(Paragraph("Explicación", st_expl))
    story.extend(bullets([
        "**`RECORD_AUDIO`:** permiso para usar el micrófono. Es un permiso peligroso, así que además "
        "de declararlo aquí hay que pedirlo al usuario en tiempo de ejecución (lo hace "
        "`NotasActivity.solicitarPermisos()`).",
        "**`WRITE_EXTERNAL_STORAGE` con `maxSdkVersion=\"28\"`:** la actividad guiada declara este "
        "permiso. Se mantiene, pero limitado a Android 9 o anterior, porque desde Android 10 una "
        "aplicación puede escribir en su propia carpeta `Android/data/<paquete>/files` sin ningún "
        "permiso y en Android 13+ el sistema lo deniega siempre. Por eso no se pide en tiempo de ejecución.",
        "**`<application>`:** configuración general (icono, nombre `@string/app_name` y tema Material 3).",
        "**`MainActivity`:** tiene el `intent-filter` `MAIN` / `LAUNCHER`, así que es la pantalla que "
        "se abre al pulsar el icono de la app (el login).",
        "**`NotasActivity`:** `exported=\"false\"` porque solo se abre desde la propia aplicación. "
        "`windowSoftInputMode=\"adjustResize\"` hace que la pantalla se redimensione al aparecer el teclado.",
    ]))


def seccion_layouts(story):
    story.append(PageBreak())
    story.append(Paragraph("4. Interfaz de usuario (ficheros XML)", st_h1))

    story.append(Paragraph("4.1 Pantalla de login: activity_main.xml", st_h2))
    story.append(codigo(leer(os.path.join(MAIN, "res", "layout", "activity_main.xml"))))
    story.append(Paragraph("Explicación", st_expl))
    story.extend(bullets([
        "**`ConstraintLayout` (`@+id/main`):** contenedor raíz. Cada vista se coloca mediante "
        "restricciones (constraints) respecto al padre o a otras vistas. El id `main` se usa en Kotlin "
        "para aplicar el margen de las barras del sistema.",
        "**`tvTitulo`:** título \"Notas de voz\" centrado horizontalmente y situado 48dp por encima del "
        "campo de usuario (`layout_constraintBottom_toTopOf`).",
        "**`etUsername`:** `EditText` para el nombre de usuario. Está anclado a los cuatro lados del padre "
        "y `layout_constraintVertical_bias=\"0.4\"` lo sube un poco respecto al centro.",
        "**`etPassword`:** `EditText` con `inputType=\"textPassword\"` para que la contraseña se vea con "
        "puntos. Se alinea con el campo de usuario y queda 24dp por debajo.",
        "**`btnLogin` y `btnRegister`:** botones encadenados horizontalmente (cada uno apunta al otro con "
        "`toStartOf` / `toEndOf`) para que se repartan el ancho; `btnRegister` se alinea verticalmente "
        "con `btnLogin`.",
    ]))

    story.append(PageBreak())
    story.append(Paragraph("4.2 Pantalla de notas de voz: activity_notas.xml", st_h2))
    story.append(codigo(leer(os.path.join(MAIN, "res", "layout", "activity_notas.xml"))))
    story.append(Paragraph("Explicación", st_expl))
    story.extend(bullets([
        "**`LinearLayout` exterior (`@+id/main`):** desde Kotlin recibe como padding el tamaño de la "
        "barra de estado y de navegación (la app dibuja de borde a borde). Se usa un segundo "
        "`LinearLayout` interior con `padding=\"24dp\"` para que ese margen visual no se pierda al "
        "aplicar el de las barras.",
        "**`tvUsuario`:** cabecera; en Kotlin se cambia por \"Notas de voz de <usuario>\".",
        "**`etNombreNota`:** el `EditText` que pide el enunciado. `singleLine` evita saltos de línea y "
        "`maxLength=\"40\"` limita la longitud del nombre del fichero.",
        "**Filas de botones:** dos `LinearLayout` horizontales con **Grabar / Detener** y "
        "**Reproducir / Borrar grabación**. Cada botón tiene `layout_width=\"0dp\"` y "
        "`layout_weight=\"1\"`, de modo que ambos ocupan exactamente la mitad del ancho.",
        "**`tvEstado`:** equivale al `TextView` `tv1` de la actividad guiada: informa de lo que está "
        "pasando (grabando, reproduciendo, guardada, errores...).",
        "**`tvListaTitulo` y `lvNotas`:** título y `ListView` con las notas del usuario. El `ListView` "
        "tiene `layout_height=\"0dp\"` y `layout_weight=\"1\"` para ocupar todo el espacio libre.",
        "**`btnCerrarSesion`:** botón con estilo `OutlinedButton` de Material 3 (solo borde) para "
        "distinguirlo de las acciones principales.",
    ]))


def seccion_kotlin(story):
    story.append(PageBreak())
    story.append(Paragraph("5. Lógica de la aplicación (ficheros Kotlin)", st_h1))

    # ---------------------------------------------------------------- DatabaseHelper
    story.append(Paragraph("5.1 DatabaseHelper.kt", st_h2))
    story.append(codigo(leer(os.path.join(JAVA, "DatabaseHelper.kt"))))
    story.append(Paragraph("Explicación", st_expl))
    story.extend(bullets([
        "**Clase `DatabaseHelper`:** hereda de `SQLiteOpenHelper`, como en las prácticas anteriores. "
        "Recibe el nombre de la base de datos (`NotasVozBD`) y su versión.",
        "**`onConfigure`:** SQLite no comprueba las claves foráneas por defecto; "
        "`setForeignKeyConstraintsEnabled(true)` las activa cada vez que se abre la base de datos.",
        "**`onCreate`:** se ejecuta solo la primera vez y crea las dos tablas. En `usuarios`, "
        "`unique collate nocase` impide registrar dos veces el mismo nombre aunque cambien las "
        "mayúsculas. En `notas`, `unique(usuario, archivo)` impide que un usuario tenga dos filas para "
        "el mismo fichero y la clave foránea enlaza cada nota con su usuario.",
        "**`onUpgrade`:** si se sube la versión de la BD, borra las tablas (primero `notas`, que depende "
        "de `usuarios`) y las vuelve a crear.",
    ]))

    # ---------------------------------------------------------------- MainActivity
    story.append(PageBreak())
    story.append(Paragraph("5.2 MainActivity.kt (login y registro)", st_h2))
    story.append(codigo(leer(os.path.join(JAVA, "MainActivity.kt"))))
    story.append(Paragraph("Explicación", st_expl))
    story.extend(bullets([
        "**Variables `etUsername` y `etPassword`:** se declaran con `lateinit` porque se usan desde "
        "varias funciones y solo se pueden inicializar después de `setContentView`.",
        "**`onCreate`:** activa el modo de borde a borde (`enableEdgeToEdge`) y aplica como padding el "
        "tamaño de las barras del sistema para que nada quede debajo de ellas. Después enlaza las vistas "
        "con `findViewById` y asigna a cada botón su función.",
        "**`registrarUsuario`:** valida que los campos no estén vacíos y que el usuario tenga de 3 a 20 "
        "letras o números (con `Regex`), ya que el nombre de usuario formará parte del nombre de los "
        "ficheros. Inserta la fila con `ContentValues` y `insert`; si devuelve `-1` es porque el usuario "
        "ya existe (columna `unique`).",
        "**`iniciarSesion`:** busca el usuario con `rawQuery` usando parámetros `?` (evita la inyección "
        "SQL). Si `moveToFirst()` encuentra una fila, el login es correcto: se lee el nombre tal y como "
        "está guardado en la BD (así \"alejandro\" entra como \"Alejandro\" y los ficheros siempre usan el "
        "mismo nombre), se envía en el `Intent` con la clave `USERNAME` y se cierra el login con `finish()`.",
        "En ambos casos se cierran el `Cursor` y la base de datos al terminar para liberar recursos.",
    ]))

    # ---------------------------------------------------------------- NotasActivity
    story.append(PageBreak())
    story.append(Paragraph("5.3 NotasActivity.kt (grabación de notas de voz)", st_h2))
    story.append(p(
        "Es la clase principal de la práctica. Por su tamaño, el código completo se presenta dividido "
        "en sus secciones (tal y como están separadas por comentarios en el propio fichero) y cada una "
        "va seguida de su explicación. Juntas forman el fichero completo."))

    fuente = leer(os.path.join(JAVA, "NotasActivity.kt"))
    secciones = dividir_notas_activity(fuente)
    assert "\n".join(s[1] for s in secciones) == fuente, "Las secciones no reconstruyen el fichero"

    for i, (titulo, trozo) in enumerate(secciones, start=1):
        # "1. Grabar / Detener" -> "5.3.5 Grabar / Detener (requisito 1 del enunciado)"
        m = re.match(r"(\d)\. (.*)", titulo)
        visible = f"{m.group(2)} (requisito {m.group(1)} del enunciado)" if m else titulo
        story.append(Paragraph(f"5.3.{i} {visible}", st_h3))
        story.append(codigo(trozo))
        story.extend(bullets(EXPLICACIONES_NOTAS[titulo]))
        story.append(Spacer(1, 6))


def dividir_notas_activity(fuente):
    """Divide el fichero por los bloques de comentario '// ----- / // Título / // -----'."""
    lineas = fuente.split("\n")
    separador = re.compile(r"^\s*// -{20,}\s*$")
    secciones = []
    titulo = "Declaraciones e importaciones"
    actual = []
    i = 0
    while i < len(lineas):
        if (separador.match(lineas[i]) and i + 2 < len(lineas)
                and separador.match(lineas[i + 2])):
            secciones.append((titulo, actual))
            titulo = lineas[i + 1].strip().lstrip("/").strip()
            actual = lineas[i:i + 3]
            i += 3
            continue
        actual.append(lineas[i])
        i += 1
    secciones.append((titulo, actual))

    # La primera sección se divide en "variables" y "onCreate" para explicarla mejor
    titulo0, lineas0 = secciones[0]
    corte = next(n for n, l in enumerate(lineas0) if l.startswith("    override fun onCreate"))
    resultado = [("Importaciones y variables de la clase", lineas0[:corte]),
                 ("Método onCreate", lineas0[corte:])]
    resultado += secciones[1:]
    return [(t, "\n".join(ls)) for t, ls in resultado]


EXPLICACIONES_NOTAS = {
    "Importaciones y variables de la clase": [
        "**Importaciones:** clases de Android para audio (`MediaRecorder`, `MediaPlayer`), permisos "
        "(`Manifest`, `ContextCompat`, `ActivityCompat`), base de datos (`ContentValues`, "
        "`SQLiteDatabase`), vistas, y de Java `File` (ficheros), `IOException` y `Normalizer` "
        "(para quitar tildes).",
        "**`mediaRecorder`, `mediaPlayer`, `audioFilePath`:** las mismas variables que en la actividad "
        "guiada. Son anulables (`?`) porque solo existen mientras se graba o se reproduce.",
        "**`username`:** usuario que ha iniciado sesión; se recibe de `MainActivity`.",
        "**`nombreNotaGrabando` y `archivoGrabando`:** recuerdan qué nota se está grabando, porque se "
        "guarda en la base de datos al pulsar Detener (no al empezar).",
        "**Referencias a la interfaz:** botones, `EditText`, `TextView` y `ListView`, declarados con "
        "`lateinit` porque se inicializan en `onCreate`.",
        "**`nombresNotas` y `adaptador`:** la lista de nombres y el `ArrayAdapter` que la conecta con el "
        "`ListView`.",
    ],
    "Método onCreate": [
        "Carga el layout `activity_notas` y aplica el margen de las barras del sistema.",
        "Lee el usuario del `Intent` (`getStringExtra(\"USERNAME\")`). Si no llegara, vuelve al login.",
        "Inicializa las referencias a las vistas con `findViewById` y personaliza la cabecera.",
        "Configura el `ListView` con un `ArrayAdapter` y el diseño estándar "
        "`android.R.layout.simple_list_item_1`. Al pulsar un elemento, su nombre se copia en el `EditText`.",
        "Llama a `modoGrabando(false)` para dejar los botones en su estado inicial (solo Detener "
        "desactivado), pide el permiso del micrófono y carga las notas del usuario desde la BD.",
        "Asigna a cada botón su función con `setOnClickListener`.",
    ],
    "Permisos": [
        "**`solicitarPermisos`:** si el permiso `RECORD_AUDIO` no está concedido, lo pide con "
        "`ActivityCompat.requestPermissions`, igual que la actividad guiada (aunque solo se pide el "
        "micrófono, por lo explicado en el apartado del manifiesto).",
        "**`tienePermisoMicrofono`:** comprueba el permiso con `ContextCompat.checkSelfPermission`. Se "
        "vuelve a comprobar justo antes de grabar, por si el usuario lo denegó la primera vez.",
    ],
    "Nombre y ruta del fichero de audio": [
        "**`leerNombreNota`:** obtiene el texto del `EditText` sin espacios al principio ni al final. "
        "Si está vacío, o si después de limpiarlo no queda ninguna letra ni número, muestra un `Toast` "
        "y devuelve `null`. Las tres acciones (grabar, reproducir y borrar) empiezan con "
        "`leerNombreNota() ?: return`, que sale de la función si el nombre no es válido.",
        "**`limpiarNombre`:** `Normalizer` descompone las letras con tilde (\"ó\" = \"o\" + tilde) y la "
        "expresión regular `\\p{M}` elimina las marcas, de forma que \"Reunión\" pasa a `Reunion`. "
        "Después los espacios se convierten en guiones y se eliminan los demás símbolos, para obtener "
        "siempre un nombre de fichero válido.",
        "**`archivoDeNota`:** forma el nombre del fichero: usuario + `_` + nombre limpio + `.3gp`.",
        "**`rutaDeArchivo`:** devuelve la ruta completa dentro de `getExternalFilesDir(null)` (o de la "
        "memoria interna `filesDir` si el almacenamiento externo no estuviera disponible).",
        "Como grabar, reproducir y borrar usan las mismas funciones, el mismo texto en el `EditText` "
        "siempre lleva al mismo fichero.",
    ],
    "1. Grabar / Detener": [
        "**`iniciarGrabacion`:** valida el nombre y el permiso, para una posible reproducción en curso y, "
        "**antes de empezar a grabar**, calcula `audioFilePath` a partir del texto del `EditText`, tal "
        "y como pide el enunciado. Si ya existía una nota con ese nombre, se borra para sustituirla.",
        "Configura el `MediaRecorder` igual que en la actividad guiada: fuente `MIC`, formato "
        "`THREE_GPP`, codificador `AMR_NB` y fichero de salida. Después `prepare()` y `start()`. Si algo "
        "falla (por ejemplo, el micrófono está ocupado) se libera el grabador y se informa en el estado.",
        "**`crearMediaRecorder`:** a partir de Android 12 (API 31) el constructor sin parámetros está "
        "obsoleto y se usa `MediaRecorder(context)`; en versiones anteriores se mantiene el constructor "
        "clásico.",
        "**`detenerGrabacion`:** llama a `stop()`, que termina de escribir el audio en la ruta, y a "
        "`release()`. Si todo ha ido bien guarda la nota en la BD y recarga la lista. `stop()` lanza una "
        "excepción si se pulsa Detener justo después de Grabar (no hay audio); en ese caso se borra el "
        "fichero vacío y se avisa al usuario.",
        "**`modoGrabando`:** mientras se graba solo queda activo Detener; el resto de botones, el "
        "`EditText` y la lista se desactivan.",
    ],
    "2. Reproducir grabación por nombre": [
        "**`reproducirGrabacion`:** toma el nombre del `EditText`, calcula su ruta y comprueba con "
        "`File.exists()` que la nota existe. Si no, muestra \"No existe ninguna nota llamada ...\".",
        "Antes de reproducir libera el reproductor anterior (si se pulsa Reproducir dos veces no se "
        "solapan dos audios). Después sigue los pasos de la actividad guiada: `setDataSource`, "
        "`prepare` y `start`, y con `setOnCompletionListener` cambia el estado a \"Reproducción "
        "finalizada.\" y libera el reproductor al terminar.",
        "El `MediaPlayer` se guarda en `mediaPlayer` solo cuando ha arrancado bien; si se produce una "
        "`IOException` se libera inmediatamente.",
        "**`detenerReproduccion`:** `release()` detiene el audio y libera el `MediaPlayer`.",
    ],
    "3. Borrar grabación por nombre": [
        "**`borrarGrabacion`:** calcula la ruta a partir del nombre escrito y aplica el código de ayuda "
        "del enunciado: crea `File(audioFilePath)`, verifica con `exists()` que el archivo existe e "
        "intenta borrarlo con `delete()`, que devuelve `true` si lo ha conseguido.",
        "Si se borra, se elimina también la fila de la tabla `notas`, se recarga la lista y se vacía el "
        "`EditText`. Antes se para la reproducción por si esa nota estaba sonando.",
        "Si el archivo no existe se informa al usuario y, por si hubiera quedado una fila sin fichero en "
        "la BD, también se elimina.",
    ],
    "4. Base de datos: relación usuario - nombre de nota": [
        "**`guardarNotaEnBD`:** inserta en `notas` el usuario, el nombre escrito y el nombre del fichero. "
        "Se usa `insertWithOnConflict` con `CONFLICT_REPLACE`: si el usuario vuelve a grabar una nota con "
        "el mismo nombre, se sustituye la fila en lugar de dar error por la restricción `unique`.",
        "**`borrarNotaDeBD`:** elimina la fila con `delete` usando una condición con parámetros "
        "(`usuario = ? and archivo = ?`), de forma que un usuario nunca puede borrar notas de otro.",
        "**`cargarNotas`:** consulta los nombres de las notas del usuario ordenados alfabéticamente, los "
        "copia en `nombresNotas` y llama a `notifyDataSetChanged()` para que el `ListView` se actualice. "
        "También actualiza el título con el número de notas.",
    ],
    "Sesión y ciclo de vida": [
        "**`cerrarSesion`:** vuelve a `MainActivity` con los flags `FLAG_ACTIVITY_NEW_TASK` y "
        "`FLAG_ACTIVITY_CLEAR_TASK`, que vacían la pila de actividades para que con Atrás no se pueda "
        "volver a las notas del usuario anterior.",
        "**`onStop`:** se ejecuta cuando la actividad deja de verse (botón Inicio, otra app, giro de "
        "pantalla...). Si se estaba grabando, detiene y guarda la grabación; además para la reproducción.",
        "**`onDestroy`:** como en la actividad guiada, libera el `MediaRecorder` y el `MediaPlayer` para "
        "evitar fugas de memoria y dejar el micrófono libre para otras aplicaciones.",
    ],
}


def seccion_pruebas(story):
    story.append(PageBreak())
    story.append(Paragraph("6. Pruebas realizadas", st_h1))
    story.append(p(
        "La aplicación se ha compilado y probado en el emulador de Android Studio (Medium Phone, "
        "API 37). Se comprobaron los ficheros generados en `Android/data/dev.danoglez.prctica7/files` "
        "y el contenido de las tablas de la base de datos después de cada prueba."))
    story.append(tabla([
        ["#", "Prueba", "Resultado obtenido"],
        ["1", "Registrar el usuario \"Al\" (2 letras).", "Se rechaza con un aviso: mínimo 3 letras o números."],
        ["2", "Registrar \"Alejandro\" y repetir el registro, también como \"alejandro\".",
         "Se crea una sola fila; los intentos repetidos muestran \"el usuario ya existe\"."],
        ["3", "Login con contraseña incorrecta.", "\"Usuario o contraseña incorrectos\"; no se cambia de pantalla."],
        ["4", "Login como \"alejandro\" (en minúsculas).", "Entra y muestra \"Notas de voz de Alejandro\"."],
        ["5", "Pulsar Grabar sin escribir nombre.", "Aviso \"Escribe primero el nombre de la nota\"."],
        ["6", "Grabar \"Lista compra\" y pulsar Detener.",
         "Se crea `Alejandro_Lista-compra.3gp` y su fila en `notas`; aparece en la lista."],
        ["7", "Durante la grabación.", "Solo Detener está activo; el estado indica \"Grabando ...\"."],
        ["8", "Reproducir \"Reunion\".", "Estado \"Reproduciendo\" y al acabar \"Reproducción finalizada.\"."],
        ["9", "Reproducir \"Otra\" (no existe).", "\"No existe ninguna nota llamada \"Otra\"\"."],
        ["10", "Borrar \"Lista compra\".", "Se eliminan el fichero y la fila; la lista se actualiza."],
        ["11", "Usuario \"Maria\" reproduce \"Reunion\" (solo existe la de Alejandro).",
         "No existe para Maria. Al grabarla se crea `Maria_Reunion.3gp` y conviven las dos."],
        ["12", "Girar la pantalla mientras se graba.", "La grabación se detiene y se guarda sin errores."],
        ["13", "Nombres con tildes y símbolos.",
         "\"Reunión\" se guarda como `Reunion`, \"Año nuevo\" como `Ano-nuevo`; \"¿?\" se rechaza."],
    ], [22, 215, 250]))

    capturas = [
        ("01_login.png", "Pantalla de login"),
        ("02_grabando.png", "Grabando una nota"),
        ("03_guardada.png", "Nota guardada y ruta del fichero"),
        ("04_reproduciendo.png", "Reproduciendo por nombre"),
        ("05_no_existe.png", "Nota inexistente"),
        ("06_borrada.png", "Nota borrada"),
    ]
    celdas = []
    for fichero, pie in capturas:
        ruta = os.path.join(CAPTURAS, fichero)
        if os.path.exists(ruta):
            celdas.append([Image(ruta, width=4.0 * cm, height=4.0 * cm * 2400 / 1080),
                           Paragraph(pie, st_pie_img)])
    filas = [celdas[i:i + 3] for i in range(0, len(celdas), 3)]
    for n, fila in enumerate(filas):
        t = Table([fila], colWidths=[162] * len(fila))
        t.setStyle(TableStyle([("ALIGN", (0, 0), (-1, -1), "CENTER"),
                               ("VALIGN", (0, 0), (-1, -1), "TOP")]))
        bloque = [t, Spacer(1, 8)]
        if n == 0:
            # El título va junto a la primera fila para que no quede solo al final de una página
            bloque.insert(0, Paragraph("6.1 Capturas de pantalla", st_h2))
        story.append(KeepTogether(bloque))


def seccion_conclusiones(story):
    story.append(Paragraph("7. Conclusiones", st_h1))
    story.append(p(
        "La práctica amplía la actividad guiada de captura de audio con tres ideas nuevas: usar un nombre "
        "elegido por el usuario para construir la ruta del fichero, localizar después ese fichero a partir "
        "del mismo nombre para reproducirlo o borrarlo con la clase `File`, y separar las notas de cada "
        "usuario combinando un login con SQLite y un prefijo en el nombre del fichero."))
    story.append(p(
        "También ha servido para practicar aspectos que no aparecían en la actividad guiada pero que son "
        "necesarios en una aplicación real: pedir permisos en tiempo de ejecución, liberar siempre "
        "`MediaRecorder` y `MediaPlayer`, reaccionar al ciclo de vida de la actividad y validar la entrada "
        "del usuario antes de usarla como nombre de fichero o en una consulta SQL."))


def main():
    story = []
    portada(story)
    indice(story)
    seccion_descripcion(story)
    seccion_arquitectura(story)
    seccion_manifest(story)
    seccion_layouts(story)
    seccion_kotlin(story)
    seccion_pruebas(story)
    seccion_conclusiones(story)

    doc = Informe(SALIDA)
    doc.multiBuild(story)
    print("PDF generado:", SALIDA)


if __name__ == "__main__":
    main()
