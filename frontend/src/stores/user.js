import { defineStore } from 'pinia'
import { getMe, login as loginApi, register as registerApi } from '@/api/auth'

function readStoredUser() {
  try {
    const raw = localStorage.getItem('tg_user')
    return raw ? JSON.parse(raw) : null
  } catch (e) {
    localStorage.removeItem('tg_user')
    return null
  }
}

export const useUserStore = defineStore('user', {
  state: () => ({
    // token 从 localStorage 的 tg_token 初始化
    token: localStorage.getItem('tg_token') || '',
    // 用户信息从 localStorage 的 tg_user 初始化
    user: readStoredUser()
  }),

  getters: {
    isLogin: (state) => Boolean(state.token),
    isAdmin: (state) => Boolean(state.user && state.user.role === 'ADMIN'),
    nickname: (state) => (state.user && (state.user.nickname || state.user.username)) || '旅行者'
  },

  actions: {
    /** 同步写入 token 与 localStorage */
    setToken(token) {
      this.token = token || ''
      if (token) localStorage.setItem('tg_token', token)
      else localStorage.removeItem('tg_token')
    },

    /** 同步写入用户信息与 localStorage */
    setUser(user) {
      this.user = user || null
      if (user) localStorage.setItem('tg_user', JSON.stringify(user))
      else localStorage.removeItem('tg_user')
    },

    /** 登录：成功后保存 token 与 user */
    async loginAction(form) {
      const data = await loginApi(form)
      this.setToken(data && data.token)
      this.setUser(data && data.user)
      return data
    },

    /** 注册（后端注册即自动登录） */
    async registerAction(form) {
      const data = await registerApi(form)
      this.setToken(data && data.token)
      this.setUser(data && data.user)
      return data
    },

    /** 拉取最新的当前用户信息 */
    async fetchMe() {
      const user = await getMe()
      this.setUser(user)
      return user
    },

    /** 退出登录：清空内存状态与 localStorage */
    logout() {
      this.setToken('')
      this.setUser(null)
    }
  }
})
