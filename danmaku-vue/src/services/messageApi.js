import request from '@/utils/request'

export const messageApi = {
  getConversationList(params) {
    return request.get('/message/conversations', { params })
  },

  getConversationDetail(userId, params) {
    return request.get(`/message/conversation/${userId}`, { params })
  },

  sendMessage(data) {
    return request.post('/message/send', data)
  },

  markAsRead(id) {
    return request.put(`/message/conversation/${id}/read`)
  },

  deleteConversation(id) {
    return request.delete(`/message/conversation/${id}`)
  }
}
