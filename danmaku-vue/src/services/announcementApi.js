import request from '@/utils/request'

export const announcementApi = {
  getActiveAnnouncements() {
    return request.get('/announcement/active')
  }
}
