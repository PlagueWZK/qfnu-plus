<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { get } from '../api/index.js'
import { studentInfo as sharedInfo } from '../stores/student.js'

const router = useRouter()
const studentInfo = ref(null)
const loading = ref(true)
const error = ref('')

const avatarChar = computed(() => studentInfo.value?.name?.charAt(0) ?? '')

const modules = [
  { key: 'notifications', icon: '📋', label: '通知公告', sub: '教务通知 · 最新动态', available: true },
  { key: 'courses',      icon: '📅', label: '课表查询', sub: '本周课程 · 学期课表', available: true },
  { key: 'exams',        icon: '📝', label: '考试查询', sub: '考试安排 · 座号信息', available: true },
  { key: 'grades',       icon: '📊', label: '成绩查询', sub: 'GPA · 成绩报告',       available: true },
  { key: 'evaluations',  icon: '⭐', label: '自动评教', sub: '一键评教 · 又快又准',   available: true },
]

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  error.value = ''
  try {
    const info = await get('/api/v1/info/student')
    studentInfo.value = info
    sharedInfo.value = info  // 写入共享 store
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

function goModule(key) {
  router.push({ name: key.charAt(0).toUpperCase() + key.slice(1) })
}
</script>

<template>
  <div>
    <!-- loading -->
    <div v-if="loading" class="state-box">
      <div class="loader"></div>
      <p>加载中…</p>
    </div>

    <!-- error -->
    <div v-else-if="error" class="state-box">
      <p class="state-error">{{ error }}</p>
      <button class="btn-retry" @click="fetchData">重试</button>
    </div>

    <template v-else>
      <!-- Student Info -->
      <div class="card info-card">
        <div class="info-header">
          <div class="avatar">{{ avatarChar }}</div>
          <div class="info-main">
            <h2>{{ studentInfo?.name }}</h2>
            <span class="info-id">{{ studentInfo?.studentId }}</span>
          </div>
        </div>
        <div class="info-divider"></div>
        <div class="info-details">
          <div class="detail"><span class="dl">学院</span><span class="dv">{{ studentInfo?.academy }}</span></div>
          <div class="detail"><span class="dl">专业</span><span class="dv">{{ studentInfo?.major }}</span></div>
          <div class="detail"><span class="dl">班级</span><span class="dv">{{ studentInfo?.className }}</span></div>
        </div>
      </div>

      <!-- Module Grid -->
      <div class="module-grid">
        <button
          v-for="m in modules"
          :key="m.key"
          class="module-card"
          @click="goModule(m.key)"
        >
          <span class="module-icon">{{ m.icon }}</span>
          <span class="module-label">{{ m.label }}</span>
          <span class="module-sub">{{ m.available ? m.sub : '即将开放' }}</span>
          <span v-if="!m.available" class="module-badge">开发中</span>
        </button>
      </div>
    </template>
  </div>
</template>

<style scoped>
/* ── state ── */
.state-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 64px 0;
  color: var(--ink-muted);
  font-size: 15px;
}

.state-error {
  color: var(--seal);
  font-size: 14px;
  text-align: center;
  max-width: 280px;
  line-height: 1.6;
}

.btn-retry {
  padding: 8px 24px;
  background: var(--surface);
  color: var(--ink);
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}
.btn-retry:hover { background: var(--paper); }

.loader {
  width: 24px; height: 24px;
  border: 2px solid var(--border);
  border-top-color: var(--ink-muted);
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

/* ── card ── */
.card {
  background: var(--surface);
  border-radius: var(--radius-md);
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: var(--card-shadow);
  border: 1px solid var(--border);
}

/* ── info ── */
.info-header {
  display: flex;
  align-items: center;
  gap: 14px;
}

.avatar {
  width: 48px; height: 48px;
  border-radius: 50%;
  background: var(--ink);
  color: var(--paper);
  font-size: 20px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.info-main h2 {
  font-size: 18px; font-weight: 600; color: var(--ink); line-height: 1.3;
}

.info-id {
  font-size: 13px; color: var(--ink-muted); letter-spacing: 0.5px;
}

.info-divider {
  height: 1px; background: var(--border); margin: 16px 0;
}

.info-details {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 12px;
}

.detail { display: flex; flex-direction: column; gap: 2px; }
.dl { font-size: 12px; color: var(--ink-muted); letter-spacing: 1px; }
.dv { font-size: 14px; color: var(--ink); font-weight: 500; }

/* ── module grid ── */
.module-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.module-card {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 6px;
  padding: 20px 16px;
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
  cursor: pointer;
  text-align: left;
  position: relative;
  transition: transform 0.15s, box-shadow 0.15s;
  box-shadow: var(--card-shadow);
  font-family: inherit;
}
.module-card:active { transform: scale(0.97); }

.module-icon { font-size: 28px; line-height: 1; }

.module-label {
  font-size: 15px; font-weight: 600; color: var(--ink);
}

.module-sub {
  font-size: 12px; color: var(--ink-muted); line-height: 1.4;
}

.module-badge {
  position: absolute;
  top: 10px; right: 10px;
  font-size: 11px;
  color: var(--ink-muted);
  background: var(--paper);
  padding: 2px 8px;
  border-radius: var(--radius-sm);
  border: 1px solid var(--border);
}

/* ── desktop ── */
@media (min-width: 640px) {
  .card { padding: 24px; margin-bottom: 24px; }
  .avatar { width: 56px; height: 56px; font-size: 22px; }
  .module-grid { grid-template-columns: repeat(3, 1fr); gap: 16px; }
}
</style>
