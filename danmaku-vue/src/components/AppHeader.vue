<template>
  <header class="header">
    <div class="header-center">
      <div class="search-box">
        <span class="search-icon">🔍</span>
        <input
          v-model="keyword"
          type="text"
          placeholder="搜索视频..."
          class="search-input"
          @keyup.enter="handleSearch"
        />
      </div>
    </div>

    <div class="header-right">
      <div
        class="dropdown-wrapper"
        @mouseenter="handleMenuEnter('message')"
        @mouseleave="handleMenuLeave('message')"
      >
        <button class="icon-btn" title="消息">
          <span class="icon">🔔</span>
          <span class="badge" v-if="unreadCount > 0">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
        </button>
        <div class="dropdown-menu message-menu" v-show="activeMenu === 'message'">
          <div class="menu-header">
            <span class="menu-title">消息通知</span>
          </div>
          <div class="menu-list">
            <div class="menu-item" v-for="msg in messageList" :key="msg.id">
              <span class="item-icon">{{ msg.icon }}</span>
              <div class="item-content">
                <span class="item-title">{{ msg.title }}</span>
                <span class="item-desc">{{ msg.desc }}</span>
              </div>
            </div>
            <div class="menu-empty" v-if="messageList.length === 0">
              <span>暂无消息</span>
            </div>
          </div>
          <div class="menu-footer">
            <router-link to="/messages" class="footer-link">查看全部</router-link>
          </div>
        </div>
      </div>

      <router-link to="/creator" class="creator-btn" v-if="userStore.isCreator" target="_blank">
        <span class="btn-icon">📹</span>
        <span class="btn-text">投稿</span>
      </router-link>
      <router-link to="/creator-apply" class="creator-btn" v-else-if="userStore.isLoggedIn">
        <span class="btn-icon">✨</span>
        <span class="btn-text">加入创作者</span>
      </router-link>

      <div
        class="dropdown-wrapper"
        @mouseenter="handleMenuEnter('user')"
        @mouseleave="handleMenuLeave('user')"
      >
        <router-link to="/profile" class="user-avatar-link" v-if="userStore.isLoggedIn">
          <div class="user-avatar" v-if="!userStore.userInfo?.avatar">
            {{ userStore.username?.charAt(0) || 'U' }}
          </div>
          <img v-else :src="userStore.userInfo.avatar" alt="头像" class="user-avatar-img" />
        </router-link>
        <div class="dropdown-menu user-menu" v-show="activeMenu === 'user' && userStore.isLoggedIn">
          <div class="menu-user-info">
            <div class="menu-avatar" v-if="!userStore.userInfo?.avatar">
              {{ userStore.username?.charAt(0) || 'U' }}
            </div>
            <img v-else :src="userStore.userInfo.avatar" alt="头像" class="menu-avatar-img" />
            <div class="menu-user-detail">
              <span class="menu-username">{{ userStore.username }}</span>
              <span class="menu-userhandle">@{{ userStore.username }}</span>
            </div>
          </div>
          <div class="menu-divider"></div>
          <router-link to="/profile" class="menu-item">
            <span class="item-icon">👤</span>
            <span>个人中心</span>
          </router-link>
          <router-link to="/creator" class="menu-item" v-if="userStore.isCreator" target="_blank">
            <span class="item-icon">📹</span>
            <span>创作者中心</span>
          </router-link>
          <router-link to="/favorites" class="menu-item">
            <span class="item-icon">⭐</span>
            <span>我的收藏</span>
          </router-link>
          <div class="menu-divider"></div>
          <button class="menu-item logout" @click="handleLogout">
            <span class="item-icon">🚪</span>
            <span>退出登录</span>
          </button>
        </div>
      </div>

      <button class="login-link" v-if="!userStore.isLoggedIn" @click="handleLogin">
        登录
      </button>
    </div>
  </header>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useModalStore } from '@/stores/modal'
import { notificationApi } from '@/services/notificationApi'
import { announcementApi } from '@/services/announcementApi'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const modalStore = useModalStore()

const keyword = ref('')
const unreadCount = ref(0)
const activeMenu = ref(null)
let leaveTimer = null

const messageList = ref([])

const loadNotifications = async () => {
  if (!userStore.isLoggedIn) return
  try {
    const [unreadData, listData, announcementData] = await Promise.all([
      notificationApi.getUnreadCount().catch(() => null),
      notificationApi.getNotifications({ page: 1, size: 5 }).catch(() => null),
      announcementApi.getActiveAnnouncements().catch(() => [])
    ])

    unreadCount.value = unreadData?.count || 0

    const announcements = (announcementData || []).map(a => ({
      id: `ann-${a.id}`,
      icon: '📢',
      title: a.title,
      desc: a.content?.substring(0, 30) + (a.content?.length > 30 ? '...' : ''),
      isRead: false,
      isAnnouncement: true
    }))

    const notifications = (listData?.records || listData || []).map(n => ({
      id: n.id,
      icon: n.type === 1 ? '❤️' : n.type === 2 ? '💬' : n.type === 3 ? '👤' : n.type === 4 ? '📢' : '⚠️',
      title: n.title,
      desc: formatNotifyTime(n.createTime),
      isRead: n.isRead
    }))

    messageList.value = [...announcements, ...notifications].slice(0, 5)
  } catch (e) {
    console.error(e)
  }
}

const formatNotifyTime = (timeStr) => {
  if (!timeStr) return ''
  const time = new Date(timeStr)
  const now = new Date()
  const diff = Math.floor((now - time) / 1000)
  if (diff < 60) return '刚刚'
  if (diff < 3600) return `${Math.floor(diff / 60)}分钟前`
  if (diff < 86400) return `${Math.floor(diff / 3600)}小时前`
  return `${Math.floor(diff / 86400)}天前`
}

const handleMenuEnter = (menuType) => {
  if (leaveTimer) {
    clearTimeout(leaveTimer)
    leaveTimer = null
  }
  activeMenu.value = menuType
}

const handleMenuLeave = (menuType) => {
  leaveTimer = setTimeout(() => {
    if (activeMenu.value === menuType) {
      activeMenu.value = null
    }
    leaveTimer = null
  }, 500)
}

const handleSearch = () => {
  if (keyword.value.trim()) {
    router.push({ path: '/home', query: { keyword: keyword.value } })
  }
}

const handleLogout = () => {
  userStore.logout()
  activeMenu.value = null
  ElMessage.success('已退出登录')
  router.push('/home')
}

const handleLogin = () => {
  modalStore.openLoginModal()
}

onMounted(() => {
  if (userStore.isLoggedIn) {
    userStore.fetchUserInfo()
    loadNotifications()
  }
})
</script>

<style scoped>
.header {
  position: sticky;
  top: 0;
  background: var(--dy-bg-primary);
  padding: 16px 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-center {
  width: 100%;
  max-width: 500px;
}

.header-right {
  position: absolute;
  right: 0;
  display: flex;
  align-items: center;
  gap: 16px;
}

.search-box {
  display: flex;
  align-items: center;
  background: var(--dy-bg-secondary);
  border: 1px solid var(--dy-border);
  border-radius: 8px;
  padding: 8px 16px;
  transition: all 0.2s ease;
  width: 100%;
}

.search-box:focus-within {
  border-color: var(--dy-accent);
  background: var(--dy-bg-card);
}

.search-icon {
  font-size: 16px;
  margin-right: 8px;
  opacity: 0.6;
}

.search-input {
  flex: 1;
  background: transparent;
  border: none;
  outline: none;
  color: var(--dy-text-primary);
  font-size: 14px;
}

.search-input::placeholder {
  color: var(--dy-text-muted);
}

.icon-btn {
  position: relative;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--dy-bg-secondary);
  border: none;
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.2s ease;
}

.icon-btn:hover {
  background: var(--dy-bg-hover);
}

.icon-btn .icon {
  font-size: 20px;
}

.icon-btn .badge {
  position: absolute;
  top: -2px;
  right: -2px;
  min-width: 18px;
  height: 18px;
  padding: 0 4px;
  background: var(--dy-accent);
  color: white;
  font-size: 10px;
  font-weight: bold;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-avatar-link {
  display: flex;
  align-items: center;
}

.user-avatar {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: bold;
  color: white;
  transition: transform 0.2s ease;
}

.user-avatar-img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.user-avatar-link:hover .user-avatar {
  transform: scale(1.05);
}

.login-link {
  padding: 8px 20px;
  background: var(--dy-accent);
  border-radius: 20px;
  color: white;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s ease;
  border: none;
  cursor: pointer;
  text-decoration: none;
  display: inline-block;
}

.login-link:hover {
  background: #e6264d;
}

.creator-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: linear-gradient(135deg, var(--dy-accent) 0%, #ff6b8a 100%);
  border-radius: 20px;
  color: white;
  font-size: 13px;
  font-weight: 500;
  text-decoration: none;
  transition: all 0.2s ease;
  box-shadow: 0 2px 8px rgba(254, 44, 85, 0.3);
}

.creator-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(254, 44, 85, 0.4);
}

.creator-btn .btn-icon {
  font-size: 14px;
}

.creator-btn .btn-text {
  white-space: nowrap;
}

.dropdown-wrapper {
  position: relative;
}

.dropdown-menu {
  position: absolute;
  top: calc(100% + 8px);
  right: 0;
  background: var(--dy-bg-card);
  border: 1px solid var(--dy-border);
  border-radius: 12px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.3);
  z-index: 1000;
  overflow: hidden;
  animation: dropdownFadeIn 0.2s ease;
}

@keyframes dropdownFadeIn {
  from {
    opacity: 0;
    transform: translateY(-8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message-menu {
  width: 320px;
}

.user-menu {
  width: 220px;
}

.menu-header {
  padding: 16px;
  border-bottom: 1px solid var(--dy-border);
}

.menu-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--dy-text-primary);
}

.menu-list {
  max-height: 280px;
  overflow-y: auto;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  cursor: pointer;
  transition: background 0.2s ease;
  text-decoration: none;
  color: var(--dy-text-primary);
  border: none;
  background: transparent;
  width: 100%;
  text-align: left;
  font-size: 14px;
}

.menu-item:hover {
  background: var(--dy-bg-hover);
}

.menu-item .item-icon {
  font-size: 18px;
}

.menu-item .item-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.menu-item .item-title {
  font-size: 13px;
  color: var(--dy-text-primary);
}

.menu-item .item-desc {
  font-size: 11px;
  color: var(--dy-text-muted);
}

.menu-empty {
  padding: 40px 16px;
  text-align: center;
  color: var(--dy-text-muted);
  font-size: 13px;
}

.menu-footer {
  padding: 12px 16px;
  border-top: 1px solid var(--dy-border);
  text-align: center;
}

.footer-link {
  font-size: 13px;
  color: var(--dy-accent);
  text-decoration: none;
}

.footer-link:hover {
  text-decoration: underline;
}

.menu-user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
}

.menu-avatar {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: bold;
  color: white;
}

.menu-avatar-img {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
}

.menu-user-detail {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.menu-username {
  font-size: 14px;
  font-weight: 600;
  color: var(--dy-text-primary);
}

.menu-userhandle {
  font-size: 12px;
  color: var(--dy-text-secondary);
}

.menu-divider {
  height: 1px;
  background: var(--dy-border);
  margin: 4px 0;
}

.menu-item.logout {
  color: var(--dy-accent);
}

@media (max-width: 768px) {
  .header {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }

  .search-container {
    max-width: 100%;
  }
}
</style>
