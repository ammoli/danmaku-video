<template>
  <div class="hot-page">
    <SideNav />

    <main class="main-content">
      <AppHeader />

      <div class="category-bar" v-if="categories.length > 0">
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

      <div class="video-feed" v-loading="loading">
        <el-empty v-if="!loading && videos.length === 0" description="暂无热门视频" />

        <div v-else class="video-grid">
          <VideoCard
            v-for="video in videos"
            :key="video.id"
            :video="video"
          />
        </div>

        <div class="load-more" v-if="videos.length > 0 && hasMore">
          <button class="load-more-btn" @click="loadMore" :disabled="loadingMore">
            {{ loadingMore ? '加载中...' : '加载更多' }}
          </button>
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
import { ElMessage } from 'element-plus'
import SideNav from '@/components/SideNav.vue'
import VideoCard from '@/components/VideoCard.vue'
import AppHeader from '@/components/AppHeader.vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const loadingMore = ref(false)
const videos = ref([])
const categories = ref([])
const selectedCategory = ref(null)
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

    const newVideos = await videoApi.getHotVideos(params)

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

const loadCategories = async () => {
  try {
    categories.value = await videoApi.getCategories()
  } catch (e) {
    console.error(e)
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

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/home')
}

onMounted(() => {
  if (userStore.isLoggedIn) {
    userStore.fetchUserInfo()
  }
  loadVideos()
  loadCategories()
})
</script>

<style scoped>
.hot-page {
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

.category-bar {
  display: flex;
  gap: 8px;
  padding: 12px 0;
  overflow-x: auto;
  scrollbar-width: none;
}

.category-bar::-webkit-scrollbar {
  display: none;
}

.category-item {
  padding: 6px 16px;
  background: var(--dy-bg-secondary);
  border: 1px solid var(--dy-border);
  border-radius: 16px;
  color: var(--dy-text-secondary);
  font-size: 13px;
  white-space: nowrap;
  cursor: pointer;
  transition: all 0.2s ease;
}

.category-item:hover {
  background: var(--dy-bg-hover);
  color: var(--dy-text-primary);
}

.category-item.active {
  background: var(--dy-accent);
  border-color: var(--dy-accent);
  color: white;
}

.video-feed {
  padding-top: 8px;
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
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

@media (max-width: 768px) {
  .main-content {
    margin-left: 0;
    padding: 0 16px 16px;
    max-width: 100vw;
  }

  .video-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }
}
</style>