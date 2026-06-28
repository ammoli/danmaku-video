import { defineStore } from 'pinia'

export const useThemeStore = defineStore('theme', {
  state: () => ({
    isDark: localStorage.getItem('theme') === 'dark'
  }),

  getters: {
    /**
     * echarts 图表色值（响应主题切换）
     * brandRgb 提供 "r, g, b" 三元组，供组件拼接 rgba(r,g,b,alpha)
     */
    echartsColors: (state) => {
      if (state.isDark) {
        return {
          brand: '#ff4d6d',
          brandRgb: '255, 77, 109',
          brandSecondary: '#ff6b8a',
          info: '#40a9ff',
          success: '#73d13d',
          successRgb: '115, 209, 61',
          borderColor: '#3a3a3a',
          textColor: '#a0a0a0',
          axisLineColor: '#4a4a4a'
        }
      }
      return {
        brand: '#fe2c55',
        brandRgb: '254, 44, 85',
        brandSecondary: '#ff6b8a',
        info: '#1890ff',
        success: '#52c41a',
        successRgb: '82, 196, 26',
        borderColor: '#ffffff',
        textColor: '#666666',
        axisLineColor: '#e5e5e5'
      }
    }
  },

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
