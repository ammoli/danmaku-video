<template>
  <div class="creator-home-page">
    <div class="user-card">
      <div class="user-info">
        <div class="avatar-wrapper">
          <img
            v-if="userStore.userInfo?.avatar"
            :src="userStore.userInfo.avatar"
            class="avatar-img"
            alt="avatar"
          />
          <div v-else class="avatar-placeholder">
            {{ userStore.username?.charAt(0) || 'U' }}
          </div>
          <span v-if="userStore.isCreator" class="creator-badge" title="认证创作者">✓</span>
        </div>
        <div class="user-details">
          <div class="user-top">
            <span class="username">{{ userStore.username || '创作者' }}</span>
            <span v-if="userStore.isCreator" class="creator-tag">创作者</span>
          </div>
          <div class="user-desc">{{ userStore.userInfo?.bio || '这个人很懒，什么都没写' }}</div>
        </div>
      </div>
      <div class="user-stats">
        <div class="user-stat-item">
          <div class="user-stat-value">{{ formatCount(followCount) }}</div>
          <div class="user-stat-label">关注</div>
        </div>
        <div class="user-stat-item">
          <div class="user-stat-value">{{ formatCount(fansCount) }}</div>
          <div class="user-stat-label">粉丝</div>
        </div>
        <div class="user-stat-item">
          <div class="user-stat-value">{{ formatCount(likesCount) }}</div>
          <div class="user-stat-label">获赞</div>
        </div>
      </div>
    </div>

    <div class="quick-actions">
      <div class="action-card" @click="$router.push('/creator/upload')">
        <span class="action-icon">📤</span>
        <span class="action-label">投稿</span>
      </div>
      <div class="action-card" @click="$router.push('/creator/works-manage')">
        <span class="action-icon">📋</span>
        <span class="action-label">作品管理</span>
      </div>
      <div class="action-card" @click="$router.push('/creator/overview')">
        <span class="action-icon">📊</span>
        <span class="action-label">数据概览</span>
      </div>
      <div class="action-card" @click="$router.push('/creator/comments')">
        <span class="action-icon">💬</span>
        <span class="action-label">评论管理</span>
      </div>
      <div class="action-card" @click="$router.push('/creator/danmaku')">
        <span class="action-icon">🎯</span>
        <span class="action-label">弹幕管理</span>
      </div>
      <div class="action-card" @click="$router.push('/creator/messages')">
        <span class="action-icon">✉️</span>
        <span class="action-label">私信管理</span>
      </div>
    </div>

    <div class="data-section">
      <div class="section-header">
        <div class="section-left">
          <h3 class="section-title">数据中心</h3>
          <span class="section-desc">统计周期：近7天，每日中午12:00更新</span>
        </div>
        <span class="more-link" @click="$router.push('/creator/overview')">查看更多 →</span>
      </div>
      <div v-if="dataLoading" class="data-grid loading-grid">
        <div class="data-item skeleton" v-for="i in 6" :key="i">
          <div class="skeleton-value"></div>
          <div class="skeleton-label"></div>
        </div>
      </div>
      <div v-else class="data-grid">
        <div class="data-item">
          <div class="data-value-row">
            <span class="data-value">{{ formatCount(stats.playCount) }}</span>
            <span
              v-if="stats.playTrend !== 0"
              class="data-trend"
              :class="stats.playTrend > 0 ? 'up' : 'down'"
            >
              {{ stats.playTrend > 0 ? '↑' : '↓' }}{{ Math.abs(stats.playTrend) }}%
            </span>
          </div>
          <div class="data-label">总播放</div>
        </div>
        <div class="data-item">
          <div class="data-value-row">
            <span class="data-value">{{ formatCount(stats.likeCount) }}</span>
            <span
              v-if="stats.likeTrend !== 0"
              class="data-trend"
              :class="stats.likeTrend > 0 ? 'up' : 'down'"
            >
              {{ stats.likeTrend > 0 ? '↑' : '↓' }}{{ Math.abs(stats.likeTrend) }}%
            </span>
          </div>
          <div class="data-label">总点赞</div>
        </div>
        <div class="data-item">
          <div class="data-value-row">
            <span class="data-value">{{ formatCount(stats.favCount) }}</span>
            <span
              v-if="stats.favTrend !== 0"
              class="data-trend"
              :class="stats.favTrend > 0 ? 'up' : 'down'"
            >
              {{ stats.favTrend > 0 ? '↑' : '↓' }}{{ Math.abs(stats.favTrend) }}%
            </span>
          </div>
          <div class="data-label">总收藏</div>
        </div>
        <div class="data-item">
          <div class="data-value-row">
            <span class="data-value">{{ formatCount(stats.commentCount) }}</span>
            <span
              v-if="stats.commentTrend !== 0"
              class="data-trend"
              :class="stats.commentTrend > 0 ? 'up' : 'down'"
            >
              {{ stats.commentTrend > 0 ? '↑' : '↓' }}{{ Math.abs(stats.commentTrend) }}%
            </span>
          </div>
          <div class="data-label">总评论</div>
        </div>
        <div class="data-item">
          <div class="data-value-row">
            <span class="data-value">{{ formatCount(stats.danmakuCount) }}</span>
            <span
              v-if="stats.danmakuTrend !== 0"
              class="data-trend"
              :class="stats.danmakuTrend > 0 ? 'up' : 'down'"
            >
              {{ stats.danmakuTrend > 0 ? '↑' : '↓' }}{{ Math.abs(stats.danmakuTrend) }}%
            </span>
          </div>
          <div class="data-label">总弹幕</div>
        </div>
        <div class="data-item">
          <div class="data-value-row">
            <span class="data-value">{{ formatCount(stats.videoCount) }}</span>
          </div>
          <div class="data-label">作品数</div>
        </div>
      </div>
    </div>

    <div class="announcement-section" v-if="announcements.length > 0">
      <div class="section-header">
        <div class="section-left">
          <h3 class="section-title">📢 平台公告</h3>
        </div>
      </div>
      <div class="announcement-list">
        <div
          class="announcement-item"
          v-for="item in announcements"
          :key="item.id"
          @click="handleAnnouncementClick(item)"
        >
          <span class="announcement-dot"></span>
          <span class="announcement-title">{{ item.title }}</span>
          <span class="announcement-time">{{ formatTime(item.createTime) }}</span>
        </div>
      </div>
    </div>

    <div class="recent-works-section">
      <div class="section-header">
        <div class="section-left">
          <h3 class="section-title">近期作品</h3>
          <span class="section-desc">最近发布的视频</span>
        </div>
        <span class="more-link" @click="$router.push('/creator/works-manage')">管理作品 →</span>
      </div>
      <div v-if="worksLoading" class="works-grid loading-grid">
        <div class="work-card skeleton" v-for="i in 4" :key="i">
          <div class="skeleton-cover"></div>
          <div class="skeleton-text"></div>
          <div class="skeleton-text short"></div>
        </div>
      </div>
      <div v-else-if="recentWorks.length === 0" class="works-empty">
        <div class="empty-icon">📹</div>
        <div class="empty-text">暂无作品，快去投稿吧</div>
        <button class="empty-btn" @click="$router.push('/creator/upload')">立即投稿</button>
      </div>
      <div v-else class="works-grid">
        <div
          class="work-card"
          v-for="work in recentWorks"
          :key="work.id"
          @click="$router.push(`/video/${work.id}`)"
        >
          <div class="work-cover">
            <img v-if="work.coverUrl" :src="work.coverUrl" alt="cover" />
            <div v-else class="cover-placeholder">📹</div>
            <span class="work-duration" v-if="work.duration">{{ work.duration }}</span>
          </div>
          <div class="work-info">
            <div class="work-title">{{ work.title }}</div>
            <div class="work-stats">
              <span>▶ {{ formatCount(work.viewCount) }}</span>
              <span>💬 {{ formatCount(work.commentCount) }}</span>
              <span>{{ formatTime(work.createTime) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="interact-section">
      <h3 class="section-title">互动管理</h3>
      <div class="interact-grid">
        <div class="interact-card">
          <div class="interact-header">
            <span class="interact-icon">💬</span>
            <span>作品评论区</span>
            <span v-if="recentComments.length > 0" class="interact-count">{{ recentComments.length }}</span>
          </div>
          <div class="interact-empty" v-if="commentsLoading">
            <div class="loading-spinner"></div>
          </div>
          <div class="interact-empty" v-else-if="recentComments.length === 0">
            暂无新评论
          </div>
          <div class="interact-list" v-else>
            <div class="interact-item" v-for="comment in recentComments" :key="comment.id">
              <div class="interact-avatar">{{ comment.username?.charAt(0) || '?' }}</div>
              <div class="interact-content">
                <div class="interact-user">{{ comment.username }}</div>
                <div class="interact-text">{{ comment.content }}</div>
              </div>
              <div class="interact-time">{{ formatTime(comment.createTime || comment.time) }}</div>
            </div>
          </div>
          <button class="manage-btn" @click="$router.push('/creator/comments')">管理入口</button>
        </div>
        <div class="interact-card">
          <div class="interact-header">
            <span class="interact-icon">✉️</span>
            <span>私信消息</span>
            <span v-if="recentMessages.length > 0" class="interact-count">{{ recentMessages.length }}</span>
          </div>
          <div class="interact-empty" v-if="messagesLoading">
            <div class="loading-spinner"></div>
          </div>
          <div class="interact-empty" v-else-if="recentMessages.length === 0">
            暂无新私信
          </div>
          <div class="interact-list" v-else>
            <div class="interact-item" v-for="msg in recentMessages" :key="msg.id">
              <div class="interact-avatar">{{ msg.fromUser?.charAt(0) || '?' }}</div>
              <div class="interact-content">
                <div class="interact-user">{{ msg.fromUser }}</div>
                <div class="interact-text">{{ msg.content }}</div>
              </div>
              <div class="interact-time">{{ formatTime(msg.createTime || msg.time) }}</div>
            </div>
          </div>
          <button class="manage-btn" @click="$router.push('/creator/messages')">管理入口</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { creatorApi } from '@/services/creatorApi'
import { commentApi } from '@/services/commentApi'
import { messageApi } from '@/services/messageApi'
import { videoApi } from '@/services/videoApi'
import { announcementApi } from '@/services/announcementApi'
import { notificationApi } from '@/services/notificationApi'

const router = useRouter()
const userStore = useUserStore()

const followCount = ref(0)
const fansCount = ref(0)
const likesCount = ref(0)

const dataLoading = ref(true)
const worksLoading = ref(true)
const commentsLoading = ref(true)
const messagesLoading = ref(true)

const stats = ref({
  playCount: 0,
  likeCount: 0,
  favCount: 0,
  commentCount: 0,
  danmakuCount: 0,
  videoCount: 0,
  playTrend: 0,
  likeTrend: 0,
  favTrend: 0,
  commentTrend: 0,
  danmakuTrend: 0
})

const recentComments = ref([])
const recentMessages = ref([])
const recentWorks = ref([])
const announcements = ref([])

const formatCount = (count) => {
  if (!count || count === 0) return '0'
  if (count >= 100000000) return (count / 100000000).toFixed(1) + '亿'
  if (count >= 10000) return (count / 10000).toFixed(1) + '万'
  return count.toString()
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 86400000 * 7) return `${Math.floor(diff / 86400000)}天前`

  return `${date.getMonth() + 1}-${date.getDate()}`
}

const handleAnnouncementClick = (item) => {
  if (item.id) {
    notificationApi.markAsRead(item.id).catch(() => {})
  }
}

onMounted(async () => {
  try {
    dataLoading.value = true
    const res = await creatorApi.getDataOverview()
    if (res) {
      stats.value = {
        playCount: res.totalViews || 0,
        likeCount: res.totalLikes || 0,
        favCount: res.totalFavorites || 0,
        commentCount: res.totalComments || 0,
        danmakuCount: res.totalDanmaku || 0,
        videoCount: res.totalVideos || 0,
        playTrend: res.viewTrend || 0,
        likeTrend: res.likeTrend || 0,
        favTrend: res.favTrend || 0,
        commentTrend: res.commentTrend || 0,
        danmakuTrend: res.danmakuTrend || 0
      }
      followCount.value = res.followCount || 0
      fansCount.value = res.fansCount || 0
      likesCount.value = res.totalLikes || 0
    }
  } catch (e) {
    console.error('加载创作者概览失败', e)
  } finally {
    dataLoading.value = false
  }

  try {
    commentsLoading.value = true
    const commentsRes = await commentApi.getCreatorComments({ size: 5 })
    recentComments.value = Array.isArray(commentsRes) ? commentsRes : (commentsRes?.records || [])
  } catch (e) {
    console.error('加载最新评论失败', e)
  } finally {
    commentsLoading.value = false
  }

  try {
    messagesLoading.value = true
    const messagesRes = await messageApi.getConversationList({ size: 5 })
    recentMessages.value = Array.isArray(messagesRes) ? messagesRes : (messagesRes?.records || [])
  } catch (e) {
    console.error('加载最新私信失败', e)
  } finally {
    messagesLoading.value = false
  }

  try {
    worksLoading.value = true
    const worksRes = await videoApi.getMyVideos({ page: 1, size: 4 })
    if (Array.isArray(worksRes)) {
      recentWorks.value = worksRes
    } else if (worksRes?.records) {
      recentWorks.value = worksRes.records
    } else if (worksRes?.list) {
      recentWorks.value = worksRes.list
    }
  } catch (e) {
    console.error('加载近期作品失败', e)
  } finally {
    worksLoading.value = false
  }

  try {
    const announceRes = await announcementApi.getActiveAnnouncements()
    if (Array.isArray(announceRes)) {
      announcements.value = announceRes.slice(0, 3)
    } else if (announceRes?.records) {
      announcements.value = announceRes.records.slice(0, 3)
    }
  } catch (e) {
    console.error('加载公告失败', e)
  }
})
</script>

<style scoped>
.creator-home-page {
  padding: 24px 32px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.user-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: var(--dy-bg-card);
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar-wrapper {
  position: relative;
  flex-shrink: 0;
}

.avatar-img {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid var(--dy-border);
}

.avatar-placeholder {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 700;
  font-size: 24px;
}

.creator-badge {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: var(--dy-accent);
  color: white;
  font-size: 11px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid var(--dy-bg-card);
}

.user-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.user-top {
  display: flex;
  align-items: center;
  gap: 8px;
}

.username {
  font-size: 18px;
  font-weight: 600;
  color: var(--dy-text-primary);
}

.creator-tag {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 10px;
  background: linear-gradient(135deg, #fe2c55, #ff6b8a);
  color: white;
  font-weight: 500;
}

.user-desc {
  font-size: 13px;
  color: var(--dy-text-muted);
  max-width: 300px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-stats {
  display: flex;
  gap: 32px;
}

.user-stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.user-stat-value {
  font-size: 20px;
  font-weight: 600;
  color: var(--dy-text-primary);
}

.user-stat-label {
  font-size: 12px;
  color: var(--dy-text-muted);
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 12px;
}

.action-card {
  background: var(--dy-bg-card);
  border-radius: 10px;
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: all 0.2s;
}

.action-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.action-icon {
  font-size: 24px;
}

.action-label {
  font-size: 13px;
  color: var(--dy-text-secondary);
  font-weight: 500;
}

.data-section {
  background: var(--dy-bg-card);
  border-radius: 12px;
  padding: 20px 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.section-left {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin: 0;
}

.section-desc {
  font-size: 12px;
  color: var(--dy-text-muted);
}

.more-link {
  font-size: 13px;
  color: var(--dy-accent);
  cursor: pointer;
}

.more-link:hover {
  text-decoration: underline;
}

.data-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 12px;
}

.data-item {
  background: var(--dy-bg-secondary);
  border-radius: 8px;
  padding: 16px;
  text-align: center;
}

.data-value-row {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 6px;
  margin-bottom: 4px;
}

.data-value {
  font-size: 20px;
  font-weight: 600;
  color: var(--dy-text-primary);
}

.data-trend {
  font-size: 11px;
  font-weight: 500;
}

.data-trend.up {
  color: #52c41a;
}

.data-trend.down {
  color: #ff4d4f;
}

.data-label {
  font-size: 12px;
  color: var(--dy-text-muted);
}

.announcement-section {
  background: var(--dy-bg-card);
  border-radius: 12px;
  padding: 20px 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.announcement-list {
  display: flex;
  flex-direction: column;
}

.announcement-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid var(--dy-border);
  cursor: pointer;
  transition: background 0.2s;
}

.announcement-item:last-child {
  border-bottom: none;
}

.announcement-item:hover {
  background: var(--dy-bg-hover);
  border-radius: 6px;
  padding: 10px 8px;
  margin: 0 -8px;
}

.announcement-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--dy-accent);
  flex-shrink: 0;
}

.announcement-title {
  flex: 1;
  font-size: 13px;
  color: var(--dy-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.announcement-time {
  font-size: 12px;
  color: var(--dy-text-muted);
  flex-shrink: 0;
}

.recent-works-section {
  background: var(--dy-bg-card);
  border-radius: 12px;
  padding: 20px 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.works-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.work-card {
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid var(--dy-border);
}

.work-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.work-cover {
  position: relative;
  width: 100%;
  aspect-ratio: 16 / 9;
  background: var(--dy-bg-secondary);
  overflow: hidden;
}

.work-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  background: var(--dy-bg-secondary);
}

.work-duration {
  position: absolute;
  bottom: 4px;
  right: 4px;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  font-size: 11px;
  padding: 1px 6px;
  border-radius: 3px;
}

.work-info {
  padding: 10px 12px;
}

.work-title {
  font-size: 13px;
  font-weight: 500;
  color: var(--dy-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 6px;
}

.work-stats {
  display: flex;
  gap: 10px;
  font-size: 11px;
  color: var(--dy-text-muted);
}

.works-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
  gap: 12px;
}

.empty-icon {
  font-size: 40px;
}

.empty-text {
  font-size: 14px;
  color: var(--dy-text-muted);
}

.empty-btn {
  padding: 8px 24px;
  background: linear-gradient(135deg, #fe2c55, #ff6b8a);
  color: white;
  border: none;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: opacity 0.2s;
}

.empty-btn:hover {
  opacity: 0.9;
}

.interact-section {
  background: var(--dy-bg-card);
  border-radius: 12px;
  padding: 20px 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.interact-section .section-title {
  margin-bottom: 16px;
}

.interact-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.interact-card {
  border: 1px solid var(--dy-border);
  border-radius: 10px;
  padding: 16px;
  display: flex;
  flex-direction: column;
}

.interact-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  font-size: 14px;
  font-weight: 500;
  color: var(--dy-text-primary);
}

.interact-icon {
  font-size: 16px;
}

.interact-count {
  margin-left: auto;
  font-size: 11px;
  padding: 1px 8px;
  border-radius: 10px;
  background: var(--dy-accent);
  color: white;
  font-weight: 500;
}

.interact-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--dy-text-muted);
  font-size: 13px;
  padding: 32px 0;
  background: var(--dy-bg-secondary);
  border-radius: 8px;
}

.interact-list {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 12px;
}

.interact-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 8px;
  border-radius: 6px;
  transition: background 0.2s;
}

.interact-item:hover {
  background: var(--dy-bg-hover);
}

.interact-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 600;
  font-size: 12px;
  flex-shrink: 0;
}

.interact-content {
  flex: 1;
  min-width: 0;
}

.interact-user {
  font-size: 13px;
  font-weight: 500;
  color: var(--dy-text-primary);
  margin-bottom: 2px;
}

.interact-text {
  font-size: 12px;
  color: var(--dy-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.interact-time {
  font-size: 11px;
  color: var(--dy-text-muted);
  flex-shrink: 0;
}

.manage-btn {
  align-self: flex-end;
  padding: 6px 16px;
  background: var(--dy-bg-secondary);
  border: 1px solid var(--dy-border);
  border-radius: 6px;
  font-size: 12px;
  color: var(--dy-text-secondary);
  cursor: pointer;
  transition: all 0.2s;
}

.manage-btn:hover {
  background: var(--dy-bg-hover);
  color: var(--dy-text-primary);
}

.loading-spinner {
  width: 24px;
  height: 24px;
  border: 3px solid var(--dy-border);
  border-top-color: var(--dy-accent);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.skeleton-value {
  width: 60%;
  height: 22px;
  background: var(--dy-bg-hover);
  border-radius: 4px;
  margin: 0 auto 8px;
  animation: pulse 1.5s ease-in-out infinite;
}

.skeleton-label {
  width: 40%;
  height: 14px;
  background: var(--dy-bg-hover);
  border-radius: 4px;
  margin: 0 auto;
  animation: pulse 1.5s ease-in-out infinite;
}

.skeleton-cover {
  width: 100%;
  aspect-ratio: 16 / 9;
  background: var(--dy-bg-hover);
  animation: pulse 1.5s ease-in-out infinite;
}

.skeleton-text {
  width: 80%;
  height: 14px;
  background: var(--dy-bg-hover);
  border-radius: 4px;
  margin: 10px 12px 0;
  animation: pulse 1.5s ease-in-out infinite;
}

.skeleton-text.short {
  width: 50%;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

@media (max-width: 1200px) {
  .quick-actions {
    grid-template-columns: repeat(3, 1fr);
  }

  .works-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .creator-home-page {
    padding: 16px;
  }

  .user-card {
    flex-direction: column;
    gap: 16px;
    align-items: flex-start;
  }

  .quick-actions {
    grid-template-columns: repeat(3, 1fr);
  }

  .data-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .works-grid {
    grid-template-columns: 1fr;
  }

  .interact-grid {
    grid-template-columns: 1fr;
  }
}
</style>
