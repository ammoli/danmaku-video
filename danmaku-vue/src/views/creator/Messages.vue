<template>
  <div class="messages-page">
    <div class="page-header">
      <h2 class="page-title">私信管理</h2>
      <div class="header-actions">
        <input
          type="text"
          class="search-input"
          placeholder="搜索用户名..."
          v-model="searchKeyword"
          @input="handleSearch"
        />
      </div>
    </div>

    <div class="stats-bar">
      <div class="stat-item">
        <span class="stat-label">会话总数</span>
        <span class="stat-value">{{ conversations.length }}</span>
      </div>
      <div class="stat-item unread">
        <span class="stat-label">未读会话</span>
        <span class="stat-value">{{ unreadConvCount }}</span>
      </div>
      <div class="stat-item today">
        <span class="stat-label">今日消息</span>
        <span class="stat-value">{{ todayMessageCount }}</span>
      </div>
    </div>

    <div class="messages-container">
      <div class="sidebar">
        <div class="sidebar-tabs">
          <div
            class="tab-item"
            :class="{ active: activeTab === 'all' }"
            @click="activeTab = 'all'"
          >
            全部消息
            <span class="tab-count" v-if="conversations.length > 0">{{ conversations.length }}</span>
          </div>
          <div
            class="tab-item"
            :class="{ active: activeTab === 'unread' }"
            @click="activeTab = 'unread'"
          >
            未读消息
            <span class="tab-count unread-count" v-if="unreadConvCount > 0">{{ unreadConvCount > 99 ? '99+' : unreadConvCount }}</span>
          </div>
        </div>

        <div class="sidebar-content" v-loading="loadingConvs">
          <div class="empty-list" v-if="filteredConversations.length === 0 && !loadingConvs">
            <svg viewBox="0 0 24 24" width="48" height="48" fill="none" class="empty-icon">
              <path d="M20 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 4l-8 5-8-5V6l8 5 8-5v2z" fill="#e0e0e0"/>
            </svg>
            <p class="empty-text">暂无私信</p>
            <p class="empty-hint">与粉丝互动从这里开始</p>
          </div>

          <div
            v-for="conv in filteredConversations"
            :key="conv.userId"
            class="conversation-item"
            :class="{
              active: selectedConv?.userId === conv.userId,
              unread: conv.unreadCount > 0
            }"
            @click="selectConversation(conv)"
          >
            <div class="conv-avatar">
              <img v-if="conv.avatar" :src="conv.avatar" class="avatar-img" />
              <span v-else class="avatar-text">{{ conv.username?.charAt(0) || 'U' }}</span>
              <span class="unread-badge" v-if="conv.unreadCount > 0">
                {{ conv.unreadCount > 99 ? '99+' : conv.unreadCount }}
              </span>
            </div>
            <div class="conv-info">
              <div class="conv-header">
                <span class="conv-name">{{ conv.username }}</span>
                <span class="conv-time">{{ formatTime(conv.lastTime) }}</span>
              </div>
              <div class="conv-preview">{{ conv.lastMessage || '暂无消息' }}</div>
            </div>
          </div>
        </div>
      </div>

      <div class="chat-area">
        <div v-if="selectedConv" class="chat-content">
          <div class="chat-header">
            <div class="chat-user-info">
              <div class="chat-avatar">
                <img v-if="selectedConv.avatar" :src="selectedConv.avatar" class="avatar-img" />
                <span v-else class="avatar-text">{{ selectedConv.username?.charAt(0) || 'U' }}</span>
              </div>
              <div class="chat-user-meta">
                <span class="chat-username">{{ selectedConv.username }}</span>
                <span class="chat-user-status">{{ selectedConv.unreadCount > 0 ? '有未读消息' : '无未读消息' }}</span>
              </div>
            </div>
            <div class="chat-actions">
              <button class="action-btn" @click="handleMarkAllRead" title="标记已读">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                  <circle cx="12" cy="12" r="3"/>
                </svg>
                标记已读
              </button>
              <button class="action-btn danger" @click="handleDeleteConversation" title="删除会话">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="3 6 5 6 21 6"/>
                  <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                </svg>
                删除会话
              </button>
            </div>
          </div>

          <div class="chat-messages" ref="chatMessagesRef" @scroll="handleScroll">
            <div v-if="loadingHistory" class="loading-more">
              <div class="loading-spinner"></div>
              <span>加载中...</span>
            </div>
            <div
              v-for="msg in currentMessages"
              :key="msg.id"
              class="message"
              :class="{ 'message-self': msg.isMine }"
            >
              <div class="message-avatar" v-if="!msg.isMine">
                <img v-if="msg.avatar" :src="msg.avatar" class="avatar-img-small" />
                <span v-else class="avatar-text-small">{{ msg.username?.charAt(0) || 'U' }}</span>
              </div>
              <div class="message-wrapper">
                <div class="message-bubble">{{ msg.content }}</div>
                <div class="message-time">{{ formatTime(msg.createTime) }}</div>
              </div>
              <div class="message-avatar" v-if="msg.isMine">
                <span class="avatar-text-small self">{{ userStore.username?.charAt(0) || 'U' }}</span>
              </div>
            </div>
          </div>

          <div class="chat-input-area">
            <el-input
              v-model="inputMessage"
              type="textarea"
              :rows="3"
              placeholder="输入消息... (Ctrl+Enter 发送)"
              resize="none"
              @keydown.enter.ctrl="sendMessage"
            />
            <div class="input-actions">
              <span class="input-hint">Ctrl + Enter 发送</span>
              <button
                class="send-btn"
                @click="sendMessage"
                :disabled="!inputMessage.trim() || sending"
              >
                {{ sending ? '发送中...' : '发送' }}
              </button>
            </div>
          </div>
        </div>

        <div class="empty-chat" v-else>
          <svg viewBox="0 0 24 24" width="64" height="64" fill="none" class="empty-icon">
            <path d="M20 2H4c-1.1 0-2 .9-2 2v18l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2z" fill="#e0e0e0"/>
          </svg>
          <p class="empty-text">选择一个会话开始聊天</p>
          <p class="empty-hint">从左侧列表选择一个对话</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { messageApi } from '@/services/messageApi'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const activeTab = ref('all')
const searchKeyword = ref('')
const conversations = ref([])
const selectedConv = ref(null)
const messages = ref([])
const inputMessage = ref('')
const loadingConvs = ref(false)
const loadingHistory = ref(false)
const sending = ref(false)
const chatMessagesRef = ref(null)
const historyPage = ref(1)
const hasMoreHistory = ref(true)
const pageSize = 20

const unreadConvCount = computed(() => {
  return conversations.value.filter(c => c.unreadCount > 0).length
})

const todayMessageCount = computed(() => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return conversations.value.filter(c => new Date(c.lastTime) >= today).length
})

const filteredConversations = computed(() => {
  let list = [...conversations.value]
  if (activeTab.value === 'unread') {
    list = list.filter(c => c.unreadCount > 0)
  }
  if (searchKeyword.value) {
    const query = searchKeyword.value.toLowerCase()
    list = list.filter(c => c.username?.toLowerCase().includes(query))
  }
  return list.sort((a, b) => new Date(b.lastTime) - new Date(a.lastTime))
})

const currentMessages = computed(() => {
  return messages.value
})

const handleSearch = () => {}

onMounted(() => {
  loadConversations()
})

const loadConversations = async () => {
  loadingConvs.value = true
  try {
    const res = await messageApi.getConversationList({ page: 1, size: 100 })
    conversations.value = res?.records || (Array.isArray(res) ? res : [])
  } catch (e) {
    console.error('加载私信列表失败', e)
    conversations.value = []
  } finally {
    loadingConvs.value = false
  }
}

const loadChatHistory = async (userId, page = 1, append = false) => {
  if (!userId) return

  if (append) {
    loadingHistory.value = true
  }

  try {
    const data = await messageApi.getConversationDetail(userId, { page, size: pageSize })
    const newMessages = data?.records || (Array.isArray(data) ? data : [])

    if (append) {
      messages.value = [...newMessages.reverse(), ...messages.value]
      hasMoreHistory.value = newMessages.length === pageSize
    } else {
      messages.value = newMessages.reverse()
      hasMoreHistory.value = newMessages.length === pageSize
      await nextTick()
      scrollToBottom()
    }
  } catch (e) {
    console.error('加载消息详情失败', e)
    if (!append) {
      messages.value = []
    }
  } finally {
    loadingHistory.value = false
  }
}

const selectConversation = async (conv) => {
  selectedConv.value = conv
  historyPage.value = 1

  await loadChatHistory(conv.userId)

  if (conv.unreadCount > 0) {
    try {
      await messageApi.markAsRead(conv.userId)
      conv.unreadCount = 0
    } catch (e) {
      console.error('标记已读失败', e)
    }
  }
}

const handleScroll = async () => {
  if (!chatMessagesRef.value || !selectedConv.value || loadingHistory.value || !hasMoreHistory.value) return

  const { scrollTop } = chatMessagesRef.value
  if (scrollTop < 50) {
    historyPage.value++
    await loadChatHistory(selectedConv.value.userId, historyPage.value, true)
    await nextTick()
    if (chatMessagesRef.value) {
      chatMessagesRef.value.scrollTop = 60
    }
  }
}

const scrollToBottom = () => {
  if (chatMessagesRef.value) {
    chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
  }
}

const sendMessage = async () => {
  if (!inputMessage.value.trim() || !selectedConv.value || sending.value) return

  const content = inputMessage.value.trim()
  sending.value = true

  const optimisticMsg = {
    id: Date.now(),
    content,
    createTime: new Date().toISOString(),
    isMine: true,
    username: userStore.username,
    avatar: userStore.userInfo?.avatar
  }
  messages.value.push(optimisticMsg)
  inputMessage.value = ''

  const convIndex = conversations.value.findIndex(c => c.userId === selectedConv.value.userId)
  if (convIndex !== -1) {
    conversations.value[convIndex].lastMessage = content
    conversations.value[convIndex].lastTime = new Date().toISOString()
  }

  await nextTick()
  scrollToBottom()

  try {
    await messageApi.sendMessage({
      targetUserId: selectedConv.value.userId,
      content
    })
    ElMessage.success('发送成功')
  } catch (e) {
    console.error('发送消息失败', e)
    ElMessage.error('发送失败')
    const idx = messages.value.findIndex(m => m.id === optimisticMsg.id)
    if (idx !== -1) {
      messages.value.splice(idx, 1)
    }
  } finally {
    sending.value = false
  }
}

const handleMarkAllRead = async () => {
  if (!selectedConv.value) return
  try {
    await messageApi.markAsRead(selectedConv.value.userId)
    selectedConv.value.unreadCount = 0
    ElMessage.success('已标记为已读')
  } catch (e) {
    console.error('标记已读失败', e)
    ElMessage.error('操作失败')
  }
}

const handleDeleteConversation = async () => {
  if (!selectedConv.value) return

  try {
    await ElMessageBox.confirm('确定要删除这个会话吗？删除后无法恢复。', '删除确认', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await messageApi.deleteConversation(selectedConv.value.userId)

    const index = conversations.value.findIndex(c => c.userId === selectedConv.value.userId)
    if (index !== -1) {
      conversations.value.splice(index, 1)
    }
    selectedConv.value = null
    messages.value = []
    ElMessage.success('删除成功')
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除会话失败', e)
      ElMessage.error('删除失败')
    }
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 2592000000) return `${Math.floor(diff / 86400000)}天前`

  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

watch(activeTab, () => {
  selectedConv.value = null
  messages.value = []
})
</script>

<style scoped>
.messages-page {
  padding: 24px 32px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--dy-text-primary, #333);
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-input {
  padding: 8px 16px;
  border: 1px solid var(--dy-border, #e0e0e0);
  border-radius: 8px;
  font-size: 13px;
  width: 240px;
  outline: none;
  background: var(--dy-bg-card, #fff);
  color: var(--dy-text-primary, #333);
  transition: border-color 0.2s;
}

.search-input:focus {
  border-color: var(--dy-accent, #e63946);
}

.stats-bar {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  padding: 16px;
  background: var(--dy-bg-card, #fff);
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 24px;
  background: var(--dy-bg-secondary);
  border-radius: 8px;
  flex: 1;
}

.stat-item.unread {
  background: var(--dy-color-danger-bg);
}

.stat-item.today {
  background: var(--dy-color-info-bg);
}

.stat-label {
  font-size: 12px;
  color: var(--dy-text-secondary, #666);
  margin-bottom: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: var(--dy-text-primary, #333);
}

.stat-item.unread .stat-value {
  color: var(--dy-color-danger);
}

.stat-item.today .stat-value {
  color: var(--dy-color-info);
}

.messages-container {
  display: flex;
  gap: 16px;
  height: calc(100vh - 280px);
  min-height: 500px;
}

.sidebar {
  width: 300px;
  background: var(--dy-bg-card, #fff);
  border-radius: 12px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.sidebar-tabs {
  display: flex;
  padding: 12px;
  gap: 4px;
  border-bottom: 1px solid var(--dy-border, #f0f0f0);
}

.tab-item {
  flex: 1;
  padding: 8px 12px;
  border: 1px solid var(--dy-border, #e0e0e0);
  border-radius: 8px;
  font-size: 13px;
  color: var(--dy-text-secondary, #666);
  cursor: pointer;
  transition: all 0.2s;
  text-align: center;
  background: transparent;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.tab-item:hover {
  background: var(--dy-bg-hover, #f5f5f5);
  color: var(--dy-text-primary, #333);
}

.tab-item.active {
  background: var(--dy-accent, #e63946);
  color: white;
  border-color: var(--dy-accent, #e63946);
  font-weight: 500;
}

.tab-count {
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.25);
  min-width: 18px;
  text-align: center;
}

.tab-item:not(.active) .tab-count {
  background: var(--dy-bg-secondary, #f0f0f0);
  color: var(--dy-text-secondary, #666);
}

.tab-item:not(.active) .unread-count {
  background: var(--dy-color-danger-bg);
  color: var(--dy-color-danger);
}

.sidebar-content {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.empty-list {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  color: var(--dy-text-muted, #999);
  text-align: center;
}

.empty-icon {
  margin-bottom: 12px;
  opacity: 0.6;
}

.empty-text {
  font-size: 14px;
  color: var(--dy-text-primary, #333);
  font-weight: 500;
  margin: 0 0 4px;
}

.empty-hint {
  font-size: 12px;
  color: var(--dy-text-muted, #999);
  margin: 0;
}

.conversation-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
  border-left: 3px solid transparent;
}

.conversation-item:hover {
  background: var(--dy-bg-hover, #f5f5f5);
}

.conversation-item.active {
  background: linear-gradient(90deg, rgba(230, 57, 70, 0.1) 0%, transparent 100%);
  border-left-color: var(--dy-accent, #e63946);
}

.conversation-item.unread {
  background: linear-gradient(90deg, rgba(230, 57, 70, 0.05) 0%, transparent 100%);
  border-left-color: var(--dy-accent, #e63946);
}

.conversation-item.unread .conv-name {
  color: var(--dy-accent, #e63946);
  font-weight: 600;
}

.conv-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 600;
  font-size: 16px;
  flex-shrink: 0;
  position: relative;
  overflow: visible;
}

.conv-avatar .avatar-img {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  object-fit: cover;
}

.conv-avatar .avatar-text {
  z-index: 1;
}

.unread-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  min-width: 18px;
  height: 18px;
  background: var(--dy-accent, #e63946);
  border-radius: 9px;
  font-size: 10px;
  font-weight: 600;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 4px;
  border: 2px solid var(--dy-bg-card, #fff);
  z-index: 2;
}

.conv-info {
  flex: 1;
  min-width: 0;
}

.conv-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.conv-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--dy-text-primary, #333);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.conv-time {
  font-size: 11px;
  color: var(--dy-text-muted, #999);
  flex-shrink: 0;
  margin-left: 8px;
}

.conv-preview {
  font-size: 12px;
  color: var(--dy-text-muted, #999);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.chat-area {
  flex: 1;
  background: var(--dy-bg-card, #fff);
  border-radius: 12px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.empty-chat {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.empty-chat .empty-icon {
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-chat .empty-text {
  font-size: 16px;
  font-weight: 600;
  color: var(--dy-text-primary, #333);
  margin: 0 0 6px;
}

.empty-chat .empty-hint {
  font-size: 13px;
  color: var(--dy-text-muted, #999);
  margin: 0;
}

.chat-content {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.chat-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--dy-border, #f0f0f0);
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(180deg, var(--dy-bg-secondary, #fafafa) 0%, transparent 100%);
}

.chat-user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.chat-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 600;
  font-size: 16px;
  flex-shrink: 0;
  overflow: hidden;
}

.chat-avatar .avatar-img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.chat-user-meta {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.chat-username {
  font-size: 15px;
  font-weight: 600;
  color: var(--dy-text-primary, #333);
}

.chat-user-status {
  font-size: 12px;
  color: var(--dy-text-muted, #999);
}

.chat-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  border: 1px solid var(--dy-border, #e0e0e0);
  border-radius: 6px;
  background: transparent;
  color: var(--dy-text-secondary, #666);
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn:hover {
  background: var(--dy-bg-hover, #f5f5f5);
  color: var(--dy-text-primary, #333);
}

.action-btn.danger:hover {
  background: var(--dy-color-danger-bg);
  color: var(--dy-color-danger);
  border-color: var(--dy-color-danger-border);
}

.chat-messages {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.loading-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px;
  color: var(--dy-text-muted, #999);
  font-size: 13px;
}

.loading-spinner {
  width: 16px;
  height: 16px;
  border: 2px solid var(--dy-border, #e0e0e0);
  border-top-color: var(--dy-accent, #e63946);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.message {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  max-width: 75%;
}

.message-self {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 600;
  font-size: 13px;
  flex-shrink: 0;
  overflow: hidden;
}

.message-avatar .avatar-img-small {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
}

.message-avatar .avatar-text-small {
  z-index: 1;
}

.message-avatar .avatar-text-small.self {
  background: linear-gradient(135deg, var(--dy-accent, #e63946) 0%, #ff6b6b 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}

.message-wrapper {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.message-bubble {
  padding: 10px 14px;
  border-radius: 12px;
  background: var(--dy-bg-secondary, #f5f5f5);
  color: var(--dy-text-primary, #333);
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
}

.message-self .message-bubble {
  background: linear-gradient(135deg, var(--dy-accent, #e63946) 0%, #ff6b6b 100%);
  color: white;
}

.message-time {
  font-size: 11px;
  color: var(--dy-text-muted, #999);
}

.message-self .message-time {
  text-align: right;
}

.chat-input-area {
  padding: 16px 20px;
  border-top: 1px solid var(--dy-border, #f0f0f0);
  background: var(--dy-bg-secondary, #fafafa);
}

.chat-input-area :deep(.el-textarea__inner) {
  border-radius: 8px;
  border-color: var(--dy-border, #e0e0e0);
  font-size: 14px;
  padding: 10px 14px;
}

.chat-input-area :deep(.el-textarea__inner:focus) {
  border-color: var(--dy-accent, #e63946);
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}

.input-hint {
  font-size: 12px;
  color: var(--dy-text-muted, #999);
}

.send-btn {
  padding: 8px 20px;
  background: var(--dy-accent, #e63946);
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.send-btn:hover:not(:disabled) {
  opacity: 0.9;
  transform: translateY(-1px);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

@media (max-width: 1024px) {
  .messages-container {
    flex-direction: column;
    height: auto;
  }

  .sidebar {
    width: 100%;
    max-height: 400px;
  }

  .chat-area {
    min-height: 500px;
  }
}
</style>
