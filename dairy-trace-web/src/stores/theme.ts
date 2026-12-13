import { defineStore } from 'pinia'
import { readJson, writeJson } from '../lib/storage'

const THEME_KEY = 'dairy_trace_theme'

export type ThemeMode = 'light' | 'dark'

function applyTheme(mode: ThemeMode) {
  document.documentElement.dataset.theme = mode
}

export function applyThemeFromStorage() {
  const mode = readJson<ThemeMode>(THEME_KEY, 'light')
  applyTheme(mode)
}

export const useThemeStore = defineStore('theme', {
  state: () => ({
    mode: readJson<ThemeMode>(THEME_KEY, 'light') as ThemeMode,
  }),
  actions: {
    setMode(mode: ThemeMode) {
      this.mode = mode
      writeJson(THEME_KEY, mode)
      applyTheme(mode)
    },
    toggle() {
      this.setMode(this.mode === 'dark' ? 'light' : 'dark')
    },
  },
})

