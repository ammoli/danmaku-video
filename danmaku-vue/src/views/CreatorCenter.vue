<template>
  <div class="creator-center-container">
    <aside class="creator-sidebar">
      <div class="publish-btn" @click="navigateTo('upload')">
        <span>投稿</span>
      </div>
      <div class="nav-list">
        <div class="nav-item" @click="navigateTo('home')" :class="{ current: activeMenu === 'home' }">
          <span class="nav-icon">🏠</span>
          <span>首页</span>
        </div>
        <div class="nav-group">
          <div class="nav-item" @click="toggleContent" :class="{ 'active-group': contentExpanded }">
            <span class="nav-icon">📁</span>
            <span>内容管理</span>
            <span class="arrow">{{ contentExpanded ? '▲' : '▼' }}</span>
          </div>
          <div class="sub-nav-list" v-show="contentExpanded">
            <div class="sub-nav-item" @click="navigateTo('works-manage')" :class="{ current: activeMenu === 'works-manage' }">作品管理</div>
          </div>
        </div>
        <div class="nav-group">
          <div class="nav-item" @click="toggleInteractive" :class="{ 'active-group': interactiveExpanded }">
            <span class="nav-icon">💬</span>
            <span>互动管理</span>
            <span class="arrow">{{ interactiveExpanded ? '▲' : '▼' }}</span>
          </div>
          <div class="sub-nav-list" v-show="interactiveExpanded">
            <div class="sub-nav-item" @click="navigateTo('follow')" :class="{ current: activeMenu === 'follow' }">关注管理</div>
            <div class="sub-nav-item" @click="navigateTo('fans')" :class="{ current: activeMenu === 'fans' }">粉丝管理</div>
            <div class="sub-nav-item" @click="navigateTo('comments')" :class="{ current: activeMenu === 'comments' }">评论管理</div>
            <div class="sub-nav-item" @click="navigateTo('danmaku')" :class="{ current: activeMenu === 'danmaku' }">弹幕管理</div>
            <div class="sub-nav-item" @click="navigateTo('messages')" :class="{ current: activeMenu === 'messages' }">私信管理</div>
          </div>
        </div>
      </div>
    </aside>

    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const interactiveExpanded = ref(true)
const contentExpanded = ref(true)

const activeMenu = computed(() => {
  const path = route.path.replace('/creator/', '')
  if (['home', 'overview', 'works', 'fans', 'fans-analysis', 'follow', 'comments', 'danmaku', 'messages', 'works-manage'].includes(path)) {
    return path
  }
  return 'home'
})

onMounted(() => {
  userStore.fetchUserInfo()
  if (route.path === '/creator' || route.path === '/creator/') {
    router.replace('/creator/home')
  }
})

const navigateTo = (menu) => {
  router.push(`/creator/${menu}`)
}

const toggleInteractive = () => {
  interactiveExpanded.value = !interactiveExpanded.value
}

const toggleContent = () => {
  contentExpanded.value = !contentExpanded.value
}
</script>

<style scoped>
.creator-center-container {
  display: flex;
  min-height: 100vh;
  background: #f5f5f5;
}

.creator-sidebar {
  width: 200px;
  background: #fff;
  border-right: 1px solid #e5e5e5;
  padding: 20px 0;
  flex-shrink: 0;
}

.publish-btn {
  margin: 0 16px 24px;
  padding: 12px 0;
  background: linear-gradient(90deg, #ff6b6b 0%, #ee5a6f 100%);
  border-radius: 24px;
  text-align: center;
  color: white;
  font-weight: 600;
  font-size: 15px;
  cursor: pointer;
  transition: opacity 0.2s;
}

.publish-btn:hover {
  opacity: 0.9;
}

.nav-list {
  padding: 0 8px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  border-radius: 8px;
  cursor: pointer;
  color: #333;
  font-size: 14px;
  transition: all 0.2s;
}

.nav-item:hover {
  background: #f5f5f5;
}

.nav-item.current {
  background: #f0f0f0;
  font-weight: 500;
}

.nav-item.active-group {
  background: #f0f0f0;
  font-weight: 500;
}

.nav-icon {
  font-size: 16px;
}

.arrow {
  margin-left: auto;
  font-size: 10px;
  color: #999;
}

.sub-nav-list {
  padding-left: 24px;
}

.sub-nav-item {
  padding: 10px 16px;
  color: #666;
  font-size: 13px;
  cursor: pointer;
  border-radius: 6px;
  margin: 2px 0;
  transition: all 0.2s;
}

.sub-nav-item:hover {
  background: #f5f5f5;
  color: #333;
}

.sub-nav-item.current {
  background: #f5f5f5;
  color: #333;
  font-weight: 500;
}

.main-content {
  flex: 1;
  overflow-y: auto;
}
</style>
