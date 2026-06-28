import request from '@/utils/request'

export const videoApi = {
  getVideoList(params) {
    return request.get('/video/list', { params })
  },

  getHotVideos(params) {
    return request.get('/video/hot', { params })
  },

  getVideoById(id) {
    return request.get(`/video/${id}`)
  },

  getVideoStatus(id) {
    return request.get(`/video/${id}/status`)
  },

  getVideosByUserId(userId) {
    return request.get(`/video/user/${userId}`)
  },

  likeVideo(id) {
    return request.post(`/video/${id}/like`)
  },

  unlikeVideo(id) {
    return request.delete(`/video/${id}/like`)
  },

  favoriteVideo(id) {
    return request.post(`/video/${id}/favorite`)
  },

  unfavoriteVideo(id) {
    return request.delete(`/video/${id}/favorite`)
  },

  getMyVideos(params) {
    return request.get('/video/my', { params })
  },

  getMyFavorites(params) {
    return request.get('/video/my/favorites', { params })
  },

  getCategories() {
    return request.get('/video/categories')
  },

  uploadVideo(data) {
    return request.post('/video', data)
  },

  deleteVideo(id) {
    return request.delete(`/video/${id}`)
  },

  updateVideo(id, data) {
    return request.put(`/video/${id}`, data)
  },

  recordWatchHistory(id) {
    return request.post(`/video/${id}/history`)
  },

  getWatchHistory(params) {
    return request.get('/video/my/history', { params })
  },

  clearWatchHistory() {
    return request.delete('/video/my/history')
  },

  deleteWatchHistory(videoId) {
    return request.delete(`/video/${videoId}/history`)
  }
}
