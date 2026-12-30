import { computed, reactive } from 'vue'

const SESSION_KEY = 'techprep:session'
const USERS_KEY = 'techprep:users'

/** 演示账号：仅用于纯前端体验，密码以明文保存在浏览器本地存储中 */
const DEMO_ACCOUNT = { name: 'Demo', email: 'demo@techprep.dev', password: 'demo1234' }

function readJSON(key, fallback) {
  try {
    const raw = localStorage.getItem(key)
    return raw ? JSON.parse(raw) : fallback
  } catch (error) {
    return fallback
  }
}

function writeJSON(key, value) {
  try {
    localStorage.setItem(key, JSON.stringify(value))
  } catch (error) {
    console.warn('[auth] 本地存储写入失败', error)
  }
}

function loadUsers() {
  const users = readJSON(USERS_KEY, null)
  if (!Array.isArray(users) || users.length === 0) {
    writeJSON(USERS_KEY, [DEMO_ACCOUNT])
    return [DEMO_ACCOUNT]
  }
  if (!users.some((user) => user.email === DEMO_ACCOUNT.email)) {
    users.push(DEMO_ACCOUNT)
    writeJSON(USERS_KEY, users)
  }
  return users
}

const state = reactive({
  user: readJSON(SESSION_KEY, null)
})

const isAuthenticated = computed(() => Boolean(state.user))
const isMember = computed(() => state.user?.role === 'member')
const isGuest = computed(() => state.user?.role === 'guest')
const displayName = computed(() => (state.user && state.user.role === 'member' ? state.user.name : ''))

function persist(user) {
  state.user = user
  if (user) {
    writeJSON(SESSION_KEY, user)
  } else {
    localStorage.removeItem(SESSION_KEY)
  }
}

function normalizeEmail(email) {
  return String(email || '').trim().toLowerCase()
}

export function useAuth() {
  function login(email, password) {
    const users = loadUsers()
    const account = users.find((user) => user.email === normalizeEmail(email))
    if (!account) {
      return { ok: false, error: 'auth.errors.notFound' }
    }
    if (account.password !== password) {
      return { ok: false, error: 'auth.errors.invalidCredentials' }
    }
    persist({ name: account.name, email: account.email, role: 'member' })
    return { ok: true }
  }

  function register({ name, email, password }) {
    const users = loadUsers()
    const normalized = normalizeEmail(email)
    if (users.some((user) => user.email === normalized)) {
      return { ok: false, error: 'auth.errors.emailTaken' }
    }
    users.push({ name: String(name).trim(), email: normalized, password })
    writeJSON(USERS_KEY, users)
    persist({ name: String(name).trim(), email: normalized, role: 'member' })
    return { ok: true }
  }

  function loginAsGuest() {
    persist({ name: '', email: '', role: 'guest' })
    return { ok: true }
  }

  function logout() {
    persist(null)
  }

  return { state, isAuthenticated, isMember, isGuest, displayName, login, register, loginAsGuest, logout }
}

loadUsers()
