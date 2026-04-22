# User Manual — MindFlow

**Version:** 1.2  
**Date:** April 2026  
**Platform:** Web (desktop and mobile)

---

## Table of Contents

1. [What is MindFlow?](#1-what-is-mindflow)
2. [Getting Started](#2-getting-started)
   - 2.1 [Create an Account](#21-create-an-account)
   - 2.2 [Sign In](#22-sign-in)
   - 2.3 [Sign Out](#23-sign-out)
3. [Navigation Bar (Header)](#3-navigation-bar-header)
4. [Main Panel (Dashboard)](#4-main-panel-dashboard)
   - 4.1 [XP Progress Bar](#41-xp-progress-bar)
   - 4.2 [Streak Broken Banner](#42-streak-broken-banner)
   - 4.3 [Overdue Tasks](#43-overdue-tasks)
5. [Quick Capture & Inbox](#5-quick-capture--inbox)
   - 5.1 [Add a Task](#51-add-a-task)
   - 5.2 [Edit a Task](#52-edit-a-task)
   - 5.3 [Delete a Task](#53-delete-a-task)
6. [Weekly Planning](#6-weekly-planning)
   - 6.1 [Drag Tasks to the Calendar](#61-drag-tasks-to-the-calendar)
   - 6.2 [Plan with the Calendar Button](#62-plan-with-the-calendar-button)
   - 6.3 [Planning Rules](#63-planning-rules)
   - 6.4 [Task Cards in the Weekly View](#64-task-cards-in-the-weekly-view)
   - 6.5 [Navigate Between Weeks](#65-navigate-between-weeks)
7. [Focus Mode](#7-focus-mode)
   - 7.1 [Smart Pick — Intelligent Selection](#71-smart-pick--intelligent-selection)
   - 7.2 [Start a Focus Session](#72-start-a-focus-session)
   - 7.3 [Pause and Resume](#73-pause-and-resume)
   - 7.4 [Complete a Task](#74-complete-a-task)
   - 7.5 [Close Without Completing](#75-close-without-completing)
   - 7.6 [Inactivity Warnings](#76-inactivity-warnings)
8. [Gamification](#8-gamification)
   - 8.1 [XP and Levels](#81-xp-and-levels)
   - 8.2 [Daily Streak](#82-daily-streak)
   - 8.3 [Penalties](#83-penalties)
9. [Insights (Analytics)](#9-insights-analytics)
   - 9.1 [Summary Cards](#91-summary-cards)
   - 9.2 [Intention vs Reality](#92-intention-vs-reality)
   - 9.3 [Focus Quality — Flow Map](#93-focus-quality--flow-map)
   - 9.4 [Category Distribution](#94-category-distribution)
   - 9.5 [Incomplete Tasks](#95-incomplete-tasks)
10. [Preferences](#10-preferences)
    - 10.1 [Dark Mode](#101-dark-mode)
    - 10.2 [Language](#102-language)
11. [Quick Reference](#11-quick-reference)

---

## 1. What is MindFlow?

MindFlow is a personal productivity application designed to help you manage your tasks, plan your week, and measure the quality of your focused work. It combines three principles:

- **Frictionless capture** — log any task in seconds without filling out long forms.
- **Intentional planning** — distribute your work across specific days with realistic time limits that reflect an 8-hour human workday.
- **Measured focus** — an integrated timer records the actual time spent on each task and generates productivity and wellbeing metrics.

---

## 2. Getting Started

### 2.1 Create an Account

![Sign up screen](images/Sign%20up_es.png)

1. Open MindFlow in your browser.
2. On the welcome screen, click **Sign up**.
3. Fill in the required fields:
   - **Name** — your username visible in the application.
   - **Email** — used to sign in; must be a valid address.
   - **Password** — the password you will use to access your account.
   - **Confirm password** — must match the password field exactly.
4. Click **Sign up**.

If registration is successful, you will be taken directly to the main dashboard.

> **Note:** If any field is left empty or the passwords do not match, a red error message will appear below the corresponding field.

### 2.2 Sign In

![Sign in screen](images/login_es.png)

1. Enter your **email** and **password**.
2. Click **Sign in**.

> **Note:** If you open MindFlow in another tab or device with an active session, both sessions work independently with their own access tokens.

### 2.3 Sign Out

In the top navigation bar, click **Sign out** (next to your username). The session closes and all cached data is automatically cleared to protect your privacy.

---

## 3. Navigation Bar (Header)

![Navigation bar](images/Header_es.png)

The navigation bar appears at the top of every screen in the application. It contains the following elements, from left to right:

| Element | Description |
|---|---|
| **MindFlow logo** | Link back to the Dashboard from any screen. |
| **Insights** | Link to the analytics and productivity metrics page (bar chart icon). |
| **Streak 🔥** | Shows your consecutive active days streak. Only visible when streak is greater than 0. |
| **Language selector** | Menu showing the current language flag. Click to switch between ES, EN, or FR. |
| **Username** | Displays your current username. |
| **Sign out** | Closes the session and redirects to the sign-in screen. |
| **Dark mode** | Toggles between light mode (☀️) and dark mode (🌙). Preference is saved in your browser. |

> **Note:** On small screens (mobile), elements reorganize into two rows to better use the available space.

---

## 4. Main Panel (Dashboard)

![Main Dashboard](images/Dashboard_es.png)

The dashboard is the central hub of MindFlow. Sections appear in this order when you access it:

1. **XP Progress Bar** — your current level and accumulated experience.
2. **Streak Broken Banner** *(conditional)* — appears if you lost your streak the previous day.
3. **Overdue Tasks** *(conditional)* — tasks from previous weeks still not completed.
4. **Quick Capture** — text field to capture tasks instantly.
5. **Inbox** — list of captured tasks pending planning.
6. **Week** — weekly view with the days of the current week.

In the upper-right corner you will find the **Smart Pick** button (lightning bolt icon ⚡), which opens the intelligent task selection assistant.

### 4.1 XP Progress Bar

The XP bar sits at the top of the Dashboard and displays four elements:

- **Level circle** — your current level number (1–10) in the brand color.
- **Level name** — label for your current level (e.g., *Beginner*, *Focused*, *Master*).
- **XP progress** — text in the format `{current xp} / {xp for next level} XP` with an animated bar showing the percentage progress.
- **Streak 🔥** — orange badge with the number of consecutive active days.

### 4.2 Streak Broken Banner

If you did not complete any task the previous day, an orange banner will appear at the top of the dashboard with the message:

> *"Streak broken — Lost 10 XP. Today is a new beginning!"*

You can close this notice by clicking the **×** button on the right side of the banner.

### 4.3 Overdue Tasks

Overdue tasks are tasks that were planned in **previous weeks** but have not yet been completed. This section appears automatically when such tasks exist.

From this panel you can:

- **View** the current status of each task: *Pending*, *In Progress*, or *Paused*.
- **Defer** — assigns the task to the current week so it becomes visible in the weekly view again.

If there are no overdue tasks, the section is not shown.

---

## 5. Quick Capture & Inbox

![Quick Capture and Inbox](images/Quick%20Task%20and%20Inbox_es.png)

### 5.1 Add a Task

1. Click the **New task...** field (in the *Quick Capture* section).
2. Type the task title.
3. Press **Enter** or click the **+** button.

The task appears immediately in the **Inbox** with a *RAW* status (unplanned). RAW status means the task has not yet been processed or assigned to any day.

> **Tip:** Don't worry about filling in all the details when capturing. MindFlow's philosophy is to record first and enrich later.

### 5.2 Edit a Task

![Task edit panel](images/Edit%20Task_es.png)

Click on any task in the Inbox or the weekly view to open the **edit panel**. Available fields are:

| Field | Description | Required |
|---|---|---|
| **Title** | Name of the task. | Yes |
| **Description** | Additional notes or context. | No |
| **Priority** | **High** (red), **Medium** (yellow), or **Low** (blue). Affects Smart Pick order. Click the desired priority button; click again to deselect. | Recommended |
| **Category** | One of the 8 system categories. Dropdown menu with a color dot next to each option. | Recommended |
| **Estimated time** | Expected duration. Use the hours and minutes fields. Maximum 8 hours per task. | Yes, if planned |
| **Non-Negotiable** | Marks the task as unmovable on the planned day. Maximum 3 per day. Shows an orange dot on the weekly card. | No |

**Available categories:**

| # | Name |
|---|---|
| 1 | Work |
| 2 | Personal |
| 3 | Health |
| 4 | Learning |
| 5 | Finance |
| 6 | Projects |
| 7 | Family |
| 8 | Leisure |

**Validations when saving:**

- If the **title** is empty, the **Save** button remains disabled.
- If you leave optional fields (description, priority, category) blank, clicking **Save** shows a warning modal listing the missing fields. You can choose **Cancel** (to go back and fill them) or **Save anyway** if you want to skip them.

![Incomplete task info warning](images/Edit%20Incompleted%20info%20Task_es.png)
- If the estimated time would cause the day to exceed 8 hours, a red error shows the committed time for that day and the resulting total.
- If you try to mark a task as Non-Negotiable when the day already has 3 of that type, the toggle is blocked with the orange notice *"3 NN limit reached"*.

Click **Save** to apply changes, or **Cancel** to discard them.

### 5.3 Delete a Task

![Delete task confirmation](images/Delete%20Task_es.png)

1. In the Inbox, click the **×** icon next to the task.
2. Confirm the deletion in the dialog that appears by selecting **Yes, delete**.

> **Warning:** This action cannot be undone. Only tasks in the Inbox (RAW status) can be deleted.

---

## 6. Weekly Planning

### 6.1 Drag Tasks to the Calendar

![Drag task to calendar](images/Planning%20Task%20Drag%20and%20Drop_es.png)

The primary way to plan a task is to drag it from the Inbox to the weekly view:

1. Locate the task in the **Inbox** (left column of the dashboard).
2. Drag the task from its left side (drag handle icon ⠿) to the column of the desired day.
3. Drop it. The task is assigned to that day and disappears from the Inbox.

> **On touch devices:** press and hold the task for approximately 200 ms to activate drag mode.

> **Important:** Once a task has been assigned to a week, its planning week is fixed and cannot be moved to a different week. This is intentional: MindFlow preserves the original week so that *Intention vs Reality* analytics accurately reflect what you planned. The drag handle disappears from the task once it has been planned.

### 6.2 Plan with the Calendar Button

![Plan with calendar button](images/Planning%20Task%20Button_es.png)

Alternatively, you can plan a task from the Inbox using the calendar button:

1. Click the **calendar icon 📅** next to the task in the Inbox.
2. A selector opens showing the available days of the current week.
3. Select the desired day and confirm.

> **Tip:** This method is useful on devices where dragging may be uncomfortable.

### 6.3 Planning Rules

MindFlow automatically applies three validations every time you try to plan a task, whether by drag or by the calendar button:

| Rule | Description |
|---|---|
| **Estimated time required** | The task must have an estimated time greater than 0 minutes. If it does not, you must edit the task and assign a duration before planning it. |
| **Non-Negotiable limit** | Each day allows a maximum of **3 Non-Negotiable tasks**. If the day already has 3, the action is blocked. |
| **8-hour daily limit** | The sum of estimated times for all tasks planned in a day cannot exceed **8 hours (480 minutes)**. The warning shows the time already planned, the new task's time, and the resulting total. |

Validation notices appear as an orange banner at the top of the screen and close automatically after a few seconds.

### 6.4 Task Cards in the Weekly View

![Weekly view with task cards](images/Planned%20week_es.png)

Each planned task is shown as a card in its day's column. The visual elements are:

| Element | Meaning |
|---|---|
| **Green left border** | Task In Progress. |
| **Yellow left border** | Task Paused. |
| **Blue (brand) left border** | Task Completed. |
| **Gray/white left border** | Task Pending. |
| **Orange dot** | The task is Non-Negotiable. |
| **Time (right corner)** | Completed: actual time spent (e.g., `1h 15m`). Pending/Paused: estimated time in gray (e.g., `45m`). |

**Hover tooltip:**

Hovering over a card (or pressing and holding on mobile for 500 ms) shows a floating panel with: status badge with icon, full task title, description (if any, clamped to 3 lines), priority badge, Non-Negotiable badge (if applicable), category dot + name, and a breakdown of estimated vs actual time.

### 6.5 Navigate Between Weeks

At the top of the weekly view you will find the navigation controls:

- **← Previous week** — goes back 7 days.
- **Current week** — returns immediately to the current week.
- **Next week →** — advances 7 days.

Below each day, a stats line shows the task count, total estimated time, and the number of Non-Negotiable tasks for that day.

---

## 7. Focus Mode

Focus Mode is the core of MindFlow. It activates a timer linked to a specific task and records the actual time invested, continuously syncing with the server via a heartbeat system.

### 7.1 Smart Pick — Intelligent Selection

![Smart Pick panel](images/Smart%20pick_es.png)

Smart Pick analyzes your available capacity for the day and suggests which task to work on next. Only tasks for which you have enough time are shown.

1. Click the **Smart Pick** ⚡ button (upper-right corner of the Dashboard).
2. A side panel opens with candidate tasks ordered by the following priority:

| Group | Task type |
|---|---|
| **1st — Paused** | Tasks you were already working on and left paused. Shown with the yellow badge **⏸ Paused**. |
| **2nd — Today pending** | Tasks planned for today with *Pending* status. |
| **3rd — In progress** | Tasks with *In Progress* status (started in another session). |
| **4th — Inbox** | Tasks with no assigned date, if you still have available capacity. |
| **5th — Overdue** | Tasks from previous days still pending. |

Within each group, tasks are ordered by: **Non-Negotiable first**, then priority **High → Medium → Low**, then by creation date.

**Day capacity bar:**

The panel header shows a bar with the minutes already planned, the minutes available, and the usage percentage. The text appears in **green** if minutes are available, or **red** if the day is at capacity.

3. Click on the task you want to work on to immediately start Focus Mode.

> **Note:** If the selected task has no estimated time, a yellow form will appear asking how many minutes you need before starting the session. The maximum available is calculated automatically based on your remaining capacity.

> **Tip:** If you have already completed all your planned tasks but still have time available, Smart Pick will suggest Inbox tasks. Selecting one will automatically assign it to today.

### 7.2 Start a Focus Session

![Focus Mode active](images/Focus%20mode_es.png)

When you select a task, the timer window opens with:

- The **task title** in the header.
- The **timer** starting automatically (hours:minutes:seconds).
- A **green status indicator** *"In progress"* when the session is active.
- The **browser tab title** updating with elapsed time, for example: `⏱ 12:34 — MindFlow`.

Buttons available during an active session:

| Button | Action |
|---|---|
| **Pause** | Stops the timer temporarily. |
| **Stop** | Opens the session close form. |
| **Complete** | Shortcut to mark the task as finished. |
| **×** | Closes the timer with confirmation if the session is active. |

### 7.3 Pause and Resume

![Focus Mode paused](images/Focus%20mode%20paused_es.png)

- Click **Pause** to stop the timer temporarily. The status indicator changes to yellow *"Paused"*.
- Click **Resume** to continue from exactly where you left off.

Time while the session is paused is **not counted** as productive focus time.

### 7.4 Complete a Task

![Session close form](images/Task%20survey_es.png)

When you finish your work:

1. Click **Complete** (green button) or **Stop**.
2. The close form opens with the following fields:
   - **Cognitive load** — how mentally demanding the task was (scale 1–5: Very low / Low / Medium / High / Very high).
   - **Satisfaction** — how well you felt during the work (scale 1–5: Very low / Low / Medium / High / Very high).
   - **Note** *(optional)* — any observation about interruptions or the state of the session.
3. Toggle **Mark as completed** if you want to permanently close the task.
4. Click **Stop** to confirm.

The task is marked as **Completed** and the actual time invested is recorded in your Insights metrics. Cognitive load and satisfaction feed the **flow map** in the Insights page.

> **Tip:** Filling in the cognitive load and satisfaction survey is key to making the flow map provide useful insights about your work patterns.

### 7.5 Close Without Completing

If you need to interrupt work without finishing the task:

1. Click the **×** icon (upper-right corner of the timer).
2. If the session was active (not paused), a confirmation dialog appears with two options:
   - **Keep working** — dismisses the close action and resumes the session from the current point.
   - **Pause and close** — saves all time worked, changes the task status to *Paused*, and closes the timer.
3. If the session was already paused, the timer closes directly.

> **Important:** Time worked is **always recorded**, whether the task ends up paused or completed. The paused task will be available in Smart Pick next time, appearing first (group 1).

### 7.6 Inactivity Warnings

MindFlow continuously monitors user activity during an active session. The system considers you inactive if there is no interaction (mouse, keyboard, or touch) for a certain time, or if the tab loses focus.

| Time without activity | System action |
|---|---|
| **10 minutes** | An orange warning is sent: *"Still there? You've been inactive for 10 minutes."* (sent only once per inactivity period). |
| **12 minutes** | The session is **automatically paused** (AUTO_PAUSE). The timer stops and the status changes to *Paused*. |

![Inactivity warning](images/Focus%20mode%20Nudge%20by%20inactivity_es.png)

![Session auto-paused by inactivity](images/Focus%20mode%20paused%20by%20inactivity_es.png)

Any interaction with the interface resets the inactivity counter. If the server applies the auto-pause while the browser was in the background, the frontend detects the change on the next heartbeat and syncs the status.

---

## 8. Gamification

MindFlow includes a progression system to motivate consistency in your work.

### 8.1 XP and Levels

Every completed task earns **experience points (XP)**. Accumulating enough XP raises your level.

**Level table:**

| Level | Name |
|---|---|
| 1 | Beginner |
| 2 | Apprentice |
| 3 | Consistent |
| 4 | Focused |
| 5 | Concentrated |
| 6 | Disciplined |
| 7 | Persistent |
| 8 | Advanced |
| 9 | Expert |
| 10 | Master |

**When you level up**, a celebration modal appears with:
- Animated trophy icon 🏆 with spring animation.
- **"Level up!"** text in brand color.
- Your new level and level name.
- Confetti animation in three waves from different angles.
- **Close** button to dismiss.

**When you level down**, a warning modal appears with:
- Animated down-arrow icon 📉.
- **"Level down"** text in orange.
- Your new level and level name, with a motivational message.
- **Close** button (orange).

### 8.2 Daily Streak

The streak counts **consecutive days** on which you have completed at least one task.

- Shown as an orange badge with the 🔥 icon both in the **navigation bar** (header) and the **XP bar** on the dashboard.
- The number indicates accumulated days (e.g., *🔥 7*).
- The streak increments automatically when you complete the first task of the day.

### 8.3 Penalties

The system applies XP penalties in two situations:

| Situation | Penalty |
|---|---|
| **Streak broken** | **10 XP** are deducted if a day passes without completing any task. The notice appears in the dashboard on the next access. |
| **Non-Negotiable tasks not completed** | At the end of the day, if any task marked as Non-Negotiable was not completed, an additional XP penalty is applied. If it causes a level drop, the *"Level down"* modal appears. |

---

## 9. Insights (Analytics)

![Insights page](images/Insights_es.png)

The Insights page shows metrics about your productivity and focus quality. Access it from the **Insights** link (chart icon) in the header.

### 9.1 Summary Cards

Four cards with cumulative metrics from all your activity in MindFlow:

| Card | What it measures |
|---|---|
| **Total tasks** | Total number of tasks created since your account began. |
| **Completed** | Number of tasks marked as completed. |
| **Completion rate** | Percentage of tasks completed out of the total created. |
| **Focus time** | Total time recorded in Focus Mode sessions, including sessions closed without completing the task. |

Additionally, the cards display your **current level**, **accumulated XP**, and **active streak**.

### 9.2 Intention vs Reality

Two bar charts covering the **last 4 weeks** that compare what you planned with what you actually did.

**Task chart:**

| Bar | Meaning |
|---|---|
| **Light blue** — Planned | Number of tasks you assigned to that week (your intention). |
| **Dark blue** — Completed | Number of tasks you actually finished. |

**Minutes chart:**

| Bar | Meaning |
|---|---|
| **Light violet** — Est. min | Sum of estimated times for all tasks in the week. |
| **Dark violet** — Actual min | Sum of actual time invested in Focus Mode sessions that week. |

**Interactivity:**

- Hover over a bar to see the exact detail for that week in a tooltip.
- **Click on a bar** to open a modal with the corresponding task list:
  - Click *Planned* → lists all tasks for that week.
  - Click *Completed* → lists only completed tasks.
  - Click *Est. min* → lists tasks with an estimated time.
  - Click *Actual min* → lists tasks with Focus Mode time recorded.

The modal shows for each task: title, status (with color badge), estimated time, and actual time invested.

### 9.3 Focus Quality — Flow Map

This section maps your Focus Mode sessions across two subjective dimensions you recorded when closing each session: **cognitive load** (horizontal axis) and **satisfaction** (vertical axis).

The plane is divided into four quadrants:

| Quadrant | Condition | Meaning |
|---|---|---|
| **Flow** | High load · High satisfaction | Ideal zone: challenging and rewarding work. |
| **Easy** | Low load · High satisfaction | Simple and enjoyable tasks; consider adding more challenge. |
| **Drained** | High load · Low satisfaction | Demanding work with low wellbeing; review your workload. |
| **Disconnected** | Low load · Low satisfaction | No challenge or motivation; consider restructuring those tasks. |

Each quadrant shows:
- Percentage of sessions that fell in that quadrant.
- Average focus time per session in that quadrant.
- Average cognitive load and average wellbeing indicators.

**Click on any quadrant** to open a modal with the list of sessions in that quadrant, including the task title, focus time, cognitive load, and satisfaction recorded.

> **Note:** This section requires at least one Focus Mode session with recorded metrics. Data reflects the **last 4 weeks**.

### 9.4 Category Distribution

Donut chart and listing showing how many tasks you completed in each category and how much focus time you dedicated to each.

**Center of the donut chart:** shows the total number of completed tasks and total focus time.

**Category list:** ordered from most to fewest tasks completed. For each category:
- Color identification dot.
- Category name.
- Accumulated focus time.
- Percentage of total.
- Proportional progress bar.

**Interactivity:**

- **Click on a donut slice** → opens a modal with the completed tasks in that category.
- **Click on a row in the list** → opens the same modal.

The modal shows for each task: title, status, estimated time, and actual time invested.

### 9.5 Incomplete Tasks

This section, located at the bottom of the Insights page, shows all your tasks that have not yet been finished: those with *In Progress*, *Paused*, or *Pending* status.

**Status filters:**

Click the filter chips to see only the tasks in the status you are interested in:

| Chip | What it shows |
|---|---|
| **All** | All incomplete tasks (the number on the chip indicates the total). |
| **In progress** | Tasks with an active or started Focus Mode session. |
| **Paused** | Tasks you worked on and left paused (appear first in Smart Pick). |
| **Pending** | Planned tasks that have not yet been started. |

**Information for each task:**

- **Priority dot** (left): red = High, yellow = Medium, green = Low.
- **Title** and *NN* badge if Non-Negotiable.
- **Category** (color dot + name), assigned week, estimated time, and actual time invested.
- **Status badge** (right): background color based on status.

If there are no incomplete tasks, the section shows *"No pending tasks"*.

> **Tip:** Review this section periodically to identify forgotten or stalled tasks and re-plan or close them.

---

## 10. Preferences

### 10.1 Dark Mode

Click the **sun ☀️** (light mode) or **moon 🌙** (dark mode) icon at the far right of the header to toggle between both themes. The preference is automatically saved in your browser and persists between sessions.

### 10.2 Language

![Language selector](images/Language%20selector_es.png)

MindFlow is available in three languages:

| Code | Language |
|---|---|
| 🇪🇸 ES | Español |
| 🇬🇧 EN | English |
| 🇫🇷 FR | Français |

To change the language:

1. Click the **language selector** (shows the current language flag and code) in the header.
2. Select the desired language from the dropdown menu.

The change applies immediately to the entire interface. The URL reflects the active language (e.g., `/en/dashboard`, `/es/dashboard`).

---

## 11. Quick Reference

### Shortcuts and Key Flows

| Action | How to do it |
|---|---|
| Add a quick task | *Quick Capture* field → Enter |
| Edit a task | Click on the task in the Inbox or weekly view |
| Plan a task | Drag from Inbox to desired day, or use the 📅 button |
| Start focus | Smart Pick ⚡ → select task |
| Resume a paused task | Smart Pick ⚡ → appears first in list (⏸ badge) |
| Pause session | **Pause** button in the timer |
| Complete a task | **Complete** button → fill in metrics → **Stop** |
| Close without completing | **×** button → **Pause and close** |
| View incomplete tasks | **Insights** link → *Incomplete tasks* section |
| View chart details | Click on bar, donut slice, or quadrant in Insights |
| Resume overdue task | *Overdue Tasks* panel → **Defer** button |
| Change language | Flag selector in the header |
| Toggle dark mode | ☀️ / 🌙 icon in the header |
| Sign out | **Sign out** button in the header |

### System Limits

| Parameter | Value |
|---|---|
| Maximum Non-Negotiable tasks per day | 3 |
| Daily planned time limit | 8 hours (480 min) |
| Maximum time per task | 8 hours (480 min) |
| Inactivity time before warning | 10 minutes |
| Inactivity time before auto-pause | 12 minutes |
| Sync heartbeat frequency | Every 30 seconds |
| Sessions in the flow map | Last 4 weeks |
| Weeks in Intention vs Reality | Last 4 weeks |
| Available levels | 10 |
| System categories | 8 (not customizable in v1.2) |

### Frequently Asked Questions

**Does time count if I close the session without completing the task?**  
Yes. Using the **Pause and close** button records the time worked even if the task remains paused. Time is also preserved if the browser closes unexpectedly: the server detects inactivity, auto-pauses the session, and keeps the accumulated time.

**What happens if I lose internet during a focus session?**  
The local timer keeps running. The heartbeat system retries synchronization when the connection is restored. If the disconnection lasts more than 12 minutes, the server will have auto-paused the session; once reconnected, the frontend detects the actual state and reflects it on screen.

**Can I plan tasks for past dates?**  
Yes, you can navigate to previous weeks. Dragging tasks is only available for the current week. Insights metrics use Focus Mode data regardless of the planned week.

**What happens if I exceed the 8-hour limit when editing an already planned task?**  
The edit panel validates the limit in real time and shows a red error message indicating the time already committed for that day and the resulting total. You cannot save until you correct the estimated time.

**Can the categories be customized?**  
In this version, the 8 categories are system categories and cannot be modified or extended.

**Why doesn't my task appear in Smart Pick?**  
Smart Pick only shows tasks for which you have available capacity today. If your day is already committed with 480 planned minutes, no more suggestions will appear. Free up time by removing or reducing tasks for the day so Smart Pick can suggest candidates again.

**What does the flow map mean and why don't I see data?**  
The flow map requires that you have closed Focus Mode sessions while recording cognitive load and satisfaction values. If you always skip that form when finishing a session, the chart will have no data. Try filling in both sliders the next time you close a session.

**Can I use MindFlow on my phone?**  
Yes. The interface is fully responsive. On small screens, the header reorganizes into two rows to keep all controls accessible.

---

*User Manual generated for MindFlow v1.2 — April 2026*
