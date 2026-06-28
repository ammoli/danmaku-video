<template>
  <div class="message-page">
    <SideNav />

    <main class="main-content">
      <AppHeader />

      <div class="message-container">
        <div class="message-sidebar">
          <div class="sidebar-header">
            <div class="sidebar-tabs">
              <button
                class="tab-btn"
                :class="{ active: currentTab === 'all' }"
                @click="currentTab = 'all'"
              >
                全部消息
                <span class="tab-count" v-if="totalUnread > 0">{{ totalUnread > 99 ? '99+' : totalUnread }}</span>
              </button>
              <button
                class="tab-btn"
                :class="{ active: currentTab === 'unread' }"
                @click="currentTab = 'unread'"
              >
                未读消息
                <span class="tab-count" v-if="unreadCount > 0">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
              </button>
            </div>

            <div class="search-box">
              <input
                v-model="searchKeyword"
                type="text"
                placeholder="搜索用户名"
                class="search-input"
              />
            </div>
          </div>

          <div class="message-list" v-if="filteredMessages.length > 0">
            <div
              class="message-item"
              v-for="msg in filteredMessages"
              :key="msg.id"
              :class="{
                unread: msg.unreadCount > 0,
                active: selectedMessage?.id === msg.id
              }"
              @click="selectMessage(msg)"
            >
              <div class="msg-avatar">
                <div class="avatar" v-if="!msg.avatar">{{ msg.username?.charAt(0) || 'U' }}</div>
                <img v-else :src="msg.avatar" class="avatar-img" />
                <span class="unread-badge" v-if="msg.unreadCount > 0">
                  {{ msg.unreadCount > 99 ? '99+' : msg.unreadCount }}
                </span>
              </div>
              <div class="msg-content">
                <div class="msg-header">
                  <span class="msg-username">{{ msg.username }}</span>
                  <span class="msg-time">{{ formatTime(msg.lastTime) }}</span>
                </div>
                <p class="msg-preview">{{ msg.lastMessage }}</p>
              </div>
            </div>
          </div>

          <div class="empty-state" v-else>
            <p class="empty-text">暂无私信</p>
            <p class="empty-hint">开始与朋友互动吧</p>
          </div>
        </div>

        <div class="message-detail" v-if="selectedMessage">
          <div class="detail-header">
            <div class="user-info">
              <div class="avatar" v-if="!selectedMessage.avatar">
                {{ selectedMessage.username?.charAt(0) || 'U' }}
              </div>
              <img v-else :src="selectedMessage.avatar" class="avatar-img" />
              <div class="user-meta">
                <h3 class="username">{{ selectedMessage.username }}</h3>
                <p class="user-status">在线</p>
              </div>
            </div>
            <div class="detail-actions">
              <button class="action-btn" @click="handleDeleteConversation" title="删除会话">
                删除会话
              </button>
            </div>
          </div>

          <div class="chat-messages" ref="chatMessagesRef" @scroll="handleScroll">
            <div v-if="loadingHistory" class="loading-more">
              <div class="loading-spinner-small"></div>
              <span>加载中...</span>
            </div>
            <div
              class="chat-item"
              v-for="chat in currentChats"
              :key="chat.id"
              :class="{ 'is-mine': chat.isMine }"
            >
              <div class="chat-avatar">
                <div class="avatar-small" v-if="!chat.avatar">{{ chat.username?.charAt(0) || 'U' }}</div>
                <img v-else :src="chat.avatar" class="avatar-img-small" />
              </div>
              <div class="chat-content">
                <div class="chat-bubble">{{ chat.content }}</div>
                <span class="chat-time">{{ formatTime(chat.time) }}</span>
              </div>
            </div>
          </div>

          <div class="chat-input">
            <el-input
              v-model="messageInput"
              type="textarea"
              :rows="3"
              placeholder="输入消息..."
              resize="none"
              @keydown.enter.ctrl="handleSendMessage"
            />
            <div class="input-actions">
              <span class="input-hint">Ctrl + Enter 发送</span>
              <button
                class="send-btn"
                @click="handleSendMessage"
                :disabled="!messageInput.trim()"
              >
                发送
              </button>
            </div>
          </div>
        </div>

        <div class="message-detail empty" v-else>
          <p class="empty-text">选择一个会话开始聊天</p>
          <p class="empty-hint">从左侧列表选择一个对话</p>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { messageApi } from '@/services/messageApi'
import { userApi } from '@/services/userApi'
import { ElMessage, ElMessageBox } from 'element-plus'
import SideNav from '@/components/SideNav.vue'
import AppHeader from '@/components/AppHeader.vue'

const route = useRoute()
const router = useRouter()

const searchKeyword = ref('')
const currentTab = ref('all')
const selectedMessage = ref(null)
const messageInput = ref('')
const chatMessagesRef = ref(null)
const loading = ref(false)
const loadingHistory = ref(false)
const messageList = ref([])
const chatHistory = ref({})
const hasMoreHistory = ref(true)
const historyPage = ref(1)
const pageSize = 20

const totalUnread = computed(() => {
  return messageList.value.reduce((sum, msg) => sum + (msg.unreadCount || 0), 0)
})

const unreadCount = computed(() => {
  return messageList.value.filter(msg => msg.unreadCount > 0).length
})

const filteredMessages = computed(() => {
  let messages = [...messageList.value]

  if (currentTab.value === 'unread') {
    messages = messages.filter(msg => msg.unreadCount > 0)
  }

  if (searchKeyword.value) {
    messages = messages.filter(msg =>
      msg.username?.toLowerCase().includes(searchKeyword.value.toLowerCase())
    )
  }

  return messages.sort((a, b) => new Date(b.lastTime) - new Date(a.lastTime))
})

const currentChats = computed(() => {
  if (!selectedMessage.value) return []
  return chatHistory.value[selectedMessage.value.id] || []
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

const loadConversationList = async () => {
  loading.value = true
  try {
    const data = await messageApi.getConversationList({ page: 1, size: 100 })
    messageList.value = data?.records || data || []

    if (route.query.uid && !selectedMessage.value) {
      const targetId = parseInt(route.query.uid)
      const target = messageList.value.find(m => m.id === targetId)
      if (target) {
        selectMessage(target)
      } else {
        await createTempConversation(targetId)
      }
    }
  } catch (e) {
    console.error('加载会话列表失败:', e)
    messageList.value = []
  } finally {
    loading.value = false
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

    const existingIndex = messageList.value.findIndex(m => m.id === targetId)
    if (existingIndex === -1) {
      messageList.value.unshift(tempMsg)
    }

    chatHistory.value[targetId] = chatHistory.value[targetId] || []
    selectMessage(tempMsg)
  } catch (e) {
    console.error('获取目标用户信息失败:', e)
  }
}

const loadChatHistory = async (userId, page = 1, append = false) => {
  if (!userId) return

  if (append) {
    loadingHistory.value = true
  }

  try {
    const data = await messageApi.getConversationDetail(userId, { page, size: pageSize })
    const messages = data?.records || data || []

    if (append) {
      const existing = chatHistory.value[userId] || []
      chatHistory.value[userId] = [...messages.reverse(), ...existing]
      hasMoreHistory.value = messages.length === pageSize
    } else {
      chatHistory.value[userId] = messages.reverse()
      hasMoreHistory.value = messages.length === pageSize
    }
  } catch (e) {
    console.error('加载聊天记录失败:', e)
    if (!append) {
      chatHistory.value[userId] = []
    }
  } finally {
    loadingHistory.value = false
  }
}

const handleScroll = async () => {
  if (!chatMessagesRef.value || !selectedMessage.value || loadingHistory.value || !hasMoreHistory.value) return

  const { scrollTop } = chatMessagesRef.value
  if (scrollTop < 50) {
    historyPage.value++
    await loadChatHistory(selectedMessage.value.id, historyPage.value, true)
    await nextTick()
    if (chatMessagesRef.value) {
      chatMessagesRef.value.scrollTop = 60
    }
  }
}

const selectMessage = async (msg) => {
  selectedMessage.value = msg
  msg.unreadCount = 0
  historyPage.value = 1

  if (!chatHistory.value[msg.id]) {
    await loadChatHistory(msg.id)
  } else {
    await nextTick()
    scrollToBottom()
  }

  try {
    await messageApi.markAsRead(msg.id)
  } catch (e) {
    console.error('标记已读失败:', e)
  }
}

const scrollToBottom = () => {
  if (chatMessagesRef.value) {
    chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
  }
}

const handleSendMessage = async () => {
  if (!messageInput.value.trim() || !selectedMessage.value) return

  const newChat = {
    id: Date.now(),
    username: '我',
    avatar: '',
    content: messageInput.value,
    time: new Date().toISOString(),
    isMine: true
  }

  if (!chatHistory.value[selectedMessage.value.id]) {
    chatHistory.value[selectedMessage.value.id] = []
  }

  chatHistory.value[selectedMessage.value.id].push(newChat)

  const msgIndex = messageList.value.findIndex(m => m.id === selectedMessage.value.id)
  if (msgIndex !== -1) {
    messageList.value[msgIndex].lastMessage = messageInput.value
    messageList.value[msgIndex].lastTime = new Date().toISOString()
  }

  messageInput.value = ''
  await nextTick()
  scrollToBottom()

  try {
    await messageApi.sendMessage({
      targetUserId: selectedMessage.value.id,
      content: newChat.content
    })
    ElMessage.success('发送成功')
  } catch (e) {
    console.error('发送消息失败:', e)
    ElMessage.error('发送失败')
  }
}

const handleDeleteConversation = async () => {
  if (!selectedMessage.value) return

  try {
    await ElMessageBox.confirm('确定要删除这个会话吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await messageApi.deleteConversation(selectedMessage.value.id)

    const index = messageList.value.findIndex(m => m.id === selectedMessage.value.id)
    if (index !== -1) {
      messageList.value.splice(index, 1)
    }
    delete chatHistory.value[selectedMessage.value.id]
    selectedMessage.value = null
    ElMessage.success('删除成功')
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除会话失败:', e)
    }
  }
}

watch(currentTab, () => {
  selectedMessage.value = null
})

onMounted(() => {
  loadConversationList()
})
</script>

<style scoped>
.message-page {
  min-height: 100vh;
  background: var(--dy-bg-primary);
}

.main-content {
  margin-left: var(--dy-sidebar-width);
  padding: 0 24px 24px;
  max-width: calc(100vw - var(--dy-sidebar-width));
}

.message-container {
  display: flex;
  gap: 16px;
  height: calc(100vh - 120px);
  min-height: 500px;
}

.message-sidebar {
  width: 340px;
  background: var(--dy-bg-card);
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.sidebar-header {
  border-bottom: 1px solid var(--dy-border);
}

.sidebar-tabs {
  display: flex;
  padding: 16px 16px 12px;
  gap: 8px;
}

.tab-btn {
  flex: 1;
  padding: 10px 16px;
  background: transparent;
  border: 1px solid var(--dy-border);
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  color: var(--dy-text-secondary);
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.tab-btn:hover {
  background: var(--dy-bg-hover);
  color: var(--dy-text-primary);
  border-color: var(--dy-text-secondary);
}

.tab-btn.active {
  background: var(--dy-accent);
  color: white;
  border-color: var(--dy-accent);
}

.tab-count {
  background: rgba(255, 255, 255, 0.25);
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
  min-width: 20px;
  text-align: center;
}

.tab-btn:not(.active) .tab-count {
  background: var(--dy-bg-secondary);
  color: var(--dy-accent);
}

.search-box {
  padding: 0 16px 16px;
}

.search-input {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid var(--dy-border);
  border-radius: 10px;
  font-size: 14px;
  background: var(--dy-bg-secondary);
  color: var(--dy-text-primary);
  transition: all 0.2s ease;
  outline: none;
}

.search-input::placeholder {
  color: var(--dy-text-secondary);
}

.search-input:focus {
  border-color: var(--dy-accent);
  background: var(--dy-bg-primary);
  box-shadow: 0 0 0 3px rgba(255, 107, 152, 0.1);
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px 0;
}

.message-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 16px;
  border-left: 3px solid transparent;
  cursor: pointer;
  transition: all 0.2s ease;
  position: relative;
}

.message-item:hover {
  background: var(--dy-bg-hover);
}

.message-item.unread {
  background: linear-gradient(90deg, rgba(255, 107, 152, 0.08) 0%, transparent 100%);
  border-left-color: var(--dy-accent);
}

.message-item.unread:hover {
  background: linear-gradient(90deg, rgba(255, 107, 152, 0.12) 0%, transparent 100%);
}

.message-item.active {
  background: linear-gradient(90deg, rgba(255, 107, 152, 0.15) 0%, transparent 100%);
  border-left-color: var(--dy-accent);
}

.msg-avatar {
  position: relative;
  flex-shrink: 0;
}

.avatar {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 700;
  color: white;
  box-shadow: 0 2px 6px rgba(255, 107, 152, 0.3);
}

.avatar-img {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.unread-badge {
  position: absolute;
  top: -2px;
  right: -2px;
  min-width: 20px;
  height: 20px;
  background: var(--dy-accent);
  border-radius: 10px;
  font-size: 11px;
  font-weight: 600;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 5px;
  border: 2px solid var(--dy-bg-card);
}

.msg-content {
  flex: 1;
  min-width: 0;
}

.msg-header {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 6px;
}

.msg-username {
  font-size: 15px;
  font-weight: 600;
  color: var(--dy-text-primary);
}

.message-item.unread .msg-username {
  color: var(--dy-accent);
}

.msg-time {
  font-size: 12px;
  color: var(--dy-text-secondary);
  flex-shrink: 0;
  margin-left: 8px;
}

.msg-preview {
  font-size: 13px;
  color: var(--dy-text-secondary);
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.4;
}

.message-detail {
  flex: 1;
  background: var(--dy-bg-card);
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.message-detail.empty {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 8px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 24px;
  border-bottom: 1px solid var(--dy-border);
  background: linear-gradient(180deg, var(--dy-bg-secondary) 0%, transparent 100%);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 14px;
}

.user-info .avatar,
.user-info .avatar-img {
  width: 42px;
  height: 42px;
  font-size: 17px;
}

.user-meta {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.username {
  font-size: 16px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin: 0;
}

.user-status {
  font-size: 12px;
  color: #52c41a;
  margin: 0;
  font-weight: 500;
}

.detail-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  padding: 8px 16px;
  border: 1px solid var(--dy-border);
  border-radius: 8px;
  background: transparent;
  color: var(--dy-text-secondary);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.action-btn:hover {
  background: var(--dy-bg-hover);
  color: var(--dy-text-primary);
  border-color: var(--dy-text-secondary);
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.loading-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px;
  color: var(--dy-text-secondary);
  font-size: 13px;
}

.loading-spinner-small {
  width: 16px;
  height: 16px;
  border: 2px solid var(--dy-border);
  border-top-color: var(--dy-accent);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.chat-item {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  max-width: 85%;
}

.chat-item.is-mine {
  flex-direction: row-reverse;
  align-self: flex-end;
}

.chat-avatar {
  flex-shrink: 0;
}

.avatar-small {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 700;
  color: white;
  box-shadow: 0 2px 4px rgba(255, 107, 152, 0.25);
}

.avatar-img-small {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.08);
}

.chat-content {
  display: flex;
  flex-direction: column;
  gap: 5px;
  max-width: calc(100% - 48px);
}

.chat-item.is-mine .chat-content {
  align-items: flex-end;
}

.chat-bubble {
  background: var(--dy-bg-secondary);
  padding: 11px 15px;
  border-radius: 14px;
  font-size: 14px;
  color: var(--dy-text-primary);
  line-height: 1.5;
  word-break: break-word;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.chat-item.is-mine .chat-bubble {
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  color: white;
  box-shadow: 0 2px 6px rgba(255, 107, 152, 0.3);
}

.chat-time {
  font-size: 11px;
  color: var(--dy-text-secondary);
  padding: 0 4px;
  font-weight: 500;
}

.chat-input {
  border-top: 1px solid var(--dy-border);
  padding: 18px 24px;
  background: var(--dy-bg-secondary);
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.input-hint {
  font-size: 12px;
  color: var(--dy-text-secondary);
  font-weight: 500;
}

.send-btn {
  padding: 10px 24px;
  background: var(--dy-accent);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 2px 6px rgba(255, 107, 152, 0.3);
}

.send-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 10px rgba(255, 107, 152, 0.4);
}

.send-btn:active:not(:disabled) {
  transform: translateY(0);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  box-shadow: none;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
  flex: 1;
  gap: 6px;
}

.empty-text {
  font-size: 16px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin: 0;
}

.empty-hint {
  font-size: 13px;
  color: var(--dy-text-secondary);
  margin: 0;
}

@media (max-width: 1024px) {
  .message-container {
    flex-direction: column;
    height: auto;
  }

  .message-sidebar {
    width: 100%;
    max-height: 400px;
  }

  .message-detail {
    min-height: 500px;
  }
}
</style>
