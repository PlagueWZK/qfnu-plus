<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { post, setToken } from '../api/index.js'

const router = useRouter()
const studentID = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

async function handleLogin() {
  error.value = ''
  if (!studentID.value || !password.value) {
    error.value = '请输入学号和密码'
    return
  }
  loading.value = true
  try {
    const token = await post('/api/v1/login', {
      studentID: studentID.value,
      password: password.value,
    })
    setToken(token)
    router.replace('/home')
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-card">

      <!-- Brand -->
      <div class="brand">
        <div class="brand-mark"></div>
        <h1 class="brand-name">QFNU <span>Plus</span></h1>
        <p class="brand-desc">曲阜师范大学教务助手</p>
      </div>

      <!-- Form -->
      <form class="login-form" @submit.prevent="handleLogin">
        <div class="field">
          <label for="student-id">学号</label>
          <input
            id="student-id"
            v-model="studentID"
            type="text"
            inputmode="numeric"
            placeholder="请输入学号"
            autocomplete="username"
          />
        </div>

        <div class="field">
          <label for="password">密码</label>
          <input
            id="password"
            v-model="password"
            type="password"
            placeholder="请输入教务系统密码"
            autocomplete="current-password"
          />
        </div>

        <p v-if="error" class="form-error" role="alert">{{ error }}</p>

        <button type="submit" class="btn-login" :disabled="loading">
          <span v-if="loading" class="spinner"></span>
          <span>{{ loading ? '验证中…' : '登 录' }}</span>
        </button>
      </form>

      <!-- Footer -->
      <p class="login-footer">安全登录 · 曲阜师范大学</p>
    </div>
  </div>
</template>

<style scoped>
/* ── Page ── */
.login-page {
  min-height: 100vh;
  min-height: 100dvh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: var(--paper);
}

/* ── Card ── */
.login-card {
  width: 100%;
  max-width: 400px;
  background: var(--surface);
  border-radius: var(--radius-lg);
  padding: 40px 28px 36px;
  box-shadow: var(--card-shadow);
  border: 1px solid var(--border);
}

/* ── Brand ── */
.brand {
  text-align: center;
  margin-bottom: 36px;
}

/* the seal mark — a thin red line, the page's only color */
.brand-mark {
  width: 36px;
  height: 3px;
  border-radius: 2px;
  background: var(--seal);
  margin: 0 auto 20px;
}

.brand-name {
  font-size: 28px;
  font-weight: 700;
  letter-spacing: -0.3px;
  color: var(--ink);
}

.brand-name span {
  font-weight: 300;
  color: var(--ink-light);
}

.brand-desc {
  margin-top: 6px;
  font-size: 14px;
  color: var(--ink-muted);
  letter-spacing: 2px;
}

/* ── Form fields ── */
.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.field label {
  font-size: 14px;
  font-weight: 500;
  color: var(--ink-light);
}

.field input {
  width: 100%;
  height: 48px;
  padding: 0 16px;
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  background: var(--paper);
  color: var(--ink);
  font-size: 16px;
  outline: none;
  transition: border 0.2s, box-shadow 0.2s;
  -webkit-appearance: none;
}

.field input::placeholder {
  color: var(--ink-muted);
}

.field input:focus {
  border-color: var(--ink-light);
  box-shadow: 0 0 0 3px rgba(107, 101, 96, 0.1);
  background: var(--surface);
}

/* ── Error ── */
.form-error {
  font-size: 13px;
  color: var(--seal);
  background: #FEF7F6;
  border-radius: var(--radius-sm);
  padding: 10px 14px;
  margin: -4px 0;
  line-height: 1.5;
}

/* ── Button ── */
.btn-login {
  width: 100%;
  height: 48px;
  margin-top: 4px;
  background: var(--seal);
  color: #fff;
  border: none;
  border-radius: var(--radius-sm);
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: background 0.2s, transform 0.1s;
  -webkit-tap-highlight-color: transparent;
}

.btn-login:hover:not(:disabled) {
  background: var(--seal-hover);
}

.btn-login:active:not(:disabled) {
  transform: scale(0.98);
}

.btn-login:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

/* ── Spinner ── */
.spinner {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255,255,255,0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* ── Footer ── */
.login-footer {
  text-align: center;
  margin-top: 24px;
  font-size: 12px;
  color: var(--ink-muted);
  letter-spacing: 1px;
}

/* ── Desktop ── */
@media (min-width: 640px) {
  .login-card {
    padding: 48px 40px 44px;
  }

  .brand-name {
    font-size: 32px;
  }

  .btn-login {
    height: 50px;
  }
}
</style>
