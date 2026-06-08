import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/services/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('admin_token') || '')
  const adminInfo = ref(
    JSON.parse(localStorage.getItem('admin_info') || '{}')
  )

  const isLoggedIn = computed(() => !!token.value)
  const nickname = computed(() => adminInfo.value.username || '管理员')
  const avatar = computed(() => adminInfo.value.avatar || '')
  const email = computed(() => adminInfo.value.email || '')

  async function login(username, password) {
    const data = await authApi.login(username, password)
    token.value = data.token
    adminInfo.value = {
      ...data.admin,
      role: 2,
    }
    localStorage.setItem('admin_token', data.token)
    localStorage.setItem('admin_info', JSON.stringify(adminInfo.value))
    return data
  }

  async function logout() {
    try {
      await authApi.logout()
    } finally {
      token.value = ''
      adminInfo.value = {}
      localStorage.removeItem('admin_token')
      localStorage.removeItem('admin_info')
    }
  }

  async function fetchAdminInfo() {
    const data = await authApi.getAdminInfo()
    adminInfo.value = {
      ...data,
      role: 2,
    }
    localStorage.setItem('admin_info', JSON.stringify(adminInfo.value))
    return data
  }

  async function updateAdminInfo(updateData) {
    await authApi.updateAdminInfo(updateData)
    adminInfo.value = { ...adminInfo.value, ...updateData }
    localStorage.setItem('admin_info', JSON.stringify(adminInfo.value))
  }

  async function updatePassword(oldPassword, newPassword) {
    return authApi.updatePassword(oldPassword, newPassword)
  }

  return {
    token,
    adminInfo,
    isLoggedIn,
    nickname,
    avatar,
    email,
    login,
    logout,
    fetchAdminInfo,
    updateAdminInfo,
    updatePassword,
  }
})
