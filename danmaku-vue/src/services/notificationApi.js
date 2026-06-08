import request from '@/utils/request'

export const notificationApi = {
  getNotifications(params) {
    return request.get('/announcement/list', { params })
  },

  getUnreadCount() {
    return request.get('/announcement/unread-count')
  },

  markAsRead(id) {
    return request.put(`/announcement/${id}/read`)
  },

  markAllAsRead() {
    return request.put('/announcement/read-all')
  }
}
