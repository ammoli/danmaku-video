import request from '@/utils/request'

export const creatorApi = {
  getDataOverview() {
    return request.get('/creator/data/overview')
  },

  getFansAnalysis() {
    return request.get('/creator/data/fans')
  },

  getWorksAnalysis(params) {
    return request.get('/creator/data/works', { params })
  },

  applyCreator(data) {
    return request.post('/creator/apply', data)
  }
}
