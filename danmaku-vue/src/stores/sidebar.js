import { defineStore } from 'pinia'

/**
 * 侧边栏抽屉状态管理（仅移动端生效）
 * 桌面端 SideNav 始终固定显示，不读取此 store
 */
export const useSidebarStore = defineStore('sidebar', {
  state: () => ({
    isOpen: false
  }),

  actions: {
    open() {
      this.isOpen = true
    },

    close() {
      this.isOpen = false
    },

    toggle() {
      this.isOpen = !this.isOpen
    }
  }
})
