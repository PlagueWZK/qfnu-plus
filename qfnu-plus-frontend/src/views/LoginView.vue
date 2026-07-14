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
    <form class="login-form" @submit.prevent="handleLogin">
      <h1>QFNU Plus</h1>
      <p class="subtitle">曲阜师范大学教务助手</p>

      <label>
        <span>学号</span>
        <input
          v-model="studentID"
          type="text"
          placeholder="请输入学号"
          autocomplete="username"
        />
      </label>

      <label>
        <span>密码</span>
        <input
          v-model="password"
          type="password"
          placeholder="请输入教务系统密码"
          autocomplete="current-password"
        />
      </label>

      <p v-if="error" class="error">{{ error }}</p>

      <button type="submit" :disabled="loading">
        {{ loading ? '登录中…' : '登 录' }}
      </button>
    </form>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
}

.login-form {
  background: #fff;
  padding: 48px 40px;
  border-radius: 12px;
  width: 380px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

h1 {
  text-align: center;
  color: #2c3e50;
  margin: 0 0 4px;
  font-size: 28px;
}

.subtitle {
  text-align: center;
  color: #94a3b8;
  margin: 0 0 32px;
  font-size: 14px;
}

label {
  display: block;
  margin-bottom: 20px;
}

label span {
  display: block;
  font-size: 13px;
  color: #64748b;
  margin-bottom: 6px;
  font-weight: 500;
}

input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  font-size: 15px;
  color: #334155;
  outline: none;
  box-sizing: border-box;
  transition: border-color 0.2s;
}

input:focus {
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.15);
}

.error {
  color: #ef4444;
  font-size: 13px;
  margin: -8px 0 12px;
}

button {
  width: 100%;
  padding: 12px;
  background: #3b82f6;
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s;
}

button:hover:not(:disabled) {
  background: #2563eb;
}

button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
