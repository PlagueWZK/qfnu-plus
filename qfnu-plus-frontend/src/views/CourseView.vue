<script setup>
import { ref, computed, onMounted } from 'vue'
import { get } from '../api/index.js'
import { studentInfo as sharedInfo } from '../stores/student.js'

const courseTable = ref(null)
const loading = ref(true)
const error = ref('')
const termInput = ref('')
const weekInput = ref(1)
const queryKey = ref(0)  // bump to force full re-render

const DAYS = ['星期一', '星期二', '星期三', '星期四', '星期五', '星期六', '星期日']
const DAY_SHORT = ['周一','周二','周三','周四','周五','周六','周日']

// ── term list from student id + today ──
const termOptions = computed(() => {
  const sid = sharedInfo.value?.studentId ?? ''
  const ey = parseInt(sid.substring(0, 4)) || new Date().getFullYear()
  const now = new Date()
  const cy = now.getFullYear(); const cm = now.getMonth() + 1
  let maxStart, maxIndex
  if (cm >= 6) { maxStart = cy;     maxIndex = 1 }
  else         { maxStart = cy - 1; maxIndex = 3 }
  const list = []
  for (let y = ey; y <= maxStart; y++) {
    const limit = (y === maxStart) ? maxIndex : 3
    for (let t = 1; t <= limit; t++)
      list.push({ label: `${y}-${y+1} 第${t}学期`, value: `${y}-${y+1}-${t}` })
  }
  return list
})

const weekOptions = computed(() => Array.from({length:20}, (_,i) => i+1))

onMounted(async () => {
  // 确保学生信息已加载（用于推导学期范围）
  if (!sharedInfo.value) {
    try { sharedInfo.value = await get('/api/v1/info/student') } catch {}
  }
  fetchCurrent()
})

async function fetchCurrent() {
  loading.value = true; error.value = ''
  try {
    const res = await get('/api/v1/info/courses')
    applyResult(res)
  } catch (e) { error.value = e.message }
  finally { loading.value = false }
}

async function doSearch() {
  if (!termInput.value) return
  loading.value = true; error.value = ''
  try {
    const res = await get(`/api/v1/info/courses/${encodeURIComponent(termInput.value)}/${weekInput.value}`)
    applyResult(res)
  } catch (e) { error.value = e.message }
  finally { loading.value = false }
}

function applyResult(res) {
  courseTable.value = res
  if (res?.term) {
    const t = res.term
    termInput.value = typeof t === 'string' ? t : `${t.startYear}-${t.endYear}-${t.termIndex}`
  }
  if (res?.week > 0) weekInput.value = res.week
  queryKey.value++
}

// ── display state ──
const state = computed(() => {
  if (loading.value) return 'loading'
  if (error.value) return 'error'
  if (!courseTable.value?.courses?.length) return 'empty'
  return 'ok'
})

// ── computed display data ──
const byDay = computed(() => {
  const ct = courseTable.value; if (!ct?.courses) return []
  const g = {}
  for (const c of ct.courses) {
    const k = c.weekday ?? '未知'
    if (!g[k]) g[k] = []
    g[k].push(c)
  }
  return DAYS.filter(d => g[d]).map((d,i) => ({ label: d, short: DAY_SHORT[i]||d, courses: g[d] }))
})

const SLOT_ROWS = [
  { key: 'S01S02', label: '1-2' }, { key: 'S03S04', label: '3-4' },
  { key: 'S05S06', label: '5-6' }, { key: 'S07S08', label: '7-8' },
  { key: 'S09S10', label: '9-10' },{ key: 'S11S12', label: '11-12' },
]

function slotRowKey(c) {
  const ps = secStart(c.section)
  if (ps<=2) return 'S01S02'; if (ps<=4) return 'S03S04'
  if (ps<=6) return 'S05S06'; if (ps<=8) return 'S07S08'
  if (ps<=10) return 'S09S10'; if (ps<=12) return 'S11S12'
  return 'S99'
}

const timetableCells = computed(() => {
  const map = {}
  for (const c of (courseTable.value?.courses ?? [])) {
    const row = slotRowKey(c); const col = c.weekday ?? ''
    if (row==='S99' || !col) continue
    const k = `${row}|${col}`; if (!map[k]) map[k] = []; map[k].push(c)
  }
  return map
})

// ── formatters (handle both old object and new string formats) ──
function pnum(s) { return parseInt((s??'').replace(/\D/g,'')) || 0 }
function fmtTerm(t) {
  if (!t) return ''
  return typeof t === 'string' ? t : `${t.startYear}-${t.endYear}-${t.termIndex}`
}
function fmtWeeks(w) {
  if (!w) return ''
  if (typeof w === 'string') return w + '周'
  if (!w.weeks?.length) return ''
  const arr=w.weeks, r=[]; let s=arr[0], e=arr[0]
  for (let i=1;i<arr.length;i++) {
    if (arr[i]===e+1){e=arr[i];continue}
    r.push(s===e?`${s}`:`${s}-${e}`); s=e=arr[i]
  }
  r.push(s===e?`${s}`:`${s}-${e}`); return r.join(',')+'周'
}

// section: string "[03-04]" or object {start:"S03",end:"S04"}
function secStart(s) {
  if (!s) return 0
  if (typeof s === 'string') { const m=s.match(/(\d+)/); return m?+m[1]:0 }
  return pnum(s.start)
}
function secEnd(s) {
  if (!s) return 0
  if (typeof s === 'string') { const m=s.match(/(\d+)-(\d+)/); return m?+m[2]:secStart(s) }
  return pnum(s.end)
}
function slotLabel(c) {
  const a=secStart(c.section), b=secEnd(c.section)
  return a===b?`${a}节`:`${a}-${b}节`
}

const COURSE_COLORS = [
  ['#EBF4FF','#1E40AF'],['#FEF3C7','#92400E'],['#D1FAE5','#065F46'],
  ['#FCE7F3','#9D174D'],['#EDE9FE','#5B21B6'],['#FEE2E2','#991B1B'],
  ['#E0F2FE','#0C4A6E'],['#FFF7ED','#9A3412'],
]
function courseColor(name) {
  let h=0; for(let i=0;i<name.length;i++) h=((h<<5)-h)+name.charCodeAt(i)
  return COURSE_COLORS[Math.abs(h)%COURSE_COLORS.length]
}
</script>

<template>
  <div>
    <div class="page-header"><h1>课表查询</h1></div>

    <!-- ── Filter bar ── -->
    <div class="filter-bar">
      <label class="filter-field">
        <span class="fl">学期</span>
        <select v-model="termInput" class="fi">
          <option value="" disabled>选择学期</option>
          <option v-for="t in termOptions" :key="t.value" :value="t.value">{{ t.label }}</option>
        </select>
      </label>
      <label class="filter-field filter-week">
        <span class="fl">周次</span>
        <select v-model="weekInput" class="fi">
          <option v-for="w in weekOptions" :key="w" :value="w">第 {{ w }} 周</option>
        </select>
      </label>
      <button class="btn-search" @click="doSearch" :disabled="loading">查询</button>
    </div>

    <!-- ── Result header ── -->
    <div v-if="courseTable && !loading" class="result-header">
      第 {{ courseTable.week || '—' }} 周 · {{ fmtTerm(courseTable.term) }}
      <span v-if="courseTable.note" class="result-note"> · {{ courseTable.note }}</span>
    </div>

    <!-- ── States ── -->
    <div v-if="state==='loading'" class="state-box"><div class="loader"></div><p>加载中…</p></div>
    <div v-else-if="state==='error'" class="state-box"><p class="state-error">{{ error }}</p><button class="btn-retry" @click="fetchCurrent">重试</button></div>
    <div v-else-if="state==='empty'" class="empty">该学期暂无课表数据</div>

    <!-- ── Timetable (data ok) ── -->
    <template v-else>
      <!-- Desktop grid -->
      <div :key="'tt-'+queryKey" class="timetable">
        <table>
          <thead>
            <tr>
              <th class="corner">节次</th>
              <th v-for="(d,i) in DAYS" :key="d" class="day-head">{{ DAY_SHORT[i] }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in SLOT_ROWS" :key="row.key" class="slot-row">
              <td class="slot-label">{{ row.label }}</td>
              <td v-for="d in DAYS" :key="d" class="cell">
                <div
                  v-for="c in (timetableCells[`${row.key}|${d}`] ?? [])"
                  :key="c.courseName"
                  class="course-chip"
                  :style="{background:courseColor(c.courseName)[0], color:courseColor(c.courseName)[1]}"
                >
                  <div class="cn">{{ c.courseName }}</div>
                  <div class="ci">{{ c.teacher }}</div>
                  <div class="ci">{{ c.location }}</div>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Mobile stacked -->
      <div class="mobile-list">
        <div v-for="day in byDay" :key="day.label" class="day-group">
          <h2 class="day-label">{{ day.short }} · {{ day.label }}</h2>
          <div class="card">
            <div v-for="c in day.courses" :key="c.courseName + c.section?.start" class="course-item">
              <div class="ci-left"><span class="ci-section">{{ slotLabel(c) }}</span></div>
              <div class="ci-body">
                <div class="ci-name">{{ c.courseName }}</div>
                <div class="ci-meta">
                  <span v-if="c.location">📍 {{ c.location }}</span>
                  <span v-if="c.teacher">👤 {{ c.teacher }}</span>
                </div>
                <div v-if="c.weeks" class="ci-weeks">📆 {{ fmtWeeks(c.weeks) }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
/* ── page ── */
.page-header { margin-bottom: 16px; }
.page-header h1 { font-size: 20px; font-weight: 700; color: var(--ink); }

/* ── filter ── */
.filter-bar {
  display: flex; align-items: flex-end; gap: 10px;
  padding: 16px; background: var(--surface);
  border-radius: var(--radius-md); border: 1px solid var(--border);
  box-shadow: var(--card-shadow); margin-bottom: 16px;
}
.filter-field { display: flex; flex-direction: column; gap: 4px; flex: 1; min-width: 0; }
.filter-week { flex: 0 0 100px; }
.fl { font-size: 12px; font-weight: 500; color: var(--ink-muted); letter-spacing: 0.5px; }
.fi {
  width: 100%; height: 40px; padding: 0 10px;
  border: 1px solid var(--border); border-radius: var(--radius-sm);
  background: var(--paper); color: var(--ink); font-size: 14px;
  font-family: inherit; outline: none; transition: border 0.2s; -webkit-appearance: none;
}
.fi:focus { border-color: var(--ink-light); }
.btn-search {
  flex-shrink: 0; height: 40px; padding: 0 20px;
  background: var(--seal); color: #fff; border: none;
  border-radius: var(--radius-sm); font-size: 14px; font-weight: 600;
  font-family: inherit; cursor: pointer; transition: background 0.2s;
}
.btn-search:hover:not(:disabled) { background: var(--seal-hover); }
.btn-search:disabled { opacity: 0.6; cursor: not-allowed; }

.result-header { font-size: 14px; color: var(--ink-muted); margin-bottom: 14px; }
.result-note { color: var(--ink-muted); }

/* ── states ── */
.state-box { display: flex; flex-direction: column; align-items: center; gap: 16px;
  padding: 64px 0; color: var(--ink-muted); font-size: 15px; }
.state-error { color: var(--seal); font-size: 14px; text-align: center; max-width: 280px; line-height: 1.6; }
.btn-retry { padding: 8px 24px; background: var(--surface); color: var(--ink);
  border: 1px solid var(--border); border-radius: var(--radius-sm); font-size: 14px; cursor: pointer; }
.btn-retry:hover { background: var(--paper); }
.loader { width: 24px; height: 24px; border: 2px solid var(--border);
  border-top-color: var(--ink-muted); border-radius: 50%; animation: spin 0.7s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }
.empty { text-align: center; padding: 64px 0; color: var(--ink-muted); font-size: 14px; }

/* ═══════════ timetable ═══════════ */
.timetable { display: none; }

@media (min-width: 768px) {
  .timetable { display: block; overflow-x: auto; -webkit-overflow-scrolling: touch; }
  .timetable table {
    width: 100%; min-width: 700px; border-collapse: separate; border-spacing: 0;
    background: var(--surface); border-radius: var(--radius-md);
    box-shadow: var(--card-shadow); border: 1px solid var(--border);
    overflow: hidden; table-layout: fixed;
  }
  .timetable thead th {
    padding: 12px 4px; font-size: 13px; font-weight: 600; color: var(--ink-light);
    text-align: center; background: var(--paper); border-bottom: 1px solid var(--border);
  }
  .timetable .corner { width: 52px; font-size: 12px; color: var(--ink-muted); font-weight: 400; border-right: 1px solid var(--border); }
  .timetable .day-head { border-right: 1px solid var(--border); }
  .timetable .day-head:last-child { border-right: none; }
  .timetable .slot-row td { vertical-align: top; }
  .timetable .slot-label { width: 52px; text-align: center; padding: 8px 4px;
    font-size: 12px; color: var(--ink-muted); border-right: 1px solid var(--border);
    border-bottom: 1px solid var(--border); }
  .timetable .cell { padding: 4px; border-right: 1px solid var(--border);
    border-bottom: 1px solid var(--border); min-height: 60px; vertical-align: top; }
  .timetable .cell:last-child { border-right: none; }
  .timetable .slot-row:last-child .slot-label,
  .timetable .slot-row:last-child .cell { border-bottom: none; }
  .course-chip { border-radius: 6px; padding: 6px 7px; margin-bottom: 3px; font-size: 12px; line-height: 1.45; }
  .cn { font-weight: 600; }
  .ci { opacity: 0.8; }
}

/* ═══════════ mobile stacked ═══════════ */
.mobile-list { display: block; }
@media (min-width: 768px) { .mobile-list { display: none; } }

.day-group { margin-bottom: 20px; }
.day-label { font-size: 15px; font-weight: 600; color: var(--ink-light); margin-bottom: 8px; padding-left: 4px; }

.card { background: var(--surface); border-radius: var(--radius-md);
  box-shadow: var(--card-shadow); border: 1px solid var(--border); overflow: hidden; }

.course-item { display: flex; padding: 14px 16px; border-bottom: 1px solid var(--border); gap: 12px; }
.course-item:last-child { border-bottom: none; }
.ci-left { flex-shrink: 0; display: flex; align-items: flex-start; padding-top: 2px; }
.ci-section { font-size: 12px; color: var(--ink-muted); background: var(--paper);
  padding: 2px 8px; border-radius: 4px; font-weight: 500; white-space: nowrap; }
.ci-body { flex: 1; min-width: 0; }
.ci-name { font-size: 15px; font-weight: 600; color: var(--ink); line-height: 1.3; margin-bottom: 4px; }
.ci-meta { display: flex; flex-wrap: wrap; gap: 12px; font-size: 13px; color: var(--ink-muted); margin-bottom: 2px; }
.ci-weeks { font-size: 12px; color: var(--ink-muted); margin-top: 2px; opacity: 0.85; }

@media (min-width: 640px) { .course-item { padding: 16px 20px; } }
</style>
