<script setup>
import { ref, computed, onMounted } from 'vue'
import { get } from '../api/index.js'
import { studentInfo as sharedInfo } from '../stores/student.js'

const report = ref(null)
const semester = ref('')
const nature = ref('')
const courseName = ref('')
const displayMode = ref('')
const loading = ref(true)
const error = ref('')

const G_COLORS = { '优':'#059669','良':'#2563EB','中':'#D97706','及格':'#6B7280','不及格':'#DC2626' }
const COURSE_NATURES = [
  '公共课','公共基础课','专业基础课','专业课','专业选修课',
  '公共选修课','专业任选课','实践教学环节','公共任选课',
  '教师教育基础课程（必修）','专业必修课','学科基础必修课',
  '专业方向限选课','考试报名虚拟课程','教师教育选修课程','公共必修课',
]
function gradeColor(sym) { return G_COLORS[sym] || 'var(--ink)' }
function fmtTerm(t) { return typeof t === 'string' ? t : t ? `${t.startYear}-${t.endYear}-${t.termIndex}` : '' }
const gpa = computed(() => report.value?.averageCreditGradePoint?.toFixed?.(2) ?? '—')
const avg  = computed(() => report.value?.averageScore?.toFixed?.(2) ?? '—')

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

onMounted(async () => {
  if (!sharedInfo.value) {
    try { sharedInfo.value = await get('/api/v1/info/student') } catch {}
  }
  fetchReport()
})

async function fetchReport() {
  loading.value = true; error.value = ''
  try {
    const params = new URLSearchParams()
    if (semester.value)    params.set('startSemester', semester.value)
    if (nature.value)      params.set('courseNature', nature.value)
    if (courseName.value.trim()) params.set('courseName', courseName.value.trim())
    if (displayMode.value) params.set('displayMode', displayMode.value)
    const qs = params.toString()
    report.value = await get(`/api/v1/grades/report${qs ? '?'+qs : ''}`)
  } catch (e) { error.value = e.message }
  finally { loading.value = false }
}
</script>

<template>
  <div>
    <div class="page-header"><h1>成绩查询</h1></div>

    <!-- Filter -->
    <div class="filter-bar">
      <div class="fb-row">
        <label class="fb-field">
          <span class="fb-label">学期</span>
          <select v-model="semester" class="fb-input">
            <option value="">全部学期</option>
            <option v-for="t in termOptions" :key="t.value" :value="t.value">{{ t.label }}</option>
          </select>
        </label>
        <label class="fb-field">
          <span class="fb-label">课程性质</span>
          <select v-model="nature" class="fb-input">
            <option value="">全部</option>
            <option v-for="n in COURSE_NATURES" :key="n" :value="n">{{ n }}</option>
          </select>
        </label>
      </div>
      <div class="fb-row">
        <label class="fb-field fb-name">
          <span class="fb-label">课程名</span>
          <input v-model="courseName" class="fb-input" type="text" placeholder="搜索课程…" @keyup.enter="fetchReport" />
        </label>
        <label class="fb-field fb-mode">
          <span class="fb-label">模式</span>
          <select v-model="displayMode" class="fb-input">
            <option value="">全部成绩</option>
            <option value="max">最高成绩</option>
          </select>
        </label>
        <button class="btn-search" @click="fetchReport" :disabled="loading">查询</button>
      </div>
    </div>

    <!-- States -->
    <div v-if="loading" class="state-box"><div class="loader"></div><p>加载中…</p></div>
    <div v-else-if="error" class="state-box"><p class="state-error">{{ error }}</p><button class="btn-retry" @click="fetchReport">重试</button></div>

    <template v-else-if="report">
      <!-- Stats -->
      <div class="stats-row">
        <div class="stat-card"><div class="sv">{{ gpa }}</div><div class="sl">GPA</div></div>
        <div class="stat-card"><div class="sv">{{ avg }}</div><div class="sl">平均分</div></div>
        <div class="stat-card"><div class="sv">{{ report.totalCredits }}</div><div class="sl">总学分</div></div>
        <div class="stat-card"><div class="sv">{{ report.totalCourseCount }}</div><div class="sl">总课程</div></div>
      </div>

      <div v-if="report.queryCondition" class="query-info">{{ report.queryCondition }}</div>

      <div v-if="report.grades?.length" class="card">
        <div v-for="g in report.grades" :key="g.serialNumber" class="grade-item">
          <div class="gi-top">
            <span class="gi-name">{{ g.courseName }}</span>
            <span class="gi-grade" :style="{color:gradeColor(g.gradeSymbol)}">{{ g.gradeSymbol || g.grade }}</span>
          </div>
          <div class="gi-meta">
            <span v-if="g.credit">📐 {{ g.credit }}学分</span>
            <span v-if="g.gradePointAverage">📈 绩点 {{ g.gradePointAverage }}</span>
            <span v-if="g.courseNature">{{ g.courseNature }}</span>
            <span v-if="g.assessmentMethod">{{ g.assessmentMethod }}</span>
            <span v-if="g.startSemester">{{ fmtTerm(g.startSemester) }}</span>
          </div>
        </div>
      </div>
      <div v-else class="empty">暂无满足条件的成绩</div>
    </template>
    <div v-else class="empty">暂无数据</div>
  </div>
</template>

<style scoped>
.page-header { margin-bottom: 16px; }
.page-header h1 { font-size: 20px; font-weight: 700; color: var(--ink); }

/* ── filter ── */
.filter-bar {
  background: var(--surface); border-radius: var(--radius-md);
  border: 1px solid var(--border); box-shadow: var(--card-shadow);
  margin-bottom: 16px; padding: 14px 16px;
}
.fb-row { display: flex; align-items: flex-end; gap: 10px; }
.fb-row + .fb-row { margin-top: 10px; }
.fb-field { display: flex; flex-direction: column; gap: 4px; flex: 1; min-width: 0; }
.fb-name { flex: 2.5; }
.fb-mode { flex: 0 0 90px; }
.fb-label { font-size: 12px; font-weight: 500; color: var(--ink-muted); letter-spacing: 0.5px; white-space: nowrap; }
.fb-input {
  width: 100%; height: 40px; padding: 0 10px;
  border: 1px solid var(--border); border-radius: var(--radius-sm);
  background: var(--paper); color: var(--ink); font-size: 14px;
  font-family: inherit; outline: none; transition: border 0.2s;
  -webkit-appearance: none;
}
.fb-input:focus { border-color: var(--ink-light); }
.btn-search {
  flex-shrink: 0; height: 40px; padding: 0 20px;
  background: var(--seal); color: #fff; border: none;
  border-radius: var(--radius-sm); font-size: 14px; font-weight: 600;
  font-family: inherit; cursor: pointer; transition: background 0.2s;
}
.btn-search:hover:not(:disabled) { background: var(--seal-hover); }
.btn-search:disabled { opacity: 0.6; cursor: not-allowed; }

/* ── states ── */
.state-box { display: flex; flex-direction: column; align-items: center; gap: 16px;
  padding: 64px 0; color: var(--ink-muted); font-size: 15px; }
.state-error { color: var(--seal); font-size: 14px; text-align: center; max-width: 280px; line-height: 1.6; }
.btn-retry { padding: 8px 24px; background: var(--surface); color: var(--ink);
  border: 1px solid var(--border); border-radius: var(--radius-sm); font-size: 14px; cursor: pointer; }
.loader { width: 24px; height: 24px; border: 2px solid var(--border);
  border-top-color: var(--ink-muted); border-radius: 50%; animation: spin 0.7s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }
.empty { text-align: center; padding: 64px 0; color: var(--ink-muted); font-size: 14px; }

/* ── stats ── */
.stats-row { display: grid; grid-template-columns: repeat(4,1fr); gap: 10px; margin-bottom: 16px; }
.stat-card { background: var(--surface); border-radius: var(--radius-md); padding: 14px 8px;
  text-align: center; box-shadow: var(--card-shadow); border: 1px solid var(--border); }
.sv { font-size: 20px; font-weight: 700; color: var(--ink); line-height: 1.2; }
.sl { font-size: 12px; color: var(--ink-muted); margin-top: 2px; }
.query-info { font-size: 13px; color: var(--ink-muted); margin-bottom: 12px; padding-left: 4px; }

/* ── grade list ── */
.card { background: var(--surface); border-radius: var(--radius-md);
  box-shadow: var(--card-shadow); border: 1px solid var(--border); overflow: hidden; }
.grade-item { padding: 14px 16px; border-bottom: 1px solid var(--border); }
.grade-item:last-child { border-bottom: none; }
.gi-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 4px; }
.gi-name { font-size: 15px; font-weight: 600; color: var(--ink); flex: 1; }
.gi-grade { font-size: 18px; font-weight: 700; margin-left: 12px; }
.gi-meta { display: flex; flex-wrap: wrap; gap: 10px; font-size: 13px; color: var(--ink-muted); }

@media (min-width: 640px) {
  .filter-bar { padding: 18px 20px; }
  .fb-row { gap: 14px; }
  .fb-mode { flex: 0 0 100px; }
  .stats-row { gap: 14px; }
  .stat-card { padding: 18px 12px; }
  .sv { font-size: 24px; }
  .grade-item { padding: 16px 20px; }
}
</style>
