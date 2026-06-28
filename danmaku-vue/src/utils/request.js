import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    const userId = localStorage.getItem('userId')
    if (userId) {
      config.headers['X-User-Id'] = userId
    }
    return config
  },
  (error) => Promise.reject(error)
)

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== undefined && res.code !== 0 && res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      // 透传业务 code 到 Error 对象，方便业务侧按 code 路由处理
      const err = new Error(res.message || '请求失败')
      err.code = res.code
      return Promise.reject(err)
    }
    return res.data !== undefined ? res.data : res
  },
  (error) => {
    if (error.response) {
      const { status, data } = error.response
      if (status === 401) {
        const hadToken = localStorage.getItem('token')
        localStorage.removeItem('token')
        localStorage.removeItem('userId')
        if (hadToken) {
          window.location.reload()
        }
      }
      if (status === 429) {
        return Promise.reject(error)
      }
      const message = data?.message || `请求错误 (${status})`
      ElMessage.error(message)
      const err = new Error(message)
      err.code = data?.code
      err.status = status
      return Promise.reject(err)
    } else if (error.code === 'ECONNABORTED') {
      ElMessage.error('请求超时')
    } else {
      ElMessage.error('网络错误')
    }
    return Promise.reject(error)
  }
)

export default request
