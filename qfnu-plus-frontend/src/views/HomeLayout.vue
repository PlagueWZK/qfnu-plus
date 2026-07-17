<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { clearToken, post } from '../api/index.js'

const router = useRouter()
const route = useRoute()

const isSubPage = computed(() => route.name !== 'Home')

function goBack() {
  router.push({ name: 'Home' })
}

async function handleLogout() {
  try { await post('/api/v1/logout') } catch {}
  clearToken()
  router.replace('/login')
}
</script>

<template>
  <div class="layout">
    <header class="topbar">
      <div class="topbar-left">
        <button v-if="isSubPage" class="btn-back" @click="goBack" aria-label="返回">
          <svg width="20" height="20" viewBox="0 0 20 20" fill="none">
            <path d="M12 5L7 10L12 15" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
        <span class="topbar-name">QFNU Plus</span>
      </div>
      <button class="btn-logout" @click="handleLogout">退出</button>
    </header>

    <main class="content">
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.layout {
  min-height: 100vh;
  min-height: 100dvh;
  background: var(--paper);
}

/* ── Top bar ── */
.topbar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 52px;
  padding: 0 16px;
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--border);
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.btn-back {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  padding: 0;
  background: none;
  border: none;
  color: var(--ink-light);
  cursor: pointer;
  border-radius: var(--radius-sm);
  transition: background 0.2s;
}

.btn-back:hover {
  background: var(--paper);
}

.topbar-name {
  font-size: 18px;
  font-weight: 700;
  color: var(--ink);
  letter-spacing: -0.3px;
}

.btn-logout {
  padding: 6px 16px;
  background: transparent;
  color: var(--ink-light);
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  font-size: 13px;
  cursor: pointer;
  transition: color 0.2s, border 0.2s;
}

.btn-logout:hover {
  color: var(--seal);
  border-color: var(--seal);
}

/* ── Content ── */
.content {
  max-width: 720px;
  margin: 0 auto;
  padding: 16px;
  padding-bottom: 40px;
}

@media (min-width: 640px) {
  .topbar {
    height: 56px;
    padding: 0 24px;
  }
  .content {
    padding: 24px 24px 48px;
  }
}
</style>
