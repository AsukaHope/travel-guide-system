import axios from 'axios'
import { ElMessage } from 'element-plus'
import mockAdapter from '@/demo/mockAdapter'

// GitHub Pages 静态演示模式：不请求后端，改用内置模拟数据（见 src/demo/mockAdapter.js）
const DEMO_MODE = import.meta.env.VITE_DEMO === 'true'

// 统一 axios 实例：baseURL=/api（开发环境由 Vite 代理到 http://localhost:8080）
const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
  ...(DEMO_MODE ? { adapter: mockAdapter } : {})
})

// 请求拦截器：从 localStorage 取 tg_token，附加 Authorization: Bearer <token>
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('tg_token')
    if (token) {
      config.headers = config.headers || {}
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

function isAuthEndpoint(url = '') {
  return /\/auth\/(login|register)/.test(url)
}

function clearLoginState() {
  localStorage.removeItem('tg_token')
  localStorage.removeItem('tg_user')
}

let redirecting = false

/** 401：清空本地登录态并跳转 /login?redirect=当前地址 */
function handleUnauthorized() {
  clearLoginState()
  if (redirecting) return
  redirecting = true
  window.setTimeout(() => {
    redirecting = false
  }, 1500)
  if (DEMO_MODE) {
    // 演示版用 hash 路由：在 #/login?redirect=... 中带上当前路由
    const currentHash = window.location.hash.replace(/^#/, '') || '/'
    if (/^\/login(\?|$)/.test(currentHash) || /^\/register(\?|$)/.test(currentHash)) return
    window.location.hash = `#/login?redirect=${encodeURIComponent(currentHash)}`
    return
  }
  const { pathname, search, hash } = window.location
  if (pathname === '/login' || pathname === '/register') return
  const current = pathname + search + hash
  window.location.replace(`/login?redirect=${encodeURIComponent(current)}`)
}

function notifyError(message) {
  ElMessage.error(message || '请求失败，请稍后再试')
}

function pickServerMessage(data) {
  if (data && typeof data === 'object' && typeof data.message === 'string' && data.message.trim()) {
    const message = data.message.trim()
    // 界面文案统一中文：后端若返回纯英文默认错误，使用本地的中文兜底
    if (/[\u4e00-\u9fa5]/.test(message)) return message
  }
  return ''
}

// 响应拦截器：解析统一响应 { code, message, data }
// code === 200 时直接返回 data；其余情况提示错误并 reject
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res && typeof res === 'object' && Object.prototype.hasOwnProperty.call(res, 'code')) {
      if (res.code === 200) return res.data
      const message = pickServerMessage(res) || '请求失败，请稍后再试'
      if (res.code === 401) handleUnauthorized()
      notifyError(message)
      return Promise.reject(new Error(message))
    }
    // 非统一响应结构（理论上不会出现），原样返回
    return res
  },
  (error) => {
    if (axios.isCancel(error)) return Promise.reject(error)

    const status = error.response ? error.response.status : 0
    const data = error.response ? error.response.data : null
    let message = pickServerMessage(data)

    if (!message) {
      if (status === 401) message = '登录已失效，请重新登录'
      else if (status === 403) message = '没有权限执行此操作'
      else if (status === 404) message = '请求的资源不存在'
      else if (status === 400) message = '请求参数有误，请检查后重试'
      else if (status === 429) message = '操作太频繁了，请稍后再试'
      else if (status >= 500) message = '服务器开小差了，请稍后再试'
      else if (error.code === 'ECONNABORTED' || /timeout/i.test(error.message || '')) {
        message = '请求超时，请检查网络后重试'
      } else if (!error.response) message = '无法连接服务器，请确认后端服务已启动'
      else message = '请求失败，请稍后再试'
    }

    if (status === 401 && !isAuthEndpoint(error.config && error.config.url)) {
      handleUnauthorized()
    }
    notifyError(message)
    return Promise.reject(new Error(message))
  }
)

export default request
