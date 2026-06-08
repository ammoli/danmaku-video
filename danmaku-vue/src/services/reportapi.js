import request from '@/utils/request'

export const reportApi = {
  submitReport(data) {
    return request.post('/report', data)
  }
}
