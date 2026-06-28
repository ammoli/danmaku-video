<template>
  <div class="favorites-container">
    <SideNav />

    <main class="main-content">
      <div class="page-header">
        <h1 class="page-title">消息中心</h1>
      </div>

      <div class="content-layout">
        <aside class="sidebar-menu">
          <div
            class="menu-item"
            :class="{ active: currentTab === 'all' }"
            @click="handleTabChange('all')"
          >
            <span class="menu-label">我的消息</span>
            <span class="menu-badge" v-if="notificationUnread > 0">{{ notificationUnread > 99 ? '99+' : notificationUnread }}</span>
          </div>
          <div
            class="menu-item"
            :class="{ active: currentTab === 'private' }"
            @click="handleTabChange('private')"
          >
            <span class="menu-label">私信</span>
            <span class="menu-badge" v-if="privateUnread > 0">{{ privateUnread > 99 ? '99+' : privateUnread }}</span>
          </div>
          <div
            class="menu-item"
            :class="{ active: currentTab === 'reply' }"
            @click="handleTabChange('reply')"
          >
            <span class="menu-label">回复我的</span>
            <span class="menu-badge" v-if="replyUnread > 0">{{ replyUnread > 99 ? '99+' : replyUnread }}</span>
          </div>
          <div
            class="menu-item"
            :class="{ active: currentTab === 'announcements' }"
            @click="handleTabChange('announcements')"
          >
            <span class="menu-label">系统通知</span>
          </div>
        </aside>

        <div class="content-area" v-if="currentTab === 'private'">
          <div class="private-message-layout">
            <div class="pm-sidebar">
              <div class="pm-search">
                <el-input
                  v-model="searchKeyword"
                  placeholder="搜索用户名"
                  clearable
                  size="small"
                >
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
              </div>

              <div class="pm-tabs">
                <button
                  class="pm-tab-btn"
                  :class="{ active: pmTab === 'all' }"
                  @click="pmTab = 'all'"
                >全部</button>
                <button
                  class="pm-tab-btn"
                  :class="{ active: pmTab === 'unread' }"
                  @click="pmTab = 'unread'"
                >
                  未读
                  <span class="pm-tab-count" v-if="privateUnread > 0">{{ privateUnread }}</span>
                </button>
              </div>

              <div class="pm-list" v-if="filteredConversations.length > 0">
                <div
                  class="pm-item"
                  v-for="msg in filteredConversations"
                  :key="msg.id"
                  :class="{ unread: msg.unreadCount > 0, active: selectedConversation?.id === msg.id }"
                  @click="selectConversation(msg)"
                >
                  <div class="pm-avatar">
                    <div class="pm-avatar-placeholder" v-if="!msg.avatar">{{ msg.username?.charAt(0) || 'U' }}</div>
                    <img v-else :src="msg.avatar" class="pm-avatar-img" />
                    <span class="pm-unread-badge" v-if="msg.unreadCount > 0">
                      {{ msg.unreadCount > 99 ? '99+' : msg.unreadCount }}
                    </span>
                  </div>
                  <div class="pm-info">
                    <div class="pm-info-header">
                      <span class="pm-username">{{ msg.username }}</span>
                      <span class="pm-time">{{ formatTime(msg.lastTime) }}</span>
                    </div>
                    <p class="pm-preview">{{ msg.lastMessage }}</p>
                  </div>
                </div>
              </div>

              <div class="pm-empty" v-else>
                <span class="pm-empty-icon">✉️</span>
                <p>暂无私信</p>
              </div>
            </div>

            <div class="pm-detail" v-if="selectedConversation">
              <div class="pm-detail-header">
                <div class="pm-detail-user">
                  <div class="pm-detail-avatar-placeholder" v-if="!selectedConversation.avatar">
                    {{ selectedConversation.username?.charAt(0) || 'U' }}
                  </div>
                  <img v-else :src="selectedConversation.avatar" class="pm-detail-avatar-img" />
                  <div class="pm-detail-meta">
                    <h3 class="pm-detail-name">{{ selectedConversation.username }}</h3>
                  </div>
                </div>
                <el-button text @click="handleDeleteConversation" title="删除会话">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>

              <div class="pm-chat-messages" ref="chatMessagesRef" @scroll="handleChatScroll">
                <div v-if="loadingHistory" class="pm-loading-more">
                  <div class="pm-spinner"></div>
                  <span>加载中...</span>
                </div>
                <div
                  class="pm-chat-item"
                  v-for="chat in currentChats"
                  :key="chat.id"
                  :class="{ 'is-mine': chat.isMine }"
                >
                  <div class="pm-chat-avatar">
                    <div class="pm-chat-avatar-placeholder" v-if="!chat.avatar">{{ chat.username?.charAt(0) || 'U' }}</div>
                    <img v-else :src="chat.avatar" class="pm-chat-avatar-img" />
                  </div>
                  <div class="pm-chat-body">
                    <div class="pm-chat-bubble">{{ chat.content }}</div>
                    <span class="pm-chat-time">{{ formatTime(chat.time) }}</span>
                  </div>
                </div>
              </div>

              <div class="pm-chat-input">
                <el-input
                  v-model="messageInput"
                  type="textarea"
                  :rows="3"
                  placeholder="输入消息..."
                  resize="none"
                  @keydown.enter.ctrl="handleSendMessage"
                />
                <div class="pm-input-actions">
                  <span class="pm-input-hint">Ctrl + Enter 发送</span>
                  <el-button type="primary" size="small" @click="handleSendMessage" :disabled="!messageInput.trim()">
                    发送
                  </el-button>
                </div>
              </div>
            </div>

            <div class="pm-detail pm-detail-empty" v-else>
              <span class="pm-empty-icon">💬</span>
              <p>选择一个会话开始聊天</p>
            </div>
          </div>
        </div>

        <div class="content-area" v-else>
          <div class="area-header">
            <h2 class="area-title">{{ currentTabLabel }}</h2>
            <el-button v-if="currentTab !== 'announcements'" text type="primary" size="small" @click="handleMarkAllRead">
              全部标为已读
            </el-button>
          </div>

          <div class="message-list" v-loading="loading">
            <div v-if="!loading && currentMessages.length === 0" class="empty-state">
              <span class="empty-icon">🔔</span>
              <p>{{ getEmptyText() }}</p>
            </div>

            <div
              v-for="item in currentMessages"
              :key="item.id"
              class="message-item"
              :class="{ unread: !item.isRead, announcement: item.isAnnouncement }"
              @click="handleNotificationClick(item)"
            >
              <span class="message-icon">{{ getNotifyIcon(item) }}</span>
              <div class="message-content">
                <h4 class="message-title">{{ item.title }}</h4>
                <p class="message-desc">{{ item.content || item.desc }}</p>
                <span class="message-time">{{ formatTime(item.createTime) }}</span>
              </div>
              <span class="unread-dot" v-if="!item.isRead"></span>
            </div>
          </div>

          <div class="pagination" v-if="totalCount > pageSize">
            <el-pagination
              v-model:current-page="currentPage"
              :page-size="pageSize"
              :total="totalCount"
              layout="prev, pager, next"
              background
              @current-change="loadMessages"
            />
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { notificationApi } from '@/services/notificationApi'
import { announcementApi } from '@/services/announcementApi'
import { messageApi } from '@/services/messageApi'
import { userApi } from '@/services/userApi'
import SideNav from '@/components/SideNav.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Delete } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const currentTab = ref('all')
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const totalCount = ref(0)
const notificationUnread = ref(0)

const notifications = ref([])
const announcements = ref([])
const replies = ref([])

const searchKeyword = ref('')
const pmTab = ref('all')
const selectedConversation = ref(null)
const messageInput = ref('')
const chatMessagesRef = ref(null)
const conversationList = ref([])
const chatHistory = ref({})
const loadingHistory = ref(false)
const hasMoreHistory = ref(true)
const historyPage = ref(1)
const chatPageSize = 20

const privateUnread = computed(() => {
  return conversationList.value.reduce((sum, msg) => sum + (msg.unreadCount || 0), 0)
})

const replyUnread = computed(() => {
  return replies.value.filter(n => !n.isRead).length
})

const filteredConversations = computed(() => {
  let list = [...conversationList.value]
  if (pmTab.value === 'unread') {
    list = list.filter(msg => msg.unreadCount > 0)
  }
  if (searchKeyword.value) {
    list = list.filter(msg =>
      msg.username?.toLowerCase().includes(searchKeyword.value.toLowerCase())
    )
  }
  return list.sort((a, b) => new Date(b.lastTime) - new Date(a.lastTime))
})

const currentChats = computed(() => {
  if (!selectedConversation.value) return []
  return chatHistory.value[selectedConversation.value.id] || []
})

const currentTabLabel = computed(() => {
  const map = { all: '我的消息', reply: '回复我的', announcements: '系统通知', private: '私信' }
  return map[currentTab.value] || ''
})

const currentMessages = computed(() => {
  if (currentTab.value === 'reply') return replies.value
  if (currentTab.value === 'announcements') return announcements.value
  return notifications.value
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

const getEmptyText = () => {
  if (currentTab.value === 'reply') return '暂无回复'
  if (currentTab.value === 'announcements') return '暂无系统通知'
  return '暂无消息'
}

const getNotifyIcon = (item) => {
  if (item.isAnnouncement) return '📢'
  const iconMap = { 1: '❤️', 2: '💬', 3: '👤', 4: '📢' }
  return iconMap[item.type] || '🔔'
}

const handleTabChange = (tab) => {
  currentTab.value = tab
  if (tab !== 'private') {
    currentPage.value = 1
    loadMessages()
  }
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
  }
}

const loadNotifications = async () => {
  loading.value = true
  try {
    const data = await notificationApi.getNotifications({
      page: currentPage.value,
      size: pageSize.value,
      excludeType: 2
    })
    const list = data?.records || data || []
    notifications.value = list.map(n => ({
      ...n,
      isAnnouncement: false,
      isRead: !!n.isRead
    }))
    totalCount.value = data?.total || notifications.value.length
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadReplies = async () => {
  loading.value = true
  try {
    const data = await notificationApi.getNotifications({
      page: currentPage.value,
      size: pageSize.value,
      type: 2
    })
    const list = data?.records || data || []
    replies.value = list.map(n => ({
      ...n,
      isAnnouncement: false,
      isRead: !!n.isRead
    }))
    totalCount.value = data?.total || replies.value.length
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadMessages = async () => {
  if (currentTab.value === 'reply') {
    await loadReplies()
  } else if (currentTab.value === 'announcements') {
    loading.value = false
  } else {
    await loadNotifications()
  }
}

const loadUnreadCount = async () => {
  try {
    const data = await notificationApi.getUnreadCount()
    notificationUnread.value = data || 0
  } catch (e) {
    console.error(e)
  }
}

const handleNotificationClick = async (item) => {
  if (item.isAnnouncement) return
  if (!item.isRead) {
    try {
      await notificationApi.markAsRead(item.id)
      item.isRead = true
      notificationUnread.value = Math.max(0, notificationUnread.value - 1)
    } catch (e) {
      console.error(e)
    }
  }
  if (item.relatedId) {
    if (item.type === 1 || item.type === 2) {
      router.push(`/video/${item.relatedId}`)
    } else if (item.type === 3) {
      router.push(`/user/${item.relatedId}`)
    }
  }
}

const handleMarkAllRead = async () => {
  try {
    await notificationApi.markAllAsRead()
    notifications.value.forEach(n => { n.isRead = true })
    replies.value.forEach(n => { n.isRead = true })
    notificationUnread.value = 0
    ElMessage.success('已全部标记为已读')
  } catch (e) {
    console.error(e)
    ElMessage.error('操作失败')
  }
}

const loadConversationList = async () => {
  try {
    const data = await messageApi.getConversationList({ page: 1, size: 100 })
    conversationList.value = data?.records || data || []

    if (route.query.uid && !selectedConversation.value) {
      const targetId = parseInt(route.query.uid)
      const target = conversationList.value.find(m => m.id === targetId)
      if (target) {
        selectConversation(target)
      } else {
        await createTempConversation(targetId)
      }
    }
  } catch (e) {
    console.error('加载会话列表失败:', e)
    conversationList.value = []
  }
}

const createTempConversation = async (targetId) => {
  try {
    let username = route.query.username || ''
    let avatar = route.query.avatar || ''

    if (!username) {
      const userInfo = await userApi.getUserById(targetId)
      username = userInfo.username || '未知用户'
      avatar = userInfo.avatar || ''
    }

    const tempMsg = {
      id: targetId,
      username,
      avatar,
      lastMessage: '',
      lastTime: new Date().toISOString(),
      unreadCount: 0
    }

    const existingIndex = conversationList.value.findIndex(m => m.id === targetId)
    if (existingIndex === -1) {
      conversationList.value.unshift(tempMsg)
    }

    chatHistory.value[targetId] = chatHistory.value[targetId] || []
    selectConversation(tempMsg)
  } catch (e) {
    console.error('获取目标用户信息失败:', e)
  }
}

const loadChatHistory = async (userId, page = 1, append = false) => {
  if (!userId) return
  if (append) loadingHistory.value = true

  try {
    const data = await messageApi.getConversationDetail(userId, { page, size: chatPageSize })
    const messages = data?.records || data || []

    if (append) {
      const existing = chatHistory.value[userId] || []
      chatHistory.value[userId] = [...messages.reverse(), ...existing]
      hasMoreHistory.value = messages.length === chatPageSize
    } else {
      chatHistory.value[userId] = messages.reverse()
      hasMoreHistory.value = messages.length === chatPageSize
    }
  } catch (e) {
    console.error('加载聊天记录失败:', e)
    if (!append) chatHistory.value[userId] = []
  } finally {
    loadingHistory.value = false
  }
}

const handleChatScroll = async () => {
  if (!chatMessagesRef.value || !selectedConversation.value || loadingHistory.value || !hasMoreHistory.value) return
  const { scrollTop } = chatMessagesRef.value
  if (scrollTop < 50) {
    historyPage.value++
    await loadChatHistory(selectedConversation.value.id, historyPage.value, true)
    await nextTick()
    if (chatMessagesRef.value) chatMessagesRef.value.scrollTop = 60
  }
}

const selectConversation = async (msg) => {
  selectedConversation.value = msg
  msg.unreadCount = 0
  historyPage.value = 1

  if (!chatHistory.value[msg.id]) {
    await loadChatHistory(msg.id)
  } else {
    await nextTick()
    scrollChatToBottom()
  }

  try {
    await messageApi.markAsRead(msg.id)
  } catch (e) {
    console.error('标记已读失败:', e)
  }
}

const scrollChatToBottom = () => {
  if (chatMessagesRef.value) {
    chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
  }
}

const handleSendMessage = async () => {
  if (!messageInput.value.trim() || !selectedConversation.value) return

  const newChat = {
    id: Date.now(),
    username: '我',
    avatar: '',
    content: messageInput.value,
    time: new Date().toISOString(),
    isMine: true
  }

  if (!chatHistory.value[selectedConversation.value.id]) {
    chatHistory.value[selectedConversation.value.id] = []
  }

  chatHistory.value[selectedConversation.value.id].push(newChat)

  const msgIndex = conversationList.value.findIndex(m => m.id === selectedConversation.value.id)
  if (msgIndex !== -1) {
    conversationList.value[msgIndex].lastMessage = messageInput.value
    conversationList.value[msgIndex].lastTime = new Date().toISOString()
  }

  messageInput.value = ''
  await nextTick()
  scrollChatToBottom()

  try {
    await messageApi.sendMessage({
      targetUserId: selectedConversation.value.id,
      content: newChat.content
    })
    ElMessage.success('发送成功')
  } catch (e) {
    console.error('发送消息失败:', e)
    ElMessage.error('发送失败')
  }
}

const handleDeleteConversation = async () => {
  if (!selectedConversation.value) return
  try {
    await ElMessageBox.confirm('确定要删除这个会话吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await messageApi.deleteConversation(selectedConversation.value.id)
    const index = conversationList.value.findIndex(m => m.id === selectedConversation.value.id)
    if (index !== -1) conversationList.value.splice(index, 1)
    delete chatHistory.value[selectedConversation.value.id]
    selectedConversation.value = null
    ElMessage.success('删除成功')
  } catch (e) {
    if (e !== 'cancel') console.error('删除会话失败:', e)
  }
}

watch(currentTab, () => {
  if (currentTab.value === 'announcements') {
    totalCount.value = announcements.value.length
  } else if (currentTab.value === 'reply') {
    totalCount.value = replies.value.length
  }
})

watch(pmTab, () => {
  selectedConversation.value = null
})

onMounted(() => {
  if (route.query.tab) {
    currentTab.value = route.query.tab
  }
  loadAnnouncements()
  loadMessages()
  loadReplies()
  loadUnreadCount()
  loadConversationList()
})
</script>

<style scoped>
.favorites-container {
  min-height: 100vh;
  background: var(--dy-bg-primary);
}

.main-content {
  margin-left: var(--dy-sidebar-width);
  padding: 0 24px 24px;
  max-width: calc(100vw - var(--dy-sidebar-width));
}

.page-header {
  padding: 16px 0;
  border-bottom: 1px solid var(--dy-border);
  margin-bottom: 24px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--dy-text-primary);
}

.content-layout {
  display: flex;
  gap: 24px;
}

.sidebar-menu {
  width: 200px;
  flex-shrink: 0;
  background: var(--dy-bg-card);
  border-radius: 12px;
  padding: 8px;
  align-self: flex-start;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  color: var(--dy-text-secondary);
  font-size: 14px;
}

.menu-item:hover {
  background: var(--dy-bg-hover);
  color: var(--dy-text-primary);
}

.menu-item.active {
  background: var(--dy-accent);
  color: white;
}

.menu-item.active .menu-badge {
  background: white;
  color: var(--dy-accent);
}



.menu-label {
  flex: 1;
}

.menu-badge {
  background: var(--dy-accent);
  color: white;
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 10px;
  font-weight: 500;
}

.content-area {
  flex: 1;
  min-width: 0;
}

.area-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.area-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin: 0;
}

.message-list {
  background: var(--dy-bg-card);
  border-radius: 12px;
  overflow: hidden;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80px 20px;
  color: var(--dy-text-secondary);
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.message-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px 20px;
  border-bottom: 1px solid var(--dy-border);
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
}

.message-item:last-child {
  border-bottom: none;
}

.message-item:hover {
  background: var(--dy-bg-hover);
}

.message-item.unread {
  background: var(--dy-bg-secondary);
}

.message-item.unread::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: var(--dy-accent);
}

.message-item.announcement.unread::before {
  background: #ff9500;
}

.message-icon {
  font-size: 24px;
  flex-shrink: 0;
  margin-top: 2px;
}

.message-content {
  flex: 1;
  min-width: 0;
}

.message-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--dy-text-primary);
  margin: 0 0 4px;
}

.message-desc {
  font-size: 13px;
  color: var(--dy-text-secondary);
  margin: 0 0 6px;
  line-height: 1.5;
}

.message-time {
  font-size: 12px;
  color: var(--dy-text-muted);
}

.unread-dot {
  width: 8px;
  height: 8px;
  background: var(--dy-accent);
  border-radius: 50%;
  flex-shrink: 0;
  margin-top: 8px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

.private-message-layout {
  display: flex;
  gap: 16px;
  height: calc(100vh - 180px);
  min-height: 500px;
}

.pm-sidebar {
  width: 280px;
  background: var(--dy-bg-card);
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  flex-shrink: 0;
}

.pm-search {
  padding: 12px;
  border-bottom: 1px solid var(--dy-border);
}

.pm-tabs {
  display: flex;
  padding: 8px 12px;
  gap: 8px;
  border-bottom: 1px solid var(--dy-border);
}

.pm-tab-btn {
  flex: 1;
  padding: 6px 12px;
  background: transparent;
  border: none;
  border-radius: 6px;
  font-size: 13px;
  color: var(--dy-text-secondary);
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

.pm-tab-btn:hover {
  background: var(--dy-bg-hover);
  color: var(--dy-text-primary);
}

.pm-tab-btn.active {
  background: var(--dy-accent);
  color: white;
}

.pm-tab-count {
  background: rgba(255, 255, 255, 0.3);
  padding: 1px 5px;
  border-radius: 8px;
  font-size: 10px;
  min-width: 16px;
  text-align: center;
}

.pm-tab-btn:not(.active) .pm-tab-count {
  background: var(--dy-bg-secondary);
  color: var(--dy-accent);
}

.pm-list {
  flex: 1;
  overflow-y: auto;
}

.pm-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-bottom: 1px solid var(--dy-border);
  cursor: pointer;
  transition: background 0.2s;
}

.pm-item:hover {
  background: var(--dy-bg-hover);
}

.pm-item.unread {
  background: var(--dy-bg-secondary);
}

.pm-item.active {
  background: var(--dy-accent);
  color: white;
}

.pm-item.active .pm-username,
.pm-item.active .pm-time,
.pm-item.active .pm-preview {
  color: white;
}

.pm-avatar {
  position: relative;
  flex-shrink: 0;
}

.pm-avatar-placeholder {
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
}

.pm-avatar-img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.pm-unread-badge {
  position: absolute;
  top: -3px;
  right: -3px;
  min-width: 16px;
  height: 16px;
  background: var(--dy-accent);
  border-radius: 8px;
  font-size: 10px;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 3px;
}

.pm-item.active .pm-unread-badge {
  background: white;
  color: var(--dy-accent);
}

.pm-info {
  flex: 1;
  min-width: 0;
}

.pm-info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2px;
}

.pm-username {
  font-size: 13px;
  font-weight: 500;
  color: var(--dy-text-primary);
}

.pm-time {
  font-size: 11px;
  color: var(--dy-text-muted);
}

.pm-preview {
  font-size: 12px;
  color: var(--dy-text-secondary);
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pm-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: var(--dy-text-secondary);
  font-size: 13px;
  flex: 1;
}

.pm-empty-icon {
  font-size: 36px;
  margin-bottom: 8px;
  opacity: 0.5;
}

.pm-detail {
  flex: 1;
  background: var(--dy-bg-card);
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.pm-detail-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 12px;
  color: var(--dy-text-secondary);
  font-size: 14px;
}

.pm-detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid var(--dy-border);
}

.pm-detail-user {
  display: flex;
  align-items: center;
  gap: 10px;
}

.pm-detail-avatar-placeholder {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
  color: white;
}

.pm-detail-avatar-img {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
}

.pm-detail-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin: 0;
}

.pm-chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.pm-loading-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 8px;
  color: var(--dy-text-secondary);
  font-size: 12px;
}

.pm-spinner {
  width: 14px;
  height: 14px;
  border: 2px solid var(--dy-border);
  border-top-color: var(--dy-accent);
  border-radius: 50%;
  animation: pm-spin 1s linear infinite;
}

@keyframes pm-spin {
  to { transform: rotate(360deg); }
}

.pm-chat-item {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}

.pm-chat-item.is-mine {
  flex-direction: row-reverse;
}

.pm-chat-avatar {
  flex-shrink: 0;
}

.pm-chat-avatar-placeholder {
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: bold;
  color: white;
}

.pm-chat-avatar-img {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}

.pm-chat-body {
  display: flex;
  flex-direction: column;
  gap: 3px;
  max-width: 60%;
}

.pm-chat-item.is-mine .pm-chat-body {
  align-items: flex-end;
}

.pm-chat-bubble {
  background: var(--dy-bg-secondary);
  padding: 8px 12px;
  border-radius: 10px;
  font-size: 13px;
  color: var(--dy-text-primary);
  line-height: 1.5;
  word-break: break-word;
}

.pm-chat-item.is-mine .pm-chat-bubble {
  background: var(--dy-accent);
  color: white;
}

.pm-chat-time {
  font-size: 10px;
  color: var(--dy-text-muted);
  padding: 0 3px;
}

.pm-chat-input {
  border-top: 1px solid var(--dy-border);
  padding: 12px 16px;
}

.pm-input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}

.pm-input-hint {
  font-size: 11px;
  color: var(--dy-text-muted);
}

@media (max-width: 768px) {
  .main-content {
    margin-left: 0;
    max-width: 100vw;
  }

  .content-layout {
    flex-direction: column;
  }

  .sidebar-menu {
    width: 100%;
    display: flex;
    gap: 8px;
    padding: 6px;
  }

  .menu-item {
    flex: 1;
    justify-content: center;
  }

  .private-message-layout {
    flex-direction: column;
    height: auto;
  }

  .pm-sidebar {
    width: 100%;
    max-height: 300px;
  }

  .pm-detail {
    min-height: 400px;
  }
}
</style>
