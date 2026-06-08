import request from '@/utils/request'

export const followApi = {
  getFollowStatus(userId) {
    return request.get(`/user/follow/status/${userId}`)
  },

  followUser(userId) {
    return request.post(`/user/follow/${userId}`)
  },

  unfollowUser(userId) {
    return request.delete(`/user/follow/${userId}`)
  },

  getFollowingList(userId, params) {
    return request.get(`/user/follow/following/${userId}`, { params })
  },

  removeFollower(followerId) {
    return request.delete(`/user/follow/follower/${followerId}`)
  },

  getFollowersList(userId, params) {
    return request.get(`/user/follow/followers/${userId}`, { params })
  },

  getFollowersListCreator(params) {
    const userId = localStorage.getItem('userId')
    return request.get(`/user/follow/followers/${userId}`, { params })
  },

  getFollowingListCreator(params) {
    const userId = localStorage.getItem('userId')
    return request.get(`/user/follow/following/${userId}`, { params })
  }
}
