const TOKEN_KEY = 'qfnu_token'

function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function clearToken() {
  localStorage.removeItem(TOKEN_KEY)
}

export function hasToken() {
  return !!getToken()
}

async function request(url, options = {}) {
  const token = getToken()
  const headers = { 'Content-Type': 'application/json', ...options.headers }

  if (token) {
    headers['Authorization'] = `Bearer ${token}`
  }

  let res
  try {
    res = await fetch(url, { ...options, headers })
  } catch {
    throw new Error('服务器开小差了，请稍后再试')
  }

  if (res.status === 401) {
    clearToken()
    window.location.hash = '#/login'
    throw new Error('登录已过期，请重新登录')
  }

  let json
  try {
    json = await res.json()
  } catch {
    throw new Error('服务器开小差了，请稍后再试')
  }

  if (json.code !== 200) {
    throw new Error(json.message || '请求失败')
  }
  return json.data
}

export function get(url) {
  return request(url)
}

export function post(url, body) {
  return request(url, {
    method: 'POST',
    body: JSON.stringify(body),
  })
}
