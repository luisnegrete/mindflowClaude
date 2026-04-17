"""
MindFlow Pitch Deck — python-pptx generator
Genera un .pptx editable compatible con PowerPoint y LibreOffice Impress.
"""

from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.enum.text import PP_ALIGN
from pptx.dml.color import RGBColor
from pptx.util import Inches, Pt
from pptx.enum.dml import MSO_THEME_COLOR
import copy

# ─── Constantes de color ────────────────────────────────────────────────────
C_DARK      = RGBColor(0x11, 0x18, 0x27)   # #111827
C_PRIMARY   = RGBColor(0x25, 0x63, 0xEB)   # #2563eb
C_ACCENT    = RGBColor(0x7C, 0x3A, 0xED)   # #7c3aed
C_WHITE     = RGBColor(0xFF, 0xFF, 0xFF)
C_LIGHT     = RGBColor(0xF9, 0xFA, 0xFB)   # #f9fafb
C_MID       = RGBColor(0x37, 0x41, 0x51)   # #374151
C_MUTED     = RGBColor(0x6B, 0x72, 0x80)   # #6b7280
C_SUCCESS   = RGBColor(0x05, 0x96, 0x69)   # #059669
C_WARNING   = RGBColor(0xD9, 0x77, 0x06)   # #d97706
C_GRAD_L    = RGBColor(0x1E, 0x3A, 0x8A)   # azul oscuro (cover)
C_GRAD_R    = RGBColor(0x7C, 0x3A, 0xED)   # morado (cover/accent)

# Slide size: 16:9 widescreen
SLIDE_W = Inches(13.33)
SLIDE_H = Inches(7.5)


def new_prs():
    prs = Presentation()
    prs.slide_width  = SLIDE_W
    prs.slide_height = SLIDE_H
    return prs


def blank_layout(prs):
    return prs.slide_layouts[6]  # completamente en blanco


# ─── Helpers de forma ───────────────────────────────────────────────────────

def add_rect(slide, x, y, w, h, fill_rgb=None, fill_alpha=None):
    shape = slide.shapes.add_shape(
        1,  # MSO_SHAPE_TYPE.RECTANGLE
        Inches(x), Inches(y), Inches(w), Inches(h)
    )
    shape.line.fill.background()  # sin borde
    if fill_rgb:
        shape.fill.solid()
        shape.fill.fore_color.rgb = fill_rgb
    else:
        shape.fill.background()
    return shape


def add_textbox(slide, text, x, y, w, h,
                font_size=18, bold=False, color=None, align=PP_ALIGN.LEFT,
                italic=False, wrap=True):
    txBox = slide.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    tf = txBox.text_frame
    tf.word_wrap = wrap
    p = tf.paragraphs[0]
    p.alignment = align
    run = p.add_run()
    run.text = text
    run.font.size  = Pt(font_size)
    run.font.bold  = bold
    run.font.italic = italic
    if color:
        run.font.color.rgb = color
    return txBox


def add_multiline_textbox(slide, lines, x, y, w, h,
                          font_size=16, color=None, line_spacing=None):
    """lines = list of (text, bold, color_override)"""
    txBox = slide.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    tf = txBox.text_frame
    tf.word_wrap = True
    first = True
    for (text, bold, col) in lines:
        if first:
            p = tf.paragraphs[0]
            first = False
        else:
            p = tf.add_paragraph()
        p.alignment = PP_ALIGN.LEFT
        run = p.add_run()
        run.text = text
        run.font.size = Pt(font_size)
        run.font.bold = bold
        run.font.color.rgb = col if col else (color if color else C_MID)
    return txBox


def fill_slide_bg(slide, color):
    bg = slide.background
    fill = bg.fill
    fill.solid()
    fill.fore_color.rgb = color


def fill_slide_gradient(slide, color_left, color_right):
    """Simula gradiente izquierda→derecha con dos rectángulos solapados."""
    fill_slide_bg(slide, color_left)
    # Rect de derecha con opacidad usando el color derecho
    r = add_rect(slide, 0, 0, SLIDE_W.inches, SLIDE_H.inches, fill_rgb=color_right)
    # No podemos hacer degradado real fácilmente en pptx, usamos el bg como color izquierdo
    # y un rect superpuesto semi-transparente a la derecha:
    # Mejor solución: usamos el color_left como bg y un rect de color_right con
    # la mitad de ancho, y aplicamos el gradiente nativo de pptx
    r.fill.gradient()
    r.fill.gradient_angle = 0  # izquierda a derecha
    stops = r.fill.gradient_stops
    stops[0].position = 0.0
    stops[0].color.rgb = color_left
    stops[1].position = 1.0
    stops[1].color.rgb = color_right
    r.line.fill.background()


def card_box(slide, x, y, w, h, fill=None, border_color=None, text_lines=None,
             font_size=14, text_color=None):
    """Caja con fondo claro y borde izquierdo de color."""
    bg_color = fill if fill else C_LIGHT
    rect = add_rect(slide, x, y, w, h, fill_rgb=bg_color)
    rect.line.fill.background()

    if border_color:
        bar = add_rect(slide, x, y, 0.06, h, fill_rgb=border_color)

    if text_lines:
        add_multiline_textbox(slide, text_lines, x + 0.15, y + 0.12,
                              w - 0.25, h - 0.2, font_size=font_size,
                              color=text_color if text_color else C_MID)


def slide_title(slide, title, subtitle=None, title_color=None, sub_color=None,
                y=0.35):
    tc = title_color if title_color else C_PRIMARY
    add_textbox(slide, title, 0.6, y, 12, 0.7,
                font_size=32, bold=True, color=tc)
    if subtitle:
        sc = sub_color if sub_color else C_MUTED
        add_textbox(slide, subtitle, 0.6, y + 0.65, 12, 0.5,
                    font_size=14, italic=True, color=sc)


def add_slide_number(slide, n, total, light=False):
    color = RGBColor(0xCC, 0xCC, 0xCC) if light else C_MUTED
    add_textbox(slide, f"{n} / {total}", 12.5, 7.1, 0.7, 0.3,
                font_size=10, color=color, align=PP_ALIGN.RIGHT)


# ─── Slides individuales ────────────────────────────────────────────────────

def slide_cover(prs, n, total):
    sld = prs.slides.add_slide(blank_layout(prs))
    fill_slide_gradient(sld, C_GRAD_L, C_GRAD_R)

    # Badge
    badge = add_rect(sld, 0.6, 0.55, 2.2, 0.35,
                     fill_rgb=RGBColor(0x2B, 0x4A, 0xAA))
    add_textbox(sld, "PRODUCTO · ABRIL 2026",
                0.68, 0.57, 2.1, 0.3,
                font_size=9, bold=True, color=C_WHITE, align=PP_ALIGN.CENTER)

    # Título principal
    add_textbox(sld, "MindFlow",
                0.6, 1.1, 10, 1.4,
                font_size=72, bold=True, color=C_WHITE)

    # Subtítulo
    add_textbox(sld,
                "El cerebro externo que los equipos de alto rendimiento necesitan.",
                0.6, 2.5, 10, 0.7,
                font_size=22, color=RGBColor(0xCC, 0xD8, 0xFF))

    # Pipeline
    add_textbox(sld, "Captura  ·  Planifica  ·  Enfócate  ·  Aprende  ·  Crece",
                0.6, 3.3, 10, 0.5,
                font_size=16, italic=True, color=RGBColor(0xA0, 0xB8, 0xFF))

    add_slide_number(sld, n, total, light=True)


def slide_problema(prs, n, total):
    sld = prs.slides.add_slide(blank_layout(prs))

    slide_title(sld, "El problema real")
    add_textbox(sld, '"Tengo muchas tareas pero no sé por cuál empezar."',
                0.6, 1.1, 12, 0.45,
                font_size=14, italic=True, color=C_ACCENT)

    # Columna izquierda
    add_textbox(sld, "La mente dispersa moderna", 0.6, 1.7, 5.8, 0.4,
                font_size=16, bold=True, color=C_DARK)
    items_l = [
        "  •  El trabajador promedio cambia de tarea cada 3 minutos",
        "  •  43% del tiempo se pierde en reorientar el foco",
        "  •  Las listas de tareas generan ansiedad, no claridad",
        "  •  Las herramientas actuales premian la cantidad, no la intención",
    ]
    add_textbox(sld, "\n".join(items_l), 0.6, 2.15, 5.8, 2.2,
                font_size=13, color=C_MID)

    # Columna derecha — cards
    add_textbox(sld, "Lo que falta en el mercado", 7.0, 1.7, 5.8, 0.4,
                font_size=16, bold=True, color=C_DARK)

    cards = [
        ("💭  Captura instantánea sin fricción", C_PRIMARY),
        ("🎯  Enfoque en lo que realmente importa hoy", C_ACCENT),
        ("📊  Datos de bienestar, no solo de productividad", C_SUCCESS),
    ]
    for i, (txt, bc) in enumerate(cards):
        card_box(sld, 7.0, 2.15 + i * 1.15, 5.7, 1.0,
                 border_color=bc,
                 text_lines=[(txt, False, C_MID)],
                 font_size=13)

    add_slide_number(sld, n, total)


def slide_solucion(prs, n, total):
    sld = prs.slides.add_slide(blank_layout(prs))
    slide_title(sld, "La solución: MindFlow")

    # Pipeline de pills
    pills = ["Captura", "Planifica", "Enfócate", "Aprende", "Crece"]
    colors = [C_PRIMARY, C_PRIMARY, C_PRIMARY, C_ACCENT, C_SUCCESS]
    x0 = 1.0
    for i, (p, c) in enumerate(zip(pills, colors)):
        rect = add_rect(sld, x0 + i * 2.35, 1.15, 1.9, 0.4,
                        fill_rgb=RGBColor(0xDB, 0xEA, 0xFE) if c == C_PRIMARY
                        else (RGBColor(0xED, 0xE9, 0xFE) if c == C_ACCENT
                              else RGBColor(0xD1, 0xFA, 0xE5)))
        add_textbox(sld, p, x0 + i * 2.35 + 0.1, 1.18, 1.7, 0.35,
                    font_size=14, bold=True, color=c, align=PP_ALIGN.CENTER)
        if i < 4:
            add_textbox(sld, "→", x0 + 1.95 + i * 2.35, 1.22, 0.35, 0.3,
                        font_size=14, color=C_MUTED, align=PP_ALIGN.CENTER)

    add_textbox(sld,
        "MindFlow es un sistema de soporte cognitivo que transforma la gestión "
        "de tareas en un ciclo de mejora continua. No es otra lista — es un proceso.",
        0.6, 1.75, 12.0, 0.75, font_size=14, color=C_MID)

    cards = [
        ("🏃 Sin fricción",
         "Captura una idea en menos de 2 segundos. Sin categorías obligatorias, sin formularios.",
         C_PRIMARY),
        ("🧭 Con intención",
         "Planifica tu semana alrededor de lo que no es negociable. El sistema te protege del exceso.",
         C_ACCENT),
        ("📈 Con aprendizaje",
         "Descubre si tus tareas más pesadas coinciden con tus peores momentos del día.",
         C_SUCCESS),
    ]
    for i, (title, body, bc) in enumerate(cards):
        bx = 0.5 + i * 4.3
        card_box(sld, bx, 2.6, 4.1, 2.0, border_color=bc,
                 text_lines=[(title, True, C_DARK), ("", False, C_MID), (body, False, C_MID)],
                 font_size=13)

    add_slide_number(sld, n, total)


def slide_quickin(prs, n, total):
    sld = prs.slides.add_slide(blank_layout(prs))
    slide_title(sld, "⚡ Captura Rápida — Quick-In")
    add_textbox(sld, '"Tuve una idea en la reunión. Estaba en mi inbox en 2 segundos."',
                0.6, 1.1, 12, 0.45, font_size=14, italic=True, color=C_ACCENT)

    # Izquierda
    add_textbox(sld, "El problema que resuelve", 0.6, 1.7, 5.8, 0.38,
                font_size=15, bold=True, color=C_DARK)
    add_textbox(sld,
        "La fricción de capturar interrumpe el flujo.\n"
        "Si anotar algo toma más de 5 segundos, se pierde o distrae.",
        0.6, 2.1, 5.8, 0.8, font_size=13, color=C_MID)

    add_textbox(sld, "Cómo funciona", 0.6, 3.05, 5.8, 0.38,
                font_size=15, bold=True, color=C_DARK)
    steps = [
        "1.  Un campo de texto siempre visible en el dashboard",
        "2.  Enter → la tarea aparece en el Inbox al instante (Optimistic UI)",
        "3.  Sin campos obligatorios — solo el título",
        "4.  El enriquecimiento (categoría, prioridad, tiempo) es posterior",
    ]
    add_textbox(sld, "\n".join(steps), 0.6, 3.5, 5.8, 2.1, font_size=13, color=C_MID)

    # Derecha
    card_box(sld, 7.0, 1.7, 5.7, 1.5, border_color=C_ACCENT,
             text_lines=[
                 ("Estado en el sistema", True, C_DARK),
                 ("", False, C_MID),
                 ("RAW  →  enriquecimiento posterior", False, C_MUTED),
                 ("        ↓", False, C_MUTED),
                 ("     PENDING  →  planificación", False, C_MUTED),
             ], font_size=13)

    card_box(sld, 7.0, 3.35, 5.7, 2.2, border_color=C_PRIMARY,
             text_lines=[
                 ("✅  Respuesta del servidor en < 150 ms", False, C_MID),
                 ("✅  Rollback automático si falla la red", False, C_MID),
                 ("✅  Disponible en móvil y desktop", False, C_MID),
             ], font_size=13)

    add_slide_number(sld, n, total)


def slide_planificacion(prs, n, total):
    sld = prs.slides.add_slide(blank_layout(prs))
    slide_title(sld, "📅 Planificación Semanal Intencional")
    add_textbox(sld,
        '"Arrastro mis tareas al día que corresponde. El sistema me avisa si me paso de 8 horas."',
        0.6, 1.1, 12, 0.45, font_size=13, italic=True, color=C_ACCENT)

    # Izq
    add_textbox(sld, "Contenedor Semanal", 0.6, 1.7, 5.8, 0.38,
                font_size=15, bold=True, color=C_DARK)
    add_textbox(sld,
        "  •  Vista de 7 días con drag & drop\n"
        "  •  Límite de 8h por día (respeta la capacidad real)\n"
        "  •  Días pasados bloqueados",
        0.6, 2.1, 5.8, 1.0, font_size=13, color=C_MID)

    add_textbox(sld, "Los 3 No Negociables (NN)", 0.6, 3.25, 5.8, 0.38,
                font_size=15, bold=True, color=C_DARK)
    add_textbox(sld,
        "  •  Máximo 3 compromisos críticos por día\n"
        "  •  Resaltados con indicador naranja\n"
        "  •  El sistema bloquea el cuarto NN automáticamente",
        0.6, 3.68, 5.8, 1.1, font_size=13, color=C_MID)

    # Der
    card_box(sld, 7.0, 1.7, 5.7, 2.0, border_color=C_PRIMARY,
             text_lines=[
                 ("¿Por qué 3?", True, C_DARK),
                 ("", False, C_MID),
                 ("El método de los '3 triunfos diarios' viene de la psicología", False, C_MID),
                 ("cognitiva: el cerebro puede sostener atención profunda en 3", False, C_MID),
                 ("prioridades antes de entrar en sobrecarga.", False, C_MID),
             ], font_size=13)

    add_textbox(sld, "Tareas rezagadas", 7.0, 3.9, 5.7, 0.38,
                font_size=15, bold=True, color=C_DARK)
    add_textbox(sld,
        "Las tareas no completadas de semanas anteriores aparecen "
        "destacadas en ámbar. Un clic las retoma sin perder el historial.",
        7.0, 4.3, 5.7, 0.9, font_size=13, color=C_MID)

    add_slide_number(sld, n, total)


def slide_smartpick(prs, n, total):
    sld = prs.slides.add_slide(blank_layout(prs))
    slide_title(sld, "🤖 Smart Pick — ¿Qué hago ahora?")
    add_textbox(sld,
        '"Cuando no sé por dónde empezar, presiono el botón y el sistema me sugiere la tarea correcta."',
        0.6, 1.1, 12, 0.45, font_size=13, italic=True, color=C_ACCENT)

    add_textbox(sld, "El algoritmo considera:", 0.6, 1.7, 5.8, 0.38,
                font_size=15, bold=True, color=C_DARK)
    steps = [
        "1. 🔥  Tareas con targetDate = hoy  →  primero",
        "2. ▶️   Tareas IN_PROGRESS o PAUSED  →  siempre visibles",
        "       (retomar es más eficiente que empezar de cero)",
        "3. 📋  Tareas PENDING dentro de la capacidad del día",
        "4. ⭐  No Negociables y prioridad Alta  →  al frente",
    ]
    add_textbox(sld, "\n".join(steps), 0.6, 2.15, 5.8, 2.5, font_size=13, color=C_MID)

    card_box(sld, 7.0, 1.7, 5.7, 1.7, border_color=C_PRIMARY,
             text_lines=[
                 ("Barra de capacidad diaria", True, C_DARK),
                 ("", False, C_MID),
                 ("Disponible: 3h 20m / 8h", False, C_MUTED),
                 ("████████████░░░░░░░░░  42%", False, C_PRIMARY),
                 ("La decisión es visible antes de aceptar.", False, C_MID),
             ], font_size=13)

    card_box(sld, 7.0, 3.55, 5.7, 1.2, border_color=C_ACCENT,
             text_lines=[
                 ("💡  Seleccionar una tarea abre el Focus Timer directamente.", False, C_MID),
                 ("    El cambio de tarea abandona la sesión anterior", False, C_MID),
                 ("    sin pérdida de datos.", False, C_MID),
             ], font_size=13)

    add_slide_number(sld, n, total)


def slide_focus(prs, n, total):
    sld = prs.slides.add_slide(blank_layout(prs))
    slide_title(sld, "⏱️ Focus Timer — Modo Enfoque")
    add_textbox(sld,
        '"Al activar el timer, la pantalla se limpia. Solo existe la tarea y el tiempo."',
        0.6, 1.1, 12, 0.45, font_size=13, italic=True, color=C_ACCENT)

    add_textbox(sld, "Diseñado para el trabajo profundo", 0.6, 1.7, 5.8, 0.38,
                font_size=15, bold=True, color=C_DARK)
    feats = [
        "  •  Cronómetro preciso con Web Worker — no se degrada en background",
        "  •  Detección de inactividad a los 10 min → nudge inteligente",
        "  •  Si no responde en 12 min: auto-pause con persistencia en BD",
        "  •  Al cerrar la pestaña: pausa automática vía fetch keepalive",
    ]
    add_textbox(sld, "\n".join(feats), 0.6, 2.15, 5.8, 2.1, font_size=13, color=C_MID)

    add_textbox(sld, "Al finalizar", 7.0, 1.7, 5.7, 0.38,
                font_size=15, bold=True, color=C_DARK)
    card_box(sld, 7.0, 2.15, 5.7, 2.0, border_color=C_PRIMARY,
             text_lines=[
                 ("El usuario registra:", True, C_DARK),
                 ("", False, C_MID),
                 ("  😓  Carga Cognitiva (1–5)", False, C_MID),
                 ("  😊  Nivel de Felicidad (1–5)", False, C_MID),
                 ("  📝  Nota de interrupción (opcional)", False, C_MID),
                 ("", False, C_MID),
                 ("Estos datos alimentan el Analytics.", False, C_MUTED),
             ], font_size=13)

    card_box(sld, 7.0, 4.3, 5.7, 1.2, border_color=C_ACCENT,
             text_lines=[
                 ("El tiempo acumulado nunca se pierde — si la sesión se", False, C_MID),
                 ("interrumpe, el próximo start retoma desde donde quedó.", False, C_MID),
             ], font_size=13)

    add_slide_number(sld, n, total)


def slide_analytics(prs, n, total):
    sld = prs.slides.add_slide(blank_layout(prs))
    slide_title(sld, "📊 Analytics — El espejo de datos")
    add_textbox(sld,
        '"No solo cuánto trabajé — cómo me sentí haciéndolo."',
        0.6, 1.1, 12, 0.45, font_size=13, italic=True, color=C_ACCENT)

    add_textbox(sld, "Dashboard de 5 métricas", 0.6, 1.7, 5.8, 0.38,
                font_size=15, bold=True, color=C_DARK)
    metrics = [
        ("📈  Resumen de productividad", "Tareas, tasa de completado, focus total, nivel", C_PRIMARY),
        ("🗓️  Intención vs Realidad",    "Lo planeado vs lo completado cada semana",    C_ACCENT),
        ("💡  Flow Index",               "Promedio ponderado: tiempo × felicidad",       C_SUCCESS),
    ]
    for i, (ttl, desc, bc) in enumerate(metrics):
        card_box(sld, 0.6, 2.1 + i * 1.3, 5.8, 1.2, border_color=bc,
                 text_lines=[(ttl, True, C_DARK), (desc, False, C_MUTED)],
                 font_size=13)

    add_textbox(sld, "Cuadrante de Flow", 7.0, 1.7, 5.7, 0.38,
                font_size=15, bold=True, color=C_DARK)
    quadrant = (
        "Felicidad ▲\n"
        "   5  │  Fácil       │  Gratificante\n"
        "      │              │\n"
        "   3  │──────────────┼──────────────\n"
        "      │              │\n"
        "   1  │  Vacío       │  Drenante\n"
        "      └──────────────┴──────────► Carga\n"
        "                    3             5"
    )
    card_box(sld, 7.0, 2.1, 5.7, 2.8, border_color=C_PRIMARY,
             text_lines=[(quadrant, False, C_MID)], font_size=11)

    add_textbox(sld, "Desglose por categoría",
                7.0, 5.05, 5.7, 0.35, font_size=13, bold=True, color=C_DARK)
    add_textbox(sld,
        "Donut chart con tiempo de foco y % de completado por área de trabajo.",
        7.0, 5.45, 5.7, 0.5, font_size=12, color=C_MID)

    add_slide_number(sld, n, total)


def slide_gamificacion(prs, n, total):
    sld = prs.slides.add_slide(blank_layout(prs))
    slide_title(sld, "🎮 Gamificación — Progresión con consecuencias")
    add_textbox(sld,
        '"Subir de nivel se siente bien. Perder la racha duele. Ambas cosas funcionan."',
        0.6, 1.1, 12, 0.45, font_size=13, italic=True, color=C_ACCENT)

    add_textbox(sld, "Sistema de XP y niveles", 0.6, 1.7, 5.8, 0.38,
                font_size=15, bold=True, color=C_DARK)

    # Tabla de niveles
    headers = ["Nivel", "Nombre", "XP necesario"]
    rows = [
        ["1", "Aprendiz",   "100"],
        ["3", "Pensador",   "520"],
        ["5", "Estratega",  "1,118"],
        ["8", "Visionario", "2,263"],
        ["10", "Maestro",   "3,162"],
    ]
    col_x = [0.6, 1.5, 3.0]
    col_w = [0.8, 1.4, 1.5]
    # Header
    for j, (hdr, cx, cw) in enumerate(zip(headers, col_x, col_w)):
        add_textbox(sld, hdr, cx, 2.15, cw, 0.3,
                    font_size=11, bold=True, color=C_PRIMARY)
    add_rect(sld, 0.6, 2.43, 4.2, 0.03, fill_rgb=C_PRIMARY)
    for i, row in enumerate(rows):
        for j, (val, cx, cw) in enumerate(zip(row, col_x, col_w)):
            add_textbox(sld, val, cx, 2.5 + i * 0.45, cw, 0.4,
                        font_size=12, color=C_MID)

    add_textbox(sld, "Fórmula: 100 × nivel^1.5",
                0.6, 4.75, 4.2, 0.3, font_size=11, italic=True, color=C_MUTED)

    # Derecha — penalizaciones
    add_textbox(sld, "Mecánicas de penalización", 7.0, 1.7, 5.7, 0.38,
                font_size=15, bold=True, color=C_DARK)
    penalties = [
        ("💔  Racha rota  →  −10 XP", "Si no completaste nada ayer", C_WARNING),
        ("❌  NN incompleto  →  −20 XP por tarea", "Evaluado a las 23:55 cada día", C_PRIMARY),
        ("📉  Bajada de nivel", "Si el XP cae por debajo del umbral — con modal motivacional", C_ACCENT),
    ]
    for i, (ttl, desc, bc) in enumerate(penalties):
        card_box(sld, 7.0, 2.1 + i * 1.5, 5.7, 1.35, border_color=bc,
                 text_lines=[(ttl, True, C_DARK), ("", False, C_MID), (desc, False, C_MUTED)],
                 font_size=13)

    add_slide_number(sld, n, total)


def slide_stack(prs, n, total):
    sld = prs.slides.add_slide(blank_layout(prs))
    fill_slide_bg(sld, C_DARK)

    slide_title(sld, "🏗️ Stack Tecnológico",
                subtitle="Construido para durar. Cada decisión tiene un porqué.",
                title_color=C_WHITE, sub_color=RGBColor(0x9C, 0xA3, 0xAF), y=0.3)

    # Backend
    add_textbox(sld, "Backend", 0.6, 1.35, 5.8, 0.35,
                font_size=15, bold=True, color=C_WHITE)
    be_pills = ["Java 17", "Spring Boot 3", "PostgreSQL", "Redis",
                "WebSocket STOMP", "Flyway", "JWT + Refresh Token"]
    add_textbox(sld, "  ".join(be_pills), 0.6, 1.75, 5.8, 0.45,
                font_size=12, color=RGBColor(0x93, 0xC5, 0xFD))  # azul claro

    add_textbox(sld, "Arquitectura", 0.6, 2.35, 5.8, 0.35,
                font_size=14, bold=True, color=RGBColor(0xD1, 0xD5, 0xDB))
    be_arch = [
        "  •  Spring Events desacoplados para Gamificación",
        "  •  Redis para estado efímero del Focus Timer",
        "  •  @Transactional(REQUIRES_NEW) para penalizaciones",
        "  •  Scheduled jobs para racha y penalizaciones NN",
    ]
    add_textbox(sld, "\n".join(be_arch), 0.6, 2.75, 5.8, 2.0,
                font_size=13, color=RGBColor(0x9C, 0xA3, 0xAF))

    # Frontend
    add_textbox(sld, "Frontend", 7.0, 1.35, 5.7, 0.35,
                font_size=15, bold=True, color=C_WHITE)
    fe_pills = ["Next.js 14 App Router", "TypeScript", "TanStack Query",
                "Tailwind CSS", "Framer Motion", "Recharts", "dnd-kit"]
    add_textbox(sld, "  ".join(fe_pills), 7.0, 1.75, 5.7, 0.6,
                font_size=12, color=RGBColor(0xC4, 0xB5, 0xFD))  # morado claro

    add_textbox(sld, "Decisiones clave", 7.0, 2.5, 5.7, 0.35,
                font_size=14, bold=True, color=RGBColor(0xD1, 0xD5, 0xDB))
    fe_arch = [
        "  •  Optimistic UI en todas las mutaciones",
        "  •  Web Worker para cronómetro preciso en background",
        "  •  Zustand + persist para estado de auth",
        "  •  staleTime: Infinity en datos de sistema",
    ]
    add_textbox(sld, "\n".join(fe_arch), 7.0, 2.9, 5.7, 2.0,
                font_size=13, color=RGBColor(0x9C, 0xA3, 0xAF))

    add_slide_number(sld, n, total, light=True)


def slide_calidad(prs, n, total):
    sld = prs.slides.add_slide(blank_layout(prs))
    fill_slide_bg(sld, C_DARK)

    slide_title(sld, "🔒 Calidad y Confiabilidad",
                title_color=C_WHITE, y=0.3)

    # Tres métricas grandes
    metrics = [
        ("91",  "Casos de prueba\nAPI (Backend)"),
        ("128", "Casos de prueba\nFrontend"),
        ("15",  "Sprints\ncompletados"),
    ]
    for i, (val, lbl) in enumerate(metrics):
        bx = 1.0 + i * 4.0
        add_textbox(sld, val, bx, 1.2, 3.5, 1.0,
                    font_size=64, bold=True, color=C_PRIMARY, align=PP_ALIGN.CENTER)
        add_textbox(sld, lbl, bx, 2.2, 3.5, 0.7,
                    font_size=13, color=RGBColor(0x9C, 0xA3, 0xAF), align=PP_ALIGN.CENTER)

    add_rect(sld, 0.6, 3.1, 12.1, 0.03, fill_rgb=RGBColor(0x37, 0x41, 0x51))

    # Dos columnas inferiores
    add_textbox(sld, "Garantías técnicas", 0.6, 3.3, 5.8, 0.35,
                font_size=14, bold=True, color=RGBColor(0xD1, 0xD5, 0xDB))
    guarantees = [
        "  •  Diferimiento atómico — no hay DEFERRED sin clon",
        "  •  XP nunca negativo (Math.max(0, xp − loss))",
        "  •  Nivel mínimo garantizado: nivel 1",
        "  •  Sesión de Focus nunca pierde tiempo acumulado",
        "  •  Rollback automático en toda la UI",
    ]
    add_textbox(sld, "\n".join(guarantees), 0.6, 3.7, 5.8, 2.4,
                font_size=13, color=RGBColor(0x9C, 0xA3, 0xAF))

    add_textbox(sld, "Cobertura de documentación", 7.0, 3.3, 5.7, 0.35,
                font_size=14, bold=True, color=RGBColor(0xD1, 0xD5, 0xDB))
    docs = [
        "  •  PRD v1.5  ·  Roadmap v1.3",
        "  •  Doc. Técnica Backend v1.6  ·  Frontend v1.3",
        "  •  Plan de pruebas BE + FE",
        "  •  Matrices de trazabilidad RF → TC",
        "  •  Colecciones Bruno para cada endpoint",
    ]
    add_textbox(sld, "\n".join(docs), 7.0, 3.7, 5.7, 2.4,
                font_size=13, color=RGBColor(0x9C, 0xA3, 0xAF))

    add_slide_number(sld, n, total, light=True)


def slide_roadmap(prs, n, total):
    sld = prs.slides.add_slide(blank_layout(prs))
    slide_title(sld, "🗺️ Estado actual y roadmap")

    add_textbox(sld, "Completado (S1–S15)", 0.6, 1.1, 12, 0.35,
                font_size=15, bold=True, color=C_DARK)
    completado = [
        "✅  Auth + Inbox",
        "✅  Planificación Semanal",
        "✅  Focus Timer",
        "✅  Smart Pick",
        "✅  Tareas Rezagadas",
        "✅  Analytics Dashboard",
        "✅  Gamificación + Penalizaciones",
    ]
    add_textbox(sld, "     ".join(completado), 0.6, 1.5, 12, 0.5,
                font_size=13, color=C_SUCCESS)

    add_textbox(sld, "Próximos sprints", 0.6, 2.2, 12, 0.35,
                font_size=15, bold=True, color=C_DARK)

    # Tabla de roadmap
    cols = ["Sprint", "Feature", "Valor"]
    rows_data = [
        ["S16", "Badges y logros desbloqueables",     "Hitos motivacionales personalizados"],
        ["S17", "Modo colaborativo (equipos)",         "Visibilidad de cargas entre miembros"],
        ["S18", "Notificaciones push + recordatorios", "Cierre del ciclo offline"],
        ["S19", "App móvil nativa (React Native)",     "Captura desde cualquier contexto"],
        ["S20", "IA: sugerencias de planificación",    "Aprendizaje de patrones personales"],
    ]
    col_xr = [0.6, 1.7, 6.2]
    col_wr = [1.0, 4.4, 6.0]

    for j, (hdr, cx, cw) in enumerate(zip(cols, col_xr, col_wr)):
        add_textbox(sld, hdr, cx, 2.65, cw, 0.3,
                    font_size=12, bold=True, color=C_PRIMARY)
    add_rect(sld, 0.6, 2.93, 12.0, 0.03, fill_rgb=C_PRIMARY)

    row_colors = [C_LIGHT, C_WHITE, C_LIGHT, C_WHITE, C_LIGHT]
    for i, row in enumerate(rows_data):
        add_rect(sld, 0.6, 3.0 + i * 0.75, 12.0, 0.7,
                 fill_rgb=row_colors[i])
        for j, (val, cx, cw) in enumerate(zip(row, col_xr, col_wr)):
            add_textbox(sld, val, cx + 0.05, 3.05 + i * 0.75, cw, 0.55,
                        font_size=13, color=C_MID if j > 0 else C_PRIMARY,
                        bold=(j == 0))

    add_slide_number(sld, n, total)


def slide_diferenciacion(prs, n, total):
    sld = prs.slides.add_slide(blank_layout(prs))
    slide_title(sld, "🎯 ¿Por qué MindFlow gana?")

    comparisons = [
        ("vs. Todoist / Things",
         "Los gestores de tareas clásicos listan — MindFlow procesa. "
         "La diferencia entre un inbox lleno y un día intencional."),
        ("vs. Notion / ClickUp",
         "Exceso de configuración, ausencia de flujo. MindFlow tiene opiniones: "
         "3 NN, 8h máximo, una tarea a la vez."),
        ("vs. Forest / Pomodoro apps",
         "El timer solo no basta. MindFlow conecta el tiempo de foco con "
         "datos de bienestar, planificación y progresión."),
    ]
    for i, (title, body) in enumerate(comparisons):
        card_box(sld, 0.6, 1.2 + i * 1.5, 5.8, 1.35, border_color=C_MUTED,
                 text_lines=[(title, True, C_DARK), ("", False, C_MID), (body, False, C_MID)],
                 font_size=13)

    card_box(sld, 7.1, 1.2, 5.6, 5.4, border_color=C_ACCENT,
             text_lines=[
                 ("El diferenciador real", True, C_DARK),
                 ("", False, C_MID),
                 ("MindFlow es la primera herramienta que", False, C_MID),
                 ("conecta los 4 pilares:", False, C_MID),
                 ("", False, C_MID),
                 ("  1.  Captura sin fricción", False, C_MID),
                 ("  2.  Planificación con límites intencionales", False, C_MID),
                 ("  3.  Ejecución con datos de bienestar", False, C_MID),
                 ("  4.  Retroalimentación gamificada con", False, C_MID),
                 ("       consecuencias reales", False, C_MID),
                 ("", False, C_MID),
                 ("No es una lista. Es un sistema.", True, C_ACCENT),
             ], font_size=13)

    add_slide_number(sld, n, total)


def slide_cta(prs, n, total):
    sld = prs.slides.add_slide(blank_layout(prs))
    fill_slide_gradient(sld, C_GRAD_R, C_GRAD_L)

    add_textbox(sld, "Únete a MindFlow",
                0.6, 0.5, 12.0, 1.0,
                font_size=40, bold=True, color=C_WHITE)

    add_textbox(sld, "Para equipos técnicos",
                0.6, 1.7, 12.0, 0.38, font_size=16, bold=True,
                color=RGBColor(0xC4, 0xB5, 0xFD))
    add_textbox(sld,
        "El stack está documentado, los endpoints están probados, las colecciones Bruno "
        "están listas.\nEl onboarding de un nuevo developer toma horas, no días.",
        0.6, 2.1, 11.8, 0.75, font_size=14, color=RGBColor(0xE0, 0xE7, 0xFF))

    add_textbox(sld, "Para usuarios finales",
                0.6, 3.0, 12.0, 0.38, font_size=16, bold=True,
                color=RGBColor(0xA7, 0xF3, 0xD0))
    add_textbox(sld,
        "Si alguna vez terminaste el día sin saber qué hiciste, o empezaste la semana "
        "con buenas intenciones\ny la terminaste con culpa — MindFlow es para ti.",
        0.6, 3.42, 11.8, 0.75, font_size=14, color=RGBColor(0xE0, 0xE7, 0xFF))

    add_rect(sld, 0.6, 4.35, 11.8, 0.04, fill_rgb=RGBColor(0xFF, 0xFF, 0xFF, ))

    add_textbox(sld,
        '"La productividad no es hacer más cosas.\nEs hacer las cosas correctas, '
        'en el momento correcto, sin destruirte en el proceso."',
        0.6, 4.55, 11.8, 1.0,
        font_size=14, italic=True, color=RGBColor(0xC7, 0xD2, 0xFE))

    add_textbox(sld, "José Luis Negrete  ·  Fundador & Developer",
                0.6, 5.75, 8.0, 0.4, font_size=14, bold=True, color=C_WHITE)
    add_textbox(sld, "MindFlow v1.5  ·  Abril 2026",
                0.6, 6.2, 8.0, 0.35, font_size=12, italic=True,
                color=RGBColor(0x9C, 0xA3, 0xAF))

    add_slide_number(sld, n, total, light=True)


# ─── Main ────────────────────────────────────────────────────────────────────

def build():
    prs = new_prs()
    total = 14

    slide_cover(prs, 1, total)
    slide_problema(prs, 2, total)
    slide_solucion(prs, 3, total)
    slide_quickin(prs, 4, total)
    slide_planificacion(prs, 5, total)
    slide_smartpick(prs, 6, total)
    slide_focus(prs, 7, total)
    slide_analytics(prs, 8, total)
    slide_gamificacion(prs, 9, total)
    slide_stack(prs, 10, total)
    slide_calidad(prs, 11, total)
    slide_roadmap(prs, 12, total)
    slide_diferenciacion(prs, 13, total)
    slide_cta(prs, 14, total)

    out = "/Volumes/DocumentosNegrete/JoseLuis/Desarrollo/IA/Proyecto MindFlow/v1.2/implementation/mindflow/docs/MindFlow Pitch Deck.pptx"
    prs.save(out)
    print(f"✅  Guardado: {out}")


if __name__ == "__main__":
    build()
