"""
Genera el informe de la Práctica 7 en Word (docs/Practica7_NotasDeVoz.docx).

Parte de una copia de la plantilla de la Práctica 6 (docs/referencia/Practica6_Cuaderno.docx):
se conservan estilos, numeración, fuentes, tema, encabezados, pies y la sección final, y solo
se sustituye el cuerpo de word/document.xml. El código que aparece en el informe se lee de los
ficheros reales del proyecto.

Si LibreOffice (soffice) y PyMuPDF están disponibles, se hace una segunda pasada para escribir
los números de página en el índice. Aun así, conviene actualizar el índice al abrir el documento.

Uso:  python3 generate_docx.py
"""
import os
import re
import shutil
import struct
import subprocess
import sys
import tempfile
import zipfile
from xml.sax.saxutils import escape

BASE = os.path.dirname(os.path.abspath(__file__))
MAIN = os.path.join(BASE, "app", "src", "main")
JAVA = os.path.join(MAIN, "java", "dev", "danoglez", "prctica7")
LAYOUT = os.path.join(MAIN, "res", "layout")
CAPTURAS = os.path.join(BASE, "docs", "capturas")
PLANTILLA = os.path.join(BASE, "docs", "referencia", "Practica6_Cuaderno.docx")
SALIDA = os.path.join(BASE, "docs", "Practica7_NotasDeVoz.docx")

NUMERO = "7"
TITULO = "Notas de voz"
FECHA = "23/11/2026"

# Imágenes de la Práctica 6 que no se usan (image5.png es el logo del encabezado y se conserva)
MEDIA_ANTIGUA = {"word/media/image1.png", "word/media/image2.png", "word/media/image3.png",
                 "word/media/image4.png", "word/media/image6.png"}

# Colores del resaltado de sintaxis (los mismos que la plantilla)
C_CLAVE, C_TIPO, C_CADENA, C_NUM, C_COMENT, C_RESTO = "1967d2", "9334e6", "188038", "c5221f", "b80672", "37474f"


def leer(ruta):
    with open(ruta, encoding="utf-8") as f:
        return f.read().rstrip("\n")


# ============================================================================
# Resaltado de sintaxis
# ============================================================================
KOTLIN_CLAVES = {
    "package", "import", "class", "interface", "object", "fun", "val", "var", "if", "else",
    "return", "override", "private", "protected", "public", "internal", "this", "super", "null",
    "true", "false", "when", "try", "catch", "finally", "throw", "while", "for", "do", "lateinit",
    "companion", "const", "constructor", "open", "abstract", "data", "init", "break", "continue",
    "is", "as",
}
KOTLIN_TIPOS = {"String", "Int", "Float", "Boolean", "Long", "Double", "Unit", "Char", "Any", "in"}
RE_NUM = re.compile(r"-?\d+(?:\.\d+)?[fFLdD]?(?!\w)")
RE_PAL = re.compile(r"[A-Za-z_]\w*")


def tokens_kotlin(linea):
    out, i = [], 0
    while i < len(linea):
        c = linea[i]
        if linea.startswith("//", i):
            out.append((linea[i:], C_COMENT))
            break
        if c in "\"'":
            j = i + 1
            while j < len(linea) and linea[j] != c:
                j += 2 if linea[j] == "\\" else 1
            out.append((linea[i:j + 1], C_CADENA))
            i = j + 1
            continue
        previo = linea[:i].rstrip()[-1:] if linea[:i].strip() else ""
        m = RE_NUM.match(linea, i)
        if m and (c != "-" or previo in ("", "=", "(", ",", ":", "<", ">", "!")) \
                and (i == 0 or not (linea[i - 1].isalnum() or linea[i - 1] in "_.")):
            out.append((m.group(), C_NUM))
            i = m.end()
            continue
        m = RE_PAL.match(linea, i)
        if m:
            pal = m.group()
            if i > 0 and linea[i - 1] == "@":
                color = C_RESTO
            elif pal in KOTLIN_CLAVES:
                color = C_CLAVE
            elif pal in KOTLIN_TIPOS:
                color = C_TIPO
            else:
                color = C_RESTO
            out.append((pal, color))
            i = m.end()
            continue
        out.append((c, C_RESTO))
        i += 1
    return out


def tokens_xml(lineas):
    """Devuelve una lista de tokens por línea. Mantiene el estado (dentro de etiqueta / comentario)."""
    resultado, en_etiqueta, en_coment, comilla = [], False, False, None
    for linea in lineas:
        out, i = [], 0
        while i < len(linea):
            if en_coment:
                j = linea.find("-->", i)
                fin = len(linea) if j < 0 else j + 3
                out.append((linea[i:fin], C_COMENT))
                en_coment = j < 0
                i = fin
            elif not en_etiqueta and linea.startswith("<!--", i):
                en_coment = True
            elif not en_etiqueta and linea.startswith("<?", i):
                j = linea.find("?>", i)
                fin = len(linea) if j < 0 else j + 2
                out.append((linea[i:fin], C_CLAVE))
                i = fin
            elif en_etiqueta:
                j = i
                while j < len(linea):
                    ch = linea[j]
                    if comilla:
                        comilla = None if ch == comilla else comilla
                    elif ch in "\"'":
                        comilla = ch
                    elif ch == ">":
                        en_etiqueta = False
                        j += 1
                        break
                    j += 1
                out.append((linea[i:j], C_TIPO))
                i = j
            elif linea[i] == "<":
                en_etiqueta = True
            else:
                j = linea.find("<", i)
                fin = len(linea) if j < 0 else j
                out.append((linea[i:fin], C_TIPO if not linea[i:fin].strip() else C_RESTO))
                i = fin
        resultado.append(out)
    return resultado


def tokenizar(texto, lenguaje):
    lineas = texto.split("\n")
    if lenguaje == "xml":
        return tokens_xml(lineas)
    return [tokens_kotlin(l) for l in lineas]


# ============================================================================
# Construcción del cuerpo (WordprocessingML)
# ============================================================================
ARIAL = '<w:rFonts w:ascii="Arial" w:cs="Arial" w:eastAsia="Arial" w:hAnsi="Arial"/>'
MONO = '<w:rFonts w:ascii="Roboto Mono" w:cs="Roboto Mono" w:eastAsia="Roboto Mono" w:hAnsi="Roboto Mono"/>'


def t(texto):
    return f'<w:t xml:space="preserve">{escape(texto)}</w:t>'


def runs_md(texto):
    """Texto con **negrita** -> runs."""
    partes = re.split(r"(\*\*.+?\*\*)", texto)
    out = []
    for p in partes:
        if not p:
            continue
        if p.startswith("**") and p.endswith("**"):
            out.append(f'<w:r><w:rPr><w:b w:val="1"/><w:bCs w:val="1"/></w:rPr>{t(p[2:-2])}</w:r>')
        else:
            out.append(f"<w:r>{t(p)}</w:r>")
    return "".join(out)


class Cuerpo:
    def __init__(self):
        self.xml = []
        self.toc = []          # (nivel, texto, marcador)
        self.imagenes = []     # (rId, ruta origen, nombre en media/)
        self._marcador = 100
        self._docpr = 100
        self.paginas = {}      # texto del título -> página (segunda pasada)

    def add(self, s):
        self.xml.append(s)

    # ---- Portada -----------------------------------------------------------
    def portada(self):
        for texto in (f"Práctica {NUMERO}", TITULO):
            self.add('<w:p><w:pPr><w:pStyle w:val="Title"/><w:spacing w:line="360" w:lineRule="auto"/>'
                     '<w:ind w:firstLine="0"/></w:pPr>'
                     f'<w:r><w:rPr><w:sz w:val="90"/><w:szCs w:val="90"/></w:rPr>{t(texto)}</w:r></w:p>')
        for _ in range(11):
            self.add('<w:p><w:pPr><w:spacing w:line="360" w:lineRule="auto"/></w:pPr></w:p>')
        lineas = ["Asignatura: Programación Multimedia y Dispositivos Móviles (PGL)",
                  "Centro: CIFP César Manrique", "Curso / Grupo: 2º DAM B",
                  "Alumno: Francisco Daniel Darias González", f"Fecha: {FECHA}"]
        for n, linea in enumerate(lineas):
            salto = '<w:r><w:br w:type="page"/></w:r>' if n == len(lineas) - 1 else ""
            self.add(f'<w:p><w:pPr><w:spacing w:line="360" w:lineRule="auto"/><w:rPr>{ARIAL}</w:rPr></w:pPr>'
                     f'<w:r><w:rPr>{ARIAL}</w:rPr>{t(linea)}</w:r>{salto}</w:p>')

    # ---- Índice ------------------------------------------------------------
    def indice(self):
        self.add('<w:p><w:pPr><w:pStyle w:val="Heading1"/><w:spacing w:line="360" w:lineRule="auto"/>'
                 f'<w:rPr>{ARIAL}</w:rPr></w:pPr><w:r><w:rPr>{ARIAL}</w:rPr>{t("Índice")}</w:r></w:p>')
        self.add("@@TOC@@")

    def construir_toc(self):
        entradas = [e for e in self.toc if e[0] <= 2]
        parrafos = []
        for n, (nivel, texto, marcador) in enumerate(entradas):
            negrita = '<w:b w:val="1"/><w:bCs w:val="1"/>' if nivel == 1 else '<w:b w:val="0"/><w:bCs w:val="0"/>'
            rpr = f'{ARIAL}{negrita}<w:color w:val="000000"/><w:sz w:val="22"/><w:szCs w:val="22"/>'
            sangria = "0" if nivel == 1 else "360"
            ppr = ('<w:pPr><w:widowControl w:val="0"/><w:tabs><w:tab w:val="right" w:leader="dot" w:pos="8494"/></w:tabs>'
                   '<w:spacing w:after="0" w:before="60" w:line="240" w:lineRule="auto"/>'
                   f'<w:ind w:left="{sangria}" w:firstLine="0"/><w:jc w:val="left"/><w:rPr>{rpr}</w:rPr></w:pPr>')
            inicio = ('<w:r><w:fldChar w:fldCharType="begin"/></w:r>'
                      '<w:r><w:instrText xml:space="preserve"> TOC \\o "1-2" \\h \\z \\u </w:instrText></w:r>'
                      '<w:r><w:fldChar w:fldCharType="separate"/></w:r>') if n == 0 else ""
            fin = '<w:r><w:fldChar w:fldCharType="end"/></w:r>' if n == len(entradas) - 1 else ""
            pagina = str(self.paginas.get(texto, ""))
            parrafos.append(f'<w:p>{ppr}{inicio}<w:hyperlink w:anchor="{marcador}" w:history="1">'
                            f'<w:r><w:rPr>{rpr}</w:rPr>{t(texto)}<w:tab/>{t(pagina)}</w:r></w:hyperlink>{fin}</w:p>')
        return ('<w:sdt><w:sdtPr><w:id w:val="-1558441446"/><w:docPartObj><w:docPartGallery w:val="Table of Contents"/>'
                '<w:docPartUnique w:val="1"/></w:docPartObj></w:sdtPr><w:sdtContent>'
                + "".join(parrafos) + "</w:sdtContent></w:sdt>")

    # ---- Títulos y saltos --------------------------------------------------
    def salto(self, nivel=1):
        """Salto de página como en la plantilla: párrafo de título vacío con un salto."""
        self.add(f'<w:p><w:pPr><w:pStyle w:val="Heading{nivel}"/><w:spacing w:line="360" w:lineRule="auto"/>'
                 '<w:ind w:firstLine="0"/></w:pPr><w:r><w:br w:type="page"/></w:r></w:p>')

    def titulo(self, nivel, texto):
        self._marcador += 1
        marcador = f"_Toc{self._marcador}"
        self.toc.append((nivel, texto, marcador))
        ppr = {1: '<w:pStyle w:val="Heading1"/><w:spacing w:line="360" w:lineRule="auto"/><w:ind w:firstLine="0"/>',
               2: '<w:pStyle w:val="Heading2"/>',
               3: '<w:pStyle w:val="Heading3"/>'}[nivel]
        self.add(f'<w:p><w:pPr>{ppr}</w:pPr><w:bookmarkStart w:id="{self._marcador}" w:name="{marcador}"/>'
                 f'<w:bookmarkEnd w:id="{self._marcador}"/><w:r><w:rPr>{ARIAL}</w:rPr>{t(texto)}</w:r></w:p>')

    # ---- Texto -------------------------------------------------------------
    def parrafo(self, texto, sangria=True, juntar=False):
        ind = '<w:ind w:firstLine="720"/>' if sangria else '<w:ind w:left="0" w:firstLine="0"/>'
        keep = "<w:keepNext/>" if juntar else ""
        self.add(f'<w:p><w:pPr>{keep}<w:spacing w:line="360" w:lineRule="auto"/>{ind}</w:pPr>{runs_md(texto)}</w:p>')

    def vacio(self):
        self.add("<w:p/>")

    def vinetas(self, lista):
        for v in lista:
            self.add('<w:p><w:pPr><w:numPr><w:ilvl w:val="0"/><w:numId w:val="1"/></w:numPr>'
                     f'<w:ind w:left="720" w:hanging="360"/></w:pPr>{runs_md(v)}</w:p>')

    # ---- Código ------------------------------------------------------------
    def codigo(self, texto, lenguaje, juntar=False):
        """Un párrafo por línea, Roboto Mono 9 pt, interlineado sencillo y sin sangría."""
        keep = "<w:keepNext/>" if juntar else ""
        for tokens in tokenizar(texto, lenguaje) + [[]]:   # + línea en blanco final, como la plantilla
            ppr = (f'<w:pPr>{keep}<w:spacing w:after="0" w:line="240" w:lineRule="auto"/>'
                   '<w:ind w:left="0" w:firstLine="0"/><w:jc w:val="left"/>'
                   f'<w:rPr>{MONO}<w:color w:val="{C_RESTO}"/><w:sz w:val="18"/><w:szCs w:val="18"/></w:rPr></w:pPr>')
            runs, actual, buf = [], None, ""
            for txt, color in tokens + [("", None)]:
                if color != actual and buf:
                    runs.append(f'<w:r><w:rPr>{MONO}<w:color w:val="{actual}"/><w:sz w:val="18"/>'
                                f'<w:szCs w:val="18"/></w:rPr>{t(buf)}</w:r>')
                    buf = ""
                actual = color
                buf += txt
            self.add(f"<w:p>{ppr}{''.join(runs)}</w:p>")

    # ---- Imágenes ----------------------------------------------------------
    def imagenes_en_linea(self, ficheros, ancho_cm=6.5):
        runs = []
        for n, fichero in enumerate(ficheros):
            ruta = os.path.join(CAPTURAS, fichero)
            if not os.path.exists(ruta):
                self.parrafo(f"[CAPTURA PENDIENTE: {fichero}]", sangria=False)
                continue
            ancho_px, alto_px = tam_png(ruta)
            rid = f"rIdCaptura{len(self.imagenes) + 1}"
            nombre = f"captura{len(self.imagenes) + 1}.png"
            self.imagenes.append((rid, ruta, nombre))
            cx = int(ancho_cm * 360000)
            cy = int(cx * alto_px / ancho_px)
            self._docpr += 1
            if n > 0:
                runs.append(f"<w:r>{t('   ')}</w:r>")
            runs.append(
                '<w:r><w:drawing><wp:inline distT="114300" distB="114300" distL="114300" distR="114300">'
                f'<wp:extent cx="{cx}" cy="{cy}"/><wp:effectExtent l="0" t="0" r="0" b="0"/>'
                f'<wp:docPr id="{self._docpr}" name="{nombre}"/>'
                '<wp:cNvGraphicFramePr><a:graphicFrameLocks noChangeAspect="1"/></wp:cNvGraphicFramePr>'
                '<a:graphic><a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture">'
                f'<pic:pic><pic:nvPicPr><pic:cNvPr id="0" name="{nombre}"/><pic:cNvPicPr preferRelativeResize="0"/></pic:nvPicPr>'
                f'<pic:blipFill><a:blip r:embed="{rid}"/><a:srcRect l="0" t="0" r="0" b="0"/><a:stretch><a:fillRect/></a:stretch></pic:blipFill>'
                f'<pic:spPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="{cx}" cy="{cy}"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom><a:ln/></pic:spPr>'
                '</pic:pic></a:graphicData></a:graphic></wp:inline></w:drawing></w:r>')
        if runs:
            self.add('<w:p><w:pPr><w:spacing w:line="240" w:lineRule="auto"/><w:ind w:left="0" w:firstLine="0"/>'
                     f'<w:jc w:val="center"/></w:pPr>{"".join(runs)}</w:p>')

    def resultado(self):
        return "".join(self.construir_toc() if x == "@@TOC@@" else x for x in self.xml)


def tam_png(ruta):
    with open(ruta, "rb") as f:
        cab = f.read(24)
    return struct.unpack(">II", cab[16:24])


# ============================================================================
# Fragmentos de código (se extraen del fichero real, sin modificarlos)
# ============================================================================
def rango_funcion(lineas, nombre):
    """(inicio, fin) de una función Kotlin, incluidos los comentarios que la preceden."""
    ini = next(i for i, l in enumerate(lineas) if re.search(rf"\bfun {nombre}\(", l))
    while ini > 0 and lineas[ini - 1].strip().startswith(("//", "@")):
        ini -= 1
    profundidad, fin = 0, None
    for j in range(ini, len(lineas)):
        profundidad += lineas[j].count("{") - lineas[j].count("}")
        if "{" in "".join(lineas[ini:j + 1]) and profundidad == 0:
            fin = j
            break
    return ini, fin


def funciones(texto, *nombres):
    lineas = texto.split("\n")
    ini = rango_funcion(lineas, nombres[0])[0]
    fin = rango_funcion(lineas, nombres[-1])[1]
    return "\n".join(lineas[ini:fin + 1])


def entre(texto, desde, hasta_marcas, incluir_desde=0):
    """Líneas desde la que contiene `desde` hasta la que contiene la última de `hasta_marcas`
    (buscadas en orden). incluir_desde=-1 empieza una línea antes."""
    lineas = texto.split("\n")
    ini = next(i for i, l in enumerate(lineas) if desde in l) + incluir_desde
    fin = ini
    for marca in hasta_marcas:
        fin = next(i for i in range(fin, len(lineas)) if marca in lineas[i])
    return "\n".join(lineas[ini:fin + 1])


def hasta_antes_de(texto, desde, antes_de):
    lineas = texto.split("\n")
    ini = next(i for i, l in enumerate(lineas) if desde in l)
    fin = next(i for i in range(ini, len(lineas)) if antes_de in lineas[i])
    return "\n".join(lineas[ini:fin]).rstrip("\n")


# ============================================================================
# Contenido del informe
# ============================================================================
def contenido(c):
    manifest = leer(os.path.join(MAIN, "AndroidManifest.xml"))
    lay_main = leer(os.path.join(LAYOUT, "activity_main.xml"))
    lay_notas = leer(os.path.join(LAYOUT, "activity_notas.xml"))
    db = leer(os.path.join(JAVA, "DatabaseHelper.kt"))
    main = leer(os.path.join(JAVA, "MainActivity.kt"))
    notas = leer(os.path.join(JAVA, "NotasActivity.kt"))

    c.portada()
    c.indice()

    # ------------------------------------------------------------------ 1
    c.salto(1)
    c.titulo(1, "1. Descripción del Proyecto y Objetivos Técnicos")
    c.parrafo(
        "El propósito de esta práctica consiste en desarrollar una aplicación de notas de voz para "
        "**Android (Kotlin)** que permita a cada usuario grabar mensajes de audio con un nombre "
        "personalizado, reproducirlos y borrarlos a partir de ese mismo nombre. La captura y la "
        "reproducción del sonido se apoyan en las clases **MediaRecorder** y **MediaPlayer**, los "
        "ficheros de audio se gestionan con la clase **File** y la información de usuarios y notas se "
        "guarda en una base de datos local **SQLite**.")
    c.parrafo(
        "Partiendo de la actividad guiada de Captura de audio, que grababa siempre sobre un único fichero "
        "fijo (grabacion.3gp) con los botones Grabar, Detener y Reproducir, la aplicación añade un campo "
        "de texto para dar nombre a cada nota, un botón para borrarla y una pantalla de inicio de sesión. "
        "Cada nota se guarda en la carpeta privada de la aplicación con el nombre del usuario como prefijo "
        "(por ejemplo, Alejandro_Reunion.3gp), de modo que distintos usuarios pueden utilizar el mismo "
        "nombre de nota sin interferir entre sí.")
    c.parrafo("**Objetivos Técnicos Principales:**")
    c.vinetas([
        "**Captura de Audio con MediaRecorder:** Configurar la fuente de audio (micrófono), el formato de "
        "salida THREE_GPP, el codificador AMR_NB y el fichero de destino, controlando el ciclo prepare(), "
        "start(), stop() y release().",
        "**Reproducción con MediaPlayer:** Reproducir la nota indicada por su nombre y liberar el "
        "reproductor al terminar mediante setOnCompletionListener.",
        "**Gestión de Ficheros por Nombre:** Construir la ruta de cada nota a partir del texto del "
        "EditText y comprobar su existencia o borrarla con los métodos exists() y delete() de la clase File.",
        "**Persistencia con SQLite:** Registrar los usuarios en la tabla usuarios y la relación entre "
        "usuario y nombre de nota en la tabla notas, utilizando consultas parametrizadas.",
        "**Permisos en Tiempo de Ejecución:** Solicitar al usuario el permiso RECORD_AUDIO antes de "
        "acceder al micrófono.",
        "**Control del Ciclo de Vida:** Detener la grabación y liberar los recursos de audio en onStop y "
        "onDestroy para evitar fugas de memoria y que el micrófono quede bloqueado.",
    ])

    # ------------------------------------------------------------------ 2
    c.salto(1)
    c.titulo(1, "2. Arquitectura del Sistema y Flujo de Navegación")
    c.titulo(2, "2.1 Diagrama de Estados y Transición de Actividades")
    c.parrafo(
        "La aplicación se compone de dos actividades. MainActivity es la actividad de arranque, declarada "
        "con la categoría LAUNCHER, y muestra el formulario de login y registro. Cuando las credenciales son "
        "correctas, crea un Intent explícito hacia NotasActivity, añade como dato extra con la clave "
        "USERNAME el nombre de usuario recuperado de la base de datos y se cierra con finish(), de forma que "
        "el botón Atrás no devuelve al login.")
    c.parrafo(
        "NotasActivity lee ese dato con getStringExtra y lo utiliza para construir los nombres de los "
        "ficheros de audio y para filtrar las notas en la base de datos. El botón Cerrar sesión realiza el "
        "recorrido inverso: lanza de nuevo MainActivity con las banderas FLAG_ACTIVITY_NEW_TASK y "
        "FLAG_ACTIVITY_CLEAR_TASK, que vacían la pila de actividades para que no se pueda volver a las notas "
        "del usuario anterior.")
    c.titulo(2, "2.2 Flujo de Datos y Almacenamiento de las Notas")
    c.vinetas([
        "**Fase de Autenticación (MainActivity):** El registro inserta una fila en la tabla usuarios tras "
        "validar que el nombre tiene entre 3 y 20 letras o números. El login consulta esa tabla con "
        "parámetros y, si encuentra la fila, envía el nombre de usuario a NotasActivity.",
        "**Fase de Grabación (NotasActivity):** Al pulsar Grabar se toma el texto del EditText, se le quitan "
        "las tildes y los símbolos y se asigna a audioFilePath la ruta getExternalFilesDir(null)/"
        "<usuario>_<nombre>.3gp. Al pulsar Detener, el MediaRecorder cierra el fichero y la nota se registra "
        "en la tabla notas.",
        "**Fase de Reproducción:** Al pulsar Reproducir se calcula la misma ruta a partir del texto escrito "
        "y, si el fichero existe, se reproduce con MediaPlayer.",
        "**Fase de Borrado:** Al pulsar Borrar grabación se elimina el fichero con File.delete() y la fila "
        "correspondiente de la tabla notas.",
        "**Listado de Notas:** Tras cada grabación o borrado, la lista de la pantalla se recarga con una "
        "consulta a la tabla notas filtrada por el usuario.",
    ])

    # ------------------------------------------------------------------ 3
    c.salto(1)
    c.titulo(1, "3. Diseño de la Capa de Presentación (Layouts XML y Recursos)")
    c.titulo(2, "3.1 Pantalla de Login y Registro (activity_main.xml)")
    c.codigo(lay_main, "xml")
    c.parrafo(
        "La pantalla de login utiliza un ConstraintLayout como contenedor raíz, en el que cada vista se "
        "posiciona mediante restricciones respecto al contenedor o a otras vistas. El título Notas de voz se "
        "ancla 48dp por encima del campo de usuario, y el campo etUsername se centra horizontalmente con un "
        "sesgo vertical de 0.4 para situar el formulario ligeramente por encima del centro de la pantalla.")
    c.vacio()
    c.parrafo(
        "El campo etPassword utiliza el tipo de entrada textPassword para ocultar los caracteres "
        "introducidos y se alinea con el campo de usuario. Los botones Login y Registro forman una cadena "
        "horizontal, ya que cada uno se ancla al otro, por lo que se reparten el ancho disponible; el botón "
        "de registro se alinea además verticalmente con el de login. El identificador main del contenedor se "
        "utiliza desde Kotlin para aplicar el margen de las barras del sistema.")

    c.salto(2)
    c.titulo(2, "3.2 Pantalla de Notas de Voz (activity_notas.xml)")
    c.parrafo("Esta pantalla reúne el campo para el nombre de la nota, los cuatro botones de acción, el "
              "estado actual y la lista de notas del usuario.")
    c.codigo(lay_notas, "xml")
    fragmentos_xml = [
        ("3.2.1 Contenedores principales",
         entre(lay_notas, "<?xml", ['android:padding="24dp">']), [
             "**LinearLayout exterior (android:id=\"@+id/main\"):** Contenedor raíz que ocupa toda la "
             "pantalla. Desde Kotlin recibe como padding el tamaño de las barras del sistema, ya que la "
             "aplicación dibuja de borde a borde.",
             "**tools:context=\".NotasActivity\":** Solo lo utiliza el editor de diseño de Android Studio "
             "para saber qué actividad usa el layout; no afecta a la aplicación.",
             "**LinearLayout interior con padding=\"24dp\":** Aplica un margen visual uniforme alrededor "
             "de todo el contenido sin que lo sustituya el padding de las barras del sistema.",
         ]),
        ("3.2.2 Cabecera y nombre de la nota",
         entre(lay_notas, 'android:id="@+id/tvUsuario"', ['android:singleLine="true" />'], -1), [
             "**tvUsuario:** TextView centrado de 22sp en negrita; desde Kotlin su texto se sustituye por "
             "\"Notas de voz de\" seguido del nombre del usuario.",
             "**etNombreNota:** EditText en el que el usuario escribe el nombre de la nota antes de grabar, "
             "reproducir o borrar.",
             "**android:hint:** Texto de ayuda \"Nombre de la nota (ej: Reunión)\" que se muestra mientras "
             "el campo está vacío.",
             "**singleLine=\"true\" y maxLength=\"40\":** Impiden los saltos de línea y limitan la longitud "
             "del nombre, que formará parte del nombre del fichero.",
         ]),
        ("3.2.3 Botones de grabación y reproducción",
         entre(lay_notas, "<!-- Fila 1", ['android:text="Borrar grabación"', "</LinearLayout>"]), [
             "**LinearLayout horizontal:** Cada fila agrupa dos botones: Grabar y Detener en la primera, "
             "Reproducir y Borrar grabación en la segunda.",
             "**layout_width=\"0dp\" y layout_weight=\"1\":** Reparten el ancho de la fila a partes iguales "
             "entre los dos botones.",
             "**layout_marginEnd y layout_marginStart=\"8dp\":** Separan los dos botones de cada fila.",
             "**android:id:** Los identificadores btnGrabar, btnDetener, btnReproducir y btnBorrar permiten "
             "asociar cada botón a su función desde Kotlin.",
         ]),
        ("3.2.4 Estado y lista de notas",
         entre(lay_notas, "<!-- Estado actual", ['android:id="@+id/lvNotas"', "/>"]), [
             "**tvEstado:** TextView centrado que informa del estado actual (grabando, reproduciendo, nota "
             "guardada o errores). Su texto inicial es \"Escribe un nombre y pulsa Grabar\".",
             "**tvListaTitulo:** Título de la lista; desde Kotlin muestra el número de notas del usuario.",
             "**lvNotas:** ListView con las notas del usuario. layout_height=\"0dp\" junto con "
             "layout_weight=\"1\" hace que ocupe todo el espacio vertical libre.",
         ]),
        ("3.2.5 Botón de cierre de sesión",
         entre(lay_notas, 'android:id="@+id/btnCerrarSesion"', ["</LinearLayout>", "</LinearLayout>"], -1), [
             "**btnCerrarSesion:** Botón que ocupa todo el ancho y devuelve al usuario a la pantalla de login.",
             "**style=\"@style/Widget.Material3.Button.OutlinedButton\":** Estilo de Material 3 que solo "
             "dibuja el borde, para diferenciarlo de las acciones principales.",
             "**Etiquetas de cierre:** Cierran el LinearLayout interior y el exterior.",
         ]),
    ]
    fragmentos(c, fragmentos_xml, "xml")

    # ------------------------------------------------------------------ 4
    c.salto(1)
    c.titulo(1, "4. Implementación de la Lógica del Negocio (Kotlin)")
    c.titulo(2, "4.1 Base de Datos SQLite (DatabaseHelper.kt)")
    c.codigo(db, "kotlin")
    c.parrafo(
        "La clase DatabaseHelper hereda de SQLiteOpenHelper y centraliza la creación de la base de datos "
        "NotasVozBD. En onConfigure se activa la comprobación de claves foráneas con "
        "setForeignKeyConstraintsEnabled(true), ya que SQLite no las verifica por defecto. El método "
        "onCreate, que solo se ejecuta la primera vez que se abre la base de datos, crea la tabla usuarios "
        "con un identificador autoincremental, el nombre de usuario y la contraseña; la restricción unique "
        "collate nocase impide registrar dos veces el mismo nombre aunque cambien las mayúsculas.")
    c.vacio()
    c.parrafo(
        "La segunda tabla, notas, guarda la relación entre cada usuario y el nombre de sus notas: la columna "
        "nombre conserva el texto tal y como lo escribió el usuario y la columna archivo el nombre del fichero "
        "de audio generado. La restricción unique(usuario, archivo) evita que un mismo usuario tenga dos filas "
        "para el mismo fichero y la clave foránea enlaza cada nota con su propietario en la tabla usuarios. Por "
        "último, onUpgrade elimina ambas tablas, empezando por notas porque depende de usuarios, y las vuelve "
        "a crear si se incrementa la versión de la base de datos.")

    c.salto(2)
    c.titulo(2, "4.2 Controlador de Login y Registro (MainActivity.kt)")
    c.parrafo("Esta actividad es la pantalla de inicio de la aplicación y gestiona el registro y el inicio "
              "de sesión de los usuarios contra la base de datos.")
    c.codigo(main, "kotlin")
    fragmentos(c, [
        ("4.2.1 Inicialización y vinculación de vistas",
         funciones_desde_clase(main, "class MainActivity", "onCreate"), [
             "**lateinit var etUsername / etPassword:** Referencias a los campos de texto. Se declaran como "
             "propiedades porque las usan varias funciones y se inicializan después de setContentView.",
             "**enableEdgeToEdge() y setOnApplyWindowInsetsListener:** La aplicación dibuja de borde a borde "
             "y el contenedor main recibe como padding el tamaño de las barras del sistema para que ningún "
             "elemento quede debajo de ellas.",
             "**findViewById:** Enlaza los campos y los botones del layout con sus variables.",
             "**setOnClickListener:** El botón Registro llama a registrarUsuario() y el botón Login a "
             "iniciarSesion().",
         ]),
        ("4.2.2 Registro de usuarios",
         funciones(main, "registrarUsuario"), [
             "**trim() e isEmpty():** Se eliminan los espacios del nombre y se comprueba que ningún campo "
             "esté vacío; si lo está, se avisa con un Toast.",
             "**Regex(\"[A-Za-z0-9]{3,20}\"):** El nombre de usuario debe tener entre 3 y 20 letras o números, "
             "ya que formará parte del nombre de los ficheros de audio.",
             "**ContentValues y bd.insert(...):** Se rellenan las columnas username y password y se inserta "
             "la fila en la tabla usuarios.",
             "**resultado != -1L:** insert devuelve -1 cuando falla, por ejemplo si el usuario ya existe por "
             "la restricción unique; en ese caso se muestra \"Error: el usuario ya existe\".",
         ]),
        ("4.2.3 Inicio de sesión",
         funciones(main, "iniciarSesion"), [
             "**bd.rawQuery(..., arrayOf(usuario, contra)):** Busca el usuario con la contraseña indicada "
             "usando parámetros ?, lo que evita la inyección SQL.",
             "**fila.moveToFirst():** Devuelve true si la consulta encuentra la fila, es decir, si las "
             "credenciales son correctas.",
             "**fila.getString(0):** Recupera el nombre de usuario tal y como está guardado en la base de "
             "datos, de forma que \"alejandro\" accede como \"Alejandro\" y los ficheros siempre usan el mismo "
             "nombre.",
             "**putExtra(\"USERNAME\", usernameBD) y finish():** Envían el nombre de usuario a NotasActivity "
             "y cierran el login para que el botón Atrás no vuelva a él.",
             "**fila.close() y bd.close():** Liberan el cursor y la base de datos en ambos casos.",
         ]),
    ], "kotlin")

    c.salto(2)
    c.titulo(2, "4.3 Controlador de Grabación de Notas de Voz (NotasActivity.kt)")
    c.parrafo("Esta actividad contiene la lógica de las notas de voz: grabación, reproducción y borrado por "
              "nombre, gestión de permisos y relación de las notas con el usuario en la base de datos.")
    c.codigo(notas, "kotlin")
    fragmentos(c, [
        ("4.3.1 Declaración de variables",
         hasta_antes_de(notas, "class NotasActivity", "    override fun onCreate"), [
             "**mediaRecorder, mediaPlayer y audioFilePath:** Las mismas variables de la actividad guiada. "
             "Son anulables porque solo existen mientras se graba o se reproduce.",
             "**username:** Nombre del usuario que ha iniciado sesión, recibido desde MainActivity.",
             "**nombreNotaGrabando y archivoGrabando:** Guardan los datos de la nota en curso, que se "
             "registra en la base de datos al pulsar Detener.",
             "**lateinit var:** Referencias a los elementos de la interfaz, que se inicializan en onCreate.",
             "**nombresNotas y adaptador:** Lista de nombres que muestra el ListView y el ArrayAdapter que "
             "la conecta con él.",
         ]),
        ("4.3.2 Inicialización de la actividad",
         funciones(notas, "onCreate"), [
             "**enableEdgeToEdge() y setOnApplyWindowInsetsListener:** Igual que en el login, el contenedor "
             "main recibe el margen de las barras del sistema.",
             "**intent.getStringExtra(\"USERNAME\"):** Recupera el usuario; si no llega, se vuelve al login "
             "con cerrarSesion().",
             "**findViewById:** Enlaza los elementos del layout y personaliza la cabecera con el nombre del "
             "usuario.",
             "**ArrayAdapter y setOnItemClickListener:** Muestran las notas en el ListView con el diseño "
             "android.R.layout.simple_list_item_1; al pulsar una, su nombre se copia en el EditText.",
             "**modoGrabando(false), solicitarPermisos() y cargarNotas():** Dejan los botones en su estado "
             "inicial, piden el permiso del micrófono y cargan las notas del usuario.",
             "**setOnClickListener:** Asocia cada botón con su función.",
         ]),
        ("4.3.3 Gestión de permisos",
         funciones(notas, "solicitarPermisos", "tienePermisoMicrofono"), [
             "**solicitarPermisos():** Si el permiso RECORD_AUDIO no está concedido, lo solicita con "
             "ActivityCompat.requestPermissions.",
             "**tienePermisoMicrofono():** Comprueba el permiso con ContextCompat.checkSelfPermission; se "
             "vuelve a consultar justo antes de grabar.",
         ]),
        ("4.3.4 Nombre y ruta del fichero de audio",
         funciones(notas, "leerNombreNota", "rutaDeArchivo"), [
             "**leerNombreNota():** Obtiene el texto del EditText sin espacios en los extremos. Si está vacío "
             "o no contiene letras ni números, muestra un Toast y devuelve null.",
             "**limpiarNombre():** Normalizer separa las tildes de las letras y la expresión \\p{M} las "
             "elimina; después los espacios se convierten en guiones y se quitan los demás símbolos. Así, "
             "\"Reunión\" se convierte en Reunion.",
             "**archivoDeNota():** Forma el nombre del fichero con el usuario, un guion bajo y el nombre "
             "limpio, por ejemplo Alejandro_Reunion.3gp.",
             "**rutaDeArchivo():** Devuelve la ruta completa dentro de getExternalFilesDir(null), es decir, "
             "/storage/emulated/0/Android/data/dev.danoglez.prctica7/files/, o dentro de filesDir si no hay "
             "almacenamiento externo.",
         ]),
        ("4.3.5 Inicio de la grabación",
         funciones(notas, "iniciarGrabacion", "crearMediaRecorder"), [
             "**leerNombreNota() ?: return:** Si el nombre no es válido, la función termina sin grabar.",
             "**tienePermisoMicrofono():** Sin permiso de micrófono se avisa al usuario y se vuelve a "
             "solicitar.",
             "**audioFilePath = rutaDeArchivo(archivoGrabando):** Antes de grabar se calcula la ruta a partir "
             "del nombre escrito, como pide el enunciado. Si ya existía una nota con ese nombre, se borra "
             "para sustituirla.",
             "**crearMediaRecorder().apply { ... }:** Configura la fuente MIC, el formato THREE_GPP, el "
             "codificador AMR_NB y el fichero de salida.",
             "**prepare() y start():** Inician la grabación; si fallan, se libera el MediaRecorder y se "
             "informa en el estado.",
             "**crearMediaRecorder():** A partir de Android 12 (API 31) se usa el constructor "
             "MediaRecorder(this), ya que el constructor sin parámetros está obsoleto.",
         ]),
        ("4.3.6 Detención de la grabación",
         funciones(notas, "detenerGrabacion", "modoGrabando"), [
             "**recorder.stop():** Termina la grabación y deja el audio escrito en audioFilePath. Lanza "
             "RuntimeException si se pulsa Detener justo después de Grabar; en ese caso grabacionCorrecta "
             "vale false.",
             "**recorder.release():** Libera el micrófono y los recursos del MediaRecorder.",
             "**guardarNotaEnBD() y cargarNotas():** Si la grabación es correcta, la nota se registra en la "
             "base de datos y la lista se actualiza; si no, se borra el fichero vacío.",
             "**modoGrabando():** Mientras se graba solo está activo Detener; el resto de botones, el "
             "EditText y la lista se desactivan.",
         ]),
        ("4.3.7 Reproducción por nombre",
         funciones(notas, "reproducirGrabacion", "detenerReproduccion"), [
             "**File(audioFilePath).exists():** Comprueba que existe una nota con el nombre escrito; si no, "
             "muestra \"No existe ninguna nota llamada ...\".",
             "**detenerReproduccion():** Libera el reproductor anterior para que no se solapen dos audios.",
             "**setDataSource, prepare y start:** Los mismos pasos de la actividad guiada para reproducir el "
             "fichero.",
             "**setOnCompletionListener:** Al terminar, cambia el estado a \"Reproducción finalizada.\" y "
             "libera el MediaPlayer.",
             "**catch (e: IOException):** Si el fichero no se puede reproducir, se libera el reproductor y se "
             "informa al usuario.",
         ]),
        ("4.3.8 Borrado por nombre",
         funciones(notas, "borrarGrabacion"), [
             "**File(audioFilePath) y exists():** Aplican el código de ayuda del enunciado para comprobar que "
             "la nota existe; si no existe, también se elimina un posible registro huérfano de la base de "
             "datos.",
             "**detenerReproduccion():** Detiene la reproducción por si la nota que se va a borrar estaba "
             "sonando.",
             "**archivoAudio.delete():** Borra el fichero y devuelve true si lo ha conseguido.",
             "**borrarNotaDeBD() y cargarNotas():** Eliminan la fila de la tabla notas y actualizan la lista; "
             "además se vacía el EditText.",
         ]),
        ("4.3.9 Relación usuario - nota en la base de datos",
         funciones(notas, "guardarNotaEnBD", "cargarNotas"), [
             "**insertWithOnConflict(..., CONFLICT_REPLACE):** Inserta la relación entre usuario, nombre y "
             "archivo; si el usuario vuelve a grabar una nota con el mismo nombre, sustituye la fila en lugar "
             "de fallar por la restricción unique.",
             "**bd.delete(\"notas\", \"usuario = ? and archivo = ?\", ...):** Borra solo la nota de ese "
             "usuario, por lo que nadie puede eliminar las notas de otro.",
             "**rawQuery(\"select nombre from notas where usuario = ? ...\"):** Obtiene los nombres de las "
             "notas del usuario ordenados alfabéticamente.",
             "**notifyDataSetChanged():** Avisa al adaptador para que el ListView muestre los cambios; el "
             "título indica además el número de notas.",
         ]),
        ("4.3.10 Cierre de sesión y ciclo de vida",
         funciones(notas, "cerrarSesion", "onDestroy"), [
             "**cerrarSesion():** Abre MainActivity con FLAG_ACTIVITY_NEW_TASK y FLAG_ACTIVITY_CLEAR_TASK, que "
             "vacían la pila de actividades.",
             "**onStop():** Si la actividad deja de verse (botón de inicio, otra aplicación o giro de "
             "pantalla) mientras se graba, se detiene y guarda la grabación; también se para la reproducción.",
             "**onDestroy():** Libera el MediaRecorder y el MediaPlayer para evitar fugas de memoria, como en "
             "la actividad guiada.",
         ]),
    ], "kotlin")

    # ------------------------------------------------------------------ 5
    c.salto(1)
    c.titulo(1, "5. Configuración del Manifiesto (AndroidManifest.xml)")
    c.codigo(manifest, "xml")
    c.parrafo(
        "El archivo de manifiesto declara los permisos y los componentes de la aplicación. El permiso "
        "RECORD_AUDIO permite utilizar el micrófono y, al tratarse de un permiso peligroso, también se "
        "solicita al usuario en tiempo de ejecución. El permiso WRITE_EXTERNAL_STORAGE de la actividad guiada "
        "se mantiene, pero limitado con maxSdkVersion a Android 9 o anterior, porque desde Android 10 la "
        "aplicación puede escribir en su carpeta Android/data/<paquete>/files sin ningún permiso.")
    c.vacio()
    c.parrafo(
        "Dentro de application se declaran las dos actividades. MainActivity incluye el intent-filter con la "
        "acción MAIN y la categoría LAUNCHER, por lo que es la pantalla que se abre al pulsar el icono de la "
        "aplicación. NotasActivity se declara con exported a false porque solo se abre desde la propia "
        "aplicación, y ambas utilizan windowSoftInputMode adjustResize para que la pantalla se adapte cuando "
        "aparece el teclado.")

    # ------------------------------------------------------------------ 6
    c.salto(1)
    c.titulo(1, "6. Ejemplos de uso")
    ejemplos = [
        ("En esta vista, podemos iniciar sesión o registrar un nuevo usuario introduciendo el nombre y la "
         "contraseña. Al pulsar Registro se da de alta la cuenta en la tabla usuarios y, al pulsar Login con "
         "unas credenciales correctas, la aplicación abre la pantalla de notas de voz del usuario.",
         ["01_login.png"]),
        ("En esta vista, podemos grabar una nota de voz con el nombre escrito en el campo de texto. Durante "
         "la grabación solo queda activo el botón Detener y el estado indica qué nota se está grabando "
         "(izquierda); al pulsar Detener, la nota se guarda, se muestra la ruta del fichero generado "
         "(Maria_Lista-compra.3gp) y aparece en la lista Mis notas (derecha).",
         ["02_grabando.png", "03_guardada.png"]),
        ("En esta vista, podemos reproducir una nota escribiendo su nombre, o pulsándola en la lista, y "
         "pulsando Reproducir (izquierda). Si no existe ninguna nota con el nombre indicado, el estado lo "
         "comunica y no se reproduce nada (derecha).",
         ["04_reproduciendo.png", "05_no_existe.png"]),
        ("En esta vista, podemos borrar una grabación escribiendo su nombre y pulsando Borrar grabación: el "
         "fichero de audio se elimina del almacenamiento, la nota desaparece de la lista y el estado confirma "
         "el borrado.",
         ["06_borrada.png"]),
    ]
    for n, (texto, imagenes) in enumerate(ejemplos):
        if n > 0:
            c.salto(2)
        c.parrafo(texto, sangria=False, juntar=True)
        c.imagenes_en_linea(imagenes)


def funciones_desde_clase(texto, linea_clase, ultima_funcion):
    lineas = texto.split("\n")
    ini = next(i for i, l in enumerate(lineas) if l.startswith(linea_clase))
    fin = rango_funcion(lineas, ultima_funcion)[1]
    return "\n".join(lineas[ini:fin + 1])


def fragmentos(c, lista, lenguaje):
    for titulo, codigo, vinetas in lista:
        c.titulo(3, titulo)
        # Los fragmentos cortos se mantienen en la misma página que su título y su explicación
        c.codigo(codigo, lenguaje, juntar=codigo.count("\n") < 40)
        c.vinetas(vinetas)


# ============================================================================
# Empaquetado
# ============================================================================
def generar(salida, paginas=None):
    c = Cuerpo()
    c.paginas = paginas or {}
    contenido(c)
    cuerpo = c.resultado()

    with zipfile.ZipFile(PLANTILLA) as z:
        documento = z.read("word/document.xml").decode("utf-8")
        rels = z.read("word/_rels/document.xml.rels").decode("utf-8")
        entradas = [(i, z.read(i.filename)) for i in z.infolist() if not i.filename.endswith("/")]

    raiz = documento[:documento.index("<w:body>") + len("<w:body>")]
    for ns in ("xmlns:wp=", "xmlns:a=", "xmlns:pic=", "xmlns:r="):
        assert ns in raiz, f"Falta el espacio de nombres {ns}"
    # Sección final de la plantilla (márgenes, encabezados, pies, titlePg)
    fin_body = documento.rindex("</w:body>")
    sect = documento[documento.rindex("<w:sectPr", 0, fin_body):fin_body]
    assert sect.rstrip().endswith("</w:sectPr>")
    nuevo_doc = raiz + cuerpo + sect + documento[fin_body:]

    # Relaciones: se quitan las imágenes antiguas del cuerpo y se añaden las nuevas
    rels = re.sub(r'<Relationship [^>]*Target="media/image(?:1|2|3|4|6)\.png"/>', "", rels)
    nuevas = "".join(f'<Relationship Id="{rid}" Type="http://schemas.openxmlformats.org/officeDocument/2006/'
                     f'relationships/image" Target="media/{nombre}"/>' for rid, _, nombre in c.imagenes)
    rels = rels.replace("</Relationships>", nuevas + "</Relationships>")

    tmp = salida + ".tmp"
    with zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as out:
        # [Content_Types].xml primero
        entradas.sort(key=lambda e: e[0].filename != "[Content_Types].xml")
        for info, datos in entradas:
            nombre = info.filename
            if nombre in MEDIA_ANTIGUA:
                continue
            if nombre == "word/document.xml":
                datos = nuevo_doc.encode("utf-8")
            elif nombre == "word/_rels/document.xml.rels":
                datos = rels.encode("utf-8")
            out.writestr(nombre, datos)
        for _, ruta, nombre in c.imagenes:
            out.write(ruta, f"word/media/{nombre}")
    os.replace(tmp, salida)
    return c


def buscar_soffice():
    for cand in (shutil.which("soffice"), "/Applications/LibreOffice.app/Contents/MacOS/soffice"):
        if cand and os.path.exists(cand):
            return cand
    return None


def a_pdf(docx, carpeta):
    soffice = buscar_soffice()
    perfil = tempfile.mkdtemp(prefix="lo_perfil_")
    subprocess.run([soffice, f"-env:UserInstallation=file://{perfil}", "--headless", "--convert-to", "pdf",
                    "--outdir", carpeta, docx], check=True, capture_output=True, timeout=300)
    shutil.rmtree(perfil, ignore_errors=True)
    return os.path.join(carpeta, os.path.splitext(os.path.basename(docx))[0] + ".pdf")


def paginas_de_titulos(pdf, toc):
    import fitz  # PyMuPDF
    doc = fitz.open(pdf)
    textos = [re.sub(r"\s+", " ", p.get_text()) for p in doc]
    paginas, desde = {}, 2           # se empieza después de la portada y el índice
    for nivel, texto, _ in toc:
        if nivel > 2:
            continue
        clave = re.sub(r"\s+", " ", texto)[:40]
        for i in range(desde, len(textos)):
            if clave in textos[i]:
                paginas[texto] = i + 1
                desde = i
                break
    return paginas


def main():
    c = generar(SALIDA)
    if buscar_soffice():
        try:
            import fitz  # noqa: F401
            with tempfile.TemporaryDirectory() as tmp:
                paginas = paginas_de_titulos(a_pdf(SALIDA, tmp), c.toc)
            generar(SALIDA, paginas)
            print("Índice con números de página:", len(paginas), "entradas")
        except Exception as e:  # sin PyMuPDF o error de conversión: el índice queda sin números
            print("Aviso: no se han podido calcular los números de página del índice:", e)
    print("Informe generado:", SALIDA)


if __name__ == "__main__":
    sys.exit(main())
