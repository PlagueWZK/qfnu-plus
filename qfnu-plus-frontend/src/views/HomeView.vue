<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { get, post, clearToken } from '../api/index.js'

const router = useRouter()
const studentInfo = ref(null)
const notifications = ref([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    const [info, notif] = await Promise.all([
      get('/api/v1/info/student'),
      get('/api/v1/info/notifications'),
    ])
    studentInfo.value = info
    notifications.value = notif
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
})

async function handleLogout() {
  try {
    await post('/api/v1/logout')
  } catch {
    // 即使后端登出失败也清掉本地 token
  }
  clearToken()
  router.replace('/login')
}
</script>

<template>
  <div class="home-page">
    <!-- 顶部栏 -->
    <header class="topbar">
      <h1>QFNU Plus</h1>
      <button class="logout-btn" @click="handleLogout">退出登录</button>
    </header>

    <main class="content">
      <p v-if="loading" class="status">加载中…</p>
      <p v-else-if="error" class="status error">{{ error }}</p>
      <template v-else>
        <!-- 学生信息卡片 -->
        <section v-if="studentInfo" class="card info-card">
          <h2>个人信息</h2>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">姓名</span>
              <span class="value">{{ studentInfo.name }}</span>
            </div>
            <div class="info-item">
              <span class="label">学号</span>
              <span class="value">{{ studentInfo.studentId }}</span>
            </div>
            <div class="info-item">
              <span class="label">学院</span>
              <span class="value">{{ studentInfo.academy }}</span>
            </div>
            <div class="info-item">
              <span class="label">专业</span>
              <span class="value">{{ studentInfo.major }}</span>
            </div>
            <div class="info-item">
              <span class="label">班级</span>
              <span class="value">{{ studentInfo.className }}</span>
            </div>
          </div>
        </section>

        <!-- 通知列表 -->
        <section class="card notif-card">
          <h2>教务通知 <span class="count">{{ notifications.length }} 条</span></h2>
          <div v-if="notifications.length === 0" class="empty">暂无通知</div>
          <ul v-else class="notif-list">
            <li v-for="n in notifications" :key="n.id" class="notif-item">
              <h3>{{ n.title }}</h3>
              <div class="meta">
                <span>{{ n.publisher }}</span>
                <span>{{ n.datetime }}</span>
              </div>
              <p v-if="n.html" class="notif-body" v-html="n.html"></p>
            </li>
          </ul>
        </section>
      </template>
    </main>
  </div>
</template>

<style scoped>
.home-page {
  min-height: 100vh;
  background: #f1f5f9;
}

.topbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 32px;
  background: #fff;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}

.topbar h1 {
  font-size: 20px;
  color: #1e293b;
  margin: 0;
}

.logout-btn {
  padding: 8px 20px;
  background: transparent;
  color: #64748b;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.logout-btn:hover {
  color: #ef4444;
  border-color: #ef4444;
}

.content {
  max-width: 860px;
  margin: 24px auto;
  padding: 0 16px;
}

.status {
  text-align: center;
  color: #94a3b8;
  padding: 48px 0;
}

.status.error {
  color: #ef4444;
}

.card {
  background: #fff;
  border-radius: 10px;
  padding: 24px 28px;
  margin-bottom: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
}

.card h2 {
  font-size: 17px;
  color: #1e293b;
  margin: 0 0 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f1f5f9;
}

.count {
  font-size: 13px;
  color: #94a3b8;
  font-weight: 400;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-item .label {
  font-size: 12px;
  color: #94a3b8;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-item .value {
  font-size: 15px;
  color: #334155;
  font-weight: 500;
}

.empty {
  color: #94a3b8;
  text-align: center;
  padding: 24px 0;
}

.notif-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.notif-item {
  padding: 16px 0;
  border-bottom: 1px solid #f1f5f9;
}

.notif-item:last-child {
  border-bottom: none;
}

.notif-item h3 {
  font-size: 15px;
  color: #1e293b;
  margin: 0 0 6px;
  font-weight: 500;
}

.meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #94a3b8;
  margin-bottom: 10px;
}

.notif-body {
  font-size: 14px;
  color: #475569;
  line-height: 1.6;
}

.notif-body :deep(p) {
  margin: 0;
}
</style>
