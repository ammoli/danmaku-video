<template>
  <div class="notifications-container">
    <SideNav />
    <main class="main-content">
      <AppHeader />

      <div class="content-layout">
        <aside class="sidebar-menu">
          <div
            class="menu-item"
            :class="{ active: currentTab === 'notification' }"
            @click="currentTab = 'notification'"
          >
            <span class="menu-label">我的消息</span>
            <span class="menu-badge" v-if="notificationUnread > 0">{{ notificationUnread > 99 ? '99+' : notificationUnread }}</span>
          </div>
          <div
            class="menu-item"
            :class="{ active: currentTab === 'reply' }"
            @click="currentTab = 'reply'"
          >
            <span class="menu-label">回复我的</span>
            <span class="menu-badge" v-if="replyUnread > 0">{{ replyUnread > 99 ? '99+' : replyUnread }}</span>
          </div>
          <div
            class="menu-item"
            :class="{ active: currentTab === 'announcement' }"
            @click="currentTab = 'announcement'"
          >
            <span class="menu-label">系统消息</span>
          </div>
        </aside>

        <div class="content-area">
          <div class="area-header" v-if="currentTab !== 'announcement'">
            <h2 class="area-title">{{ currentTabLabel }}</h2>
            <el-button text type="primary" size="small" @click="handleMarkAllRead">
              全部标为已读
            </el-button>
          </div>

          <div class="area-header" v-else>
            <h2 class="area-title">{{ currentTabLabel }}</h2>
          </div>

          <div class="notification-list" v-loading="loading">
            <div v-if="!loading && filteredMessages.length === 0" class="empty-state">
              <span class="empty-icon">🔔</span>
              <p>{{ emptyText }}</p>
            </div>

            <div
              v-for="item in filteredMessages"
              :key="item.id"
              class="notification-item"
              :class="{ unread: !item.isRead, announcement: item.isAnnouncement }"
              @click="handleClick(item)"
            >
              <span class="notification-icon">🔔</span>
              <div class="notification-content">
                <h4 class="notification-title">{{ item.title }}</h4>
                <p class="notification-desc">{{ item.content || item.desc }}</p>
                <span class="notification-time">{{ formatTime(item.createTime) }}</span>
              </div>
              <span class="unread-dot" v-if="!item.isRead"></span>
            </div>
          </div>

          <div class="pagination" v-if="currentTab !== 'announcement' && currentTotal > pageSize">
            <el-pagination
              :current-page="currentPage"
              :page-size="pageSize"
              :total="currentTotal"
              layout="prev, pager, next"
              background
              @current-change="handlePageChange"
            />
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { notificationApi } from '@/services/notificationApi'
import { announcementApi } from '@/services/announcementApi'
import SideNav from '@/components/SideNav.vue'
import AppHeader from '@/components/AppHeader.vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const announcements = ref([])
const loading = ref(false)
const currentTab = ref('notification')

const tabData = ref({
  notification: { list: [], total: 0, page: 1 },
  reply: { list: [], total: 0, page: 1 }
})

const currentList = computed(() => {
  if (currentTab.value === 'announcement') return announcements.value
  return tabData.value[currentTab.value]?.list || []
})

const currentTotal = computed(() => {
  if (currentTab.value === 'announcement') return announcements.value.length
  return tabData.value[currentTab.value]?.total || 0
})

const currentPage = computed(() => {
  return tabData.value[currentTab.value]?.page || 1
})

const filteredMessages = computed(() => {
  if (currentTab.value === 'announcement') return announcements.value
  return currentList.value
})

const notificationUnread = computed(() => {
  return (tabData.value.notification?.list || []).filter(n => !n.isRead).length
})

const replyUnread = computed(() => {
  return (tabData.value.reply?.list || []).filter(n => !n.isRead).length
})

const currentTabLabel = computed(() => {
  const map = { notification: '我的消息', reply: '回复我的', announcement: '系统消息' }
  return map[currentTab.value] || ''
})

const emptyText = computed(() => {
  if (currentTab.value === 'announcement') return '暂无系统消息'
  if (currentTab.value === 'reply') return '暂无回复'
  return '暂无消息'
})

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

const loadAnnouncements = async () => {
  try {
    const data = await announcementApi.getActiveAnnouncements()
    announcements.value = (data || []).map(a => ({
      id: `ann-${a.id}`,
      title: a.title,
      content: a.content,
      createTime: a.createTime,
      isAnnouncement: true,
      isRead: false
    }))
  } catch (e) {
    console.error(e)
    ElMessage.error('加载系统消息失败')
  }
}

const pageSize = ref(20)

const loadNotifications = async () => {
  const tab = currentTab.value
  if (tab === 'announcement') return
  const cache = tabData.value[tab]
  if (!cache) return

  loading.value = true
  try {
    const params = { page: cache.page, size: pageSize.value }
    if (tab === 'reply') {
      params.type = 2
    }
    if (tab === 'notification') {
      params.excludeType = 2
    }
    const data = await notificationApi.getNotifications(params)
    const list = (data?.records || data || []).map(n => ({ ...n, isAnnouncement: false, isRead: !!n.isRead }))
    cache.list = list
    cache.total = data?.total || list.length
  } catch (e) {
    console.error(e)
    ElMessage.error('加载通知失败')
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page) => {
  const tab = currentTab.value
  if (tab === 'announcement') return
  const cache = tabData.value[tab]
  if (!cache) return
  cache.page = page
  loadNotifications()
}

watch(currentTab, () => {
  const tab = currentTab.value
  if (tab === 'announcement') return
  const cache = tabData.value[tab]
  if (cache && cache.list.length > 0) return
  tabData.value[tab].page = 1
  loadNotifications()
})

const handleClick = async (item) => {
  if (item.isAnnouncement) return
  if (!item.isRead) {
    try {
      await notificationApi.markAsRead(item.id)
      item.isRead = true
    } catch (e) {
      console.error(e)
      ElMessage.error('标记已读失败')
    }
  }
  if (item.relatedId) {
    if (item.type === 1 || item.type === 2) {
      router.push(`/video/${item.relatedId}`)
    }
  }
}

const handleMarkAllRead = async () => {
  const unreadItems = filteredMessages.value.filter(n => !n.isRead && !n.isAnnouncement)
  if (unreadItems.length === 0) return
  try {
    await notificationApi.markAllAsRead()
    unreadItems.forEach(n => { n.isRead = true })
    ElMessage.success('已全部标记为已读')
  } catch (e) {
    console.error(e)
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadAnnouncements()
  loadNotifications()
})
</script>

<style scoped>
.notifications-container { min-height: 100vh; background: var(--dy-bg-primary); }
.main-content { margin-left: var(--dy-sidebar-width); padding: 0 24px 24px; max-width: calc(100vw - var(--dy-sidebar-width)); }
.content-layout { display: flex; gap: 24px; }
.sidebar-menu { width: 200px; flex-shrink: 0; background: var(--dy-bg-card); border-radius: 12px; padding: 8px; align-self: flex-start; }
.menu-item { display: flex; align-items: center; gap: 12px; padding: 12px 16px; border-radius: 8px; cursor: pointer; transition: all 0.2s ease; color: var(--dy-text-secondary); font-size: 14px; }
.menu-item:hover { background: var(--dy-bg-hover); color: var(--dy-text-primary); }
.menu-item.active { background: var(--dy-accent); color: white; }

.menu-label { flex: 1; }
.menu-badge { background: var(--dy-accent); color: white; font-size: 11px; padding: 2px 6px; border-radius: 10px; font-weight: 500; }
.menu-item.active .menu-badge { background: white; color: var(--dy-accent); }
.content-area { flex: 1; min-width: 0; }
.area-header { display: flex; align-items: center; justify-content: space-between; max-width: 700px; margin: 0 auto 16px; }
.area-title { font-size: 18px; font-weight: 600; color: var(--dy-text-primary); margin: 0; }
.notification-list { max-width: 700px; margin: 0 auto; }
.notification-item { display: flex; align-items: flex-start; gap: 16px; padding: 16px 20px; background: var(--dy-bg-card); border-radius: 12px; margin-bottom: 8px; cursor: pointer; transition: all 0.2s; position: relative; }
.notification-item:hover { background: var(--dy-bg-hover); }
.notification-item.unread { border-left: 3px solid var(--dy-accent); }
.notification-item.announcement { background: var(--dy-bg-secondary); }
.notification-item.announcement.unread { border-left-color: #ff9500; }
.notification-icon { font-size: 24px; flex-shrink: 0; margin-top: 2px; }
.notification-content { flex: 1; min-width: 0; }
.notification-title { font-size: 14px; font-weight: 500; color: var(--dy-text-primary); margin: 0 0 4px; }
.notification-desc { font-size: 13px; color: var(--dy-text-secondary); margin: 0 0 6px; line-height: 1.5; }
.notification-time { font-size: 12px; color: var(--dy-text-muted); }
.unread-dot { width: 8px; height: 8px; background: var(--dy-accent); border-radius: 50%; flex-shrink: 0; margin-top: 8px; }
.empty-state { display: flex; flex-direction: column; align-items: center; padding: 80px 20px; color: var(--dy-text-secondary); }
.empty-icon { font-size: 48px; margin-bottom: 16px; opacity: 0.5; }
.pagination { display: flex; justify-content: center; margin-top: 24px; }
@media (max-width: 768px) { .main-content { margin-left: 0; max-width: 100vw; } .content-layout { flex-direction: column; } .sidebar-menu { width: 100%; display: flex; gap: 8px; padding: 6px; } .menu-item { flex: 1; justify-content: center; } }
</style>
