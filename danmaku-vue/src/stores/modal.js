import { defineStore } from 'pinia'

export const useModalStore = defineStore('modal', {
  state: () => ({
    showLoginModal: false,
    showRegisterModal: false
  }),

  actions: {
    openLoginModal() {
      this.showLoginModal = true
    },
    closeLoginModal() {
      this.showLoginModal = false
    },
    openRegisterModal() {
      this.showRegisterModal = true
    },
    closeRegisterModal() {
      this.showRegisterModal = false
    }
  }
})
