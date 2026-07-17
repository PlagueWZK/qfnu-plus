<script setup>
import { ref, onMounted } from 'vue'
import { get } from '../api/index.js'

const notifications = ref([])
const loading = ref(true)
const error = ref('')

onMounted(() => fetchData())

async function fetchData() {
  loading.value = true
  error.value = ''
  try {
    notifications.value = await get('/api/v1/info/notifications')
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div>
    <!-- Title -->
    <div class="page-header">
      <h1>通知公告</h1>
      <span v-if="!loading && !error" class="count">{{ notifications.length }} 条</span>
    </div>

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

    <!-- list -->
    <template v-else>
      <div v-if="notifications.length === 0" class="empty">暂无通知</div>
      <div v-else class="card">
        <div
          v-for="(n, idx) in notifications"
          :key="n.id"
          class="notif-item"
          :class="{ 'is-first': idx === 0 }"
        >
          <h3 class="notif-title">{{ n.title }}</h3>
          <div class="notif-meta">
            <span>{{ n.publisher }}</span>
            <span class="dot"></span>
            <span>{{ n.datetime }}</span>
          </div>
          <div v-if="n.html" class="notif-body" v-html="n.html"></div>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.page-header {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin-bottom: 16px;
}
.page-header h1 { font-size: 20px; font-weight: 700; color: var(--ink); }
.count { font-size: 14px; color: var(--ink-muted); }

/* state */
.state-box {
  display: flex; flex-direction: column; align-items: center; gap: 16px;
  padding: 64px 0; color: var(--ink-muted); font-size: 15px;
}
.state-error { color: var(--seal); font-size: 14px; text-align: center; max-width: 280px; line-height: 1.6; }
.btn-retry {
  padding: 8px 24px; background: var(--surface); color: var(--ink);
  border: 1px solid var(--border); border-radius: var(--radius-sm);
  font-size: 14px; cursor: pointer; transition: background 0.2s;
}
.btn-retry:hover { background: var(--paper); }
.loader {
  width: 24px; height: 24px; border: 2px solid var(--border);
  border-top-color: var(--ink-muted); border-radius: 50%; animation: spin 0.7s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

.empty { text-align: center; padding: 64px 0; color: var(--ink-muted); font-size: 14px; }

/* card */
.card {
  background: var(--surface); border-radius: var(--radius-md);
  padding: 4px 20px; box-shadow: var(--card-shadow); border: 1px solid var(--border);
}

.notif-item {
  padding: 16px 0; border-bottom: 1px solid var(--border);
}
.notif-item:last-child { border-bottom: none; }

.notif-item.is-first .notif-title::before {
  content: ''; display: inline-block; width: 6px; height: 6px;
  border-radius: 50%; background: var(--seal); margin-right: 8px;
  vertical-align: middle; position: relative; top: -1px;
}

.notif-title { font-size: 15px; font-weight: 600; color: var(--ink); line-height: 1.4; margin-bottom: 6px; }

.notif-meta {
  display: flex; align-items: center; gap: 6px;
  font-size: 13px; color: var(--ink-muted); margin-bottom: 10px;
}
.dot { width: 3px; height: 3px; border-radius: 50%; background: var(--border); flex-shrink: 0; }

.notif-body {
  font-size: 14px; color: var(--ink-light); line-height: 1.7;
  overflow-wrap: break-word; word-break: break-word;
}
.notif-body :deep(*) { max-width: 100%; }
.notif-body :deep(img), .notif-body :deep(table) { max-width: 100%; height: auto; }
.notif-body :deep(p) { margin: 0.5em 0; }
.notif-body :deep(p:first-child) { margin-top: 0; }
.notif-body :deep(p:last-child) { margin-bottom: 0; }

@media (min-width: 640px) {
  .card { padding: 4px 24px; }
}
</style>
