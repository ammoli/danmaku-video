<template>
  <div class="upload-page">
    <h2 class="page-title">投稿</h2>

    <!-- 步骤 1: 上传视频 -->
    <div class="upload-section" v-if="!uploaded">
      <div class="upload-card">
        <div class="upload-area" @click="triggerFileInput" @dragover.prevent @drop.prevent="handleDrop">
          <input ref="fileInput" type="file" accept="video/*" class="file-input" @change="handleFileChange" />
          <div class="uploading-overlay" v-if="uploadingFile">
            <div class="upload-spinner"></div>
            <p class="uploading-text">正在上传视频...</p>
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: uploadProgress + '%' }"></div>
            </div>
            <p class="progress-text">{{ uploadProgress }}%</p>
          </div>
          <template v-else>
            <svg viewBox="0 0 24 24" width="64" height="64" fill="none" class="upload-icon">
              <path d="M19.35 10.04C18.67 6.59 15.64 4 12 4 9.11 4 6.6 5.64 5.35 8.04 2.34 8.36 0 10.91 0 14c0 3.31 2.69 6 6 6h13c2.76 0 5-2.24 5-5 0-2.64-2.05-4.78-4.65-4.96zM14 13v4h-4v-4H7l5-5 5 5h-3z" fill="#ccc"/>
            </svg>
            <p class="upload-text">点击或拖拽视频文件到此区域</p>
            <p class="upload-hint">支持 MP4、AVI、MOV 格式，最大 2GB</p>
          </template>
        </div>
      </div>
    </div>

    <!-- 步骤 2: 编辑视频信息 -->
    <div class="edit-section" v-if="uploaded">
      <div class="edit-layout">
        <div class="edit-form">
          <!-- 基本信息 -->
          <div class="form-card">
            <h3 class="card-title">基本信息</h3>

            <div class="form-group">
              <label class="form-label">视频标题</label>
              <input
                type="text"
                class="form-input"
                v-model="videoInfo.title"
                maxlength="100"
                placeholder="请输入视频标题"
              />
              <span class="char-count">{{ videoInfo.title.length }} / 100</span>
            </div>

            <div class="form-group">
              <label class="form-label">视频简介</label>
              <textarea
                class="form-textarea"
                v-model="videoInfo.description"
                maxlength="500"
                rows="4"
                placeholder="请输入视频简介"
              ></textarea>
              <span class="char-count">{{ videoInfo.description.length }} / 500</span>
            </div>

            <div class="form-group">
              <label class="form-label">分区</label>
              <select class="form-select" v-model="videoInfo.category">
                <option :value="null">请选择分区</option>
                <option v-for="cat in categories" :key="cat.id" :value="cat.id">{{ cat.name }}</option>
              </select>
            </div>

            <div class="form-group">
              <label class="form-label">标签</label>
              <input
                type="text"
                class="form-input"
                v-model="videoInfo.tags"
                placeholder="多个标签用逗号分隔"
              />
            </div>
          </div>

          <!-- 封面设置 -->
          <div class="form-card">
            <h3 class="card-title">封面设置</h3>
            <div class="cover-area" @click="triggerCoverInput">
              <input ref="coverInput" type="file" accept="image/*" class="file-input" @change="handleCoverChange" />
              <div class="cover-preview" v-if="videoInfo.cover">
                <img :src="videoInfo.cover" alt="封面预览" />
              </div>
              <div class="cover-placeholder" v-else>
                <svg viewBox="0 0 24 24" width="48" height="48" fill="none" class="cover-icon">
                  <path d="M21 19V5c0-1.1-.9-2-2-2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2zM8.5 13.5l2.5 3.01L14.5 12l4.5 6H5l3.5-4.5z" fill="#ccc"/>
                </svg>
                <p class="cover-text">点击更换封面</p>
              </div>
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="form-actions">
            <button class="btn-cancel" @click="cancelUpload">取消</button>
            <button class="btn-submit" @click="submitVideo" :disabled="uploading">
              {{ uploading ? '发布中...' : '发布视频' }}
            </button>
          </div>
        </div>

        <!-- 视频预览 -->
        <div class="preview-panel">
          <h3 class="preview-title">视频预览</h3>
          <div class="preview-content">
            <div class="video-preview">
              <video ref="videoPreview" :src="videoInfo.videoUrl" controls></video>
            </div>
            <div class="video-info">
              <p class="video-name">{{ videoInfo.fileName || '未选择文件' }}</p>
              <p class="video-size">{{ formatSize(videoInfo.fileSize) }}</p>
            </div>
            <div class="cover-actions" v-if="videoInfo.cover">
              <button class="btn-small" @click="triggerCoverInput">更换</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { videoApi } from '@/services/videoApi'
import { ossApi } from '@/services/ossApi'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const fileInput = ref(null)
const coverInput = ref(null)
const videoPreview = ref(null)
const uploaded = ref(false)
const uploadingFile = ref(false)
const uploadProgress = ref(0)
const uploadedVideoUrl = ref('')

const videoInfo = ref({
  title: '',
  description: '',
  category: null,
  tags: '',
  videoUrl: '',
  fileName: '',
  fileSize: 0,
  cover: '',
  coverFile: null
})

const categories = ref([])

const loadCategories = async () => {
  try {
    const res = await videoApi.getCategories()
    categories.value = Array.isArray(res) ? res : []
  } catch (e) {
    console.error('加载分类失败', e)
  }
}

const triggerFileInput = () => {
  fileInput.value?.click()
}

const handleFileChange = (e) => {
  const file = e.target.files[0]
  if (file) {
    processVideo(file)
  }
}

const handleDrop = (e) => {
  const file = e.dataTransfer.files[0]
  if (file && file.type.startsWith('video/')) {
    processVideo(file)
  }
}

const processVideo = async (file) => {
  uploadingFile.value = true
  uploadProgress.value = 0

  videoInfo.value.fileName = file.name
  videoInfo.value.fileSize = file.size
  videoInfo.value.videoUrl = URL.createObjectURL(file)

  const nameWithoutExt = file.name.replace(/\.[^/.]+$/, '')
  videoInfo.value.title = nameWithoutExt

  const video = document.createElement('video')
  video.src = URL.createObjectURL(file)
  await new Promise((resolve) => {
    video.addEventListener('loadeddata', () => {
      video.currentTime = 1
    })
    video.addEventListener('seeked', () => {
      const canvas = document.createElement('canvas')
      canvas.width = video.videoWidth
      canvas.height = video.videoHeight
      const ctx = canvas.getContext('2d')
      ctx.drawImage(video, 0, 0)
      videoInfo.value.cover = canvas.toDataURL('image/jpeg', 0.8)
      resolve()
    })
  })

  try {
    const formData = new FormData()
    formData.append('file', file)

    const response = await ossApi.uploadVideoWithProgress(formData, (progress) => {
      uploadProgress.value = progress
    })
    uploadedVideoUrl.value = response

    uploadingFile.value = false
    uploaded.value = true
  } catch (e) {
    console.error('视频上传失败', e)
    alert('视频上传失败，请重试')
    uploadingFile.value = false
    resetForm()
  }
}

const triggerCoverInput = () => {
  coverInput.value?.click()
}

const handleCoverChange = (e) => {
  const file = e.target.files[0]
  if (file) {
    videoInfo.value.coverFile = file
    videoInfo.value.cover = URL.createObjectURL(file)
  }
}

const formatSize = (bytes) => {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return (bytes / Math.pow(k, i)).toFixed(1) + ' ' + sizes[i]
}

const cancelUpload = () => {
  if (confirm('确定要取消上传吗？')) {
    resetForm()
  }
}

const uploading = ref(false)

const submitVideo = async () => {
  if (!videoInfo.value.title) {
    alert('请输入视频标题')
    return
  }
  if (!uploadedVideoUrl.value) {
    alert('视频文件未上传成功')
    return
  }

  uploading.value = true
  try {
    let coverUrl = ''
    if (videoInfo.value.coverFile) {
      const coverRes = await ossApi.uploadCover(videoInfo.value.coverFile)
      coverUrl = coverRes
    } else if (videoInfo.value.cover && videoInfo.value.cover.startsWith('data:')) {
      const blob = dataURItoBlob(videoInfo.value.cover)
      const coverRes = await ossApi.uploadCover(blob)
      coverUrl = coverRes
    }

    await videoApi.uploadVideo({
      title: videoInfo.value.title,
      description: videoInfo.value.description,
      categoryId: videoInfo.value.category,
      tags: videoInfo.value.tags,
      videoUrl: uploadedVideoUrl.value,
      coverUrl: coverUrl
    })
    alert('发布成功！')
    router.push('/creator/works-manage')
  } catch (e) {
    console.error('发布失败', e)
    alert('发布失败，请重试')
  } finally {
    uploading.value = false
  }
}

const dataURItoBlob = (dataURI) => {
  const byteString = atob(dataURI.split(',')[1])
  const mimeString = dataURI.split(',')[0].split(':')[1].split(';')[0]
  const ab = new ArrayBuffer(byteString.length)
  const ia = new Uint8Array(ab)
  for (let i = 0; i < byteString.length; i++) {
    ia[i] = byteString.charCodeAt(i)
  }
  return new Blob([ab], { type: mimeString })
}

const resetForm = () => {
  uploaded.value = false
  uploadingFile.value = false
  uploadProgress.value = 0
  uploadedVideoUrl.value = ''
  videoInfo.value = {
    title: '',
    description: '',
    category: null,
    tags: '',
    videoUrl: '',
    fileName: '',
    fileSize: 0,
    cover: '',
    coverFile: null
  }
}

onMounted(() => {
  if (!userStore.isLoggedIn) {
    router.push('/home')
  }
  loadCategories()
})
</script>

<style scoped>
.upload-page {
  padding: 24px 32px;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin: 0 0 24px;
}

/* 上传区域 */
.upload-card {
  background: var(--dy-bg-card);
  border-radius: 8px;
  padding: 40px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.upload-area {
  border: 2px dashed var(--dy-border);
  border-radius: 8px;
  padding: 60px 40px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
}

.upload-area:hover {
  border-color: var(--dy-color-danger);
  background: var(--dy-color-danger-bg);
}

.uploading-overlay {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 20px;
}

.upload-spinner {
  width: 48px;
  height: 48px;
  border: 4px solid var(--dy-border);
  border-top-color: var(--dy-color-danger);
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.uploading-text {
  font-size: 16px;
  color: var(--dy-text-secondary);
  margin: 0;
}

.progress-bar {
  width: 80%;
  max-width: 300px;
  height: 8px;
  background: var(--dy-bg-hover);
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #ff6b6b 0%, #ee5a6f 100%);
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 14px;
  color: var(--dy-text-muted);
  margin: 0;
}

.upload-icon {
  margin-bottom: 16px;
  opacity: 0.6;
}

.upload-text {
  font-size: 16px;
  color: var(--dy-text-secondary);
  margin: 0 0 8px;
}

.upload-hint {
  font-size: 13px;
  color: var(--dy-text-muted);
  margin: 0;
}

.file-input {
  display: none;
}

/* 编辑区域 */
.edit-layout {
  display: flex;
  gap: 24px;
}

.edit-form {
  flex: 1;
  min-width: 0;
}

.form-card {
  background: var(--dy-bg-card);
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin: 0 0 20px;
}

.form-group {
  margin-bottom: 16px;
  position: relative;
}

.form-group:last-child {
  margin-bottom: 0;
}

.form-label {
  display: block;
  font-size: 13px;
  color: var(--dy-text-secondary);
  margin-bottom: 8px;
}

.form-input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid var(--dy-border);
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s;
}

.form-input:focus {
  border-color: var(--dy-color-danger);
}

.form-textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid var(--dy-border);
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  resize: vertical;
  font-family: inherit;
  transition: border-color 0.2s;
}

.form-textarea:focus {
  border-color: var(--dy-color-danger);
}

.form-select {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid var(--dy-border);
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  background: var(--dy-bg-card);
  cursor: pointer;
}

.form-select:focus {
  border-color: var(--dy-color-danger);
}

.char-count {
  position: absolute;
  right: 0;
  bottom: -18px;
  font-size: 11px;
  color: var(--dy-text-muted);
}

/* 封面设置 */
.cover-area {
  border: 2px dashed var(--dy-border);
  border-radius: 8px;
  padding: 40px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
  min-height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-area:hover {
  border-color: var(--dy-color-danger);
  background: var(--dy-color-danger-bg);
}

.cover-preview {
  max-width: 100%;
}

.cover-preview img {
  max-width: 240px;
  max-height: 140px;
  border-radius: 4px;
  object-fit: cover;
}

.cover-icon {
  margin-bottom: 8px;
  opacity: 0.6;
}

.cover-text {
  font-size: 13px;
  color: var(--dy-text-muted);
  margin: 0;
}

/* 操作按钮 */
.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 8px;
}

.btn-cancel {
  padding: 10px 24px;
  background: var(--dy-bg-secondary);
  border: 1px solid var(--dy-border);
  border-radius: 6px;
  font-size: 14px;
  color: var(--dy-text-secondary);
  cursor: pointer;
  transition: all 0.2s;
}

.btn-cancel:hover {
  background: var(--dy-bg-hover);
  color: var(--dy-text-primary);
}

.btn-submit {
  padding: 10px 24px;
  background: linear-gradient(90deg, #ff6b6b 0%, #ee5a6f 100%);
  border: none;
  border-radius: 6px;
  font-size: 14px;
  color: white;
  cursor: pointer;
  transition: opacity 0.2s;
}

.btn-submit:hover {
  opacity: 0.9;
}

/* 预览面板 */
.preview-panel {
  width: 300px;
  flex-shrink: 0;
}

.preview-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin: 0 0 16px;
}

.preview-content {
  background: var(--dy-bg-card);
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.video-preview {
  width: 100%;
  border-radius: 6px;
  overflow: hidden;
  background: #000;
  margin-bottom: 12px;
}

.video-preview video {
  width: 100%;
  display: block;
}

.video-info {
  margin-bottom: 8px;
}

.video-name {
  font-size: 13px;
  color: var(--dy-text-primary);
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.video-size {
  font-size: 12px;
  color: var(--dy-text-muted);
  margin: 0;
}

.cover-actions {
  display: flex;
  justify-content: flex-end;
}

.btn-small {
  padding: 4px 12px;
  background: var(--dy-bg-secondary);
  border: 1px solid var(--dy-border);
  border-radius: 4px;
  font-size: 12px;
  color: var(--dy-text-secondary);
  cursor: pointer;
  transition: all 0.2s;
}

.btn-small:hover {
  background: var(--dy-bg-hover);
  color: var(--dy-text-primary);
}
</style>
