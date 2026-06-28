<template>
  <div class="creator-center-container">
    <aside class="creator-sidebar">
      <div class="publish-btn" @click="navigateTo('upload')">
        <span>投稿</span>
      </div>
      <div class="nav-list">
        <div class="nav-item" @click="navigateTo('home')" :class="{ current: activeMenu === 'home' }">
          <Icon name="home" :size="18" class="nav-icon" />
          <span>首页</span>
        </div>
        <div class="nav-group">
          <div class="nav-item" @click="toggleContent" :class="{ 'active-group': contentExpanded }">
            <Icon name="folder" :size="18" class="nav-icon" />
            <span>内容管理</span>
            <span class="arrow">{{ contentExpanded ? '▲' : '▼' }}</span>
          </div>
          <div class="sub-nav-list" v-show="contentExpanded">
            <div class="sub-nav-item" @click="navigateTo('overview')" :class="{ current: activeMenu === 'overview' }">数据概览</div>
            <div class="sub-nav-item" @click="navigateTo('works-manage')" :class="{ current: activeMenu === 'works-manage' }">作品管理</div>
            <div class="sub-nav-item" @click="navigateTo('fans')" :class="{ current: activeMenu === 'fans' }">粉丝管理</div>
            <div class="sub-nav-item" @click="navigateTo('danmaku')" :class="{ current: activeMenu === 'danmaku' }">弹幕管理</div>
          </div>
        </div>
        <div class="nav-group">
          <div class="nav-item" @click="toggleInteractive" :class="{ 'active-group': interactiveExpanded }">
            <Icon name="chat" :size="18" class="nav-icon" />
            <span>互动管理</span>
            <span class="arrow">{{ interactiveExpanded ? '▲' : '▼' }}</span>
          </div>
          <div class="sub-nav-list" v-show="interactiveExpanded">
            <div class="sub-nav-item" @click="navigateTo('follow')" :class="{ current: activeMenu === 'follow' }">关注管理</div>
            <div class="sub-nav-item" @click="navigateTo('comments')" :class="{ current: activeMenu === 'comments' }">评论管理</div>
            <div class="sub-nav-item" @click="navigateTo('messages')" :class="{ current: activeMenu === 'messages' }">私信管理</div>
          </div>
        </div>

      </div>

      <div class="nav-theme">
        <ThemeToggle />
        <span class="theme-label">{{ themeStore.isDark ? '暗色' : '亮色' }}</span>
      </div>
    </aside>

    <main class="main-content">
      <AppHeader />
      <div class="creator-content">
        <router-view />
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useThemeStore } from '@/stores/theme'
import ThemeToggle from '@/components/ThemeToggle.vue'
import AppHeader from '@/components/AppHeader.vue'
import Icon from '@/components/Icon.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const themeStore = useThemeStore()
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
  background: var(--dy-bg-secondary);
}

.creator-sidebar {
  position: fixed;
  left: 0;
  top: 0;
  width: 200px;
  height: 100vh;
  background: var(--dy-bg-card);
  border-right: 1px solid var(--dy-border);
  padding: 20px 0;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  z-index: 100;
  overflow-y: auto;
}

.publish-btn {
  margin: 0 16px 24px;
  padding: 12px 0;
  background: linear-gradient(90deg, var(--dy-accent-secondary) 0%, var(--dy-accent) 100%);
  border-radius: var(--dy-radius-xl);
  text-align: center;
  color: white;
  font-weight: var(--dy-font-semibold);
  font-size: var(--dy-text-lg);
  cursor: pointer;
  transition: opacity var(--dy-duration-fast) var(--dy-ease-standard);
}

.publish-btn:hover {
  opacity: 0.9;
}

.nav-list {
  padding: 0 var(--dy-space-2);
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: var(--dy-space-2);
  padding: 12px 16px;
  border-radius: var(--dy-radius-md);
  cursor: pointer;
  color: var(--dy-text-primary);
  font-size: var(--dy-text-md);
  transition: all var(--dy-duration-fast) var(--dy-ease-standard);
}

.nav-item:hover {
  background: var(--dy-bg-hover);
}

.nav-item.current {
  background: var(--dy-bg-hover);
  font-weight: var(--dy-font-medium);
}

.nav-item.active-group {
  background: var(--dy-bg-hover);
  font-weight: var(--dy-font-medium);
}

.nav-icon {
  font-size: var(--dy-text-lg);
}

.arrow {
  margin-left: auto;
  font-size: 10px;
  color: var(--dy-text-muted);
}

.sub-nav-list {
  padding-left: var(--dy-space-6);
}

.sub-nav-item {
  padding: 10px 16px;
  color: var(--dy-text-secondary);
  font-size: var(--dy-text-base);
  cursor: pointer;
  border-radius: var(--dy-radius-sm);
  margin: 2px 0;
  transition: all var(--dy-duration-fast) var(--dy-ease-standard);
}

.sub-nav-item:hover {
  background: var(--dy-bg-hover);
  color: var(--dy-text-primary);
}

.sub-nav-item.current {
  background: var(--dy-bg-hover);
  color: var(--dy-text-primary);
  font-weight: var(--dy-font-medium);
}

.nav-theme {
  padding: var(--dy-space-4) 20px;
  display: flex;
  align-items: center;
  gap: var(--dy-space-2);
  border-top: 1px solid var(--dy-border);
  margin-top: -20px;
  margin-bottom: -20px;
  flex-shrink: 0;
}

.theme-label {
  font-size: var(--dy-text-sm);
  color: var(--dy-text-secondary);
}

.main-content {
  margin-left: 200px;
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: var(--dy-bg-primary);
}

.creator-content {
  flex: 1;
  overflow-y: auto;
}
</style>
