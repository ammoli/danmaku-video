<template>
  <div class="favorites-page-container">
    <SideNav />

    <main class="main-content">
      <AppHeader />

      <div class="favorites-layout">
        <div class="favorites-header">
          <h1 class="page-title">我的收藏</h1>
          <span class="favorite-count" v-if="favoriteTotal > 0">共 {{ favoriteTotal }} 个收藏</span>
        </div>

        <div class="favorite-tabs">
          <button
            v-for="sort in favoriteSorts"
            :key="sort.value"
            class="sort-btn"
            :class="{ active: favoriteSort === sort.value }"
            @click="handleFavoriteSortChange(sort.value)"
          >
            {{ sort.label }}
          </button>
        </div>

        <div v-if="loading" class="content-loading">
          <el-icon class="is-loading"><Loading /></el-icon>
          <p>加载中...</p>
        </div>

        <div v-else-if="myFavorites.length > 0" class="video-grid">
          <div
            v-for="video in myFavorites"
            :key="video.id"
            class="video-item favorite-item"
            @click="goToVideoDetail(video.id)"
          >
            <div class="video-cover">
              <img :src="video.coverUrl" :alt="video.title" />
              <div class="video-duration">{{ formatDuration(video.duration) }}</div>
              <div class="video-stats">
                <span>▶ {{ formatCount(video.viewCount || 0) }}</span>
                <span>💬 {{ formatCount(video.danmakuCount || 0) }}</span>
              </div>
              <button
                class="unfavorite-btn"
                @click.stop="handleUnfavorite(video)"
                title="取消收藏"
              >
                ⭐
              </button>
            </div>
            <div class="video-info">
              <h4 class="video-title">{{ video.title }}</h4>
              <div class="video-meta">
                <span class="uploader-name">{{ video.username || '未知UP主' }}</span>
                <span class="favorite-time" v-if="video.favoriteTime">{{ formatTime(video.favoriteTime) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="content-empty">
          <span class="empty-icon">⭐</span>
          <p>还没有收藏内容</p>
          <router-link to="/home" class="empty-action">去首页看看</router-link>
        </div>

        <div class="pagination-wrapper" v-if="favoriteTotal > pageSize">
          <el-pagination
            v-model:current-page="favoritePage"
            :page-size="pageSize"
            :total="favoriteTotal"
            layout="prev, pager, next"
            @current-change="handleFavoritePageChange"
          />
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { videoApi } from '@/services/videoApi'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import SideNav from '@/components/SideNav.vue'
import AppHeader from '@/components/AppHeader.vue'

const router = useRouter()

const myFavorites = ref([])
const loading = ref(false)
const favoritePage = ref(1)
const favoriteTotal = ref(0)
const favoriteSort = ref('latest')
const pageSize = 20

const favoriteSorts = [
  { label: '最近收藏', value: 'latest' },
  { label: '最多播放', value: 'play' },
  { label: '最近投稿', value: 'newest' }
]

const formatCount = (count) => {
  if (count >= 10000) {
    return (count / 10000).toFixed(1) + 'w'
  }
  if (count >= 1000) {
    return (count / 1000).toFixed(1) + 'k'
  }
  return count.toString()
}

const formatDuration = (seconds) => {
  if (!seconds) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const time = new Date(timeStr)
  const now = new Date()
  const diff = Math.floor((now - time) / 1000)
  if (diff < 60) return '刚刚'
  if (diff < 3600) return `${Math.floor(diff / 60)}分钟前`
  if (diff < 86400) return `${Math.floor(diff / 3600)}小时前`
  if (diff < 2592000) return `${Math.floor(diff / 86400)}天前`
  return time.toLocaleDateString('zh-CN')
}

const loadMyFavorites = async () => {
  try {
    loading.value = true
    const params = {
      page: favoritePage.value,
      size: pageSize,
      sort: favoriteSort.value
    }
    const data = await videoApi.getMyFavorites(params)
    if (data?.records) {
      myFavorites.value = data.records
      favoriteTotal.value = data.total || data.records.length
    } else if (Array.isArray(data)) {
      myFavorites.value = data
      favoriteTotal.value = data.length
    } else {
      myFavorites.value = []
      favoriteTotal.value = 0
    }
  } catch (e) {
    console.error('加载收藏列表失败:', e)
    myFavorites.value = []
    favoriteTotal.value = 0
  } finally {
    loading.value = false
  }
}

const handleFavoriteSortChange = async (sort) => {
  favoriteSort.value = sort
  favoritePage.value = 1
  await loadMyFavorites()
}

const handleFavoritePageChange = async (page) => {
  favoritePage.value = page
  await loadMyFavorites()
}

const handleUnfavorite = async (video) => {
  try {
    await videoApi.unfavoriteVideo(video.id)
    ElMessage.success('已取消收藏')
    await loadMyFavorites()
  } catch (e) {
    console.error('取消收藏失败:', e)
    ElMessage.error('操作失败')
  }
}

const goToVideoDetail = (videoId) => {
  router.push(`/video/${videoId}`)
}

onMounted(() => {
  loadMyFavorites()
})
</script>

<style scoped>
.favorites-page-container {
  min-height: 100vh;
  background: var(--dy-bg-primary);
}

.main-content {
  margin-left: var(--dy-sidebar-width);
  padding: 0 24px 24px;
  max-width: calc(100vw - var(--dy-sidebar-width));
}

.favorites-layout {
  max-width: 1200px;
  margin: 0 auto;
}

.favorites-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 0;
  border-bottom: 1px solid var(--dy-border);
  margin-bottom: 20px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin: 0;
}

.favorite-count {
  font-size: 13px;
  color: var(--dy-text-secondary);
}

.favorite-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
}

.sort-btn {
  padding: 6px 16px;
  background: var(--dy-bg-secondary);
  border: 1px solid var(--dy-border);
  border-radius: 16px;
  color: var(--dy-text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.sort-btn:hover {
  border-color: var(--dy-accent);
  color: var(--dy-accent);
}

.sort-btn.active {
  background: var(--dy-accent);
  border-color: var(--dy-accent);
  color: white;
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.video-item {
  cursor: pointer;
}

.video-item:hover .video-cover img {
  transform: scale(1.05);
}

.video-cover {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  background: var(--dy-bg-secondary);
  margin-bottom: 10px;
}

.video-cover img {
  width: 100%;
  aspect-ratio: 16/9;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.video-duration {
  position: absolute;
  bottom: 8px;
  right: 8px;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 11px;
}

.video-stats {
  position: absolute;
  bottom: 8px;
  left: 8px;
  display: flex;
  gap: 8px;
  font-size: 11px;
  color: white;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
}

.favorite-item {
  position: relative;
}

.favorite-item:hover .unfavorite-btn {
  opacity: 1;
}

.unfavorite-btn {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 32px;
  height: 32px;
  background: rgba(0, 0, 0, 0.6);
  border: none;
  border-radius: 50%;
  color: #FFD700;
  font-size: 16px;
  cursor: pointer;
  opacity: 0;
  transition: all 0.2s ease;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: center;
}

.unfavorite-btn:hover {
  background: rgba(230, 38, 54, 0.9);
  color: white;
  transform: scale(1.1);
}

.video-info {
  padding: 4px 0;
}

.video-title {
  font-size: 13px;
  color: var(--dy-text-primary);
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin: 0 0 6px;
}

.video-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.uploader-name {
  font-size: 12px;
  color: var(--dy-text-secondary);
}

.favorite-time {
  font-size: 11px;
  color: var(--dy-text-muted);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid var(--dy-border);
}

.content-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  color: var(--dy-text-secondary);
  gap: 12px;
}

.content-loading .el-icon {
  font-size: 32px;
}

.content-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  color: var(--dy-text-secondary);
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-action {
  display: inline-block;
  margin-top: 16px;
  padding: 8px 20px;
  background: var(--dy-accent);
  color: white;
  border-radius: 20px;
  font-size: 14px;
  text-decoration: none;
  transition: all 0.2s ease;
}

.empty-action:hover {
  background: #e6264d;
}

@media (max-width: 768px) {
  .main-content {
    margin-left: 0;
    max-width: 100vw;
  }

  .video-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
}
</style>
