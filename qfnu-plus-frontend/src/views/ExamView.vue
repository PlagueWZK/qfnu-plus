<script setup>
import { ref, computed, onMounted } from 'vue'
import { get } from '../api/index.js'
import { studentInfo as sharedInfo } from '../stores/student.js'

const exams = ref([])
const loading = ref(true)
const error = ref('')
const termInput = ref('current')

onMounted(async () => {
  if (!sharedInfo.value) {
    try { sharedInfo.value = await get('/api/v1/info/student') } catch {}
  }
  fetchExams()
})

async function fetchExams() {
  loading.value = true; error.value = ''
  try {
    const url = termInput.value === 'current'
      ? '/api/v1/info/exams'
      : `/api/v1/info/exams/${encodeURIComponent(termInput.value)}`
    exams.value = await get(url)
  } catch (e) { error.value = e.message }
  finally { loading.value = false }
}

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
</script>

<template>
  <div>
    <div class="page-header"><h1>考试查询</h1></div>

    <!-- Filter -->
    <div class="filter-bar">
      <select v-model="termInput" class="fi" @change="fetchExams">
        <option value="current">本学期</option>
        <option v-for="t in termOptions" :key="t.value" :value="t.value">{{ t.label }}</option>
      </select>
    </div>

    <!-- States -->
    <div v-if="loading" class="state-box"><div class="loader"></div><p>加载中…</p></div>
    <div v-else-if="error" class="state-box"><p class="state-error">{{ error }}</p><button class="btn-retry" @click="fetchExams">重试</button></div>
    <div v-else-if="exams.length===0" class="empty">暂无考试安排</div>

    <!-- List -->
    <template v-else>
      <div class="card">
        <div v-for="e in exams" :key="e.index" class="exam-item">
          <div class="ei-top">
            <span class="ei-name">{{ e.courseName }}</span>
            <span class="ei-seat">座位 {{ e.seatNumber || '—' }}</span>
          </div>
          <div class="ei-meta">
            <span>🕐 {{ e.examTime }}</span>
          </div>
          <div class="ei-meta">
            <span>📍 {{ e.campus }} · {{ e.examRoom }}</span>
          </div>
          <div class="ei-meta">
            <span>👤 {{ e.instructor }}</span>
            <span v-if="e.admissionNo">🪪 {{ e.admissionNo }}</span>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.page-header { margin-bottom: 16px; }
.page-header h1 { font-size: 20px; font-weight: 700; color: var(--ink); }

.filter-bar { margin-bottom: 16px; }
.fi {
  width: 100%; height: 44px; padding: 0 12px;
  border: 1px solid var(--border); border-radius: var(--radius-sm);
  background: var(--surface); color: var(--ink); font-size: 15px;
  font-family: inherit; outline: none; -webkit-appearance: none;
  box-shadow: var(--card-shadow);
}

.state-box { display: flex; flex-direction: column; align-items: center; gap: 16px;
  padding: 64px 0; color: var(--ink-muted); font-size: 15px; }
.state-error { color: var(--seal); font-size: 14px; text-align: center; max-width: 280px; }
.btn-retry { padding: 8px 24px; background: var(--surface); color: var(--ink);
  border: 1px solid var(--border); border-radius: var(--radius-sm); font-size: 14px; cursor: pointer; }
.loader { width: 24px; height: 24px; border: 2px solid var(--border);
  border-top-color: var(--ink-muted); border-radius: 50%; animation: spin 0.7s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }
.empty { text-align: center; padding: 64px 0; color: var(--ink-muted); font-size: 14px; }

.card { background: var(--surface); border-radius: var(--radius-md);
  box-shadow: var(--card-shadow); border: 1px solid var(--border); overflow: hidden; }
.exam-item { padding: 16px; border-bottom: 1px solid var(--border); }
.exam-item:last-child { border-bottom: none; }
.ei-top { display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 8px; }
.ei-name { font-size: 16px; font-weight: 600; color: var(--ink); }
.ei-seat { font-size: 13px; color: var(--seal); font-weight: 600; padding: 2px 10px; background: #FEF7F6; border-radius: 10px; }
.ei-meta { display: flex; flex-wrap: wrap; gap: 12px; font-size: 13px; color: var(--ink-muted); margin-bottom: 2px; }

@media (min-width: 640px) {
  .fi { max-width: 320px; }
  .exam-item { padding: 18px 20px; }
}
</style>
