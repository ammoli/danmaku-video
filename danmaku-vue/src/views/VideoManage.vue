<template>
  <div class="video-manage-container">
    <SideNav />

    <main class="main-content">
      <AppHeader />

      <div class="manage-layout">
        <div class="page-header">
          <h1 class="page-title">视频管理</h1>
          <button class="upload-btn" @click="handleUpload">
            <span>＋</span>
            上传视频
          </button>
        </div>

        <div class="video-list" v-loading="loading">
          <el-empty v-if="!loading && videos.length === 0" description="暂无视频，快去上传吧" />

          <div v-else class="video-items">
            <div v-for="video in videos" :key="video.id" class="video-item">
              <div class="video-cover">
                <img v-if="video.coverUrl" :src="video.coverUrl" :alt="video.title" />
                <span v-else class="cover-placeholder">🎬</span>
              </div>
              <div class="video-info">
                <h3 class="video-title">{{ video.title }}</h3>
                <div class="video-meta">
                  <span>▶ {{ formatCount(video.viewCount || 0) }}播放</span>
                  <span>💬 {{ formatCount(video.danmakuCount || 0) }}弹幕</span>
                  <span>{{ formatDate(video.createTime) }}</span>
                </div>
                <div class="video-status" :class="getStatusClass(video.status)">
                  {{ getStatusText(video.status) }}
                </div>
              </div>
              <div class="video-actions">
                <button class="action-btn edit" @click="handleEdit(video)">编辑</button>
                <button class="action-btn delete" @click="handleDelete(video)">删除</button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import SideNav from '@/components/SideNav.vue'
import AppHeader from '@/components/AppHeader.vue'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const videos = ref([])
const loading = ref(false)

const formatCount = (count) => {
  if (count >= 10000) return (count / 10000).toFixed(1) + '万'
  return count.toString()
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const getStatusText = (status) => {
  const map = { 0: '审核中', 1: '已发布', 2: '已拒绝' }
  return map[status] ?? '未知'
}

const getStatusClass = (status) => {
  const map = { 0: 'pending', 1: 'published', 2: 'rejected' }
  return map[status] ?? ''
}

const fetchVideos = async () => {
  loading.value = true
  try {
    videos.value = []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleUpload = () => {
  router.push('/creator')
}

const handleEdit = (video) => {
  router.push(`/video/${video.id}`)
}

const handleDelete = async (video) => {
  try {
    await ElMessageBox.confirm('确定要删除这个视频吗？', '提示', { type: 'warning' })
    ElMessage.success('删除成功')
    fetchVideos()
  } catch {
    // cancelled
  }
}

onMounted(() => {
  if (userStore.isLoggedIn) fetchVideos()
})
</script>

<style scoped>
.video-manage-container {
  display: flex;
  min-height: 100vh;
  background: var(--dy-bg-primary);
}

.main-content {
  flex: 1;
  margin-left: 72px;
  padding: 24px 32px;
}

.manage-layout {
  max-width: 960px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: var(--dy-text-primary);
}

.upload-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  background: linear-gradient(135deg, var(--dy-accent) 0%, #e6264d 100%);
  border: none;
  border-radius: 10px;
  color: white;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
}

.upload-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(254, 44, 85, 0.3);
}

.video-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: var(--dy-bg-card);
  border: 1px solid var(--dy-border);
  border-radius: 12px;
  margin-bottom: 12px;
  transition: all 0.2s ease;
}

.video-item:hover {
  border-color: var(--dy-accent);
}

.video-cover {
  width: 160px;
  height: 90px;
  border-radius: 8px;
  overflow: hidden;
  background: var(--dy-bg-secondary);
  flex-shrink: 0;
}

.video-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  font-size: 32px;
}

.video-info {
  flex: 1;
  min-width: 0;
}

.video-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.video-meta {
  display: flex;
  gap: 12px;
  font-size: 13px;
  color: var(--dy-text-muted);
  margin-bottom: 6px;
}

.video-status {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.video-status.pending {
  background: rgba(250, 173, 20, 0.15);
  color: #faad14;
}

.video-status.published {
  background: rgba(82, 196, 26, 0.15);
  color: #52c41a;
}

.video-status.rejected {
  background: rgba(245, 34, 45, 0.15);
  color: #f5222d;
}

.video-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.action-btn {
  padding: 6px 14px;
  border: none;
  border-radius: 6px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.action-btn.edit {
  background: var(--dy-bg-secondary);
  color: var(--dy-text-primary);
}

.action-btn.edit:hover {
  background: var(--dy-accent);
  color: white;
}

.action-btn.delete {
  background: var(--dy-bg-secondary);
  color: var(--dy-text-secondary);
}

.action-btn.delete:hover {
  background: #f5222d;
  color: white;
}
</style>
