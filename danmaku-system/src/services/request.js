import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000,
})

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('admin_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  (response) => {
    const { data } = response
    if (data.code !== 200) {
      return Promise.reject(new Error(data.message || '请求失败'))
    }
    return data.data
  },
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('admin_token')
      localStorage.removeItem('admin_info')
      window.location.href = '/login'
    }
    const msg = error.response?.data?.message || error.message || '请求失败'
    return Promise.reject(new Error(msg))
  }
)

export default request

export const authApi = {
  login(username, password) {
    return request.post('/admin/login', { username, password })
  },
  logout() {
    return request.post('/admin/logout')
  },
  getAdminInfo() {
    return request.get('/admin/info')
  },
  updateAdminInfo(data) {
    return request.put('/admin/info', data)
  },
  updatePassword(oldPassword, newPassword) {
    return request.put('/admin/password', { oldPassword, newPassword })
  },
}

export const adminApi = {
  getVideoList(params) {
    return request.get('/admin/video/list', { params })
  },
  getVideoById(id) {
    return request.get(`/admin/video/${id}`)
  },
  updateVideoStatus(id, status) {
    return request.put(`/admin/video/${id}/status`, null, { params: { status } })
  },
  deleteVideo(id) {
    return request.delete(`/admin/video/${id}`)
  },

  getUserList(params) {
    return request.get('/admin/user/list', { params })
  },
  getUserById(id) {
    return request.get(`/admin/user/${id}`)
  },
  updateUserStatus(id, status) {
    return request.put(`/admin/user/${id}/status`, null, { params: { status } })
  },
  deleteUser(id) {
    return request.delete(`/admin/user/${id}`)
  },
  assignUserRole(userId, roleId) {
    return request.put(`/admin/user/${userId}/role`, { roleId })
  },

  getDanmakuList(params) {
    return request.get('/admin/danmaku/list', { params })
  },
  getDanmakuByVideoId(videoId) {
    return request.get(`/admin/danmaku/video/${videoId}`)
  },
  deleteDanmaku(id) {
    return request.delete(`/admin/danmaku/${id}`)
  },

  getReportList(params) {
    return request.get('/admin/report/list', { params })
  },
  handleReport(id, data) {
    return request.put(`/admin/report/${id}/handle`, data)
  },

  getCreatorApplicationList(params) {
    return request.get('/admin/creator/list', { params })
  },
  reviewCreatorApplication(id, data) {
    return request.put(`/admin/creator/${id}/review`, data)
  },

  getAnnouncementList(params) {
    return request.get('/admin/announcement/list', { params })
  },
  createAnnouncement(data) {
    return request.post('/admin/announcement', data)
  },
  updateAnnouncement(id, data) {
    return request.put(`/admin/announcement/${id}`, data)
  },
  deleteAnnouncement(id) {
    return request.delete(`/admin/announcement/${id}`)
  },

  getRoleList() {
    return request.get('/admin/role/list')
  },
  createRole(data) {
    return request.post('/admin/role', data)
  },
  updateRole(id, data) {
    return request.put(`/admin/role/${id}`, data)
  },
  deleteRole(id) {
    return request.delete(`/admin/role/${id}`)
  },
  assignPermissions(roleId, permissionIds) {
    return request.post(`/admin/role/${roleId}/permissions`, { permissionIds })
  },
  getPermissionsByRoleId(roleId) {
    return request.get(`/admin/role/${roleId}/permissions`)
  },
  getAllPermissions() {
    return request.get('/admin/role/permissions')
  },

  getViolationCategoryList() {
    return request.get('/admin/violation-category/list')
  },
  getActiveViolationCategories() {
    return request.get('/admin/violation-category/active')
  },
  createViolationCategory(data) {
    return request.post('/admin/violation-category', data)
  },
  updateViolationCategory(id, data) {
    return request.put(`/admin/violation-category/${id}`, data)
  },
  deleteViolationCategory(id) {
    return request.delete(`/admin/violation-category/${id}`)
  },
}

export const statsApi = {
  getSummary() {
    return request.get('/admin/stats/summary')
  },
  getDanmakuTrend(period) {
    return request.get('/admin/stats/danmaku-trend', { params: { period: period || '7d' } })
  },
  getUserActivity() {
    return request.get('/admin/stats/user-activity')
  },
  getTopVideos(limit) {
    return request.get('/admin/stats/top-videos', { params: { limit: limit || 10 } })
  },
}
