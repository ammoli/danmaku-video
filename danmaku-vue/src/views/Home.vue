<template>
  <div class="douyin-home">
    <SideNav />

    <main class="main-content">
      <AppHeader />

      <div class="category-bar" v-if="categories.length > 0">
        <div class="category-scroll">
          <button
            class="category-item"
            :class="{ active: selectedCategory === null }"
            @click="handleCategoryChange(null)"
          >
            全部
          </button>
          <button
            v-for="cat in categories"
            :key="cat.id"
            class="category-item"
            :class="{ active: selectedCategory === cat.id }"
            @click="handleCategoryChange(cat.id)"
          >
            {{ cat.name }}
          </button>
        </div>
      </div>

      <div class="video-feed" v-loading="loading">
        <el-empty v-if="!loading && videos.length === 0" description="暂无视频" />

        <div v-else class="video-grid home-grid">
          <template v-if="loading">
            <div class="home-card skeleton-card" v-for="n in 12" :key="n">
              <div class="home-card-cover skeleton-cover"></div>
              <div class="home-card-info">
                <div class="skeleton-line skeleton-title"></div>
                <div class="skeleton-line skeleton-meta"></div>
              </div>
            </div>
          </template>
          <div class="home-card" v-else v-for="video in videos" :key="video.id" @click="goToVideo(video)">
            <div class="home-card-cover">
              <img v-if="video.coverUrl" :src="video.coverUrl" :alt="video.title" loading="lazy" />
              <div v-else class="cover-placeholder">
                <svg class="play-icon-svg" viewBox="0 0 24 24" fill="currentColor">
                  <path d="M8 5v14l11-7z"/>
                </svg>
              </div>
              <div class="home-card-duration" v-if="video.duration">{{ video.duration }}</div>
              <div class="home-card-stats">
                <span class="home-stat-item">
                  <svg class="stat-icon" viewBox="0 0 24 24" fill="currentColor">
                    <path d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z"/>
                  </svg>
                  {{ formatCount(video.viewCount || 0) }}
                </span>
                <span class="home-stat-item">
                  <svg class="stat-icon" viewBox="0 0 24 24" fill="currentColor">
                    <path d="M20 2H4c-1.1 0-2 .9-2 2v18l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm0 14H6l-2 2V4h16v12z"/>
                  </svg>
                  {{ formatCount(video.commentCount || video.danmakuCount || 0) }}
                </span>
              </div>
            </div>
            <div class="home-card-info">
              <h3 class="home-card-title">{{ video.title }}</h3>
              <div class="home-card-meta">
                <div class="home-card-uploader" @click.stop="goToUploader(video)">
                  <img v-if="video.avatar" :src="video.avatar" :alt="video.username" class="home-avatar-img" />
                  <div v-else class="home-avatar">{{ video.username?.charAt(0) || 'U' }}</div>
                  <span class="home-uploader-name">{{ video.username || '未知UP主' }}</span>
                </div>
                <div class="home-card-time">{{ formatTime(video.createTime) }}</div>
              </div>
            </div>
          </div>
        </div>

        <div class="load-more" v-if="videos.length > 0 && hasMore">
          <button class="load-more-btn" @click="loadMore" :disabled="loadingMore">
            <svg v-if="loadingMore" class="loading-spinner" viewBox="0 0 24 24">
              <circle cx="12" cy="12" r="10" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-dasharray="31.4 31.4"/>
            </svg>
            {{ loadingMore ? '加载中...' : '加载更多' }}
          </button>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { videoApi } from '@/services/videoApi'
import SideNav from '@/components/SideNav.vue'
import AppHeader from '@/components/AppHeader.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const formatCount = (count) => {
  if (count >= 10000) return (count / 10000).toFixed(1) + 'w'
  if (count >= 1000) return (count / 1000).toFixed(1) + 'k'
  return count.toString()
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const time = new Date(timeStr)
  const year = time.getFullYear()
  const month = String(time.getMonth() + 1).padStart(2, '0')
  const day = String(time.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const goToVideo = (video) => {
  router.push(`/video/${video.id}`)
}

const goToUploader = (video) => {
  if (!video?.userId) return
  router.push(`/user/${video.userId}`)
}

const loading = ref(false)
const loadingMore = ref(false)
const videos = ref([])
const categories = ref([])
const keyword = ref('')
const selectedCategory = ref(null)
const currentTab = ref('recommend')
const currentPage = ref(1)
const pageSize = ref(12)
const hasMore = ref(true)

const loadVideos = async (append = false) => {
  if (append) {
    loadingMore.value = true
  } else {
    loading.value = true
  }

  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (selectedCategory.value) {
      params.categoryId = selectedCategory.value
    }
    if (keyword.value) {
      params.keyword = keyword.value
    }

    let newVideos
    if (currentTab.value === 'hot') {
      newVideos = await videoApi.getHotVideos?.(params) || []
    } else {
      newVideos = await videoApi.getVideoList(params)
    }

    if (append) {
      videos.value = [...videos.value, ...newVideos]
    } else {
      videos.value = newVideos
    }

    hasMore.value = newVideos.length >= pageSize.value
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const handleCategoryChange = (categoryId) => {
  selectedCategory.value = categoryId
  currentPage.value = 1
  loadVideos()
}

const loadMore = () => {
  currentPage.value++
  loadVideos(true)
}

onMounted(() => {
  if (route.query.tab) {
    currentTab.value = route.query.tab
  }
  if (route.query.keyword) {
    keyword.value = route.query.keyword
  }
  if (userStore.isLoggedIn) {
    userStore.fetchUserInfo()
  }
  loadVideos()
})
</script>

<style scoped>
.douyin-home {
  display: flex;
  min-height: 100vh;
  background: var(--dy-bg-primary);
  overflow-x: hidden;
}

.main-content {
  flex: 1;
  margin-left: 80px;
  padding: 0 24px 40px;
  max-width: calc(100vw - 80px);
  animation: fadeInUp 0.5s ease-out;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.category-bar {
  position: sticky;
  top: 72px;
  z-index: 50;
  padding: 20px 0;
  margin: 0 -24px 28px;
  padding-left: 24px;
  padding-right: 24px;
  background: linear-gradient(180deg, 
    var(--dy-bg-primary) 0%, 
    var(--dy-bg-primary) 85%, 
    rgba(255, 255, 255, 0) 100%
  );
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
}

[data-theme="dark"] .category-bar {
  background: linear-gradient(180deg, 
    var(--dy-bg-primary) 0%, 
    var(--dy-bg-primary) 85%, 
    rgba(0, 0, 0, 0) 100%
  );
}

.category-scroll {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  scrollbar-width: none;
  padding: 4px 2px;
}

.category-scroll::-webkit-scrollbar {
  display: none;
}

.category-item {
  position: relative;
  padding: 10px 22px;
  background: transparent;
  border: 1.5px solid transparent;
  color: var(--dy-text-secondary);
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
  cursor: pointer;
  transition: all 0.28s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 24px;
  overflow: hidden;
  letter-spacing: 0.3px;
}

.category-item::before {
  content: '';
  position: absolute;
  inset: 0;
  background: var(--dy-bg-secondary);
  border-radius: inherit;
  opacity: 0;
  transition: opacity 0.28s ease;
  z-index: 0;
}

.category-item:hover::before {
  opacity: 1;
}

.category-item:hover {
  color: var(--dy-text-primary);
  transform: translateY(-1px);
}

.category-item:active {
  transform: translateY(0) scale(0.98);
}

.category-item.active {
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  color: white;
  border-color: transparent;
  box-shadow: 0 4px 16px rgba(254, 44, 85, 0.35);
  transform: translateY(-2px);
}

.category-item.active::before {
  opacity: 0;
}

.category-item.active:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(254, 44, 85, 0.45);
}

.video-feed {
  padding-top: 4px;
  min-height: 400px;
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 24px;
}

.home-card {
  display: flex;
  flex-direction: column;
  background: var(--dy-bg-card);
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  border: 1px solid var(--dy-border);
  position: relative;
}

.home-card:hover {
  transform: translateY(-6px) scale(1.015);
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.12);
  border-color: var(--dy-accent);
}

.home-card:active {
  transform: translateY(-3px) scale(1.005);
}

.home-card::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.35s ease;
  box-shadow: inset 0 0 0 2px var(--dy-accent);
}

.home-card:hover::after {
  opacity: 1;
}

.home-card:hover .home-card-cover img {
  transform: scale(1.08);
}

.home-card:hover .home-card-overlay {
  opacity: 1;
}

.home-card-cover {
  position: relative;
  width: 100%;
  aspect-ratio: 16 / 9;
  background: var(--dy-bg-secondary);
  overflow: hidden;
}

.home-card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.45s cubic-bezier(0.4, 0, 0.2, 1);
}

.home-card-cover .cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--dy-bg-secondary) 0%, var(--dy-bg-hover) 100%);
}

.home-card-cover .play-icon-svg {
  width: 56px;
  height: 56px;
  color: var(--dy-text-muted);
  opacity: 0.35;
  transition: all 0.3s ease;
}

.home-card:hover .play-icon-svg {
  opacity: 0.6;
  transform: scale(1.1);
}

.home-card-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    180deg,
    rgba(0, 0, 0, 0) 0%,
    rgba(0, 0, 0, 0.15) 100%
  );
  opacity: 0;
  transition: opacity 0.35s ease;
  pointer-events: none;
}

.home-card-duration {
  position: absolute;
  bottom: 10px;
  right: 10px;
  background: rgba(0, 0, 0, 0.8);
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
  color: white;
  padding: 5px 10px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 600;
  z-index: 2;
  letter-spacing: 0.5px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
}

.home-card-stats {
  position: absolute;
  bottom: 10px;
  left: 10px;
  right: 80px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  z-index: 2;
}

.home-stat-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.95);
  background: rgba(0, 0, 0, 0.65);
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
  padding: 5px 10px;
  border-radius: 8px;
  font-weight: 500;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.stat-icon {
  width: 15px;
  height: 15px;
  opacity: 0.9;
}

.home-card-info {
  padding: 14px 14px 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.home-card-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.home-card-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
  min-height: 3em;
  letter-spacing: 0.2px;
}

.home-card-uploader {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  padding: 4px 6px;
  margin: -4px -6px;
  border-radius: 8px;
}

.home-card-uploader:hover {
  background: var(--dy-bg-hover);
}

.home-card-uploader:hover .home-uploader-name {
  color: var(--dy-accent);
}

.home-avatar {
  width: 26px;
  height: 26px;
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  color: white;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(254, 44, 85, 0.3);
}

.home-avatar-img {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
  border: 2px solid var(--dy-bg-card);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.12);
}

.home-uploader-name {
  font-size: 13px;
  color: var(--dy-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 140px;
  font-weight: 500;
}

.home-card-time {
  font-size: 12px;
  color: var(--dy-text-muted);
  font-weight: 400;
}

.load-more {
  display: flex;
  justify-content: center;
  margin-top: 48px;
  padding: 8px 0;
}

.load-more-btn {
  position: relative;
  padding: 14px 64px;
  background: var(--dy-bg-card);
  border: 2px solid var(--dy-border);
  border-radius: 14px;
  color: var(--dy-text-primary);
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  align-items: center;
  gap: 10px;
  overflow: hidden;
  letter-spacing: 0.5px;
}

.load-more-btn::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  opacity: 0;
  transition: opacity 0.35s ease;
  z-index: 0;
}

.load-more-btn:hover:not(:disabled)::before {
  opacity: 1;
}

.load-more-btn:hover:not(:disabled) {
  color: white;
  border-color: var(--dy-accent);
  transform: translateY(-3px);
  box-shadow: 0 10px 28px rgba(254, 44, 85, 0.35);
}

.load-more-btn:active:not(:disabled) {
  transform: translateY(-1px);
}

.load-more-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.load-more-btn > * {
  position: relative;
  z-index: 1;
}

.loading-spinner {
  width: 20px;
  height: 20px;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

@keyframes shimmer {
  0% {
    background-position: -200% 0;
  }
  100% {
    background-position: 200% 0;
  }
}

.skeleton-card {
  pointer-events: none;
  animation: fadeIn 0.3s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

.skeleton-cover {
  background: linear-gradient(
    90deg,
    var(--dy-bg-secondary) 25%,
    var(--dy-bg-hover) 50%,
    var(--dy-bg-secondary) 75%
  );
  background-size: 200% 100%;
  animation: shimmer 1.5s ease-in-out infinite;
  border-radius: 16px 16px 0 0;
}

.skeleton-line {
  background: linear-gradient(
    90deg,
    var(--dy-bg-secondary) 25%,
    var(--dy-bg-hover) 50%,
    var(--dy-bg-secondary) 75%
  );
  background-size: 200% 100%;
  animation: shimmer 1.5s ease-in-out infinite;
  border-radius: 6px;
}

.skeleton-title {
  height: 18px;
  width: 85%;
  margin-bottom: 8px;
}

.skeleton-meta {
  height: 14px;
  width: 65%;
}

@media (min-width: 1800px) {
  .video-grid {
    grid-template-columns: repeat(5, 1fr);
  }
}

@media (max-width: 1600px) {
  .video-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 1400px) {
  .video-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 1100px) {
  .video-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .main-content {
    margin-left: 0;
    padding: 0 16px 24px;
    max-width: 100vw;
  }

  .category-bar {
    margin: 0 -16px 20px;
    padding-left: 16px;
    padding-right: 16px;
  }

  .video-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 14px;
  }

  .home-card:hover {
    transform: none;
  }

  .home-card:active {
    transform: scale(0.98);
  }
}
</style>
