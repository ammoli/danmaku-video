import { defineStore } from 'pinia'

export const useThemeStore = defineStore('theme', {
  state: () => ({
    isDark: localStorage.getItem('theme') === 'dark'
  }),

  actions: {
    toggleTheme() {
      this.isDark = !this.isDark
      localStorage.setItem('theme', this.isDark ? 'dark' : 'light')
      this._applyTheme()
    },

    _applyTheme() {
      const html = document.documentElement
      html.setAttribute('data-theme', this.isDark ? 'dark' : 'light')
      html.classList.toggle('dark', this.isDark)
    },

    initTheme() {
      this._applyTheme()
    }
  }
})
