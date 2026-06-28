<template>
  <div class="history-page">
    <SideNav />

    <main class="main-content">
      <AppHeader />

      <div class="login-prompt" v-if="!userStore.isLoggedIn">
        <el-empty description="登录后查看观看历史">
          <router-link to="/login">
            <el-button type="primary">登录</el-button>
          </router-link>
        </el-empty>
      </div>

      <div v-else class="history-content">
        <div class="history-actions" v-if="historyList.length > 0">
          <button class="clear-btn" @click="handleClearHistory" :disabled="clearing">
            🗑️ 清空历史
          </button>
        </div>

        <div class="video-feed" v-loading="loading">
          <el-empty v-if="!loading && historyList.length === 0" description="暂无观看历史，去看看喜欢的视频吧">
            <router-link to="/home">
              <el-button type="primary">发现更多</el-button>
            </router-link>
          </el-empty>

          <div v-else class="video-grid history-grid">
            <div class="history-item" v-for="item in historyList" :key="item.id">
              <div class="history-card" @click="goToVideo(item)">
                <div class="history-card-cover">
                  <img v-if="item.coverUrl" :src="item.coverUrl" :alt="item.title" />
                  <div v-else class="cover-placeholder">
                    <span class="play-icon">▶</span>
                  </div>
                  <div class="history-card-stats">
                    <span class="history-stat-item">▶ {{ formatCount(item.viewCount || 0) }}</span>
                    <span class="history-stat-item">💬 {{ formatCount(item.danmakuCount || 0) }}</span>
                  </div>
                </div>
                <div class="history-card-info">
                  <h3 class="history-card-title">{{ item.title }}</h3>
                  <div class="history-card-meta">
                    <div class="history-card-uploader" @click.stop="goToUploader(item)">
                      <img v-if="item.avatar" :src="item.avatar" :alt="item.username" class="history-avatar-img" />
                      <div v-else class="history-avatar">{{ item.username?.charAt(0) || 'U' }}</div>
                      <span class="history-uploader-name">{{ item.username || '未知UP主' }}</span>
                    </div>
                    <div class="history-watch-time">{{ formatWatchTime(item.watchTime) }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="load-more" v-if="historyList.length > 0 && hasMore">
            <button class="load-more-btn" @click="loadMore" :disabled="loadingMore">
              {{ loadingMore ? '加载中...' : '加载更多' }}
            </button>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { videoApi } from '@/services/videoApi'
import { ElMessage, ElMessageBox } from 'element-plus'
import SideNav from '@/components/SideNav.vue'
import AppHeader from '@/components/AppHeader.vue'

const router = useRouter()
const userStore = useUserStore()

const formatCount = (count) => {
  if (count >= 10000) return (count / 10000).toFixed(1) + 'w'
  if (count >= 1000) return (count / 1000).toFixed(1) + 'k'
  return count.toString()
}

const goToVideo = (item) => {
  router.push(`/video/${item.id}`)
}

const goToUploader = (item) => {
  if (!item?.userId) return
  router.push(`/user/${item.userId}`)
}

const loading = ref(false)
const loadingMore = ref(false)
const clearing = ref(false)
const historyList = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const hasMore = ref(true)

const formatWatchTime = (timeStr) => {
  if (!timeStr) return ''
  const time = new Date(timeStr)
  const now = new Date()
  const diff = Math.floor((now - time) / 1000)
  if (diff < 60) return '刚刚观看'
  if (diff < 3600) return `${Math.floor(diff / 60)}分钟前观看`
  if (diff < 86400) return `${Math.floor(diff / 3600)}小时前观看`
  if (diff < 2592000) return `${Math.floor(diff / 86400)}天前观看`
  return time.toLocaleDateString('zh-CN') + ' 观看'
}

const loadHistory = async (append = false) => {
  if (!userStore.isLoggedIn) return

  if (append) {
    loadingMore.value = true
  } else {
    loading.value = true
  }

  try {
    const data = await videoApi.getWatchHistory({
      page: currentPage.value,
      size: pageSize.value
    })
    const list = data || []
    historyList.value = append ? [...historyList.value, ...list] : list
    hasMore.value = list.length === pageSize.value
  } catch (e) {
    console.error(e)
    if (!append) {
      historyList.value = []
    }
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const loadMore = () => {
  currentPage.value++
  loadHistory(true)
}

const handleClearHistory = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有观看历史吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    clearing.value = true
    await videoApi.clearWatchHistory()
    historyList.value = []
    hasMore.value = false
    ElMessage.success('已清空观看历史')
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('清空失败')
    }
  } finally {
    clearing.value = false
  }
}

onMounted(() => {
  if (userStore.isLoggedIn) {
    loadHistory()
  }
})
</script>

<style scoped>
.history-page {
  display: flex;
  min-height: 100vh;
  background: var(--dy-bg-primary);
}

.main-content {
  flex: 1;
  margin-left: var(--dy-sidebar-width);
  padding: 0 24px 24px;
  max-width: calc(100vw - var(--dy-sidebar-width));
}

.login-prompt {
  padding: 60px 0;
}

.history-content {
  padding-top: 8px;
}

.history-actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 16px;
}

.clear-btn {
  padding: 8px 16px;
  background: var(--dy-bg-secondary);
  border: 1px solid var(--dy-border);
  border-radius: 8px;
  color: var(--dy-text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.clear-btn:hover:not(:disabled) {
  background: var(--dy-bg-hover);
  color: var(--dy-accent);
  border-color: var(--dy-accent);
}

.clear-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.video-feed {
  padding-top: 8px;
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.history-item {
  position: relative;
}

.history-card {
  display: flex;
  flex-direction: column;
  background: var(--dy-bg-card);
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.history-card:hover {
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.4);
}

.history-card:hover .history-card-cover img {
  transform: scale(1.05);
}

.history-card-cover {
  position: relative;
  width: 100%;
  aspect-ratio: 18 / 9;
  background: var(--dy-bg-secondary);
  overflow: hidden;
}

.history-card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.history-card-cover .cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--dy-bg-hover);
}

.history-card-cover .play-icon {
  font-size: 28px;
  color: var(--dy-text-muted);
  opacity: 0.5;
}

.history-card-duration {
  position: absolute;
  bottom: 6px;
  right: 6px;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  padding: 1px 5px;
  border-radius: 3px;
  font-size: 11px;
  z-index: 2;
}

.history-card-stats {
  position: absolute;
  bottom: 4px;
  left: 8px;
  right: 8px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  z-index: 2;
}

.history-stat-item {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.85);
  background: rgba(0, 0, 0, 0.5);
  padding: 2px 6px;
  border-radius: 4px;
}

.history-card-info {
  padding: 10px 8px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.history-card-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 6px;
}

.history-card-title {
  font-size: 13px;
  font-weight: 500;
  color: var(--dy-text-primary);
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.35;
  min-height: 2.7em;
}

.history-card-uploader {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  transition: opacity 0.2s ease;
}

.history-card-uploader:hover {
  opacity: 0.8;
}

.history-card-uploader:hover .history-uploader-name {
  color: var(--dy-accent);
}

.history-avatar {
  width: 22px;
  height: 22px;
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: bold;
  color: white;
  flex-shrink: 0;
}

.history-avatar-img {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.history-uploader-name {
  font-size: 12px;
  color: var(--dy-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.history-watch-time {
  font-size: 11px;
  color: var(--dy-text-muted);
}


.load-more {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

.load-more-btn {
  padding: 12px 48px;
  background: var(--dy-bg-secondary);
  border: 1px solid var(--dy-border);
  border-radius: 8px;
  color: var(--dy-text-secondary);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.load-more-btn:hover:not(:disabled) {
  background: var(--dy-bg-hover);
  color: var(--dy-text-primary);
}

.load-more-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

@media (min-width: 1600px) {
  .video-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 1400px) {
  .video-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 1100px) {
  .video-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .main-content {
    margin-left: 0;
    padding: 0 16px 16px;
    max-width: 100vw;
  }

  .header {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }

  .video-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
}
</style>