import request from '@/utils/request'

export const danmakuApi = {
  getDanmakuByVideoId(videoId) {
    return request.get(`/danmaku/video/${videoId}`)
  },

  sendDanmaku(data) {
    return request.post('/danmaku', data)
  },

  blockDanmaku(id) {
    return request.post(`/danmaku/${id}/block`)
  },

  unblockDanmaku(id) {
    return request.post(`/danmaku/${id}/unblock`)
  },

  deleteDanmaku(id) {
    return request.delete(`/danmaku/${id}`)
  },

  getCreatorDanmaku(params) {
    return request.get('/danmaku/my', { params })
  }
}
