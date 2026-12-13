import { defineStore } from 'pinia'
import type { Role, User } from '../types'
import { apiRequest, getToken, setToken } from '../lib/api'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: '' as string,
    me: null as User | null,
    hydrated: false,
    loadingMe: false,
  }),
  getters: {
    role(): Role | null {
      return this.me?.role ?? null
    },
    isAuthed: (s) => Boolean(s.token),
  },
  actions: {
    async hydrate() {
      if (this.hydrated) return
      this.token = getToken()
      this.hydrated = true
      if (this.token) await this.fetchMe()
    },
    logout() {
      this.token = ''
      this.me = null
      setToken('')
    },
    async register(payload: {
      email: string
      phone?: string
      password: string
      role: Role
      enterpriseName?: string
      licenseName?: string
    }) {
      return apiRequest<User>('/api/auth/register', {
        method: 'POST',
        body: JSON.stringify({
          email: payload.email,
          phone: payload.phone,
          password: payload.password,
          role: payload.role,
          enterpriseName: payload.enterpriseName,
          licenseName: payload.licenseName,
        }),
      })
    },
    async login(payload: { identifier: string; password: string }) {
      const res = await apiRequest<{ token: string; authorization: string }>('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify({
          identifier: payload.identifier,
          password: payload.password,
        }),
      })
      this.token = res.token
      setToken(res.token)
      await this.fetchMe()
      return this.me
    },
    async fetchMe() {
      if (!this.token || this.loadingMe) return
      this.loadingMe = true
      try {
        this.me = await apiRequest<User>('/api/auth/me')
      } catch (e) {
        this.logout()
        throw e
      } finally {
        this.loadingMe = false
      }
    },
  },
})
