import request from '@/utils/request'

export const userApi = {
  login(data) {
    return request.post('/user/login', data)
  },

  register(data) {
    return request.post('/user/register', data)
  },

  getUserInfo() {
    return request.get('/user/info')
  },

  getUserById(userId) {
    return request.get(`/user/${userId}`)
  },

  updateUsername(username) {
    return request.put('/user/username', null, { params: { username } })
  },

  updateUserInfo(data) {
    return request.put('/user/info', null, { params: data })
  },

  updatePassword(oldPassword, newPassword) {
    return request.put('/user/password', null, { params: { oldPassword, newPassword } })
  }
}
