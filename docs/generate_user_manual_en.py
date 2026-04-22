"""
Generates the MindFlow User Manual as a .docx file (English version).
Usage: python3 generate_user_manual_en.py
"""

from docx import Document
from docx.shared import Pt, Cm, RGBColor, Inches
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_ALIGN_VERTICAL
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

# ── Brand colors ──────────────────────────────────────────────────────────────
BRAND_600    = RGBColor(0x4F, 0x46, 0xE5)
BRAND_700    = RGBColor(0x43, 0x38, 0xCA)
GRAY_900     = RGBColor(0x11, 0x18, 0x27)
GRAY_600     = RGBColor(0x4B, 0x55, 0x63)
GRAY_400     = RGBColor(0x9C, 0xA3, 0xAF)
WHITE        = RGBColor(0xFF, 0xFF, 0xFF)
TABLE_HEADER = RGBColor(0x4F, 0x46, 0xE5)
TABLE_ROW_ALT= RGBColor(0xF5, 0xF3, 0xFF)

# ── Formatting helpers ────────────────────────────────────────────────────────

def rgb_to_hex(rgb):
    return str(rgb)


def set_cell_bg(cell, rgb):
    tc   = cell._tc
    tcPr = tc.get_or_add_tcPr()
    shd  = OxmlElement('w:shd')
    shd.set(qn('w:val'),   'clear')
    shd.set(qn('w:color'), 'auto')
    shd.set(qn('w:fill'),  rgb_to_hex(rgb))
    tcPr.append(shd)


def set_para_spacing(para, before_pt=0, after_pt=6):
    pf = para.paragraph_format
    pf.space_before = Pt(before_pt)
    pf.space_after  = Pt(after_pt)


def set_run_font(run, size_pt, bold=False, italic=False, color=None, name='Calibri'):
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
        run.font.name = 'Calibri'; run.font.size = Pt(20)
        run.font.bold = True; run.font.color.rgb = BRAND_600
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
        run.font.name = 'Calibri'; run.font.size = Pt(14)
        run.font.bold = True; run.font.color.rgb = BRAND_700
    else:
        run.font.name = 'Calibri'; run.font.size = Pt(12)
        run.font.bold = True; run.font.color.rgb = GRAY_600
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
    tbl  = doc.add_table(rows=1, cols=1)
    tbl.alignment = WD_TABLE_ALIGNMENT.LEFT
    cell = tbl.cell(0, 0)
    set_cell_bg(cell, bg)
    cell.width = Cm(15)
    tcPr  = cell._tc.get_or_add_tcPr()
    tcMar = OxmlElement('w:tcMar')
    for side in ('top', 'left', 'bottom', 'right'):
        el = OxmlElement(f'w:{side}')
        el.set(qn('w:w'), '120'); el.set(qn('w:type'), 'dxa')
        tcMar.append(el)
    tcPr.append(tcMar)
    para = cell.paragraphs[0]
    para.paragraph_format.space_before = Pt(2)
    para.paragraph_format.space_after  = Pt(2)
    label_run = para.add_run(f'{icon}  ')
    label_run.font.size = Pt(11)
    body_run = para.add_run(text)
    body_run.font.name = 'Calibri'; body_run.font.size = Pt(10.5)
    body_run.font.color.rgb = fg
    doc.add_paragraph().paragraph_format.space_after = Pt(2)


def add_bullet(doc, text, level=1, bold_prefix=None):
    para = doc.add_paragraph()
    set_para_spacing(para, before_pt=1, after_pt=3)
    para.paragraph_format.left_indent       = Cm(0.6 * level)
    para.paragraph_format.first_line_indent = Cm(-0.4)
    bullet_run = para.add_run('•  ')
    set_run_font(bullet_run, 11, color=BRAND_600)
    if bold_prefix:
        pr = para.add_run(bold_prefix)
        set_run_font(pr, 11, bold=True, color=GRAY_900)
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
    set_run_font(q_para.add_run(question), 11, bold=True, color=BRAND_700)
    a_para = doc.add_paragraph()
    set_para_spacing(a_para, before_pt=0, after_pt=6)
    set_run_font(a_para.add_run(answer), 11, color=GRAY_900)


def add_image(doc, path, caption=None, width_inches=5.5):
    import os
    if not os.path.exists(path):
        return
    para = doc.add_paragraph()
    para.alignment = WD_ALIGN_PARAGRAPH.CENTER
    set_para_spacing(para, before_pt=6, after_pt=2)
    para.add_run().add_picture(path, width=Inches(width_inches))
    if caption:
        cap = doc.add_paragraph()
        cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
        set_para_spacing(cap, before_pt=0, after_pt=8)
        set_run_font(cap.add_run(caption), 9, italic=True, color=GRAY_400)


# ══════════════════════════════════════════════════════════════════════════════
# BUILD DOCUMENT
# ══════════════════════════════════════════════════════════════════════════════

doc = Document()

for section in doc.sections:
    section.top_margin    = Cm(2.5)
    section.bottom_margin = Cm(2.5)
    section.left_margin   = Cm(3.0)
    section.right_margin  = Cm(2.5)

# ── Cover page ────────────────────────────────────────────────────────────────
doc.add_paragraph()
doc.add_paragraph()

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
set_para_spacing(p, after_pt=8)
r = p.add_run('MindFlow')
r.font.name = 'Calibri'; r.font.size = Pt(36); r.font.bold = True
r.font.color.rgb = BRAND_600

p2 = doc.add_paragraph()
p2.alignment = WD_ALIGN_PARAGRAPH.CENTER
set_para_spacing(p2, after_pt=6)
r2 = p2.add_run('User Manual')
r2.font.name = 'Calibri'; r2.font.size = Pt(20); r2.font.color.rgb = GRAY_600

p3 = doc.add_paragraph()
p3.alignment = WD_ALIGN_PARAGRAPH.CENTER
set_para_spacing(p3, after_pt=4)
r3 = p3.add_run('Version 1.2  ·  April 2026')
r3.font.name = 'Calibri'; r3.font.size = Pt(12); r3.font.color.rgb = GRAY_400

doc.add_paragraph()
doc.add_page_break()

# ═══════════════════════════════════════════════════════════════════════════════
# 1. WHAT IS MINDFLOW?
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'What is MindFlow?', 1, '1.')
add_body(doc,
    'MindFlow is a personal productivity application designed to help you manage your tasks, '
    'plan your week, and measure the quality of your focused work. It combines three principles:')
add_bullet(doc, 'Frictionless capture — log any task in seconds without filling out long forms.')
add_bullet(doc, 'Intentional planning — distribute your work across specific days with realistic '
                'time limits that reflect an 8-hour human workday.')
add_bullet(doc, 'Measured focus — an integrated timer records the actual time spent on each task '
                'and generates productivity and wellbeing metrics.')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 2. GETTING STARTED
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Getting Started', 1, '2.')

add_heading(doc, 'Create an Account', 2, '2.1')
add_image(doc, 'images/Sign up_es.png', 'Sign up screen')
add_body(doc, 'To register in MindFlow for the first time:')
add_numbered_step(doc, 1, 'Open MindFlow in your browser.')
add_numbered_step(doc, 2, 'On the welcome screen, click Sign up.')
add_numbered_step(doc, 3, 'Fill in the required fields:')
add_bullet(doc, 'Name — your username visible in the application.', level=2)
add_bullet(doc, 'Email — used to sign in; must be a valid address.', level=2)
add_bullet(doc, 'Password — the password you will use to access your account.', level=2)
add_bullet(doc, 'Confirm password — must match the password field exactly.', level=2)
add_numbered_step(doc, 4, 'Click Sign up.')
add_body(doc, 'If registration is successful, you will be taken directly to the main dashboard.')
add_note(doc,
    'If any field is left empty or the passwords do not match, a red error message will appear '
    'below the corresponding field.',
    kind='note')

add_heading(doc, 'Sign In', 2, '2.2')
add_image(doc, 'images/login_es.png', 'Sign in screen')
add_numbered_step(doc, 1, 'Enter your email and password.')
add_numbered_step(doc, 2, 'Click Sign in.')
add_note(doc,
    'If you open MindFlow in another tab or device with an active session, '
    'both sessions work independently with their own access tokens.',
    kind='note')

add_heading(doc, 'Sign Out', 2, '2.3')
add_body(doc,
    'In the top navigation bar, click Sign out (next to your username). '
    'The session closes and all cached data is automatically cleared to protect your privacy.')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 3. NAVIGATION BAR (HEADER)
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Navigation Bar (Header)', 1, '3.')
add_image(doc, 'images/Header_es.png', 'Navigation bar')
add_body(doc,
    'The navigation bar appears at the top of every screen. '
    'It contains the following elements, from left to right:')
add_table(doc,
    headers=['Element', 'Description'],
    rows=[
        ['**MindFlow logo**',       'Link back to the Dashboard from any screen.'],
        ['**Insights**',            'Link to the analytics and productivity metrics page (bar chart icon).'],
        ['**Streak 🔥**',            'Shows your consecutive active days streak. Only visible when streak > 0.'],
        ['**Language selector**',   'Menu showing the current language flag. Click to switch between ES, EN, or FR.'],
        ['**Username**',            'Displays your current username.'],
        ['**Sign out**',            'Closes the session and redirects to the sign-in screen.'],
        ['**Dark mode**',           'Toggles between light mode (☀️) and dark mode (🌙). Preference saved in browser.'],
    ],
    col_widths_cm=[4.5, 11.5],
)
add_note(doc,
    'On small screens (mobile), elements reorganize into two rows to better use the available space.',
    kind='note')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 4. MAIN PANEL (DASHBOARD)
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Main Panel (Dashboard)', 1, '4.')
add_image(doc, 'images/Dashboard_es.png', 'Main Panel — Dashboard')
add_body(doc, 'The dashboard is the central hub of MindFlow. Sections appear in this order:')
add_bullet(doc, 'XP Progress Bar — your current level and accumulated experience.')
add_bullet(doc, 'Streak Broken Banner (conditional) — appears if you lost your streak the previous day.')
add_bullet(doc, 'Overdue Tasks (conditional) — tasks from previous weeks still not completed.')
add_bullet(doc, 'Quick Capture — text field to capture tasks instantly.')
add_bullet(doc, 'Inbox — list of captured tasks pending planning.')
add_bullet(doc, 'Week — weekly view with the days of the current week.')
add_body(doc,
    'In the upper-right corner you will find the Smart Pick button (lightning bolt icon ⚡), '
    'which opens the intelligent task selection assistant.')

add_heading(doc, 'XP Progress Bar', 2, '4.1')
add_body(doc, 'The XP bar sits at the top of the Dashboard and displays four elements:')
add_bullet(doc, 'Level circle — your current level number (1–10) in the brand color.')
add_bullet(doc, 'Level name — label for your current level (e.g., Beginner, Focused, Master).')
add_bullet(doc, 'XP progress — text in the format "{current xp} / {xp for next level} XP" '
                'with an animated bar showing percentage progress.')
add_bullet(doc, 'Streak 🔥 — orange badge with the number of consecutive active days.')

add_heading(doc, 'Streak Broken Banner', 2, '4.2')
add_body(doc,
    'If you did not complete any task the previous day, an orange banner appears at the top '
    'of the dashboard: "Streak broken — Lost 10 XP. Today is a new beginning!". '
    'Close it by clicking the × button on the right.')

add_heading(doc, 'Overdue Tasks', 2, '4.3')
add_body(doc,
    'Overdue tasks are tasks planned in previous weeks that have not yet been completed. '
    'This section appears automatically when such tasks exist. From here you can:')
add_bullet(doc, 'View the current status of each task: Pending, In Progress, or Paused.')
add_bullet(doc, 'Defer — assigns the task to the current week so it becomes visible '
                'in the weekly view again and can be re-planned.')
add_body(doc, 'If there are no overdue tasks, the section is not shown.')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 5. QUICK CAPTURE & INBOX
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Quick Capture & Inbox', 1, '5.')
add_image(doc, 'images/Quick Task and Inbox_es.png', 'Quick Capture and Inbox')

add_heading(doc, 'Add a Task', 2, '5.1')
add_numbered_step(doc, 1, 'Click the New task... field (Quick Capture section).')
add_numbered_step(doc, 2, 'Type the task title.')
add_numbered_step(doc, 3, 'Press Enter or click the + button.')
add_body(doc,
    'The task appears immediately in the Inbox with RAW status (unplanned). '
    'RAW means the task has not yet been processed or assigned to any day.')
add_note(doc,
    "Don't worry about filling in all the details when capturing. "
    "MindFlow's philosophy is to record first and enrich later.",
    kind='tip')

add_heading(doc, 'Edit a Task', 2, '5.2')
add_image(doc, 'images/Edit Task_es.png', 'Task edit panel')
add_body(doc,
    'Click on any task in the Inbox or the weekly view to open the edit panel. '
    'Available fields are:')
add_table(doc,
    headers=['Field', 'Description', 'Required'],
    rows=[
        ['**Title**',           'Name of the task.',                                                                'Yes'],
        ['**Description**',     'Additional notes or context.',                                                     'No'],
        ['**Priority**',        'High (red), Medium (yellow), or Low (blue). Affects Smart Pick order. '
                                'Click the desired button; click again to deselect.',                               'Recommended'],
        ['**Category**',        'One of the 8 system categories. Dropdown with a color dot per option.',            'Recommended'],
        ['**Estimated time**',  'Expected duration using hours and minutes fields. Maximum 8 h per task.',          'Yes, if planned'],
        ['**Non-Negotiable**',  'Marks the task as unmovable on the planned day. Max 3 per day. '
                                'Shows an orange dot on the weekly card.',                                          'No'],
    ],
    col_widths_cm=[3.8, 9.2, 3.0],
)
add_body(doc, 'System categories:')
add_table(doc,
    headers=['#', 'Name'],
    rows=[
        ['1','Work'], ['2','Personal'], ['3','Health'], ['4','Learning'],
        ['5','Finance'], ['6','Projects'], ['7','Family'], ['8','Leisure'],
    ],
    col_widths_cm=[2.0, 14.0],
)
add_body(doc, 'Validations when saving:')
add_bullet(doc, 'If the title is empty, the Save button remains disabled.')
add_bullet(doc,
    'If optional fields (description, priority, category) are left blank, a warning modal '
    'lists the missing fields. Choose Cancel (to fill them) or Save anyway to skip them.')
add_image(doc, 'images/Edit Incompleted info Task_es.png', 'Incomplete task info warning')
add_bullet(doc,
    'If the estimated time would cause the day to exceed 8 hours, a red error shows the '
    'committed time and the resulting total.')
add_bullet(doc,
    'If you try to mark a task as Non-Negotiable when the day already has 3 of that type, '
    'the toggle is blocked with the orange notice "3 NN limit reached".')

add_heading(doc, 'Delete a Task', 2, '5.3')
add_image(doc, 'images/Delete Task_es.png', 'Delete task confirmation')
add_numbered_step(doc, 1, 'In the Inbox, click the × icon next to the task.')
add_numbered_step(doc, 2, 'Confirm deletion in the dialog by selecting Yes, delete.')
add_note(doc,
    'This action cannot be undone. Only tasks in the Inbox (RAW status) can be deleted.',
    kind='warning')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 6. WEEKLY PLANNING
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Weekly Planning', 1, '6.')

add_heading(doc, 'Drag Tasks to the Calendar', 2, '6.1')
add_image(doc, 'images/Planning Task Drag and Drop_es.png', 'Drag task to calendar')
add_body(doc, 'The primary way to plan a task is to drag it from the Inbox to the weekly view:')
add_numbered_step(doc, 1, 'Locate the task in the Inbox (left column of the dashboard).')
add_numbered_step(doc, 2, 'Drag the task from its left side (drag handle ⠿) to the desired day column.')
add_numbered_step(doc, 3, 'Drop it. The task is assigned to that day and disappears from the Inbox.')
add_note(doc,
    'On touch devices: press and hold the task for approximately 200 ms to activate drag mode.',
    kind='tip')
add_note(doc,
    'Once a task has been assigned to a week, its planning week is fixed and cannot be moved '
    'to a different week. This preserves Intention vs Reality analytics. '
    'The drag handle disappears from the task once it has been planned.',
    kind='warning')

add_heading(doc, 'Plan with the Calendar Button', 2, '6.2')
add_image(doc, 'images/Planning Task Button_es.png', 'Plan with calendar button')
add_body(doc, 'Alternatively, plan a task from the Inbox using the calendar button:')
add_numbered_step(doc, 1, 'Click the calendar icon 📅 next to the task in the Inbox.')
add_numbered_step(doc, 2, 'A selector opens showing the available days of the current week.')
add_numbered_step(doc, 3, 'Select the desired day and confirm.')
add_note(doc, 'This method is useful on devices where dragging may be uncomfortable.', kind='tip')

add_heading(doc, 'Planning Rules', 2, '6.3')
add_body(doc,
    'MindFlow automatically applies three validations every time you try to plan a task. '
    'If any is violated, an orange banner appears at the top of the screen:')
add_table(doc,
    headers=['Rule', 'Description'],
    rows=[
        ['**Estimated time required**',
         'The task must have an estimated time greater than 0 minutes. '
         'If it does not, edit the task and assign a duration before planning it.'],
        ['**Non-Negotiable limit**',
         'Each day allows a maximum of 3 Non-Negotiable tasks. '
         'If the day already has 3, the action is blocked.'],
        ['**8-hour daily limit**',
         'The sum of estimated times for all tasks in a day cannot exceed 480 minutes. '
         'The warning shows the time already planned, the new task time, and the resulting total.'],
    ],
    col_widths_cm=[5.0, 11.0],
)

add_heading(doc, 'Task Cards in the Weekly View', 2, '6.4')
add_image(doc, 'images/Planned week_es.png', 'Weekly view with task cards')
add_body(doc, 'Each planned task is shown as a card in its day column. Visual elements:')
add_table(doc,
    headers=['Element', 'Meaning'],
    rows=[
        ['**Green left border**',       'Task In Progress.'],
        ['**Yellow left border**',      'Task Paused.'],
        ['**Blue (brand) left border**','Task Completed.'],
        ['**Gray/white left border**',  'Task Pending.'],
        ['**Orange dot**',              'The task is Non-Negotiable.'],
        ['**Time (right corner)**',     'Completed: actual time spent (e.g. 1h 15m). '
                                        'Pending/Paused: estimated time in gray (e.g. 45m).'],
    ],
    col_widths_cm=[5.0, 11.0],
)
add_body(doc,
    'Hovering over a card (or pressing and holding on mobile for 500 ms) shows a tooltip with: '
    'status badge with icon, full task title, description, priority badge, Non-Negotiable badge, '
    'category dot + name, and a breakdown of estimated vs actual time.')

add_heading(doc, 'Navigate Between Weeks', 2, '6.5')
add_bullet(doc, '← Previous week — goes back 7 days.')
add_bullet(doc, 'Current week — returns immediately to the current week.')
add_bullet(doc, 'Next week → — advances 7 days.')
add_body(doc,
    'Below each day, a stats line shows the task count, total estimated time, '
    'and the number of Non-Negotiable tasks for that day.')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 7. FOCUS MODE
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Focus Mode', 1, '7.')
add_body(doc,
    'Focus Mode is the core of MindFlow. It activates a timer linked to a specific task '
    'and records the actual time invested, continuously syncing with the server via a heartbeat system.')

add_heading(doc, 'Smart Pick — Intelligent Selection', 2, '7.1')
add_image(doc, 'images/Smart pick_es.png', 'Smart Pick panel')
add_body(doc,
    'Smart Pick analyzes your available capacity for the day and suggests which task to work on next. '
    'Only tasks for which you have enough time are shown.')
add_numbered_step(doc, 1, 'Click the Smart Pick ⚡ button (upper-right corner of the Dashboard).')
add_numbered_step(doc, 2, 'A side panel opens with candidate tasks ordered by the following priority:')
add_table(doc,
    headers=['Group', 'Task type'],
    rows=[
        ['**1st — Paused**',
         'Tasks you were already working on and left paused. '
         'Shown with the yellow badge ⏸ Paused.'],
        ['**2nd — Today pending**',
         'Tasks planned for today with Pending status.'],
        ['**3rd — In progress**',
         'Tasks with In Progress status (started in another session).'],
        ['**4th — Inbox**',
         'Tasks with no assigned date, if you still have available capacity.'],
        ['**5th — Overdue**',
         'Tasks from previous days still pending.'],
    ],
    col_widths_cm=[4.5, 11.5],
)
add_body(doc,
    'Within each group, tasks are ordered by: Non-Negotiable first, '
    'then priority High → Medium → Low, then by creation date.')
add_body(doc,
    'The day capacity bar shows minutes already planned, minutes available, and usage percentage. '
    'Text appears in green if time is available, or red if the day is at capacity.')
add_numbered_step(doc, 3, 'Click on the task you want to work on to immediately start Focus Mode.')
add_note(doc,
    'If the selected task has no estimated time, a yellow form appears asking how many minutes '
    'you need before starting. The maximum available is calculated automatically.',
    kind='note')
add_note(doc,
    'If you have already completed all planned tasks but still have time available, '
    'Smart Pick will suggest Inbox tasks. Selecting one will automatically assign it to today.',
    kind='tip')

add_heading(doc, 'Start a Focus Session', 2, '7.2')
add_image(doc, 'images/Focus mode_es.png', 'Focus Mode active')
add_body(doc, 'When you select a task, the timer window opens with:')
add_bullet(doc, 'The task title in the header.')
add_bullet(doc, 'The timer starting automatically (hours:minutes:seconds).')
add_bullet(doc, 'A green status indicator "In progress" when the session is active.')
add_bullet(doc, 'The browser tab title updating with elapsed time, e.g.: ⏱ 12:34 — MindFlow.')
add_body(doc, 'Buttons available during an active session:')
add_table(doc,
    headers=['Button', 'Action'],
    rows=[
        ['**Pause**',    'Stops the timer temporarily.'],
        ['**Stop**',     'Opens the session close form.'],
        ['**Complete**', 'Shortcut to mark the task as finished.'],
        ['**×**',        'Closes the timer with confirmation if the session is active.'],
    ],
    col_widths_cm=[4.0, 12.0],
)

add_heading(doc, 'Pause and Resume', 2, '7.3')
add_image(doc, 'images/Focus mode paused_es.png', 'Focus Mode paused')
add_bullet(doc, 'Pause — stops the timer. Status indicator changes to yellow "Paused".')
add_bullet(doc, 'Resume — continues the session from exactly where you left off.')
add_body(doc, 'Time while the session is paused is not counted as productive focus time.')

add_heading(doc, 'Complete a Task', 2, '7.4')
add_image(doc, 'images/Task survey_es.png', 'Session close form')
add_body(doc, 'When you finish your work:')
add_numbered_step(doc, 1, 'Click Complete (green button) or Stop.')
add_numbered_step(doc, 2, 'The close form opens with the following fields:')
add_bullet(doc,
    'Cognitive load — how mentally demanding the task was '
    '(scale 1–5: Very low / Low / Medium / High / Very high).',
    level=2)
add_bullet(doc,
    'Satisfaction — how well you felt during the work '
    '(scale 1–5: Very low / Low / Medium / High / Very high).',
    level=2)
add_bullet(doc, 'Note (optional) — any observation about interruptions or session state.', level=2)
add_numbered_step(doc, 3, 'Toggle Mark as completed if you want to permanently close the task.')
add_numbered_step(doc, 4, 'Click Stop to confirm.')
add_body(doc,
    'The task is marked Completed and the actual time invested is recorded in your Insights metrics. '
    'Cognitive load and satisfaction feed the flow map in the Insights page.')
add_note(doc,
    'Filling in the cognitive load and satisfaction survey is key to making the flow map '
    'provide useful insights about your work patterns.',
    kind='tip')

add_heading(doc, 'Close Without Completing', 2, '7.5')
add_numbered_step(doc, 1, 'Click the × icon (upper-right corner of the timer).')
add_numbered_step(doc, 2,
    'If the session was active (not paused), a confirmation dialog appears with two options:')
add_bullet(doc,
    'Keep working — dismisses the close action and resumes the session from the current point.',
    level=2)
add_bullet(doc,
    'Pause and close — saves all time worked, changes the task status to Paused, '
    'and closes the timer.',
    level=2)
add_note(doc,
    'Time worked is always recorded, whether the task ends up paused or completed. '
    'The paused task will be available in Smart Pick next time, appearing first (group 1).',
    kind='tip')

add_heading(doc, 'Inactivity Warnings', 2, '7.6')
add_body(doc,
    'MindFlow monitors user activity during an active session. The system considers you inactive '
    'if there is no interaction (mouse, keyboard, or touch) for a certain time, '
    'or if the tab loses focus.')
add_table(doc,
    headers=['Time without activity', 'System action'],
    rows=[
        ['**10 minutes**',
         'An orange warning is sent: "Still there? You\'ve been inactive for 10 minutes." '
         '(sent only once per inactivity period).'],
        ['**12 minutes**',
         'The session is automatically paused (AUTO_PAUSE). '
         'The timer stops and the status changes to Paused.'],
    ],
    col_widths_cm=[4.5, 11.5],
)
add_image(doc, 'images/Focus mode Nudge by inactivity_es.png', 'Inactivity warning (10 min)')
add_image(doc, 'images/Focus mode paused by inactivity_es.png', 'Session auto-paused (12 min)')
add_body(doc,
    'Any interaction with the interface resets the inactivity counter. '
    'If the server auto-pauses while the browser was in the background, '
    'the frontend detects the change on the next heartbeat and syncs the status.')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 8. GAMIFICATION
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Gamification', 1, '8.')
add_body(doc,
    'MindFlow includes a progression system to motivate consistency. '
    'Every productive action contributes to your experience, level, and streak.')

add_heading(doc, 'XP and Levels', 2, '8.1')
add_body(doc, 'Every completed task earns experience points (XP). Accumulating enough XP raises your level.')
add_table(doc,
    headers=['Level', 'Name'],
    rows=[
        ['1','Beginner'], ['2','Apprentice'], ['3','Consistent'], ['4','Focused'],
        ['5','Concentrated'], ['6','Disciplined'], ['7','Persistent'],
        ['8','Advanced'], ['9','Expert'], ['10','Master'],
    ],
    col_widths_cm=[3.0, 13.0],
)
add_body(doc,
    'When you level up, a celebration modal appears with an animated trophy 🏆, '
    '"Level up!" text, your new level and name, and a confetti animation in three waves. '
    'When you level down, an orange warning modal appears with a 📉 icon and a motivational message.')

add_heading(doc, 'Daily Streak', 2, '8.2')
add_body(doc,
    'The streak counts consecutive days on which you have completed at least one task. '
    'Shown as an orange 🔥 badge both in the navigation bar and the XP bar on the dashboard.')
add_bullet(doc, 'Complete at least one task per day to keep the streak growing.')
add_bullet(doc, 'If a day passes without completing any task, the streak breaks and a notice '
                'appears in the dashboard on the next access.')

add_heading(doc, 'Penalties', 2, '8.3')
add_body(doc, 'The system applies XP penalties in two situations:')
add_table(doc,
    headers=['Situation', 'Penalty'],
    rows=[
        ['**Streak broken**',
         '10 XP are deducted if a day passes without completing any task. '
         'The notice appears in the dashboard on the next access.'],
        ['**Non-Negotiable tasks not completed**',
         'At end of day, if any Non-Negotiable task was not completed, '
         'an additional XP penalty is applied. If it causes a level drop, '
         'the "Level down" modal appears.'],
    ],
    col_widths_cm=[5.0, 11.0],
)
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 9. INSIGHTS (ANALYTICS)
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Insights (Analytics)', 1, '9.')
add_image(doc, 'images/Insights_es.png', 'Insights page')
add_body(doc,
    'The Insights page shows metrics about your productivity and focus quality. '
    'Access it from the Insights link (chart icon) in the header.')

add_heading(doc, 'Summary Cards', 2, '9.1')
add_body(doc, 'Four cards with cumulative metrics from all your activity in MindFlow:')
add_table(doc,
    headers=['Card', 'What it measures'],
    rows=[
        ['**Total tasks**',     'Total number of tasks created since your account began.'],
        ['**Completed**',       'Number of tasks marked as completed.'],
        ['**Completion rate**', 'Percentage of tasks completed out of the total created.'],
        ['**Focus time**',      'Total time recorded in Focus Mode sessions, including '
                                'sessions closed without completing the task.'],
    ],
    col_widths_cm=[4.5, 11.5],
)

add_heading(doc, 'Intention vs Reality', 2, '9.2')
add_body(doc, 'Two bar charts covering the last 4 weeks comparing planning with execution:')
add_table(doc,
    headers=['Bar', 'Meaning'],
    rows=[
        ['**Light blue** — Planned',    'Tasks you assigned to that week (your intention).'],
        ['**Dark blue** — Completed',   'Tasks you actually finished.'],
        ['**Light violet** — Est. min', 'Sum of estimated times for all tasks in the week.'],
        ['**Dark violet** — Actual min','Sum of actual time invested in Focus Mode sessions.'],
    ],
    col_widths_cm=[5.5, 10.5],
)
add_body(doc,
    'Hover over a bar to see the exact detail in a tooltip. '
    'Click on a bar to open a modal with the corresponding task list:')
add_bullet(doc, 'Click Planned → lists all tasks for that week.')
add_bullet(doc, 'Click Completed → lists only completed tasks.')
add_bullet(doc, 'Click Est. min → lists tasks with an estimated time.')
add_bullet(doc, 'Click Actual min → lists tasks with Focus Mode time recorded.')

add_heading(doc, 'Focus Quality — Flow Map', 2, '9.3')
add_body(doc,
    'This section maps your Focus Mode sessions across two subjective dimensions: '
    'cognitive load (horizontal axis) and satisfaction (vertical axis). '
    'The plane is divided into four quadrants:')
add_table(doc,
    headers=['Quadrant', 'Condition', 'Meaning'],
    rows=[
        ['**Flow**',         'High load · High satisfaction', 'Ideal zone: challenging and rewarding work.'],
        ['**Easy**',         'Low load · High satisfaction',  'Simple and enjoyable tasks.'],
        ['**Drained**',      'High load · Low satisfaction',  'Demanding work with low wellbeing; review your workload.'],
        ['**Disconnected**', 'Low load · Low satisfaction',   'No challenge or motivation.'],
    ],
    col_widths_cm=[3.5, 5.0, 7.5],
)
add_body(doc,
    'Each quadrant shows: percentage of sessions, average focus time per session, '
    'average cognitive load, and average wellbeing indicators.')
add_note(doc,
    'Click on any quadrant to open a modal with the list of sessions in that quadrant, '
    'including the task title, focus time, cognitive load, and satisfaction recorded.',
    kind='tip')

add_heading(doc, 'Category Distribution', 2, '9.4')
add_body(doc,
    'Donut chart and listing showing how many tasks you completed in each category '
    'and how much focus time you dedicated to each. The donut center shows the total '
    'completed tasks and total focus time.')
add_body(doc,
    'The list is ordered from most to fewest completed tasks. For each category: '
    'color dot, name, accumulated focus time, percentage, and proportional bar.')
add_note(doc,
    'Click on a donut slice or any row in the list to open a modal with the '
    'completed tasks for that category.',
    kind='tip')

add_heading(doc, 'Incomplete Tasks', 2, '9.5')
add_body(doc,
    'This section, at the bottom of the Insights page, shows all your tasks that '
    'have not yet been finished: In Progress, Paused, or Pending.')
add_body(doc, 'Status filter chips:')
add_table(doc,
    headers=['Filter chip', 'What it shows'],
    rows=[
        ['**All**',         'All incomplete tasks (the number on the chip shows the total).'],
        ['**In progress**', 'Tasks with an active or started Focus Mode session.'],
        ['**Paused**',      'Tasks you worked on and left paused (appear first in Smart Pick).'],
        ['**Pending**',     'Planned tasks that have not yet been started.'],
    ],
    col_widths_cm=[3.5, 12.5],
)
add_body(doc, 'Information for each task:')
add_bullet(doc, 'Priority dot (left): red = High, yellow = Medium, green = Low.')
add_bullet(doc, 'Title and NN badge if Non-Negotiable.')
add_bullet(doc, 'Category (color dot + name), assigned week, estimated time, and actual time invested.')
add_bullet(doc, 'Status badge with background color based on status (right).')
add_note(doc,
    'Review this section periodically to identify forgotten or stalled tasks '
    'and re-plan or close them.',
    kind='tip')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 10. PREFERENCES
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Preferences', 1, '10.')

add_heading(doc, 'Dark Mode', 2, '10.1')
add_body(doc,
    'Click the sun ☀️ (light mode) or moon 🌙 (dark mode) icon at the far right of the header '
    'to toggle between both themes. The preference is automatically saved in your browser '
    'and persists between sessions.')

add_heading(doc, 'Language', 2, '10.2')
add_image(doc, 'images/Language selector_es.png', 'Language selector')
add_body(doc, 'MindFlow is available in three languages:')
add_table(doc,
    headers=['Code', 'Language'],
    rows=[
        ['🇪🇸 ES', 'Español'],
        ['🇬🇧 EN', 'English'],
        ['🇫🇷 FR', 'Français'],
    ],
    col_widths_cm=[3.5, 12.5],
)
add_numbered_step(doc, 1, 'Click the language selector (current language flag and code) in the header.')
add_numbered_step(doc, 2, 'Select the desired language from the dropdown menu.')
add_body(doc,
    'The change applies immediately to the entire interface. '
    'The URL reflects the active language (e.g., /en/dashboard, /es/dashboard).')
add_separator(doc)

# ═══════════════════════════════════════════════════════════════════════════════
# 11. QUICK REFERENCE
# ═══════════════════════════════════════════════════════════════════════════════
add_heading(doc, 'Quick Reference', 1, '11.')

add_heading(doc, 'Shortcuts and Key Flows', 2)
add_table(doc,
    headers=['Action', 'How to do it'],
    rows=[
        ['Add a quick task',        'Quick Capture field → Enter'],
        ['Edit a task',             'Click on the task in Inbox or weekly view'],
        ['Plan a task',             'Drag from Inbox to desired day, or use the 📅 button'],
        ['Start focus',             'Smart Pick ⚡ → select task'],
        ['Resume a paused task',    'Smart Pick ⚡ → appears first in list (⏸ badge)'],
        ['Pause session',           'Pause button in the timer'],
        ['Complete a task',         'Complete button → fill in metrics → Stop'],
        ['Close without completing','× button → Pause and close'],
        ['View incomplete tasks',   'Insights link → Incomplete tasks section'],
        ['View chart details',      'Click on bar, donut slice, or quadrant in Insights'],
        ['Resume overdue task',     'Overdue Tasks panel → Defer button'],
        ['Change language',         'Flag selector in the header'],
        ['Toggle dark mode',        '☀️ / 🌙 icon in the header'],
        ['Sign out',                'Sign out button in the header'],
    ],
    col_widths_cm=[5.5, 10.5],
)

add_heading(doc, 'System Limits', 2)
add_table(doc,
    headers=['Parameter', 'Value'],
    rows=[
        ['Maximum Non-Negotiable tasks per day',    '3'],
        ['Daily planned time limit',                '8 hours (480 min)'],
        ['Maximum time per task',                   '8 hours (480 min)'],
        ['Inactivity time before warning',          '10 minutes'],
        ['Inactivity time before auto-pause',       '12 minutes'],
        ['Sync heartbeat frequency',                'Every 30 seconds'],
        ['Sessions in the flow map',                'Last 4 weeks'],
        ['Weeks in Intention vs Reality',           'Last 4 weeks'],
        ['Available levels',                        '10'],
        ['System categories',                       '8 (not customizable in v1.2)'],
    ],
    col_widths_cm=[9.0, 7.0],
)

add_heading(doc, 'Frequently Asked Questions', 2)
faqs = [
    ('Does time count if I close the session without completing the task?',
     'Yes. Using the Pause and close button records the time worked even if the task remains paused. '
     'Time is also preserved if the browser closes unexpectedly: the server detects inactivity, '
     'auto-pauses the session, and keeps the accumulated time.'),
    ('What happens if I lose internet during a focus session?',
     'The local timer keeps running. The heartbeat system retries synchronization when the connection '
     'is restored. If the disconnection lasts more than 12 minutes, the server will have auto-paused '
     'the session; once reconnected, the frontend detects the actual state and reflects it on screen.'),
    ('Can I plan tasks for past dates?',
     'Yes, you can navigate to previous weeks. Dragging tasks is only available for the current week. '
     'Insights metrics use Focus Mode data regardless of the planned week.'),
    ('What happens if I exceed the 8-hour limit when editing an already planned task?',
     'The edit panel validates the limit in real time and shows a red error indicating the time already '
     'committed and the resulting total. You cannot save until you correct the estimated time.'),
    ('Can the categories be customized?',
     'In this version, the 8 categories are system categories and cannot be modified or extended.'),
    ("Why doesn't my task appear in Smart Pick?",
     'Smart Pick only shows tasks for which you have available capacity today. If your day is already '
     'committed with 480 planned minutes, no more suggestions will appear. Free up time by removing '
     'or reducing tasks for the day so Smart Pick can suggest candidates again.'),
    ('What does the flow map mean and why do I see no data?',
     'The flow map requires that you have closed Focus Mode sessions while recording cognitive load '
     'and satisfaction. If you always skip that form, the chart will have no data. '
     'Try filling in both sliders the next time you close a session.'),
    ('Can I use MindFlow on my phone?',
     'Yes. The interface is fully responsive. On small screens, the header reorganizes into two rows '
     'to keep all controls accessible.'),
]
for q, a in faqs:
    add_faq(doc, q, a)

add_separator(doc)

# ── Footer ────────────────────────────────────────────────────────────────────
footer_para = doc.add_paragraph()
footer_para.alignment = WD_ALIGN_PARAGRAPH.CENTER
set_para_spacing(footer_para, before_pt=12, after_pt=0)
footer_run = footer_para.add_run('User Manual — MindFlow v1.2  ·  April 2026')
set_run_font(footer_run, 9, italic=True, color=GRAY_400)

# ── Save ──────────────────────────────────────────────────────────────────────
output_path = 'User Manual - MindFlow v1.0.docx'
doc.save(output_path)
print(f'✅  Document generated: {output_path}')
