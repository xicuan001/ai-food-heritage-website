import { defineStore } from 'pinia'
import { getCurrentUser, loginApi, registerApi } from '../api'

const TOKEN_KEY = 'ai-food-token'
const USER_KEY = 'ai-food-user'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    user: JSON.parse(localStorage.getItem(USER_KEY) || 'null'),
    userLoaded: false,
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    isAdmin: (state) => state.user?.role === 'admin',
  },
  actions: {
    setToken(token) {
      this.token = token
      token ? localStorage.setItem(TOKEN_KEY, token) : localStorage.removeItem(TOKEN_KEY)
    },
    setUser(user) {
      this.user = user
      user ? localStorage.setItem(USER_KEY, JSON.stringify(user)) : localStorage.removeItem(USER_KEY)
    },
    async login(payload) {
      const { data } = await loginApi(payload)
      this.setToken(data.token)
      this.setUser({
        id: data.userId,
        username: data.username,
        nickname: data.nickname,
        role: data.role,
      })
      this.userLoaded = true
      return data
    },
    async register(payload) {
      await registerApi(payload)
    },
    async fetchCurrentUser() {
      if (!this.token) {
        this.userLoaded = true
        return null
      }
      try {
        const { data } = await getCurrentUser()
        this.setUser(data)
        this.userLoaded = true
        return data
      } catch (error) {
        this.logout()
        return null
      }
    },
    logout() {
      this.setToken('')
      this.setUser(null)
      this.userLoaded = true
    },
  },
})
