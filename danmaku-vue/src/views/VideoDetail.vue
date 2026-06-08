<template>
  <div class="video-detail-container">
    <SideNav />

    <main class="main-content">
      <AppHeader />

      <div class="video-layout" v-loading="loading">
        <div v-if="video" class="video-content">
          <div class="video-left">
            <div class="video-info-card">
              <div class="video-header">
                <h1 class="video-title">{{ video.title }}</h1>
                <div class="video-stats">
                  <span class="stat-item">
                    <span class="stat-icon">▶</span>
                    {{ formatCount(video.viewCount || 0) }}播放
                  </span>
                  <span class="stat-item">
                    <span class="stat-icon">💬</span>
                    {{ formatCount(video.danmakuCount || 0) }}弹幕
                  </span>
                  <span class="stat-item">
                    <span class="stat-icon">📅</span>
                    {{ formatDate(video.createTime) }}
                  </span>
                </div>
              </div>
            </div>

            <div class="video-player-wrapper">
              <video-player
                ref="videoPlayerRef"
                :video-url="video.videoUrl"
                :danmaku-list="currentDanmakuList"
                :video-id="video.id"
                @timeupdate="handleTimeUpdate"
                @loaded="handleVideoLoaded"
              />
            </div>
          <div class="video-description">
                <p>{{ video.description || '暂无描述' }}</p>
              </div>

            <div class="video-actions">
              <button class="action-item" :class="{ active: isLiked }" @click="handleLike">
                <span class="action-icon">❤️{{ formatCount(video.likeCount || 0) }}</span>

              </button>
              <button class="action-item" :class="{ active: isFavorited }" @click="handleFavorite">
                <span class="action-icon">⭐{{ formatCount(video.favoriteCount || 0) }}</span>
              </button>
              <button class="action-item" @click="handleShare">
                <span class="action-icon">📤 分享</span>
              </button>
              <button class="action-item" @click="handleReportVideo">
                <span class="action-icon">🚨举报</span>

              </button>
            </div>

            <div class="comment-section">
              <div class="comment-header">
                <h3 class="comment-title">评论 {{ comments.length }}</h3>
                <el-select v-model="commentSort" placeholder="排序" size="small" style="width: 120px">
                  <el-option label="最新" value="latest" />
                  <el-option label="最热" value="hot" />
                </el-select>
              </div>

              <div class="comment-input-area">
                <img v-if="userStore.userInfo?.avatar" :src="userStore.userInfo.avatar" :alt="userStore.userInfo.username" class="comment-avatar-img" />
                <div v-else class="comment-avatar">
                  {{ userStore.userInfo?.username?.charAt(0) || 'U' }}
                </div>
                <div class="comment-input-wrapper">
                  <el-input
                    v-model="commentText"
                    type="textarea"
                    :rows="3"
                    placeholder="发表你的评论..."
                    maxlength="500"
                    show-word-limit
                    :disabled="commentSending"
                  />
                  <div class="comment-actions">
                    <el-button
                      type="primary"
                      @click="handleSendComment"
                      :disabled="!commentText.trim() || commentSending"
                      :loading="commentSending"
                    >
                      {{ commentSending ? '发送中...' : '发表评论' }}
                    </el-button>
                  </div>
                </div>
              </div>

              <div class="comment-list" v-if="sortedComments.length > 0">
                <div class="comment-item" v-for="comment in sortedComments" :key="comment.id">
                  <img v-if="comment.avatar" :src="comment.avatar" :alt="comment.username" class="comment-avatar-img" />
                  <div v-else class="comment-avatar">
                    {{ (comment.username || 'U').charAt(0) }}
                  </div>
                  <div class="comment-content">
                    <div class="comment-user-info">
                      <span class="comment-username">{{ comment.username }}</span>
                      <span class="comment-time">{{ formatCommentTime(comment.createTime) }}</span>
                    </div>
                    <p class="comment-text">{{ comment.content }}</p>
                    <div class="comment-footer">
                      <button
                        class="comment-action-btn"
                        :class="{ active: comment.isLiked }"
                        @click="handleLikeComment(comment)"
                      >
                        <span class="action-icon">👍</span>
                        <span v-if="comment.likeCount > 0">{{ comment.likeCount }}</span>
                      </button>
                      <button class="comment-action-btn" @click="handleReplyComment(comment)">
                        <span class="action-icon">💬</span>
                        回复
                      </button>
                      <button
                        class="comment-action-btn report"
                        v-if="comment.userId !== userStore.userInfo?.id"
                        @click="handleReportComment(comment)"
                      >
                        <span class="action-icon">🚨</span>
                        举报
                      </button>
                      <button
                        class="comment-action-btn delete"
                        v-if="comment.userId === userStore.userInfo?.id"
                        @click="handleDeleteComment(comment)"
                      >
                        <span class="action-icon">🗑️</span>
                        删除
                      </button>
                    </div>

                    <div class="reply-input-area" v-if="replyingTo === comment.id">
                      <el-input
                        v-model="replyText"
                        type="textarea"
                        :rows="2"
                        :placeholder="`回复 @${comment.username}`"
                        maxlength="200"
                        :disabled="replySending"
                      />
                      <div class="reply-actions">
                        <el-button size="small" @click="replyingTo = null" :disabled="replySending">取消</el-button>
                        <el-button size="small" type="primary" @click="handleSendReply(comment)" :disabled="!replyText.trim() || replySending">
                          {{ replySending ? '发送中...' : '回复' }}
                        </el-button>
                      </div>
                    </div>

                    <div class="reply-list" v-if="comment.replies && comment.replies.length > 0">
                      <div class="reply-item" v-for="reply in comment.replies" :key="reply.id">
                        <img v-if="reply.avatar" :src="reply.avatar" :alt="reply.username" class="reply-avatar-img" />
                        <div v-else class="reply-avatar">
                          {{ (reply.username || 'U').charAt(0) }}
                        </div>
                        <div class="reply-content">
                          <div class="reply-user-info">
                            <span class="reply-username">{{ reply.username }}</span>
                            <span v-if="reply.replyToUsername" class="reply-to">
                              回复 @{{ reply.replyToUsername }}
                            </span>
                            <span class="reply-time">{{ formatCommentTime(reply.createTime) }}</span>
                          </div>
                          <p class="reply-text">{{ reply.content }}</p>
                          <div class="reply-footer">
                            <button
                              class="comment-action-btn"
                              :class="{ active: reply.isLiked }"
                              @click="handleLikeReply(reply)"
                            >
                              <span class="action-icon">👍</span>
                              <span v-if="reply.likeCount > 0">{{ reply.likeCount }}</span>
                            </button>
                            <button class="comment-action-btn" @click="handleReplyToReply(comment, reply)">
                              <span class="action-icon">💬</span>
                              回复
                            </button>
                            <button
                              class="comment-action-btn report"
                              v-if="reply.userId !== userStore.userInfo?.id"
                              @click="handleReportReply(reply)"
                            >
                              <span class="action-icon">🚨</span>
                              举报
                            </button>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <div class="empty-comments" v-else>
                <div class="empty-icon">💬</div>
                <p class="empty-text">还没有评论，快来抢沙发吧~</p>
              </div>
            </div>
          </div>

          <div class="video-right">
            <div class="creator-section">
              <div class="creator-card">
                <div class="creator-left" @click="goToCreatorProfile" style="cursor: pointer;">
                  <img v-if="video.avatar" :src="video.avatar" :alt="video.username" class="creator-avatar-large" />
                  <div v-else class="creator-avatar-large">
                    {{ (video.username || 'U').charAt(0) }}
                  </div>
                </div>
                <div class="creator-details">
                  <span class="creator-name-large" @click="goToCreatorProfile" style="cursor: pointer;">{{ video.username || '未知UP主' }}</span>
                  <span class="creator-bio" v-if="video.bio">{{ video.bio }}</span>
                  <div class="creator-actions">
                    <button class="follow-btn-large" v-if="!isFollowing && !isVideoOwner" @click="handleFollow">+ 关注</button>
                    <button class="following-btn-large" v-else-if="isFollowing && !isVideoOwner" @click="handleFollow">已关注</button>
                    <router-link v-if="!isVideoOwner" :to="messageRoute" class="message-btn-large">私信</router-link>
                  </div>
                </div>
              </div>
            </div>

            <div class="creator-danmaku-section">
              <h3 class="section-title">全部弹幕 {{ sortedDanmakuList.length }}</h3>
              <div class="creator-danmaku-list" v-if="sortedDanmakuList.length > 0">
                <div class="creator-danmaku-item" v-for="danmaku in sortedDanmakuList" :key="danmaku.id" @click="seekToDanmaku(danmaku)">
                  <span class="danmaku-time">{{ formatDanmakuTime(danmaku.timePoint) }}</span>
                  <span class="danmaku-text" :style="{ color: danmaku.color || '#FFFFFF' }">{{ danmaku.content }}</span>
                  <span class="danmaku-user">{{ danmaku.username || '用户' + danmaku.userId }}</span>
                </div>
              </div>
              <div class="empty-creator-danmaku" v-else>
                <p>暂无弹幕</p>
              </div>
            </div>

            <div class="other-videos-section">
              <h3 class="section-title">其他视频</h3>
              <div class="other-videos-list" v-if="otherVideos.length > 0">
                <div
                  class="other-video-item"
                  v-for="item in otherVideos"
                  :key="item.id"
                  @click="goToVideo(item.id)"
                >
                  <div class="other-video-cover">
                    <img v-if="item.coverUrl" :src="item.coverUrl" :alt="item.title" />
                    <div v-else class="cover-placeholder">
                      <span class="play-icon">▶</span>
                    </div>
                    <div class="other-video-duration" v-if="item.duration">{{ item.duration }}</div>
                  </div>
                  <div class="other-video-info">
                    <h4 class="other-video-title">{{ item.title }}</h4>
                    <div class="other-video-stats">
                      <span>{{ formatCount(item.viewCount || 0) }}播放</span>
                      <span>📅 {{ formatDate(item.createTime) }}</span>
                    </div>
                  </div>
                </div>
              </div>
              <div class="empty-other-videos" v-else>
                <p>暂无其他视频</p>
              </div>
            </div>
          </div>
        </div>

        <el-empty v-else-if="!loading" description="视频不存在" />
      </div>

      <ReportDialog v-model="showReportDialog" :target-id="videoReportTargetId" :target-type="3" @submitted="handleReportSubmitted" />
      <ReportDialog v-model="showCommentReportDialog" :target-id="reportTargetId" :target-type="reportTargetType" @submitted="handleReportSubmitted" />
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useRequireAuth } from '@/composables/useRequireAuth'
import { videoApi } from '@/services/videoApi'
import { userApi } from '@/services/userApi'
import { danmakuApi } from '@/services/danmakuApi'
import { commentApi } from '@/services/commentApi'
import { followApi } from '@/services/followApi'
import { reportApi } from '@/services/reportApi'
import danmakuWs from '@/services/danmakuWs'
import VideoPlayer from '@/components/VideoPlayer.vue'
import SideNav from '@/components/SideNav.vue'
import AppHeader from '@/components/AppHeader.vue'
import ReportDialog from '@/components/ReportDialog.vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const { requireAuth } = useRequireAuth()

const loading = ref(false)
const video = ref(null)
const videoPlayerRef = ref(null)
const currentTime = ref(0)
const allDanmakuList = ref([])
const danmakuText = ref('')
const danmakuColor = ref('#FFFFFF')
const danmakuSpeed = ref(100)
const danmakuFontSize = ref(20)
const danmakuPosition = ref(1)
const danmakuSending = ref(false)
const lastSendTime = ref(0)
const isLiked = ref(false)
const isFavorited = ref(false)
const isFollowing = ref(false)
const showReportDialog = ref(false)
const videoReportTargetId = ref(null)

const commentText = ref('')
const commentSort = ref('latest')
const comments = ref([])
const replyingTo = ref(null)
const replyText = ref('')
const loadingComments = ref(false)
const commentSending = ref(false)
const replySending = ref(false)
const lastCommentTime = ref(0)
const replyLastTime = ref(0)
const showCommentReportDialog = ref(false)
const reportTargetId = ref(null)
const reportTargetType = ref(2)
const otherVideos = ref([])

const isVideoOwner = computed(() => {
  return video.value && userStore.userInfo && video.value.userId === userStore.userInfo.id
})

const messageRoute = computed(() => {
  if (!video.value?.userId) return '/messages?tab=private'
  const params = new URLSearchParams()
  params.set('tab', 'private')
  params.set('uid', video.value.userId)
  if (video.value.username) params.set('username', video.value.username)
  if (video.value.avatar) params.set('avatar', video.value.avatar)
  return `/messages?${params.toString()}`
})

const currentDanmakuList = computed(() => {
  if (!allDanmakuList.value || allDanmakuList.value.length === 0) {
    return []
  }
  return allDanmakuList.value
})

const sortedComments = computed(() => {
  const list = [...comments.value]
  if (commentSort.value === 'latest') {
    return list.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
  } else {
    return list.sort((a, b) => b.likeCount - a.likeCount)
  }
})

const sortedDanmakuList = computed(() => {
  const list = [...allDanmakuList.value]
  return list.sort((a, b) => (a.timePoint || 0) - (b.timePoint || 0))
})

const formatDanmakuTime = (timePoint) => {
  if (!timePoint) return '00:00'
  const sec = Math.floor(parseFloat(timePoint))
  const m = Math.floor(sec / 60).toString().padStart(2, '0')
  const s = (sec % 60).toString().padStart(2, '0')
  return `${m}:${s}`
}

const formatCount = (count) => {
  if (count >= 10000) {
    return (count / 10000).toFixed(1) + 'w'
  }
  if (count >= 1000) {
    return (count / 1000).toFixed(1) + 'k'
  }
  return count.toString()
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const formatCommentTime = (timeStr) => {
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

const loadVideo = async () => {
  loading.value = true
  try {
    const id = route.params.id
    video.value = await videoApi.getVideoById(id)
    if (video.value?.userId) {
      try {
        const userInfo = await userApi.getUserById(video.value.userId)
        video.value.avatar = userInfo.avatar
        video.value.bio = userInfo.bio
        video.value.username = userInfo.username
      } catch {
        video.value.username = video.value.username || '未知UP主'
      }
    }
    await loadVideoStatus()
    recordWatchHistory()
  } catch (e) {
    console.error(e)
    ElMessage.error('加载视频失败')
  } finally {
    loading.value = false
  }
}

const recordWatchHistory = () => {
  if (!video.value?.id) return
  try {
    const stored = localStorage.getItem('watch_history')
    let history = stored ? JSON.parse(stored) : []
    history = history.filter(item => item.videoId !== video.value.id)
    history.unshift({
      videoId: video.value.id,
      watchTime: new Date().toISOString(),
      video: {
        id: video.value.id,
        title: video.value.title,
        coverUrl: video.value.coverUrl,
        videoUrl: video.value.videoUrl,
        viewCount: video.value.viewCount,
        danmakuCount: video.value.danmakuCount,
        duration: video.value.duration,
        username: video.value.username,
        avatar: video.value.avatar,
        userId: video.value.userId
      }
    })
    if (history.length > 100) {
      history = history.slice(0, 100)
    }
    localStorage.setItem('watch_history', JSON.stringify(history))
  } catch (e) {
    console.error('记录观看历史失败:', e)
  }
}

const loadVideoStatus = async () => {
  if (!userStore.isLoggedIn || !video.value?.id) return

  try {
    const status = await videoApi.getVideoStatus(video.value.id)
    isLiked.value = status.isLiked || false
    isFavorited.value = status.isFavorited || false
    if (video.value.userId && video.value.userId !== userStore.userInfo?.id) {
      const followStatus = await followApi.getFollowStatus(video.value.userId)
      isFollowing.value = followStatus.isFollowing || false
    }
  } catch (e) {
    console.error('加载视频状态失败:', e)
  }
}

const loadOtherVideos = async () => {
  if (!video.value?.userId) return

  try {
    const videos = await videoApi.getVideosByUserId(video.value.userId)
    otherVideos.value = (videos || []).filter(v => v.id !== video.value.id)
  } catch {
    otherVideos.value = []
  }
}

const goToVideo = (id) => {
  router.push(`/video/${id}`)
}

watch(() => route.params.id, (newId, oldId) => {
  if (newId && newId !== oldId) {
    loadVideo()
    loadDanmaku()
    loadComments()
    loadOtherVideos()
    loadVideoStatus()
  }
})

const goToCreatorProfile = () => {
  if (!video.value?.userId) return
  router.push(`/user/${video.value.userId}`)
}

const loadDanmaku = async () => {
  try {
    const id = route.params.id
    const danmakuList = await danmakuApi.getDanmakuByVideoId(id)
    if (Array.isArray(danmakuList)) {
      allDanmakuList.value = danmakuList
    } else if (danmakuList && Array.isArray(danmakuList.records)) {
      allDanmakuList.value = danmakuList.records
    } else {
      allDanmakuList.value = []
    }
  } catch {
    allDanmakuList.value = []
  }
}

const loadComments = async () => {
  loadingComments.value = true
  try {
    const id = route.params.id
    const data = await commentApi.getCommentsByVideoId(id, {
      page: 1,
      size: 100
    })
    comments.value = data || []
  } catch {
    comments.value = []
  } finally {
    loadingComments.value = false
  }
}

const connectWebSocket = () => {
  if (userStore.token) {
    const videoId = route.params.id
    danmakuWs.connect(videoId, userStore.token)

    danmakuWs.on('history', (danmakuList) => {
      if (danmakuList && danmakuList.length > 0) {
        allDanmakuList.value = danmakuList
      }
    })

    danmakuWs.on('receive', (danmaku) => {
      if (danmaku) {
        const exists = allDanmakuList.value.some(d => d.id === danmaku.id)
        if (!exists) {
          allDanmakuList.value.push(danmaku)
          if (video.value) {
            video.value.danmakuCount = (video.value.danmakuCount || 0) + 1
          }
        }
        if (videoPlayerRef.value && typeof videoPlayerRef.value.addLiveDanmaku === 'function') {
          videoPlayerRef.value.addLiveDanmaku(danmaku)
        }
      }
    })

    danmakuWs.on('ack', () => {})

    danmakuWs.on('error', () => {})
  }
}

const handleTimeUpdate = (time) => {
  currentTime.value = time
}

const handleVideoLoaded = () => {
}

const handleLike = async () => {
  if (!requireAuth()) return

  try {
    if (isLiked.value) {
      await videoApi.unlikeVideo(video.value.id)
      video.value.likeCount = Math.max(0, (video.value.likeCount || 0) - 1)
      isLiked.value = false
      ElMessage.success('已取消点赞')
    } else {
      await videoApi.likeVideo(video.value.id)
      video.value.likeCount = (video.value.likeCount || 0) + 1
      isLiked.value = true
      ElMessage.success('已点赞')
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('操作失败')
  }
}

const handleFavorite = async () => {
  if (!requireAuth()) return

  try {
    if (isFavorited.value) {
      await videoApi.unfavoriteVideo(video.value.id)
      video.value.favoriteCount = Math.max(0, (video.value.favoriteCount || 0) - 1)
      isFavorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await videoApi.favoriteVideo(video.value.id)
      video.value.favoriteCount = (video.value.favoriteCount || 0) + 1
      isFavorited.value = true
      ElMessage.success('已收藏')
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('操作失败')
  }
}

const handleShare = () => {
  ElMessage.success('分享链接已复制到剪贴板')
}

const handleFullscreen = () => {
  if (videoPlayerRef.value) {
    videoPlayerRef.value.requestFullscreen()
  }
}

const handleFollow = async () => {
  if (!requireAuth()) return
  try {
    if (isFollowing.value) {
      await followApi.unfollowUser(video.value.userId)
      isFollowing.value = false
      ElMessage.success('已取消关注')
    } else {
      await followApi.followUser(video.value.userId)
      isFollowing.value = true
      ElMessage.success('关注成功')
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('操作失败')
  }
}

const handleSendDanmaku = async () => {
  const text = danmakuText.value.trim()
  
  if (!text) {
    ElMessage.warning('请输入弹幕内容')
    return
  }
  
  if (!requireAuth()) return
  
  if (text.length > 100) {
    ElMessage.warning('弹幕内容不能超过100个字符')
    return
  }
  
  const now = Date.now()
  if (now - lastSendTime.value < 1000) {
    ElMessage.warning('发送太频繁，请稍后再试')
    return
  }
  
  if (danmakuSending.value) return
  
  danmakuSending.value = true
  lastSendTime.value = now

  try {
    const danmakuData = {
      videoId: video.value.id,
      content: text,
      timePoint: currentTime.value.toString(),
      color: danmakuColor.value,
      position: danmakuPosition.value,
      speed: danmakuSpeed.value,
      fontSize: danmakuFontSize.value
    }

    const result = await danmakuApi.sendDanmaku(danmakuData)

    if (result) {
      const liveDanmaku = {
        ...result,
        timePoint: parseFloat(danmakuData.timePoint)
      }
      const exists = allDanmakuList.value.some(d => d.id === liveDanmaku.id)
      if (!exists) {
        allDanmakuList.value.push(liveDanmaku)
        if (video.value) {
          video.value.danmakuCount = (video.value.danmakuCount || 0) + 1
        }
      }
      if (videoPlayerRef.value && typeof videoPlayerRef.value.addLiveDanmaku === 'function') {
        videoPlayerRef.value.addLiveDanmaku(liveDanmaku)
      }
    }

    danmakuText.value = ''
    ElMessage.success('弹幕发送成功')
  } catch (e) {
    ElMessage.error('弹幕发送失败')
  } finally {
    danmakuSending.value = false
  }
}

const handleSendComment = async () => {
  const text = commentText.value.trim()
  
  if (!text) {
    ElMessage.warning('请输入评论内容')
    return
  }
  
  if (!requireAuth()) return
  
  if (text.length > 500) {
    ElMessage.warning('评论内容不能超过500个字符')
    return
  }
  
  const now = Date.now()
  if (now - lastCommentTime.value < 3000) {
    ElMessage.warning('发送太频繁，请稍后再试')
    return
  }
  
  if (commentSending.value) return
  commentSending.value = true
  lastCommentTime.value = now

  try {
    await commentApi.addComment({
      videoId: video.value.id,
      content: text
    })
    commentText.value = ''
    ElMessage.success('评论发表成功')
    await loadComments()
  } catch (e) {
    console.error(e)
    ElMessage.error('评论发表失败')
  } finally {
    commentSending.value = false
  }
}

const handleLikeComment = async (comment) => {
  if (!requireAuth()) return

  try {
    if (comment.isLiked) {
      await commentApi.unlikeComment(comment.id)
      comment.likeCount = Math.max(0, comment.likeCount - 1)
      comment.isLiked = false
    } else {
      await commentApi.likeComment(comment.id)
      comment.likeCount += 1
      comment.isLiked = true
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('操作失败')
  }
}

const handleReplyComment = (comment) => {
  if (!requireAuth()) return
  replyingTo.value = comment.id
  replyText.value = ''
}

const handleSendReply = async (comment) => {
  const text = replyText.value.trim()
  
  if (!text) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  if (!requireAuth()) return
  
  if (text.length > 200) {
    ElMessage.warning('回复内容不能超过200个字符')
    return
  }
  
  const now = Date.now()
  if (now - replyLastTime.value < 2000) {
    ElMessage.warning('发送太频繁，请稍后再试')
    return
  }
  
  if (replySending.value) return
  replySending.value = true
  replyLastTime.value = now

  try {
    await commentApi.replyComment(comment.id, {
      content: text
    })
    replyText.value = ''
    replyingTo.value = null
    ElMessage.success('回复成功')
    await loadComments()
  } catch (e) {
    console.error(e)
    ElMessage.error('回复失败')
  } finally {
    replySending.value = false
  }
}

const handleReplyToReply = (comment, reply) => {
  if (!requireAuth()) return
  replyingTo.value = comment.id
  replyText.value = `@${reply.username} `
}

const handleLikeReply = async (reply) => {
  if (!requireAuth()) return

  try {
    if (reply.isLiked) {
      await commentApi.unlikeComment(reply.id)
      reply.likeCount = Math.max(0, reply.likeCount - 1)
      reply.isLiked = false
    } else {
      await commentApi.likeComment(reply.id)
      reply.likeCount += 1
      reply.isLiked = true
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('操作失败')
  }
}

const handleDeleteComment = async (comment) => {
  ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await commentApi.deleteComment(comment.id)
      ElMessage.success('删除成功')
      await loadComments()
    } catch (e) {
      console.error(e)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleReportComment = (comment) => {
  if (!requireAuth()) return
  reportTargetId.value = comment.id
  reportTargetType.value = 2
  showCommentReportDialog.value = true
}

const handleReportReply = (reply) => {
  if (!requireAuth()) return
  reportTargetId.value = reply.id
  reportTargetType.value = 2
  showCommentReportDialog.value = true
}

const handleReportVideo = () => {
  if (!requireAuth()) return
  if (!video.value?.id) {
    ElMessage.warning('视频信息未加载')
    return
  }
  videoReportTargetId.value = video.value.id
  showReportDialog.value = true
}

const handleReportSubmitted = () => {
  showReportDialog.value = false
  showCommentReportDialog.value = false
}

onMounted(async () => {
  await loadVideo()
  if (video.value) {
    await Promise.all([
      loadDanmaku(),
      loadComments(),
      loadOtherVideos()
    ])
    connectWebSocket()
  }
})

onUnmounted(() => {
  danmakuWs.close()
})
</script>

<style scoped>
.video-detail-container {
  min-height: 100vh;
  background: var(--dy-bg-primary);
}

.main-content {
  margin-left: 80px;
  padding: 0 24px 24px;
  max-width: calc(100vw - 80px);
}

.video-layout {
  max-width: 1400px;
  margin: 0 auto;
}

.video-content {
  display: flex;
  gap: 24px;
  margin-bottom: 24px;
}

.video-left {
  flex: 0 0 70%;
  min-width: 0;
}

.video-player-wrapper {
  background: var(--dy-bg-secondary);
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 16px;
  aspect-ratio: 16 / 9;
}

.video-actions {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  /* gap: 4px; */
  padding: 2px 6px;
  background: var(--dy-bg-secondary);
  border: none;
  border-radius: 1px;
  cursor: pointer;
  transition: all 0.2s ease;
  flex: 1;
}

.action-item:hover {
  background: var(--dy-bg-hover);
  transform: scale(1.02);
}

.action-item.active .action-icon {
  transform: scale(1.1);
}

.action-icon {
  font-size: 24px;
  transition: transform 0.2s ease;
}

.action-count {
  font-size: 12px;
  font-weight: 500;
  color: var(--dy-text-primary);
}

.action-label {
  font-size: 12px;
  color: var(--dy-text-secondary);
}

.video-info-card {
  background: var(--dy-bg-card);
  border-radius: 16px;
  padding: 2px;
}

.video-header {
  margin-bottom: 20px;
}

.video-title {
  font-size: 22px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin-bottom: 12px;
  line-height: 1.4;
}

.video-stats {
  display: flex;
  gap: 20px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--dy-text-secondary);
}

.stat-icon {
  font-size: 12px;
}

.video-creator {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: var(--dy-bg-secondary);
  border-radius: 12px;
  margin-bottom: 16px;
}

.creator-avatar {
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
  flex-shrink: 0;
}

.creator-avatar-img {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.creator-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.creator-name {
  font-size: 15px;
  font-weight: 500;
  color: var(--dy-text-primary);
}

.creator-tag {
  font-size: 12px;
  color: var(--dy-text-secondary);
  background: var(--dy-bg-hover);
  padding: 2px 8px;
  border-radius: 4px;
  width: fit-content;
}

.follow-btn {
  padding: 8px 20px;
  background: var(--dy-accent);
  border: none;
  border-radius: 20px;
  color: white;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.follow-btn:hover {
  background: #e6264d;
}

.following-btn {
  padding: 8px 20px;
  background: var(--dy-bg-hover);
  border: 1px solid var(--dy-border);
  border-radius: 20px;
  color: var(--dy-text-secondary);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.following-btn:hover {
  border-color: var(--dy-accent);
  color: var(--dy-accent);
}

.divider {
  border-color: var(--dy-border);
  margin: 16px 0;
}

.video-description {
  color: var(--dy-text-secondary);
  font-size: 14px;
  line-height: 1.6;
}

.danmaku-input-section {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid var(--dy-border);
}

.danmaku-input-wrapper {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.danmaku-style-controls {
  display: flex;
  gap: 12px;
  align-items: center;
}

.danmaku-input {
  flex: 1;
  padding: 12px 16px;
  background: var(--dy-bg-secondary);
  border: 1px solid var(--dy-border);
  border-radius: 24px;
  color: var(--dy-text-primary);
  font-size: 14px;
  outline: none;
  transition: all 0.2s ease;
}

.danmaku-input:focus {
  border-color: var(--dy-accent);
  background: var(--dy-bg-card);
}

.danmaku-input::placeholder {
  color: var(--dy-text-muted);
}

.send-btn {
  padding: 12px 24px;
  background: var(--dy-accent);
  border: none;
  border-radius: 24px;
  color: white;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.send-btn:hover:not(:disabled) {
  background: #e6264d;
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.comment-section {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid var(--dy-border);
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.comment-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin: 0;
}

.comment-input-area {
  display: flex;
  gap: 12px;
  margin-bottom: 32px;
}

.comment-avatar {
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
  flex-shrink: 0;
}

.comment-avatar-img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.comment-input-wrapper {
  flex: 1;
}

.comment-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.comment-item {
  display: flex;
  gap: 12px;
}

.comment-content {
  flex: 1;
  min-width: 0;
}

.comment-user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.comment-username {
  font-size: 14px;
  font-weight: 500;
  color: var(--dy-text-primary);
}

.comment-time {
  font-size: 12px;
  color: var(--dy-text-secondary);
}

.comment-text {
  font-size: 14px;
  color: var(--dy-text-primary);
  line-height: 1.6;
  margin: 0 0 12px;
  word-break: break-word;
}

.comment-footer {
  display: flex;
  gap: 16px;
  align-items: center;
}

.comment-action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  background: transparent;
  border: none;
  border-radius: 4px;
  font-size: 13px;
  color: var(--dy-text-secondary);
  cursor: pointer;
  transition: all 0.2s ease;
}

.comment-action-btn:hover {
  background: var(--dy-bg-hover);
  color: var(--dy-text-primary);
}

.comment-action-btn.active {
  color: var(--dy-accent);
}

.comment-action-btn.delete:hover {
  color: #ff4d4f;
}

.comment-action-btn.report:hover {
  color: #ff9800;
}

.comment-action-btn .action-icon {
  font-size: 14px;
}

.reply-input-area {
  margin-top: 12px;
  padding: 12px;
  background: var(--dy-bg-secondary);
  border-radius: 8px;
}

.reply-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 8px;
}

.reply-list {
  margin-top: 16px;
  padding-left: 12px;
  border-left: 2px solid var(--dy-border);
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.reply-item {
  display: flex;
  gap: 10px;
}

.reply-avatar {
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
  color: white;
  flex-shrink: 0;
}

.reply-avatar-img {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.reply-content {
  flex: 1;
  min-width: 0;
}

.reply-user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
  flex-wrap: wrap;
}

.reply-username {
  font-size: 13px;
  font-weight: 500;
  color: var(--dy-text-primary);
}

.reply-to {
  font-size: 12px;
  color: var(--dy-text-secondary);
}

.reply-time {
  font-size: 11px;
  color: var(--dy-text-secondary);
}

.reply-text {
  font-size: 13px;
  color: var(--dy-text-primary);
  line-height: 1.6;
  margin: 0 0 8px;
  word-break: break-word;
}

.reply-footer {
  display: flex;
  gap: 12px;
  align-items: center;
}

.empty-comments {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-text {
  font-size: 14px;
  color: var(--dy-text-secondary);
  margin: 0;
}

.video-right {
  flex: 0 0 30%;
  min-width: 0;
}

.creator-section {
  background: var(--dy-bg-card);
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 20px;
}

.creator-danmaku-section {
  background: var(--dy-bg-card);
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 20px;
}

.creator-danmaku-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 200px;
  overflow-y: auto;
}

.creator-danmaku-item {
  display: flex;
  gap: 8px;
  padding: 6px 10px;
  background: var(--dy-bg-secondary);
  border-radius: 8px;
  font-size: 12px;
  cursor: pointer;
  transition: background 0.2s;
}

.creator-danmaku-item:hover {
  background: var(--dy-bg-hover);
}

.creator-danmaku-item .danmaku-time {
  flex-shrink: 0;
  color: var(--dy-text-secondary);
  font-family: monospace;
  min-width: 36px;
}

.creator-danmaku-item .danmaku-text {
  flex: 1;
  line-height: 1.4;
  word-break: break-word;
}

.creator-danmaku-item .danmaku-user {
  flex-shrink: 0;
  color: var(--dy-text-muted);
  font-size: 11px;
}

.empty-creator-danmaku {
  text-align: center;
  padding: 16px;
  color: var(--dy-text-secondary);
  font-size: 13px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin: 0 0 16px;
}

.creator-card {
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 16px;
}

.creator-left {
  flex-shrink: 0;
}

.creator-avatar-large {
  width: 72px;
  height: 72px;
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  font-weight: bold;
  color: white;
}

.creator-details {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 6px;
}

.creator-name-large {
  font-size: 16px;
  font-weight: 600;
  color: var(--dy-text-primary);
  transition: color 0.2s ease;
}

.creator-name-large:hover {
  color: var(--dy-accent);
}

.creator-left:hover .creator-avatar-large {
  transform: scale(1.05);
}

.creator-bio {
  font-size: 13px;
  color: var(--dy-text-secondary);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.creator-tag {
  font-size: 12px;
  color: var(--dy-text-secondary);
  background: var(--dy-bg-hover);
  padding: 2px 8px;
  border-radius: 4px;
}

.follow-btn-large {
  width: 100%;
  padding: 10px 20px;
  background: var(--dy-accent);
  border: none;
  border-radius: 20px;
  color: white;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.follow-btn-large:hover {
  background: #e6264d;
}

.following-btn-large {
  padding: 10px 20px;
  background: var(--dy-bg-hover);
  border: 1px solid var(--dy-border);
  border-radius: 20px;
  color: var(--dy-text-secondary);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.following-btn-large:hover {
  border-color: var(--dy-accent);
  color: var(--dy-accent);
}

.creator-actions {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

.message-btn-large {
  padding: 10px 20px;
  background: var(--dy-accent);
  border-radius: 20px;
  color: white;
  font-size: 14px;
  text-decoration: none;
  transition: all 0.2s ease;
}

.message-btn-large:hover {
  background: #e6264d;
}

.other-videos-section {
  background: var(--dy-bg-card);
  border-radius: 16px;
  padding: 20px;
}

.other-videos-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.other-video-item {
  display: flex;
  gap: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  padding: 8px;
  border-radius: 8px;
}

.other-video-item:hover {
  background: var(--dy-bg-hover);
}

.other-video-cover {
  position: relative;
  width: 120px;
  height: 68px;
  background: var(--dy-bg-secondary);
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.other-video-cover img {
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
  background: var(--dy-bg-hover);
}

.play-icon {
  font-size: 20px;
  color: var(--dy-text-muted);
  opacity: 0.5;
}

.other-video-duration {
  position: absolute;
  bottom: 4px;
  right: 4px;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 11px;
}

.other-video-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.other-video-title {
  font-size: 13px;
  font-weight: 500;
  color: var(--dy-text-primary);
  margin: 0 0 4px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}

.other-video-stats {
  font-size: 12px;
  color: var(--dy-text-secondary);
}

.empty-other-videos {
  text-align: center;
  padding: 20px;
  color: var(--dy-text-secondary);
  font-size: 14px;
}

@media (max-width: 1024px) {
  .video-right {
    display: none;
  }

  .video-content {
    flex-direction: column;
  }
}

@media (max-width: 768px) {
  .main-content {
    margin-left: 0;
    max-width: 100vw;
  }

  .video-content {
    flex-direction: column;
  }

  .video-actions {
    flex-direction: row;
    justify-content: center;
  }

  .action-item {
    flex: 1;
    max-width: 80px;
  }

  .comment-input-area {
    flex-direction: column;
  }

  .comment-avatar {
    display: none;
  }
}
</style>
