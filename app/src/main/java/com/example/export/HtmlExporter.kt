package com.example.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.model.GoalEntity
import com.example.data.model.TaskEntity
import com.example.data.model.UserProfile
import com.example.ui.theme.paletteSpecFor
import java.io.File

object HtmlExporter {

    fun generateStandaloneHtml(
        profile: UserProfile,
        goals: List<GoalEntity>,
        tasks: List<TaskEntity>
    ): String {
        val p = paletteSpecFor(profile.paletteId)
        val stateJson = buildStateJson(profile, goals, tasks)

        return """<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0" />
<title>${escapeHtml(profile.userName)} · Horizon 2027</title>
<style>
:root {
  --bg: ${p.hexBg};
  --surface: ${p.hexSurface};
  --surface-alt: ${p.hexSurfaceAlt};
  --ink: ${p.hexInk};
  --muted: ${p.hexMuted};
  --primary: ${p.hexPrimary};
  --primary-soft: ${p.hexPrimarySoft};
  --secondary: ${p.hexSecondary};
  --accent: ${p.hexAccent};
  --border: ${p.hexBorder};
  --radius: 18px;
}
* { box-sizing: border-box; margin: 0; padding: 0; }
body {
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
  background: var(--bg);
  color: var(--ink);
  line-height: 1.45;
  padding-bottom: 92px;
}
.container { max-width: 720px; margin: 0 auto; padding: 18px 16px; }
header.hero {
  background: linear-gradient(135deg, var(--primary) 0%, var(--secondary) 100%);
  color: #fff;
  padding: 24px 20px;
  border-radius: 24px;
  margin-bottom: 18px;
}
header.hero .eyebrow {
  font-size: 11px; letter-spacing: .12em; text-transform: uppercase; opacity: .88; font-weight: 700;
}
header.hero h1 {
  font-family: Georgia, "Times New Roman", serif;
  font-size: 28px; margin: 6px 0 10px; line-height: 1.15;
}
header.hero .meta { display: flex; flex-wrap: wrap; gap: 8px; font-size: 12px; opacity: .94; }
.pill {
  display: inline-flex; align-items: center; gap: 5px;
  padding: 4px 10px; border-radius: 999px; font-size: 11px; font-weight: 600;
  background: rgba(255,255,255,.18);
}
.banner {
  background: var(--surface); border: 1px solid var(--border);
  border-radius: var(--radius); padding: 14px 16px; margin-bottom: 14px;
  display: flex; justify-content: space-between; align-items: center; gap: 12px; flex-wrap: wrap;
}
.banner.warn { background: var(--primary-soft); border-color: var(--primary); }
.banner h3 { font-size: 14px; margin-bottom: 2px; }
.banner p { font-size: 12px; color: var(--muted); }
.card {
  background: var(--surface); border: 1px solid var(--border);
  border-radius: var(--radius); padding: 16px; margin-bottom: 12px;
}
.goal-header { display: flex; justify-content: space-between; align-items: flex-start; gap: 10px; }
.goal-title { font-family: Georgia, serif; font-size: 19px; line-height: 1.2; margin: 4px 0; }
.badge {
  display: inline-block; font-size: 10px; text-transform: uppercase; letter-spacing: .08em;
  font-weight: 700; padding: 3px 8px; border-radius: 999px;
  background: var(--primary-soft); color: var(--primary);
}
.badge.postponed { background: var(--surface-alt); color: var(--muted); }
.progress-track {
  height: 7px; border-radius: 999px; background: var(--surface-alt); overflow: hidden; margin: 10px 0;
}
.progress-fill { height: 100%; background: var(--primary); border-radius: 999px; transition: width .25s ease; }
.quarters { display: grid; grid-template-columns: 1fr; gap: 8px; margin-top: 10px; }
.q-item {
  display: flex; gap: 10px; align-items: flex-start; padding: 9px 10px;
  border-radius: 12px; background: var(--surface-alt); cursor: pointer; font-size: 13px;
}
.q-item input { margin-top: 3px; width: 17px; height: 17px; accent-color: var(--primary); }
.q-item.done span { text-decoration: line-through; color: var(--muted); }
.task {
  display: flex; align-items: flex-start; gap: 12px; padding: 13px 14px;
  background: var(--surface); border: 1px solid var(--border); border-radius: 15px; margin-bottom: 10px;
}
.task.done { opacity: .68; }
.task input[type="checkbox"] {
  width: 21px; height: 21px; margin-top: 2px; flex-shrink: 0; accent-color: var(--primary); cursor: pointer;
}
.task-body { flex: 1; min-width: 0; }
.task-title { font-weight: 600; font-size: 14px; margin-bottom: 4px; }
.task.done .task-title { text-decoration: line-through; color: var(--muted); }
.fallback-box {
  margin-top: 6px; padding: 7px 10px; border-radius: 10px; font-size: 12px;
  background: var(--primary-soft); color: var(--ink);
}
.task-meta { display: flex; flex-wrap: wrap; gap: 6px; font-size: 11px; color: var(--muted); margin-top: 5px; }
.task-actions { display: flex; gap: 4px; }
button, .btn {
  border: none; cursor: pointer; font-weight: 600; font-size: 13px;
  border-radius: 12px; padding: 9px 14px; transition: opacity .15s;
}
button:active { opacity: .8; }
.btn-primary { background: var(--primary); color: #fff; }
.btn-soft { background: var(--surface-alt); color: var(--ink); }
.btn-icon { background: transparent; color: var(--muted); padding: 6px 8px; font-size: 12px; }
.week-tabs { display: flex; gap: 8px; overflow-x: auto; padding-bottom: 8px; margin-bottom: 12px; }
.week-tab {
  white-space: nowrap; padding: 8px 14px; border-radius: 999px;
  background: var(--surface); border: 1px solid var(--border); color: var(--ink); font-size: 13px;
}
.week-tab.active { background: var(--primary); color: #fff; border-color: var(--primary); }
.row { display: flex; justify-content: space-between; align-items: center; gap: 10px; flex-wrap: wrap; margin-bottom: 12px; }
.planner-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 10px; }
.planner-col { background: var(--surface); border: 1px solid var(--border); border-radius: 16px; padding: 12px; }
.planner-col h4 { font-size: 12px; text-transform: uppercase; letter-spacing: .08em; color: var(--primary); margin-bottom: 8px; }
.planner-chip { padding: 8px; border-radius: 10px; background: var(--surface-alt); margin-bottom: 8px; font-size: 12px; cursor: pointer; }
.planner-chip.done { text-decoration: line-through; opacity: .65; }
nav.bottom {
  position: fixed; bottom: 0; left: 0; right: 0; background: var(--surface);
  border-top: 1px solid var(--border); display: flex; justify-content: space-around; padding: 8px 8px calc(8px + env(safe-area-inset-bottom));
}
nav.bottom button {
  flex: 1; background: transparent; color: var(--muted); padding: 8px 6px; font-size: 12px; border-radius: 12px;
}
nav.bottom button.active { background: var(--primary-soft); color: var(--primary); }
dialog {
  border: 1px solid var(--border); border-radius: 20px; padding: 20px; width: min(92vw, 440px);
  background: var(--surface); color: var(--ink); margin: auto;
}
dialog::backdrop { background: rgba(0,0,0,.45); }
label.field { display: block; margin-bottom: 12px; font-size: 12px; font-weight: 600; }
label.field input, label.field select, label.field textarea {
  display: block; width: 100%; margin-top: 4px; padding: 9px 11px; border-radius: 10px;
  border: 1px solid var(--border); background: var(--bg); color: var(--ink); font-size: 14px;
}
.toast {
  position: fixed; bottom: 76px; left: 50%; transform: translateX(-50%);
  background: var(--ink); color: var(--bg); padding: 10px 16px; border-radius: 999px;
  font-size: 13px; display: none; z-index: 40;
}
.empty { text-align: center; padding: 30px 16px; color: var(--muted); font-size: 14px; }
</style>
</head>
<body>
<div class="container">
  <header class="hero">
    <div class="eyebrow">Horizon 2027 · Personal Vision Dashboard</div>
    <h1 id="heroTitle"></h1>
    <div class="meta">
      <span class="pill" id="heroWeek"></span>
      <span class="pill" id="heroBudget"></span>
      <span class="pill" id="heroProgress"></span>
    </div>
  </header>

  <main id="app"></main>
</div>

<nav class="bottom">
  <button id="nav-week" onclick="setTab('week')">This Week</button>
  <button id="nav-goals" onclick="setTab('goals')">2027 Goals</button>
  <button id="nav-four" onclick="setTab('four')">First 4 Weeks</button>
</nav>

<dialog id="taskDialog">
  <form method="dialog" id="taskForm">
    <h3 id="taskDialogTitle" style="font-family:Georgia,serif;margin-bottom:14px;">Edit Task</h3>
    <input type="hidden" id="tId" />
    <label class="field">Task title
      <input id="tTitle" required />
    </label>
    <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
      <label class="field">Week
        <input id="tWeek" type="number" min="1" max="52" required />
      </label>
      <label class="field">Minutes
        <input id="tMin" type="number" min="5" max="240" required />
      </label>
    </div>
    <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
      <label class="field">Suggested day
        <select id="tDay">
          <option>Mon</option><option>Tue</option><option>Wed</option>
          <option>Thu</option><option>Fri</option><option>Sat</option><option>Sun</option>
        </select>
      </label>
      <label class="field">Goal
        <select id="tGoal"></select>
      </label>
    </div>
    <label class="field">10-minute fallback (for busy days)
      <input id="tFallback" placeholder="Quick 10-minute version" />
    </label>
    <div class="row" style="margin-top:14px;margin-bottom:0;">
      <button type="button" class="btn-soft" id="tDeleteBtn" onclick="deleteEditingTask()">Delete</button>
      <div style="display:flex;gap:8px;">
        <button type="button" class="btn-soft" onclick="document.getElementById('taskDialog').close()">Cancel</button>
        <button type="button" class="btn-primary" onclick="saveTaskForm()">Save</button>
      </div>
    </div>
  </form>
</dialog>

<div class="toast" id="toast"></div>

<script>
const STORAGE_KEY = "horizon_2027_dashboard_v1";
const INITIAL_STATE = $stateJson;

let state = loadState();
let currentTab = "week";
let selectedWeek = state.profile.activeWeek || 1;
let goalsView = state.profile.layoutMode === "PLANNER" ? "planner" : "cards";

function loadState() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY);
    if (saved) {
      const parsed = JSON.parse(saved);
      if (parsed && Array.isArray(parsed.goals) && Array.isArray(parsed.tasks)) return parsed;
    }
  } catch (_) {}
  return JSON.parse(JSON.stringify(INITIAL_STATE));
}
function persist() {
  try { localStorage.setItem(STORAGE_KEY, JSON.stringify(state)); } catch (_) {}
}
function toast(msg) {
  const el = document.getElementById("toast");
  el.textContent = msg;
  el.style.display = "block";
  clearTimeout(window._t);
  window._t = setTimeout(() => { el.style.display = "none"; }, 2400);
}
function esc(str) {
  return String(str ?? "").replace(/[&<>"']/g, s => ({
    "&":"&amp;","<":"&lt;",">":"&gt;","\"":"&quot;","'":"&#39;"
  }[s]));
}
function setTab(tab) {
  currentTab = tab;
  render();
}
function toggleBusy() {
  state.profile.busyDayMode = !state.profile.busyDayMode;
  persist(); render();
}
function toggleTask(id) {
  const t = state.tasks.find(x => x.id === id);
  if (!t) return;
  t.isCompleted = !t.isCompleted;
  persist(); render();
}
function toggleQuarter(goalId, q) {
  const g = state.goals.find(x => x.id === goalId);
  if (!g) return;
  const k = "q" + q + "Done";
  g[k] = !g[k];
  persist(); render();
}
function togglePostpone(goalId) {
  const g = state.goals.find(x => x.id === goalId);
  if (!g) return;
  g.isPostponed = !g.isPostponed;
  persist(); render();
}
function moveUnfinished(week) {
  const target = Math.min(52, week + 1);
  let moved = 0;
  state.tasks.forEach(t => {
    if (t.weekNumber === week && !t.isCompleted) {
      t.weekNumber = target;
      t.isMovedFromPrevWeek = true;
      moved++;
    }
  });
  if (moved > 0) {
    state.profile.activeWeek = target;
    selectedWeek = target;
    persist();
    toast("Moved " + moved + " unfinished task(s) to Week " + target);
    render();
  } else {
    toast("All tasks completed — nothing to move!");
  }
}
function openTaskModal(id, defaultWeek) {
  const dlg = document.getElementById("taskDialog");
  const goalSel = document.getElementById("tGoal");
  goalSel.innerHTML = '<option value="">General</option>' +
    state.goals.map(g => '<option value="' + g.id + '">' + esc(g.title) + '</option>').join("");
  if (id == null) {
    document.getElementById("taskDialogTitle").textContent = "Add Task";
    document.getElementById("tId").value = "";
    document.getElementById("tTitle").value = "";
    document.getElementById("tWeek").value = defaultWeek || state.profile.activeWeek;
    document.getElementById("tMin").value = 30;
    document.getElementById("tDay").value = "Mon";
    document.getElementById("tGoal").value = state.goals[0] ? state.goals[0].id : "";
    document.getElementById("tFallback").value = "";
    document.getElementById("tDeleteBtn").style.visibility = "hidden";
  } else {
    const t = state.tasks.find(x => x.id === id);
    if (!t) return;
    document.getElementById("taskDialogTitle").textContent = "Edit Task";
    document.getElementById("tId").value = t.id;
    document.getElementById("tTitle").value = t.title;
    document.getElementById("tWeek").value = t.weekNumber;
    document.getElementById("tMin").value = t.estimatedMinutes;
    document.getElementById("tDay").value = t.suggestedDay || "Mon";
    document.getElementById("tGoal").value = t.goalId || "";
    document.getElementById("tFallback").value = t.tenMinFallback || "";
    document.getElementById("tDeleteBtn").style.visibility = "visible";
  }
  dlg.showModal();
}
function saveTaskForm() {
  const idStr = document.getElementById("tId").value;
  const title = document.getElementById("tTitle").value.trim();
  if (!title) return;
  const payload = {
    title,
    weekNumber: Math.max(1, Math.min(52, parseInt(document.getElementById("tWeek").value || "1", 10))),
    estimatedMinutes: Math.max(5, parseInt(document.getElementById("tMin").value || "30", 10)),
    suggestedDay: document.getElementById("tDay").value,
    goalId: document.getElementById("tGoal").value ? Number(document.getElementById("tGoal").value) : null,
    tenMinFallback: document.getElementById("tFallback").value.trim()
  };
  if (idStr) {
    const t = state.tasks.find(x => x.id === Number(idStr));
    if (t) Object.assign(t, payload);
  } else {
    const nextId = state.tasks.reduce((m, x) => Math.max(m, x.id), 0) + 1;
    state.tasks.push({ id: nextId, ...payload, isCompleted: false, isMovedFromPrevWeek: false });
  }
  document.getElementById("taskDialog").close();
  persist(); render();
}
function deleteEditingTask() {
  const idStr = document.getElementById("tId").value;
  if (!idStr) return;
  state.tasks = state.tasks.filter(x => x.id !== Number(idStr));
  document.getElementById("taskDialog").close();
  persist(); render();
}
function goalTitle(goalId) {
  const g = state.goals.find(x => x.id === goalId);
  return g ? g.title : "General";
}
function renderTaskHtml(t) {
  const showFallback = state.profile.busyDayMode && t.tenMinFallback;
  return '<div class="task ' + (t.isCompleted ? "done" : "") + '">' +
    '<input type="checkbox" ' + (t.isCompleted ? "checked" : "") + ' onchange="toggleTask(' + t.id + ')" />' +
    '<div class="task-body">' +
      '<div class="task-title">' + esc(t.title) + '</div>' +
      (showFallback ? '<div class="fallback-box"><strong>10-min fallback:</strong> ' + esc(t.tenMinFallback) + '</div>' : '') +
      '<div class="task-meta">' +
        '<span>' + esc(t.suggestedDay) + '</span>' +
        '<span>· ' + (state.profile.busyDayMode ? 10 : t.estimatedMinutes) + ' min</span>' +
        '<span>· ' + esc(goalTitle(t.goalId)) + '</span>' +
        (t.isMovedFromPrevWeek ? '<span class="badge">Moved</span>' : '') +
      '</div>' +
    '</div>' +
    '<div class="task-actions"><button class="btn-icon" onclick="openTaskModal(' + t.id + ')">Edit</button></div>' +
  '</div>';
}
function render() {
  document.getElementById("heroTitle").textContent = state.profile.userName;
  const activeGoals = state.goals.filter(g => !g.isPostponed);
  const plannedHrs = activeGoals.reduce((s, g) => s + Number(g.weeklyHours || 0), 0);
  const weekTasks = state.tasks.filter(t => t.weekNumber === state.profile.activeWeek);
  const doneCount = weekTasks.filter(t => t.isCompleted).length;

  document.getElementById("heroWeek").textContent = "Week " + state.profile.activeWeek;
  document.getElementById("heroBudget").textContent = plannedHrs.toFixed(1) + " / " + Number(state.profile.weeklyBudgetHours).toFixed(1) + " hrs/wk";
  document.getElementById("heroProgress").textContent = doneCount + " / " + weekTasks.length + " done";

  ["week","goals","four"].forEach(k => {
    document.getElementById("nav-" + k).className = currentTab === k ? "active" : "";
  });

  const app = document.getElementById("app");
  if (currentTab === "week") {
    const unfinished = weekTasks.filter(t => !t.isCompleted).length;
    const mins = weekTasks.reduce((s, t) => s + (state.profile.busyDayMode ? 10 : Number(t.estimatedMinutes || 0)), 0);
    app.innerHTML =
      '<div class="banner ' + (state.profile.busyDayMode ? "warn" : "") + '">' +
        '<div><h3>' + (state.profile.busyDayMode ? "10-Minute Fallback Mode ON" : "Busy day? Switch to 10-minute mode") + '</h3>' +
        '<p>' + esc(state.profile.safeguardTip) + '</p></div>' +
        '<button class="' + (state.profile.busyDayMode ? "btn-primary" : "btn-soft") + '" onclick="toggleBusy()">' +
        (state.profile.busyDayMode ? "Full Plan" : "10-Min Mode") + '</button>' +
      '</div>' +
      '<div class="row">' +
        '<div><h2 style="font-family:Georgia,serif;">This Week (Week ' + state.profile.activeWeek + ')</h2>' +
        '<p style="font-size:12px;color:var(--muted);">' + (mins / 60).toFixed(1) + ' hrs scheduled · ' + unfinished + ' left</p></div>' +
        '<div style="display:flex;gap:8px;">' +
          '<button class="btn-soft" onclick="moveUnfinished(' + state.profile.activeWeek + ')">Move unfinished →</button>' +
          '<button class="btn-primary" onclick="openTaskModal(null,' + state.profile.activeWeek + ')">+ Task</button>' +
        '</div>' +
      '</div>' +
      (weekTasks.length ? weekTasks.map(renderTaskHtml).join("") : '<div class="empty">No tasks scheduled for Week ' + state.profile.activeWeek + ' yet.</div>');
  } else if (currentTab === "goals") {
    const over = plannedHrs - state.profile.weeklyBudgetHours;
    let html = '';
    if (over > 0.05) {
      html += '<div class="banner warn"><div><h3>Over capacity by ' + over.toFixed(1) + ' hrs/week</h3>' +
        '<p>Postpone a lower-priority goal to protect your ' + Number(state.profile.weeklyBudgetHours).toFixed(1) + ' hrs/wk budget.</p></div></div>';
    }
    html += '<div class="row"><h2 style="font-family:Georgia,serif;">My 2027 Goals</h2>' +
      '<div style="display:flex;gap:6px;">' +
      '<button class="' + (goalsView === "cards" ? "btn-primary" : "btn-soft") + '" onclick="goalsView=\'cards\';render()">Cards</button>' +
      '<button class="' + (goalsView === "planner" ? "btn-primary" : "btn-soft") + '" onclick="goalsView=\'planner\';render()">Planner</button>' +
      '</div></div>';
    if (goalsView === "cards") {
      html += state.goals.map(g => {
        const doneQ = [g.q1Done, g.q2Done, g.q3Done, g.q4Done].filter(Boolean).length;
        return '<div class="card">' +
          '<div class="goal-header"><div>' +
            '<span class="badge ' + (g.isPostponed ? "postponed" : "") + '">' + esc(g.category) + ' · ' + (g.isPostponed ? "Postponed" : g.weeklyHours + "h/wk") + '</span>' +
            '<div class="goal-title">' + esc(g.title) + '</div>' +
            '<p style="font-size:12px;color:var(--muted);">Target: ' + esc(g.measurableTarget) + ' · Due ' + esc(g.deadline) + '</p>' +
          '</div>' +
          '<button class="btn-soft" onclick="togglePostpone(' + g.id + ')">' + (g.isPostponed ? "Activate" : "Postpone") + '</button></div>' +
          '<div class="progress-track"><div class="progress-fill" style="width:' + (doneQ * 25) + '%"></div></div>' +
          '<div class="quarters">' +
            [1,2,3,4].map(q => '<label class="q-item ' + (g["q"+q+"Done"] ? "done" : "") + '">' +
              '<input type="checkbox" ' + (g["q"+q+"Done"] ? "checked" : "") + ' onchange="toggleQuarter(' + g.id + ',' + q + ')" />' +
              '<span><strong>Q' + q + ':</strong> ' + esc(g["q"+q+"Milestone"]) + '</span></label>').join("") +
          '</div></div>';
      }).join("");
    } else {
      html += '<div class="planner-grid">' + [1,2,3,4].map(q =>
        '<div class="planner-col"><h4>Quarter ' + q + '</h4>' +
        state.goals.map(g =>
          '<div class="planner-chip ' + (g["q"+q+"Done"] ? "done" : "") + '" onclick="toggleQuarter(' + g.id + ',' + q + ')">' +
          '<strong>' + esc(g.title) + '</strong><br/>' + esc(g["q"+q+"Milestone"]) + '</div>'
        ).join("") + '</div>'
      ).join("") + '</div>';
    }
    app.innerHTML = html;
  } else {
    const weeks = [1,2,3,4];
    const wTasks = state.tasks.filter(t => t.weekNumber === selectedWeek);
    const wMins = wTasks.reduce((s, t) => s + Number(t.estimatedMinutes || 0), 0);
    app.innerHTML =
      '<div class="week-tabs">' + weeks.map(w =>
        '<button class="week-tab ' + (selectedWeek === w ? "active" : "") + '" onclick="selectedWeek=' + w + ';render()">Week ' + w + '</button>'
      ).join("") + '</div>' +
      '<div class="row"><div><h2 style="font-family:Georgia,serif;">My First Four Weeks · Week ' + selectedWeek + '</h2>' +
      '<p style="font-size:12px;color:var(--muted);">' + (wMins / 60).toFixed(1) + ' / ' + Number(state.profile.weeklyBudgetHours).toFixed(1) + ' hrs scheduled</p></div>' +
      '<div style="display:flex;gap:8px;">' +
      '<button class="btn-soft" onclick="moveUnfinished(' + selectedWeek + ')">Roll over →</button>' +
      '<button class="btn-primary" onclick="openTaskModal(null,' + selectedWeek + ')">+ Task</button></div></div>' +
      (wTasks.length ? wTasks.map(renderTaskHtml).join("") : '<div class="empty">No tasks in Week ' + selectedWeek + ' yet.</div>');
  }
}
render();
</script>
</body>
</html>"""
    }

    fun shareHtmlFile(context: Context, html: String, fileName: String = "horizon-2027-dashboard.html") {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, fileName)
        file.writeText(html, Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/html"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Horizon 2027 Vision Dashboard")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Horizon 2027 HTML"))
    }

    private fun buildStateJson(
        profile: UserProfile,
        goals: List<GoalEntity>,
        tasks: List<TaskEntity>
    ): String {
        val profileJson = """{
            "userName":${q(profile.userName)},
            "weeklyBudgetHours":${profile.weeklyBudgetHours},
            "activeWeek":${profile.activeWeek},
            "paletteId":${q(profile.paletteId.name)},
            "layoutMode":${q(profile.layoutMode.name)},
            "busyDayMode":${profile.busyDayMode},
            "startingContext":${q(profile.startingContext)},
            "derailmentTrigger":${q(profile.derailmentTrigger)},
            "safeguardTip":${q(profile.safeguardTip)}
        }"""

        val goalsJson = goals.joinToString(",", "[", "]") { g ->
            """{
                "id":${g.id},
                "title":${q(g.title)},
                "category":${q(g.category)},
                "measurableTarget":${q(g.measurableTarget)},
                "startingPoint":${q(g.startingPoint)},
                "deadline":${q(g.deadline)},
                "weeklyHours":${g.weeklyHours},
                "priorityRank":${g.priorityRank},
                "isPostponed":${g.isPostponed},
                "q1Milestone":${q(g.q1Milestone)},"q1Done":${g.q1Done},
                "q2Milestone":${q(g.q2Milestone)},"q2Done":${g.q2Done},
                "q3Milestone":${q(g.q3Milestone)},"q3Done":${g.q3Done},
                "q4Milestone":${q(g.q4Milestone)},"q4Done":${g.q4Done},
                "fallbackTenMin":${q(g.fallbackTenMin)}
            }"""
        }

        val tasksJson = tasks.joinToString(",", "[", "]") { t ->
            """{
                "id":${t.id},
                "goalId":${t.goalId ?: "null"},
                "title":${q(t.title)},
                "weekNumber":${t.weekNumber},
                "suggestedDay":${q(t.suggestedDay)},
                "estimatedMinutes":${t.estimatedMinutes},
                "tenMinFallback":${q(t.tenMinFallback)},
                "isCompleted":${t.isCompleted},
                "isMovedFromPrevWeek":${t.isMovedFromPrevWeek}
            }"""
        }

        return """{"profile":$profileJson,"goals":$goalsJson,"tasks":$tasksJson}"""
    }

    private fun q(value: String): String {
        val sb = StringBuilder("\"")
        value.forEach { c ->
            when (c) {
                '\\' -> sb.append("\\\\")
                '"' -> sb.append("\\\"")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                '<' -> sb.append("\\u003C")
                '>' -> sb.append("\\u003E")
                else -> sb.append(c)
            }
        }
        sb.append("\"")
        return sb.toString()
    }

    private fun escapeHtml(value: String): String =
        value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
}
