"""
Genera el Manual de Usuario de MindFlow como archivo .docx.
Uso: python3 generate_user_manual.py
"""

from docx import Document
from docx.shared import Pt, Cm, RGBColor, Inches
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_LINE_SPACING
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_ALIGN_VERTICAL
from docx.oxml.ns import qn
from docx.oxml import OxmlElement
import copy

# ── Colores de marca ──────────────────────────────────────────────────────────
BRAND_600    = RGBColor(0x4F, 0x46, 0xE5)   # indigo-600
BRAND_700    = RGBColor(0x43, 0x38, 0xCA)
BRAND_50     = RGBColor(0xEE, 0xF2, 0xFF)
GRAY_900     = RGBColor(0x11, 0x18, 0x27)
GRAY_600     = RGBColor(0x4B, 0x55, 0x63)
GRAY_400     = RGBColor(0x9C, 0xA3, 0xAF)
GRAY_100     = RGBColor(0xF3, 0xF4, 0xF6)
ORANGE_600   = RGBColor(0xD9, 0x77, 0x06)
GREEN_700    = RGBColor(0x03, 0x7A, 0x48)
WHITE        = RGBColor(0xFF, 0xFF, 0xFF)
TABLE_HEADER = RGBColor(0x4F, 0x46, 0xE5)   # brand-600
TABLE_ROW_ALT= RGBColor(0xF5, 0xF3, 0xFF)   # brand-50 tint

# ── Helpers de formato ────────────────────────────────────────────────────────

def rgb_to_hex(rgb: RGBColor) -> str:
    return str(rgb)


def set_cell_bg(cell, rgb: RGBColor):
    tc   = cell._tc
    tcPr = tc.get_or_add_tcPr()
    shd  = OxmlElement('w:shd')
    shd.set(qn('w:val'),   'clear')
    shd.set(qn('w:color'), 'auto')
    shd.set(qn('w:fill'),  rgb_to_hex(rgb))
    tcPr.append(shd)


def set_cell_border(cell, **kwargs):
    tc   = cell._tc
    tcPr = tc.get_or_add_tcPr()
    tcBorders = OxmlElement('w:tcBorders')
    for side in ('top', 'left', 'bottom', 'right'):
        if side in kwargs:
            el = OxmlElement(f'w:{side}')
            el.set(qn('w:val'),   'single')
            el.set(qn('w:sz'),    str(kwargs[side].get('sz', 4)))
            el.set(qn('w:space'), '0')
            el.set(qn('w:color'), kwargs[side].get('color', 'auto'))
            tcBorders.append(el)
    tcPr.append(tcBorders)


def set_para_spacing(para, before_pt=0, after_pt=6):
    pf = para.paragraph_format
    pf.space_before = Pt(before_pt)
    pf.space_after  = Pt(after_pt)


def set_run_font(run, size_pt, bold=False, italic=False,
                 color: RGBColor = None, name='Calibri'):
    run.font.name   = name
    run.font.size   = Pt(size_pt)
    run.font.bold   = bold
    run.font.italic = italic
    if color:
        run.font.color.rgb = color


def add_heading(doc, text, level, numbering=None):
    para = doc.add_paragraph()
    set_para_spacing(para,
                     before_pt=18 if level == 1 else (12 if level == 2 else 8),
                     after_pt =8  if level == 1 else (4  if level == 2 else 4))

    run = para.add_run((f'{numbering}  ' if numbering else '') + text)

    if level == 1:
        run.font.name  = 'Calibri'
        run.font.size  = Pt(20)
        run.font.bold  = True
        run.font.color.rgb = BRAND_600
        pPr  = para._p.get_or_add_pPr()
        pBdr = OxmlElement('w:pBdr')
        bot  = OxmlElement('w:bottom')
        bot.set(qn('w:val'),   'single')
        bot.set(qn('w:sz'),    '6')
        bot.set(qn('w:space'), '4')
        bot.set(qn('w:color'), '4F46E5')
        pBdr.append(bot)
        pPr.append(pBdr)
    elif level == 2:
        run.font.name  = 'Calibri'
        run.font.size  = Pt(14)
        run.font.bold  = True
        run.font.color.rgb = BRAND_700
    else:
        run.font.name  = 'Calibri'
        run.font.size  = Pt(12)
        run.font.bold  = True
        run.font.color.rgb = GRAY_600

    return para


def add_body(doc, text, indent_cm=0):
    para = doc.add_paragraph()
    set_para_spacing(para, before_pt=0, after_pt=5)
    if indent_cm:
        para.paragraph_format.left_indent = Cm(indent_cm)
    run = para.add_run(text)
    set_run_font(run, 11, color=GRAY_900)
    return para


def add_note(doc, text, kind='note'):
    colors = {
        'note':    (RGBColor(0xEF, 0xF6, 0xFF), RGBColor(0x1D, 0x4E, 0xD8), '📘'),
        'tip':     (RGBColor(0xF0, 0xFD, 0xF4), RGBColor(0x03, 0x7A, 0x48), '💡'),
        'warning': (RGBColor(0xFF, 0xF7, 0xED), RGBColor(0xC2, 0x41, 0x0C), '⚠️'),
    }
    bg, fg, icon = colors.get(kind, colors['note'])

    tbl = doc.add_table(rows=1, cols=1)
    tbl.alignment = WD_TABLE_ALIGNMENT.LEFT
    cell = tbl.cell(0, 0)
    set_cell_bg(cell, bg)
    cell.width = Cm(15)

    tcPr  = cell._tc.get_or_add_tcPr()
    tcMar = OxmlElement('w:tcMar')
    for side in ('top', 'left', 'bottom', 'right'):
        el = OxmlElement(f'w:{side}')
        el.set(qn('w:w'),    '120')
        el.set(qn('w:type'), 'dxa')
        tcMar.append(el)
    tcPr.append(tcMar)

    para = cell.paragraphs[0]
    para.paragraph_format.space_before = Pt(2)
    para.paragraph_format.space_after  = Pt(2)
    label_run = para.add_run(f'{icon}  ')
    label_run.font.size = Pt(11)
    body_run = para.add_run(text)
    body_run.font.name  = 'Calibri'
    body_run.font.size  = Pt(10.5)
    body_run.font.color.rgb = fg

    doc.add_paragraph().paragraph_format.space_after = Pt(2)


def add_bullet(doc, text, level=1, bold_prefix=None):
    para = doc.add_paragraph()
    set_para_spacing(para, before_pt=1, after_pt=3)
    indent = 0.6 * level
    para.paragraph_format.left_indent       = Cm(indent)
    para.paragraph_format.first_line_indent = Cm(-0.4)

    bullet_run = para.add_run('•  ')
    set_run_font(bullet_run, 11, color=BRAND_600)

    if bold_prefix:
        prefix_run = para.add_run(bold_prefix)
        set_run_font(prefix_run, 11, bold=True, color=GRAY_900)

    body_run = para.add_run(text)
    set_run_font(body_run, 11, color=GRAY_900)
    return para


def add_table(doc, headers, rows, col_widths_cm=None):
    n_cols = len(headers)
    tbl = doc.add_table(rows=1 + len(rows), cols=n_cols)
    tbl.alignment = WD_TABLE_ALIGNMENT.LEFT
    tbl.style = 'Table Grid'

    if col_widths_cm:
        for i, cell in enumerate(tbl.rows[0].cells):
            cell.width = Cm(col_widths_cm[i])

    hdr_row = tbl.rows[0]
    for i, hdr in enumerate(headers):
        cell = hdr_row.cells[i]
        set_cell_bg(cell, TABLE_HEADER)
        cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
        para = cell.paragraphs[0]
        para.alignment = WD_ALIGN_PARAGRAPH.LEFT
        run = para.add_run(hdr)
        set_run_font(run, 10.5, bold=True, color=WHITE)
        para.paragraph_format.space_before = Pt(3)
        para.paragraph_format.space_after  = Pt(3)

    for r_idx, row_data in enumerate(rows):
        row = tbl.rows[r_idx + 1]
        alt = (r_idx % 2 == 1)
        for c_idx, cell_text in enumerate(row_data):
            cell = row.cells[c_idx]
            if alt:
                set_cell_bg(cell, TABLE_ROW_ALT)
            cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
            para = cell.paragraphs[0]
            parts = cell_text.split('**')
            for p_idx, part in enumerate(parts):
                if part == '':
                    continue
                run = para.add_run(part)
                set_run_font(run, 10.5, bold=(p_idx % 2 == 1), color=GRAY_900)
            para.paragraph_format.space_before = Pt(3)
            para.paragraph_format.space_after  = Pt(3)

    doc.add_paragraph().paragraph_format.space_after = Pt(4)
    return tbl


def add_separator(doc):
    para = doc.add_paragraph()
    para.paragraph_format.space_before = Pt(4)
    para.paragraph_format.space_after  = Pt(4)
    pPr  = para._p.get_or_add_pPr()
    pBdr = OxmlElement('w:pBdr')
    bot  = OxmlElement('w:bottom')
    bot.set(qn('w:val'),   'single')
    bot.set(qn('w:sz'),    '4')
    bot.set(qn('w:space'), '1')
    bot.set(qn('w:color'), 'C7D2FE')
    pBdr.append(bot)
    pPr.append(pBdr)


def add_numbered_step(doc, number, text, bold_prefix=None):
    para = doc.add_paragraph()
    set_para_spacing(para, before_pt=1, after_pt=3)
    para.paragraph_format.left_indent       = Cm(0.6)
    para.paragraph_format.first_line_indent = Cm(-0.6)

    num_run = para.add_run(f'{number}.  ')
    set_run_font(num_run, 11, bold=True, color=BRAND_600)

    if bold_prefix:
        pr = para.add_run(bold_prefix + ' ')
        set_run_font(pr, 11, bold=True, color=GRAY_900)

    body_run = para.add_run(text)
    set_run_font(body_run, 11, color=GRAY_900)


def add_faq(doc, question, answer):
    q_para = doc.add_paragraph()
    set_para_spacing(q_para, before_pt=6, after_pt=2)
    q_run = q_para.add_run(question)
    set_run_font(q_run, 11, bold=True, color=BRAND_700)

    a_para = doc.add_paragraph()
    set_para_spacing(a_para, before_pt=0, after_pt=6)
    a_run = a_para.add_run(answer)
    set_run_font(a_run, 11, color=GRAY_900)


def add_image(doc, path, caption=None, width_inches=5.5):
    import os
    if not os.path.exists(path):
        return
    para = doc.add_paragraph()
    para.alignment = WD_ALIGN_PARAGRAPH.CENTER
    set_para_spacing(para, before_pt=6, after_pt=2)
    run = para.add_run()
    run.add_picture(path, width=Inches(width_inches))
    if caption:
        cap = doc.add_paragraph()
        cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
        set_para_spacing(cap, before_pt=0, after_pt=8)
        cap_run = cap.add_run(caption)
        set_run_font(cap_run, 9, italic=True, color=GRAY_400)


# ══════════════════════════════════════════════════════════════════════════════
# CONSTRUCCIÓN DEL DOCUMENTO
# ══════════════════════════════════════════════════════════════════════════════

doc = Document()

for section in doc.sections:
    section.top_margin    = Cm(2.5)
    section.bottom_margin = Cm(2.5)
    section.left_margin   = Cm(3.0)
    section.right_margin  = Cm(2.5)

# ── Portada ───────────────────────────────────────────────────────────────────
doc.add_paragraph()
doc.add_paragraph()

cover_title = doc.add_paragraph()
cover_title.alignment = WD_ALIGN_PARAGRAPH.CENTER
set_para_spacing(cover_title, before_pt=0, after_pt=8)
r = cover_title.add_run('MindFlow')
r.font.name = 'Calibri'; r.font.size = Pt(36); r.font.bold = True
r.font.color.rgb = BRAND_600

cover_sub = doc.add_paragraph()
cover_sub.alignment = WD_ALIGN_PARAGRAPH.CENTER
set_para_spacing(cover_sub, before_pt=0, after_pt=6)
r2 = cover_sub.add_run('Manual de Usuario')
r2.font.name = 'Calibri'; r2.font.size = Pt(20); r2.font.bold = False
r2.font.color.rgb = GRAY_600

cover_ver = doc.add_paragraph()
cover_ver.alignment = WD_ALIGN_PARAGRAPH.CENTER
set_para_spacing(cover_ver, before_pt=0, after_pt=4)
r3 = cover_ver.add_run('Versión 1.2  ·  Abril 2026')
r3.font.name = 'Calibri'; r3.font.size = Pt(12)
r3.font.color.rgb = GRAY_400

doc.add_paragraph()
doc.add_page_break()

# ═══════════════════════════════════════════════════════════════════════════════
# 1. ¿QUÉ ES MINDFLOW?
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, '¿Qué es MindFlow?', 1, '1.')
add_body(doc,
    'MindFlow es una aplicación de productividad personal diseñada para ayudarte a gestionar '
    'tus tareas, planificar tu semana y medir la calidad de tu trabajo enfocado. Combina tres principios:')
add_bullet(doc, 'Captura sin fricción — anota cualquier tarea en segundos sin rellenar formularios largos.')
add_bullet(doc, 'Planificación intencional — distribuye tu trabajo en días concretos con límites de tiempo '
                'reales que reflejan una jornada humana de 8 horas.')
add_bullet(doc, 'Enfoque medido — un temporizador integrado registra el tiempo real invertido en cada tarea '
                'y genera métricas de productividad y bienestar.')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 2. PRIMEROS PASOS
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Primeros pasos', 1, '2.')

add_heading(doc, 'Crear una cuenta', 2, '2.1')
add_image(doc, 'images/Sign up_es.png', 'Pantalla de registro')
add_body(doc, 'Para registrarte en MindFlow por primera vez:')
add_numbered_step(doc, 1, 'Abre MindFlow en tu navegador.')
add_numbered_step(doc, 2, 'En la pantalla de bienvenida, haz clic en Regístrate.')
add_numbered_step(doc, 3, 'Completa los campos obligatorios:')
add_bullet(doc, 'Nombre — tu nombre de usuario visible en la aplicación.', level=2)
add_bullet(doc, 'Correo electrónico — se usará para iniciar sesión; debe ser una dirección válida.', level=2)
add_bullet(doc, 'Contraseña — la contraseña que elegirás para acceder.', level=2)
add_bullet(doc, 'Confirmar contraseña — debe coincidir exactamente con la contraseña anterior.', level=2)
add_numbered_step(doc, 4, 'Haz clic en Registrarse.')
add_body(doc, 'Si el registro es exitoso, accederás directamente al panel principal.')
add_note(doc,
    'Si algún campo queda vacío o las contraseñas no coinciden, se mostrará un mensaje de error '
    'en rojo debajo del campo correspondiente.',
    kind='note')

add_heading(doc, 'Iniciar sesión', 2, '2.2')
add_image(doc, 'images/login_es.png', 'Pantalla de inicio de sesión')
add_numbered_step(doc, 1, 'Introduce tu correo electrónico y contraseña.')
add_numbered_step(doc, 2, 'Haz clic en Iniciar sesión.')
add_note(doc,
    'Si abres MindFlow en otra pestaña o dispositivo con una sesión activa, '
    'ambas sesiones funcionan de forma independiente con sus propios tokens de acceso.',
    kind='note')

add_heading(doc, 'Cerrar sesión', 2, '2.3')
add_body(doc,
    'En la barra de navegación superior haz clic en Salir (junto a tu nombre de usuario). '
    'La sesión se cierra y todos los datos en caché se limpian automáticamente para proteger tu privacidad.')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 3. BARRA DE NAVEGACIÓN (HEADER)
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Barra de navegación (Header)', 1, '3.')
add_image(doc, 'images/Header_es.png', 'Barra de navegación')
add_body(doc,
    'La barra de navegación aparece en la parte superior de todas las pantallas de la aplicación. '
    'Contiene los siguientes elementos, de izquierda a derecha:')

add_table(doc,
    headers=['Elemento', 'Descripción'],
    rows=[
        ['**Logo MindFlow**',       'Enlace de regreso al Dashboard desde cualquier pantalla.'],
        ['**Insights**',            'Enlace a la página de analíticas y métricas de productividad (ícono de gráfica de barras).'],
        ['**Racha 🔥**',             'Muestra tu racha de días consecutivos activos. Solo visible si la racha es mayor a 0.'],
        ['**Selector de idioma**',  'Menú con la bandera del idioma actual. Haz clic para cambiar entre ES, EN o FR.'],
        ['**Nombre de usuario**',   'Muestra tu nombre de usuario actual.'],
        ['**Salir**',               'Cierra la sesión y redirige a la pantalla de inicio de sesión.'],
        ['**Modo oscuro**',         'Alterna entre modo claro (☀️) y modo oscuro (🌙). La preferencia se guarda en tu navegador.'],
    ],
    col_widths_cm=[4.5, 11.5],
)

add_note(doc,
    'En pantallas pequeñas (móvil), los elementos se reorganizan en dos filas para aprovechar '
    'mejor el espacio disponible.',
    kind='note')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 4. PANEL PRINCIPAL (DASHBOARD)
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Panel principal (Dashboard)', 1, '4.')
add_image(doc, 'images/Dashboard_es.png', 'Panel principal — Dashboard')
add_body(doc,
    'El dashboard es el punto central de MindFlow. Las secciones aparecen en este orden al acceder:')
add_bullet(doc, 'Barra de progreso XP — tu nivel actual y experiencia acumulada.')
add_bullet(doc, 'Aviso de racha rota (condicional) — aparece si perdiste tu racha el día anterior.')
add_bullet(doc, 'Tareas rezagadas (condicional) — tareas de semanas anteriores aún sin completar.')
add_bullet(doc, 'Captura rápida — campo de texto para capturar tareas al instante.')
add_bullet(doc, 'Inbox — lista de tareas capturadas pendientes de planificar.')
add_bullet(doc, 'Semana — vista semanal con los días de la semana actual.')
add_body(doc,
    'En la esquina superior derecha encontrarás el botón Smart Pick (ícono de rayo ⚡), '
    'que abre el asistente de selección inteligente de tareas.')

add_heading(doc, 'Barra de progreso XP', 2, '4.1')
add_body(doc, 'La barra de XP ocupa la parte superior del Dashboard y muestra cuatro elementos:')
add_bullet(doc, 'Círculo de nivel — número de tu nivel actual (1–10) con el color de marca.')
add_bullet(doc, 'Nombre de nivel — etiqueta del nivel actual (ej. Principiante, Enfocado, Maestro).')
add_bullet(doc, 'Progreso en XP — texto con formato "{xp actual} / {xp para el siguiente nivel} XP" '
                'y una barra animada que indica el avance porcentual.')
add_bullet(doc, 'Racha 🔥 — indicador naranja con el número de días consecutivos de actividad.')

add_heading(doc, 'Aviso de racha rota', 2, '4.2')
add_body(doc,
    'Si no completaste ninguna tarea el día anterior, al abrir el dashboard aparecerá un banner '
    'naranja con el mensaje: "Racha rota — Perdiste 10 XP. ¡Hoy es un nuevo comienzo!". '
    'Puedes cerrarlo haciendo clic en el botón × de la derecha.')

add_heading(doc, 'Tareas rezagadas', 2, '4.3')
add_body(doc,
    'Las tareas rezagadas son tareas planificadas en semanas anteriores que aún no se completaron. '
    'Esta sección aparece automáticamente cuando existen tareas en ese estado. Desde aquí puedes:')
add_bullet(doc, 'Ver el estado actual de cada tarea: Pendiente, En ejecución o Pausada.')
add_bullet(doc, 'Retomar — asigna la tarea a la semana actual para que vuelva a ser visible '
                'en la vista semanal.')
add_body(doc, 'Si no hay tareas rezagadas, la sección no se muestra.')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 5. CAPTURA RÁPIDA E INBOX
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Captura rápida e Inbox', 1, '5.')
add_image(doc, 'images/Quick Task and Inbox_es.png', 'Captura rápida e Inbox')

add_heading(doc, 'Agregar una tarea', 2, '5.1')
add_numbered_step(doc, 1, 'Haz clic en el campo Nueva tarea... (sección Captura rápida).')
add_numbered_step(doc, 2, 'Escribe el título de la tarea.')
add_numbered_step(doc, 3, 'Presiona Enter o haz clic en el botón +.')
add_body(doc,
    'La tarea aparece inmediatamente en el Inbox con estado RAW (sin planificar). '
    'El estado RAW indica que la tarea aún no ha sido procesada ni asignada a ningún día.')
add_note(doc,
    'No te preocupes por rellenar todos los detalles al capturar. '
    'La filosofía de MindFlow es registrar primero y enriquecer después.',
    kind='tip')

add_heading(doc, 'Editar una tarea', 2, '5.2')
add_image(doc, 'images/Edit Task_es.png', 'Panel de edición de tarea')
add_body(doc,
    'Haz clic sobre cualquier tarea del Inbox o de la vista semanal para abrir el panel de edición. '
    'Los campos disponibles son:')
add_table(doc,
    headers=['Campo', 'Descripción', 'Obligatorio'],
    rows=[
        ['**Título**',          'Nombre de la tarea.',                                                          'Sí'],
        ['**Descripción**',     'Notas adicionales o contexto.',                                                'No'],
        ['**Prioridad**',       'Alta (rojo), Media (amarillo) o Baja (azul). Afecta el orden en Smart Pick. '
                                'Haz clic en el botón de la prioridad deseada; haz clic de nuevo para deseleccionarla.', 'Recomendado'],
        ['**Categoría**',       'Una de las 8 categorías del sistema. Menú desplegable con punto de color.',   'Recomendado'],
        ['**Tiempo estimado**', 'Duración prevista. Usa el campo de horas y minutos. Máximo 8 h por tarea.',   'Sí, si planificada'],
        ['**No Negociable**',   'Marca la tarea como inamovible. Máximo 3 por día. '
                                'Muestra un punto naranja en la tarjeta semanal.',                             'No'],
    ],
    col_widths_cm=[3.8, 9.2, 3.0],
)

add_body(doc, 'Categorías disponibles en el sistema:')
add_table(doc,
    headers=['#', 'Nombre'],
    rows=[
        ['1', 'Trabajo'],   ['2', 'Personal'], ['3', 'Salud'],
        ['4', 'Aprendizaje'], ['5', 'Finanzas'], ['6', 'Proyectos'],
        ['7', 'Familia'],   ['8', 'Ocio'],
    ],
    col_widths_cm=[2.0, 14.0],
)

add_body(doc, 'Validaciones al guardar:')
add_bullet(doc, 'Si el título está vacío, el botón Guardar permanece desactivado.')
add_bullet(doc,
    'Si dejas campos opcionales (descripción, prioridad, categoría) sin rellenar, '
    'al hacer clic en Guardar aparece un modal de advertencia. Puedes elegir entre '
    'Cancelar (volver a rellenarlos) o Guardar de todas formas si deseas omitirlos.')
add_image(doc, 'images/Edit Incompleted info Task_es.png', 'Aviso de información incompleta')
add_bullet(doc,
    'Si el tiempo estimado hace que el día supere las 8 horas, se muestra un error en rojo '
    'indicando el tiempo comprometido y el total resultante.')
add_bullet(doc,
    'Si intentas marcar una tarea como No Negociable cuando el día ya tiene 3 de ese tipo, '
    'el toggle se bloquea con el aviso naranja "Límite 3 NN alcanzado".')

add_heading(doc, 'Eliminar una tarea', 2, '5.3')
add_image(doc, 'images/Delete Task_es.png', 'Confirmación de eliminación')
add_numbered_step(doc, 1, 'En el Inbox, haz clic en el ícono × junto a la tarea.')
add_numbered_step(doc, 2, 'Confirma la eliminación en el diálogo que aparece seleccionando Sí, eliminar.')
add_note(doc,
    'Esta acción no se puede deshacer. Solo pueden eliminarse tareas que estén en el Inbox (estado RAW).',
    kind='warning')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 6. PLANIFICACIÓN SEMANAL
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Planificación semanal', 1, '6.')

add_heading(doc, 'Arrastrar tareas al calendario', 2, '6.1')
add_image(doc, 'images/Planning Task Drag and Drop_es.png', 'Arrastrar tarea al calendario')
add_body(doc, 'La forma principal de planificar una tarea es arrastrarla desde el Inbox a la vista semanal:')
add_numbered_step(doc, 1, 'Localiza la tarea en el Inbox (columna izquierda del dashboard).')
add_numbered_step(doc, 2,
    'Arrastra la tarea desde su lado izquierdo (ícono de arrastre ⠿) '
    'hasta la columna del día deseado.')
add_numbered_step(doc, 3, 'Suéltala. La tarea queda asignada a ese día y desaparece del Inbox.')
add_note(doc,
    'En dispositivos táctiles: mantén presionada la tarea durante aproximadamente 200 ms '
    'para activar el modo de arrastre.',
    kind='tip')
add_note(doc,
    'Una vez que una tarea ha sido asignada a una semana, su semana de planificación queda fijada '
    'y no puede moverse a una semana diferente. Esto preserva el análisis de Intención vs Realidad. '
    'El ícono de arrastre desaparece de la tarea una vez planificada.',
    kind='warning')

add_heading(doc, 'Planificar con el botón de calendario', 2, '6.2')
add_image(doc, 'images/Planning Task Button_es.png', 'Planificar con el botón de calendario')
add_body(doc,
    'Alternativamente puedes planificar una tarea desde el Inbox usando el botón de calendario 📅:')
add_numbered_step(doc, 1, 'Haz clic en el ícono de calendario 📅 junto a la tarea en el Inbox.')
add_numbered_step(doc, 2, 'Se abre un selector que muestra los días disponibles de la semana actual.')
add_numbered_step(doc, 3, 'Selecciona el día deseado y confirma.')
add_note(doc,
    'Este método es útil en dispositivos donde el arrastre puede resultar incómodo.',
    kind='tip')

add_heading(doc, 'Reglas de planificación', 2, '6.3')
add_body(doc,
    'MindFlow aplica automáticamente tres validaciones al planificar. '
    'Si alguna se incumple, aparece un banner naranja en la parte superior de la pantalla:')
add_table(doc,
    headers=['Regla', 'Descripción'],
    rows=[
        ['**Tiempo estimado obligatorio**',
         'La tarea debe tener un tiempo estimado mayor a 0 minutos. '
         'Si no lo tiene, debes editar la tarea y asignarle una duración antes de planificarla.'],
        ['**Límite de No Negociables**',
         'Cada día admite un máximo de 3 tareas No Negociables. '
         'Si el día ya tiene 3, la acción se bloquea.'],
        ['**Límite de 8 horas por día**',
         'La suma de tiempos estimados de todas las tareas planificadas en un día no puede superar '
         '480 minutos. El aviso indica el tiempo ya planificado, el de la nueva tarea y el total.'],
    ],
    col_widths_cm=[5.0, 11.0],
)

add_heading(doc, 'Tarjetas de tarea en la vista semanal', 2, '6.4')
add_image(doc, 'images/Planned week_es.png', 'Vista semanal con tarjetas de tarea')
add_body(doc,
    'Cada tarea planificada se muestra como una tarjeta en la columna de su día. '
    'Los elementos visuales son:')
add_table(doc,
    headers=['Elemento', 'Significado'],
    rows=[
        ['**Borde izquierdo verde**',   'Tarea En ejecución (In Progress).'],
        ['**Borde izquierdo amarillo**','Tarea Pausada (Paused).'],
        ['**Borde izquierdo azul**',    'Tarea Completada.'],
        ['**Borde izquierdo gris**',    'Tarea Pendiente (Pending).'],
        ['**Punto naranja**',           'La tarea es No Negociable.'],
        ['**Tiempo (esquina derecha)**','Completada: tiempo real invertido (ej. 1h 15m). '
                                        'Pendiente/Pausada: tiempo estimado en gris (ej. 45m).'],
    ],
    col_widths_cm=[5.0, 11.0],
)
add_body(doc,
    'Al pasar el cursor sobre una tarjeta (o mantener pulsado en móvil 500 ms) '
    'aparece un tooltip con: estado, título completo, descripción, prioridad, '
    'badge No Negociable, categoría y desglose de tiempos estimado vs real.')

add_heading(doc, 'Navegar entre semanas', 2, '6.5')
add_body(doc, 'En la parte superior de la vista semanal encontrarás los controles de navegación:')
add_bullet(doc, '← Semana anterior — retrocede 7 días.')
add_bullet(doc, 'Semana actual — vuelve inmediatamente a la semana en curso.')
add_bullet(doc, 'Semana siguiente → — avanza 7 días.')
add_body(doc,
    'Debajo de cada día aparece una línea de estadísticas con el número de tareas, '
    'el tiempo estimado total y la cantidad de No Negociables de ese día.')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 7. MODO ENFOQUE (FOCUS MODE)
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Modo Enfoque (Focus Mode)', 1, '7.')
add_body(doc,
    'El Modo Enfoque es el núcleo de MindFlow. Activa un temporizador vinculado a una tarea '
    'concreta y registra el tiempo real invertido, sincronizando continuamente con el servidor '
    'mediante un sistema de latidos (heartbeat).')

add_heading(doc, 'Smart Pick — selección inteligente', 2, '7.1')
add_image(doc, 'images/Smart pick_es.png', 'Panel Smart Pick')
add_body(doc,
    'Smart Pick analiza tu capacidad disponible del día y te sugiere qué tarea trabajar a '
    'continuación. Solo aparecen tareas para las cuales tienes tiempo suficiente.')
add_numbered_step(doc, 1, 'Haz clic en el botón Smart Pick ⚡ (esquina superior derecha del Dashboard).')
add_numbered_step(doc, 2,
    'Se abre un panel con las tareas candidatas ordenadas según la siguiente prioridad:')

add_table(doc,
    headers=['Grupo', 'Tipo de tarea'],
    rows=[
        ['**1° — Pausadas**',
         'Tareas en las que ya estabas trabajando y quedaron pausadas. '
         'Se muestran con el badge amarillo ⏸ Pausada.'],
        ['**2° — Hoy pendientes**',
         'Tareas planificadas para hoy con estado Pendiente.'],
        ['**3° — En ejecución**',
         'Tareas con estado In Progress (iniciadas en otra sesión).'],
        ['**4° — Inbox**',
         'Tareas sin fecha asignada, si aún tienes capacidad disponible.'],
        ['**5° — Rezagadas**',
         'Tareas de días anteriores aún pendientes.'],
    ],
    col_widths_cm=[4.5, 11.5],
)

add_body(doc,
    'Dentro de cada grupo, las tareas se ordenan por: No Negociable primero, '
    'luego prioridad Alta → Media → Baja, luego por fecha de creación.')
add_body(doc,
    'La barra de capacidad del día muestra los minutos ya planificados, '
    'los disponibles y el porcentaje de uso. El texto aparece en verde si '
    'quedan minutos libres, o en rojo si el día está saturado.')
add_numbered_step(doc, 3, 'Haz clic sobre la tarea que quieras trabajar para iniciar inmediatamente el Modo Enfoque.')
add_note(doc,
    'Si la tarea seleccionada no tiene tiempo estimado, se despliega un formulario que solicita '
    'los minutos necesarios antes de iniciar la sesión. El máximo disponible se calcula '
    'automáticamente según la capacidad restante del día.',
    kind='note')
add_note(doc,
    'Si ya completaste todas las tareas planificadas pero aún tienes tiempo disponible, '
    'Smart Pick propondrá tareas del Inbox. Al seleccionar una, quedará asignada '
    'automáticamente al día de hoy.',
    kind='tip')

add_heading(doc, 'Iniciar una sesión de enfoque', 2, '7.2')
add_image(doc, 'images/Focus mode_es.png', 'Modo Enfoque activo')
add_body(doc, 'Al seleccionar una tarea, se abre la ventana del temporizador con:')
add_bullet(doc, 'El título de la tarea en la cabecera.')
add_bullet(doc, 'El cronómetro iniciándose automáticamente (horas:minutos:segundos).')
add_bullet(doc, 'Un indicador de estado verde "En curso" cuando la sesión está activa.')
add_bullet(doc, 'El título de la pestaña del navegador con el tiempo transcurrido, '
                'por ejemplo: ⏱ 12:34 — MindFlow.')

add_body(doc, 'Botones disponibles durante una sesión activa:')
add_table(doc,
    headers=['Botón', 'Acción'],
    rows=[
        ['**Pausar**',      'Detiene el cronómetro temporalmente.'],
        ['**Detener**',     'Abre el formulario de cierre de sesión.'],
        ['**Completar**',   'Acceso directo para marcar la tarea como finalizada.'],
        ['**×**',           'Cierra el temporizador con confirmación si la sesión está activa.'],
    ],
    col_widths_cm=[4.0, 12.0],
)

add_heading(doc, 'Pausar y reanudar', 2, '7.3')
add_image(doc, 'images/Focus mode paused_es.png', 'Modo Enfoque pausado')
add_bullet(doc, 'Pausar — detiene el cronómetro. El indicador de estado cambia a amarillo "Pausado".')
add_bullet(doc, 'Reanudar — continúa la sesión desde el punto exacto donde se pausó.')
add_body(doc, 'El tiempo mientras la sesión está pausada no se cuenta como tiempo de enfoque productivo.')

add_heading(doc, 'Completar una tarea', 2, '7.4')
add_image(doc, 'images/Task survey_es.png', 'Formulario de cierre de sesión')
add_body(doc, 'Cuando termines el trabajo:')
add_numbered_step(doc, 1, 'Haz clic en Finalizar (botón verde) o en Detener.')
add_numbered_step(doc, 2, 'Se abre el formulario de cierre con los siguientes campos:')
add_bullet(doc,
    'Carga cognitiva — qué tan mentalmente exigente fue la tarea (escala 1–5: '
    'Muy baja / Baja / Media / Alta / Muy alta).',
    level=2)
add_bullet(doc,
    'Satisfacción — qué tan bien te sentiste durante el trabajo (escala 1–5: '
    'Muy baja / Baja / Media / Alta / Muy alta).',
    level=2)
add_bullet(doc,
    'Nota (opcional) — cualquier observación sobre interrupciones o el estado de la sesión.',
    level=2)
add_numbered_step(doc, 3, 'Activa el toggle Marcar como completada si deseas cerrar definitivamente la tarea.')
add_numbered_step(doc, 4, 'Haz clic en Detener para confirmar.')
add_body(doc,
    'La tarea queda marcada como Completada y el tiempo real invertido se registra en tus métricas. '
    'La carga cognitiva y la satisfacción alimentan el mapa de flujo en la página de Insights.')
add_note(doc,
    'Responder la encuesta de carga y satisfacción es clave para que el mapa de flujo '
    'te ofrezca información útil sobre tus patrones de trabajo.',
    kind='tip')

add_heading(doc, 'Cerrar sin completar', 2, '7.5')
add_numbered_step(doc, 1, 'Haz clic en el ícono × (esquina superior derecha del temporizador).')
add_numbered_step(doc, 2,
    'Si la sesión estaba activa (no pausada), aparece un diálogo de confirmación con dos opciones:')
add_bullet(doc,
    'Continuar trabajando — descarta el cierre y retoma la sesión desde el punto actual.',
    level=2)
add_bullet(doc,
    'Pausar y cerrar — guarda todo el tiempo trabajado, cambia el estado a Pausada y cierra el temporizador.',
    level=2)
add_note(doc,
    'El tiempo trabajado siempre se registra, ya sea que la tarea quede pausada o completada. '
    'La tarea pausada estará disponible en Smart Pick la próxima vez, apareciendo en primer lugar.',
    kind='tip')

add_heading(doc, 'Avisos de inactividad', 2, '7.6')
add_body(doc,
    'MindFlow monitoriza la actividad del usuario durante una sesión activa. El sistema considera '
    'que estás inactivo si no hay interacción (ratón, teclado, toque) durante cierto tiempo, '
    'o si la pestaña pierde el foco.')
add_table(doc,
    headers=['Tiempo sin actividad', 'Acción del sistema'],
    rows=[
        ['**10 minutos**',
         'Se envía un aviso naranja: "¿Sigues ahí? Llevas 10 minutos sin actividad." '
         '(solo se envía una vez por período de inactividad).'],
        ['**12 minutos**',
         'La sesión se pausa automáticamente (AUTO_PAUSE). '
         'El temporizador se detiene y el estado cambia a Pausada.'],
    ],
    col_widths_cm=[4.5, 11.5],
)
add_image(doc, 'images/Focus mode Nudge by inactivity_es.png', 'Aviso de inactividad (10 min)')
add_image(doc, 'images/Focus mode paused by inactivity_es.png', 'Sesión pausada automáticamente (12 min)')
add_body(doc,
    'Cualquier interacción con la interfaz restablece el contador de inactividad. '
    'Si el servidor aplica la auto-pausa mientras el navegador estaba en segundo plano, '
    'el frontend detecta el cambio en el siguiente latido y sincroniza el estado.')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 8. GAMIFICACIÓN
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Gamificación', 1, '8.')
add_body(doc,
    'MindFlow incluye un sistema de progresión para motivar la constancia. '
    'Cada acción productiva contribuye a tu experiencia, nivel y racha.')

add_heading(doc, 'XP y niveles', 2, '8.1')
add_body(doc,
    'Cada tarea completada otorga puntos de experiencia (XP). '
    'Al acumular suficiente XP subes de nivel.')
add_table(doc,
    headers=['Nivel', 'Nombre'],
    rows=[
        ['1', 'Principiante'], ['2', 'Aprendiz'],    ['3', 'Constante'],
        ['4', 'Enfocado'],     ['5', 'Concentrado'],  ['6', 'Disciplinado'],
        ['7', 'Persistente'],  ['8', 'Avanzado'],     ['9', 'Experto'],
        ['10', 'Maestro'],
    ],
    col_widths_cm=[3.0, 13.0],
)
add_body(doc,
    'Al subir de nivel aparece un modal de celebración con ícono de trofeo 🏆 animado, '
    'texto "¡Subiste de nivel!", tu nuevo nivel y nombre, y una animación de confetti '
    'en tres oleadas. Al bajar de nivel aparece un modal de aviso en naranja con ícono 📉 '
    'y un mensaje motivacional.')

add_heading(doc, 'Racha diaria', 2, '8.2')
add_body(doc,
    'La racha cuenta los días consecutivos en que has completado al menos una tarea. '
    'Se muestra como badge naranja con ícono 🔥 tanto en la barra de navegación (header) '
    'como en la barra de XP del dashboard.')
add_bullet(doc, 'Si completas al menos una tarea al día, la racha sigue creciendo.')
add_bullet(doc,
    'Si un día no completas ninguna tarea, la racha se rompe y recibes un aviso '
    'en el dashboard al siguiente acceso.')

add_heading(doc, 'Penalizaciones', 2, '8.3')
add_body(doc, 'El sistema aplica penalizaciones de XP en dos situaciones:')
add_table(doc,
    headers=['Situación', 'Penalización'],
    rows=[
        ['**Racha rota**',
         'Se pierden 10 XP si un día transcurre sin completar ninguna tarea. '
         'El aviso aparece en el dashboard al día siguiente.'],
        ['**Tareas No Negociables sin completar**',
         'Al final del día, si alguna tarea marcada como No Negociable no se completó, '
         'se aplica una penalización de XP adicional. Si provoca un descenso de nivel, '
         'aparece el modal de "Bajaste de nivel".'],
    ],
    col_widths_cm=[5.0, 11.0],
)
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 9. INSIGHTS (ANALYTICS)
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Insights (Analytics)', 1, '9.')
add_image(doc, 'images/Insights_es.png', 'Página de Insights')
add_body(doc,
    'La página de Insights muestra métricas sobre tu productividad y calidad de enfoque. '
    'Accede desde el enlace Insights (ícono de gráfica) en el encabezado.')

add_heading(doc, 'Tarjetas de resumen', 2, '9.1')
add_body(doc, 'Cuatro tarjetas con métricas acumuladas de toda tu actividad en MindFlow:')
add_table(doc,
    headers=['Tarjeta', 'Qué mide'],
    rows=[
        ['**Tareas totales**',      'Número total de tareas creadas desde el inicio de tu cuenta.'],
        ['**Completadas**',         'Número de tareas marcadas como completadas.'],
        ['**Tasa de completado**',  'Porcentaje de tareas completadas sobre el total creado.'],
        ['**Tiempo de enfoque**',   'Suma total del tiempo registrado en sesiones de Focus Mode, '
                                    'incluyendo sesiones cerradas sin completar la tarea.'],
    ],
    col_widths_cm=[4.5, 11.5],
)

add_heading(doc, 'Intención vs Realidad', 2, '9.2')
add_body(doc,
    'Dos gráficos de barras de las últimas 4 semanas que comparan tu planificación con tu ejecución:')
add_table(doc,
    headers=['Barra', 'Significado'],
    rows=[
        ['**Azul claro** — Planificadas',   'Tareas que asignaste a esa semana (tu intención).'],
        ['**Azul oscuro** — Completadas',   'Tareas que efectivamente terminaste.'],
        ['**Violeta claro** — Min. planif.','Suma de tiempos estimados de todas las tareas de la semana.'],
        ['**Violeta oscuro** — Min. reales','Suma del tiempo real invertido en sesiones de Focus Mode.'],
    ],
    col_widths_cm=[5.5, 10.5],
)
add_body(doc,
    'Pasa el cursor sobre una barra para ver el detalle exacto en un tooltip. '
    'Haz clic en una barra para abrir un modal con las tareas correspondientes:')
add_bullet(doc, 'Clic en Planificadas → lista todas las tareas de esa semana.')
add_bullet(doc, 'Clic en Completadas → filtra solo las tareas completadas.')
add_bullet(doc, 'Clic en Min. planificados → lista las tareas con tiempo estimado.')
add_bullet(doc, 'Clic en Min. reales → lista las tareas con tiempo de Focus Mode registrado.')

add_heading(doc, 'Calidad de Enfoque — mapa de flujo', 2, '9.3')
add_body(doc,
    'Esta sección mapea tus sesiones de Focus Mode según la carga cognitiva y la satisfacción '
    'que registraste al cerrar cada sesión. El plano se divide en cuatro cuadrantes:')
add_table(doc,
    headers=['Cuadrante', 'Condición', 'Significado'],
    rows=[
        ['**Flujo**',        'Carga alta · Satisfacción alta',  'Zona ideal: trabajo retador y gratificante.'],
        ['**Fácil**',        'Carga baja · Satisfacción alta',  'Tareas simples y placenteras.'],
        ['**Agotado**',      'Carga alta · Satisfacción baja',  'Trabajo difícil con bajo bienestar; revisa la carga.'],
        ['**Desconectado**', 'Carga baja · Satisfacción baja',  'Sin reto ni motivación.'],
    ],
    col_widths_cm=[3.5, 5.0, 7.5],
)
add_body(doc,
    'Cada cuadrante muestra el porcentaje de sesiones, el tiempo de enfoque promedio y los '
    'indicadores de carga y bienestar medios.')
add_note(doc,
    'Haz clic en cualquier cuadrante para abrir un modal con la lista de sesiones en ese cuadrante, '
    'incluyendo el título de la tarea, tiempo de enfoque, carga cognitiva y satisfacción registradas.',
    kind='tip')

add_heading(doc, 'Distribución por categoría', 2, '9.4')
add_body(doc,
    'Gráfico de dona y listado que muestra cuántas tareas completaste en cada categoría y '
    'cuánto tiempo de enfoque dedicaste a cada una. El centro del gráfico muestra el total '
    'de tareas completadas y el tiempo total de enfoque.')
add_body(doc,
    'El listado está ordenado de mayor a menor número de tareas completadas. Para cada categoría: '
    'punto de color, nombre, tiempo de enfoque acumulado, porcentaje y barra proporcional.')
add_note(doc,
    'Haz clic en una porción del gráfico de dona o en cualquier fila del listado para abrir '
    'un modal con las tareas completadas de esa categoría.',
    kind='tip')

add_heading(doc, 'Tareas sin completar', 2, '9.5')
add_body(doc,
    'Sección ubicada al final de la página de Insights que muestra todas tus tareas que '
    'aún no han sido terminadas: En ejecución, Pausadas o Pendientes.')
add_body(doc, 'Filtros de estado disponibles:')
add_table(doc,
    headers=['Chip de filtro', 'Qué muestra'],
    rows=[
        ['**Todas**',       'Todas las tareas incompletas (el número en el chip indica el total).'],
        ['**En curso**',    'Tareas con sesión de Focus Mode activa o iniciada.'],
        ['**Pausadas**',    'Tareas en las que trabajaste y quedaron en pausa '
                            '(aparecen primero en Smart Pick).'],
        ['**Pendientes**',  'Tareas planificadas que aún no han sido iniciadas.'],
    ],
    col_widths_cm=[3.5, 12.5],
)
add_body(doc, 'Información de cada tarea en la lista:')
add_bullet(doc,
    'Punto de prioridad (izquierda): rojo = Alta, amarillo = Media, verde = Baja.')
add_bullet(doc, 'Título y badge NN si es No Negociable.')
add_bullet(doc,
    'Categoría (punto de color + nombre), semana asignada, tiempo estimado y tiempo real invertido.')
add_bullet(doc, 'Badge de estado con color de fondo según el estado (derecha).')
add_note(doc,
    'Revisa esta sección periódicamente para identificar tareas olvidadas o estancadas '
    'y volver a planificarlas o cerrarlas.',
    kind='tip')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 10. PREFERENCIAS
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Preferencias', 1, '10.')

add_heading(doc, 'Modo oscuro', 2, '10.1')
add_body(doc,
    'Haz clic en el ícono de sol ☀️ (modo claro) o luna 🌙 (modo oscuro) '
    'en el extremo derecho del encabezado para alternar entre ambos temas. '
    'La preferencia se guarda automáticamente en tu navegador y se mantiene entre sesiones.')

add_heading(doc, 'Idioma', 2, '10.2')
add_image(doc, 'images/Language selector_es.png', 'Selector de idioma')
add_body(doc, 'MindFlow está disponible en tres idiomas:')
add_table(doc,
    headers=['Bandera', 'Idioma'],
    rows=[
        ['🇪🇸 ES', 'Español'],
        ['🇬🇧 EN', 'English'],
        ['🇫🇷 FR', 'Français'],
    ],
    col_widths_cm=[3.5, 12.5],
)
add_numbered_step(doc, 1,
    'Haz clic en el selector de idioma (bandera + código del idioma actual) en el encabezado.')
add_numbered_step(doc, 2, 'Selecciona el idioma deseado en el menú desplegable.')
add_body(doc,
    'El cambio se aplica inmediatamente a toda la interfaz. '
    'La URL refleja el idioma activo (ej. /es/dashboard, /en/dashboard).')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 11. REFERENCIA RÁPIDA
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Referencia rápida', 1, '11.')

add_heading(doc, 'Atajos y flujos clave', 2)
add_table(doc,
    headers=['Acción', 'Cómo hacerlo'],
    rows=[
        ['Agregar tarea rápida',        'Campo Captura rápida → Enter'],
        ['Editar tarea',                'Clic sobre la tarea en Inbox o vista semanal'],
        ['Planificar tarea',            'Arrastra del Inbox al día deseado, o usa el botón 📅'],
        ['Iniciar enfoque',             'Botón Smart Pick ⚡ → seleccionar tarea'],
        ['Retomar tarea pausada',       'Smart Pick ⚡ → aparece primera en la lista (badge ⏸)'],
        ['Pausar sesión',               'Botón Pausar en el temporizador'],
        ['Completar tarea',             'Botón Finalizar → rellenar métricas → Detener'],
        ['Cerrar sin completar',        'Botón × → Pausar y cerrar'],
        ['Ver tareas incompletas',      'Enlace Insights → sección Tareas sin completar'],
        ['Ver detalle de gráfica',      'Clic en barra, porción de dona o cuadrante en Insights'],
        ['Retomar tarea rezagada',      'Panel Tareas rezagadas → botón Retomar'],
        ['Cambiar idioma',              'Selector de bandera en el encabezado'],
        ['Modo oscuro / claro',         'Ícono ☀️ / 🌙 en el encabezado'],
        ['Cerrar sesión',               'Botón Salir en el encabezado'],
    ],
    col_widths_cm=[5.5, 10.5],
)

add_heading(doc, 'Límites del sistema', 2)
add_table(doc,
    headers=['Parámetro', 'Valor'],
    rows=[
        ['Máximo de tareas No Negociables por día',         '3'],
        ['Límite de tiempo planificado por día',            '8 horas (480 min)'],
        ['Tiempo máximo por tarea',                         '8 horas (480 min)'],
        ['Tiempo sin actividad antes del aviso',            '10 minutos'],
        ['Tiempo sin actividad antes de auto-pausa',        '12 minutos'],
        ['Frecuencia del heartbeat de sincronización',      'Cada 30 segundos'],
        ['Sesiones en el mapa de flujo',                    'Últimas 4 semanas'],
        ['Semanas en Intención vs Realidad',                'Últimas 4 semanas'],
        ['Niveles disponibles',                             '10'],
        ['Categorías del sistema',                          '8 (no personalizables en v1.2)'],
    ],
    col_widths_cm=[9.0, 7.0],
)

add_heading(doc, 'Preguntas frecuentes', 2)
faqs = [
    ('¿El tiempo cuenta si cierro la sesión sin completar la tarea?',
     'Sí. Al usar el botón Pausar y cerrar, el tiempo trabajado se registra aunque la tarea quede '
     'pausada. También se preserva si el navegador se cierra: el servidor pausa la sesión por '
     'inactividad y conserva el tiempo acumulado.'),
    ('¿Qué pasa si se va el internet durante una sesión de enfoque?',
     'El temporizador local sigue contando. El sistema de heartbeat reintenta la sincronización al '
     'recuperar la conexión. Si la desconexión dura más de 12 minutos, el servidor habrá pausado '
     'la sesión; al reconectar, el frontend detecta el estado real y lo refleja en pantalla.'),
    ('¿Puedo planificar tareas para fechas pasadas?',
     'Sí, puedes navegar a semanas anteriores. El arrastre de tareas solo está disponible para la '
     'semana actual. Las métricas de Insights utilizan los datos del Focus Mode '
     'independientemente de la semana planificada.'),
    ('¿Qué ocurre si supero el límite de 8h al editar una tarea ya planificada?',
     'El panel de edición valida el límite en tiempo real y muestra un mensaje de error en rojo '
     'indicando el tiempo ya comprometido en ese día y el total que resultaría. '
     'No podrás guardar hasta corregir el tiempo estimado.'),
    ('¿Las categorías se pueden personalizar?',
     'En esta versión, las 8 categorías son del sistema y no se pueden modificar ni agregar nuevas.'),
    ('¿Por qué mi tarea no aparece en Smart Pick?',
     'Smart Pick solo muestra tareas para las que tienes capacidad disponible hoy. Si tu día ya '
     'está comprometido con 480 minutos planificados, no aparecerán más sugerencias. '
     'Libera tiempo reduciendo tareas del día para que Smart Pick vuelva a sugerir candidatas.'),
    ('¿Qué significa el mapa de flujo y por qué no veo datos?',
     'El mapa de flujo requiere que hayas cerrado sesiones de Focus Mode registrando la carga '
     'cognitiva y la satisfacción. Si siempre omites ese formulario, el gráfico no tendrá datos. '
     'Rellena los dos sliders la próxima vez que cierres una sesión.'),
    ('¿Puedo usar MindFlow desde el teléfono?',
     'Sí. La interfaz es completamente adaptable (responsive). En pantallas pequeñas el encabezado '
     'se organiza en dos filas para mantener todos los controles accesibles.'),
]
for q, a in faqs:
    add_faq(doc, q, a)

add_separator(doc)

# ── Pie de página ─────────────────────────────────────────────────────────────
footer_para = doc.add_paragraph()
footer_para.alignment = WD_ALIGN_PARAGRAPH.CENTER
set_para_spacing(footer_para, before_pt=12, after_pt=0)
footer_run = footer_para.add_run('Manual de Usuario — MindFlow v1.2  ·  Abril 2026')
set_run_font(footer_run, 9, italic=True, color=GRAY_400)

# ── Guardar ───────────────────────────────────────────────────────────────────
output_path = 'Manual de Usuario - MindFlow v1.0.docx'
doc.save(output_path)
print(f'✅  Documento generado: {output_path}')
