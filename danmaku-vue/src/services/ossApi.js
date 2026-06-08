import request from '@/utils/request'

export const ossApi = {
  uploadAvatar(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/oss/upload/avatar', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  uploadCover(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/oss/upload/cover', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  uploadVideo(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/oss/upload/video', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  uploadVideoWithProgress(formData, onProgress) {
    return new Promise((resolve, reject) => {
      const xhr = new XMLHttpRequest()

      xhr.upload.addEventListener('progress', (e) => {
        if (e.lengthComputable) {
          const progress = Math.round((e.loaded / e.total) * 100)
          onProgress(progress)
        }
      })

      xhr.addEventListener('load', () => {
        if (xhr.status >= 200 && xhr.status < 300) {
          try {
            const res = JSON.parse(xhr.responseText)
            if (res.code === 0 || res.code === 200) {
              resolve(res.data)
            } else {
              reject(new Error(res.message || '上传失败'))
            }
          } catch (e) {
            reject(e)
          }
        } else {
          reject(new Error(`HTTP ${xhr.status}`))
        }
      })

      xhr.addEventListener('error', () => reject(new Error('网络错误')))
      xhr.addEventListener('abort', () => reject(new Error('上传已取消')))

      xhr.open('POST', '/api/oss/upload/video')

      const token = localStorage.getItem('token')
      if (token) {
        xhr.setRequestHeader('Authorization', `Bearer ${token}`)
      }
      const userId = localStorage.getItem('userId')
      if (userId) {
        xhr.setRequestHeader('X-User-Id', userId)
      }

      xhr.send(formData)
    })
  },

  uploadFile(file, type = 'other') {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('type', type)
    return request.post('/oss/upload/file', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}
