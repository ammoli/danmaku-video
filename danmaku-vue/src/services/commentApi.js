import request from '@/utils/request'

export const commentApi = {
  getCommentsByVideoId(videoId, params) {
    return request.get(`/comment/video/${videoId}`, { params })
  },

  addComment(data) {
    return request.post('/comment', data)
  },

  likeComment(id) {
    return request.post(`/comment/${id}/like`)
  },

  unlikeComment(id) {
    return request.post(`/comment/${id}/unlike`)
  },

  replyComment(id, data) {
    return request.post(`/comment/${id}/reply`, data)
  },

  deleteComment(id) {
    return request.delete(`/comment/${id}`)
  },

  approveComment(id) {
    return request.post(`/comment/${id}/approve`)
  },

  rejectComment(id) {
    return request.post(`/comment/${id}/reject`)
  },

  getCreatorComments(params) {
    return request.get('/comment/my', { params })
  }
}
