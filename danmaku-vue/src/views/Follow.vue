<template>
  <div class="follow-page">
    <SideNav />

    <main class="main-content">
      <AppHeader />

      <div class="login-prompt" v-if="!userStore.isLoggedIn">
        <el-empty description="登录后查看关注内容">
          <router-link to="/login">
            <el-button type="primary">登录</el-button>
          </router-link>
        </el-empty>
      </div>

      <div v-else class="video-feed" v-loading="loading">
        <el-empty v-if="!loading && videos.length === 0" description="暂无关注动态，去发现更多感兴趣的内容吧">
          <router-link to="/home">
            <el-button type="primary">发现更多</el-button>
          </router-link>
        </el-empty>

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
import { followApi } from '@/services/followApi'
import SideNav from '@/components/SideNav.vue'
import VideoCard from '@/components/VideoCard.vue'
import AppHeader from '@/components/AppHeader.vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const loadingMore = ref(false)
const videos = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const hasMore = ref(true)

const loadVideos = async (append = false) => {
  if (!userStore.isLoggedIn) return

  if (append) {
    loadingMore.value = true
  } else {
    loading.value = true
  }

  try {
    const userId = userStore.userInfo?.id
    if (!userId) return

    const followingData = await followApi.getFollowingList(userId, { page: 1, size: 100 })
    const followingList = followingData?.records || followingData || []
    const followingIds = followingList.map(f => f.id || f.userId)

    if (followingIds.length === 0) {
      videos.value = []
      hasMore.value = false
      return
    }

    const params = {
      page: currentPage.value,
      size: pageSize.value,
      userIds: followingIds.join(',')
    }

    const newVideos = await videoApi.getVideoList(params)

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

const loadMore = () => {
  currentPage.value++
  loadVideos(true)
}

onMounted(() => {
  if (userStore.isLoggedIn) {
    userStore.fetchUserInfo()
    loadVideos()
  }
})
</script>

<style scoped>
.follow-page {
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

.video-feed {
  padding-top: 8px;
}

.video-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
  max-width: 640px;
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
    max-width: 100%;
  }
}
</style>
