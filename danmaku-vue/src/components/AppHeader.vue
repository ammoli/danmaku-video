<template>
  <header class="header">
    <button
      class="menu-toggle"
      @click="sidebarStore.toggle"
      aria-label="菜单"
    >
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round">
        <line x1="3" y1="6" x2="21" y2="6"/>
        <line x1="3" y1="12" x2="21" y2="12"/>
        <line x1="3" y1="18" x2="21" y2="18"/>
      </svg>
    </button>
    <div class="header-center">
      <div class="search-box">
        <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="11" cy="11" r="8"/>
          <line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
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
          <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
            <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
          </svg>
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
        <svg class="btn-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M23 7l-7 5 7 5V7z"/>
          <rect x="1" y="5" width="15" height="14" rx="2" ry="2"/>
        </svg>
        <span class="btn-text">投稿</span>
      </router-link>
      <router-link to="/creator-apply" class="creator-btn" v-else-if="userStore.isLoggedIn">
        <svg class="btn-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M12 2l1.5 5.5L19 9l-5.5 1.5L12 16l-1.5-5.5L5 9l5.5-1.5L12 2z"/>
        </svg>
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
            <svg class="item-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
              <circle cx="12" cy="7" r="4"/>
            </svg>
            <span>个人中心</span>
          </router-link>
          <router-link to="/creator" class="menu-item" v-if="userStore.isCreator" target="_blank">
            <svg class="item-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M23 7l-7 5 7 5V7z"/>
              <rect x="1" y="5" width="15" height="14" rx="2" ry="2"/>
            </svg>
            <span>创作者中心</span>
          </router-link>
          <router-link to="/favorites" class="menu-item">
            <svg class="item-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
            </svg>
            <span>我的收藏</span>
          </router-link>
          <div class="menu-divider"></div>
          <button class="menu-item logout" @click="handleLogout">
            <svg class="item-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
              <polyline points="16 17 21 12 16 7"/>
              <line x1="21" y1="12" x2="9" y2="12"/>
            </svg>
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
import { useSidebarStore } from '@/stores/sidebar'
import { notificationApi } from '@/services/notificationApi'
import { announcementApi } from '@/services/announcementApi'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const modalStore = useModalStore()
const sidebarStore = useSidebarStore()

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
  z-index: var(--dy-z-header);
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-center {
  width: 100%;
  max-width: 500px;
}

.menu-toggle {
  display: none;
  position: absolute;
  left: var(--dy-space-3);
  width: 40px;
  height: 40px;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: none;
  color: var(--dy-text-primary);
  cursor: pointer;
  border-radius: var(--dy-radius-md);
  transition: background var(--dy-duration-fast) var(--dy-ease-standard);
}

.menu-toggle:hover {
  background: var(--dy-bg-hover);
}

.menu-toggle svg {
  width: 22px;
  height: 22px;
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
  transition: all var(--dy-duration-fast) var(--dy-ease-standard);
  width: 100%;
}

.search-box:focus-within {
  border-color: var(--dy-accent);
  background: var(--dy-bg-card);
}

.search-icon {
  width: 16px;
  height: 16px;
  margin-right: 8px;
  opacity: 0.6;
  flex-shrink: 0;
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
  border-radius: var(--dy-radius-full);
  cursor: pointer;
  transition: all var(--dy-duration-fast) var(--dy-ease-standard);
}

.icon-btn:hover {
  background: var(--dy-bg-hover);
}

.icon-btn .icon {
  width: 20px;
  height: 20px;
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
  border-radius: var(--dy-radius-full);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: bold;
  color: white;
  transition: transform var(--dy-duration-fast) var(--dy-ease-standard);
}

.user-avatar-img {
  width: 40px;
  height: 40px;
  border-radius: var(--dy-radius-full);
  object-fit: cover;
}

.user-avatar-link:hover .user-avatar {
  transform: scale(1.05);
}

.login-link {
  padding: 8px 20px;
  background: var(--dy-accent);
  border-radius: var(--dy-radius-xl);
  color: white;
  font-size: 14px;
  font-weight: 500;
  transition: all var(--dy-duration-fast) var(--dy-ease-standard);
  border: none;
  cursor: pointer;
  text-decoration: none;
  display: inline-block;
}

.login-link:hover {
  background: var(--dy-accent-hover);
}

.creator-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  border-radius: var(--dy-radius-xl);
  color: white;
  font-size: 15px;
  font-weight: 500;
  text-decoration: none;
  transition: all var(--dy-duration-fast) var(--dy-ease-standard);
  box-shadow: 0 2px 8px rgba(254, 44, 85, 0.3);
}

.creator-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(254, 44, 85, 0.4);
}

.creator-btn .btn-icon {
  width: 16px;
  height: 16px;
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
  z-index: var(--dy-z-modal);
  overflow: hidden;
  animation: dropdownFadeIn var(--dy-duration-fast) var(--dy-ease-standard);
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
  transition: background var(--dy-duration-fast) var(--dy-ease-standard);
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
  width: 18px;
  height: 18px;
  flex-shrink: 0;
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
  border-radius: var(--dy-radius-full);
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
  border-radius: var(--dy-radius-full);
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
    padding: 12px var(--dy-space-3);
    justify-content: flex-start;
  }

  .menu-toggle {
    display: flex;
    position: static;
    flex-shrink: 0;
  }

  .header-center {
    flex: 1;
    margin: 0 var(--dy-space-3);
    max-width: none;
  }

  .header-right {
    position: static;
    gap: var(--dy-space-2);
  }

  .creator-btn .btn-text {
    display: none;
  }

  .creator-btn {
    padding: var(--dy-space-2);
  }
}
</style>
