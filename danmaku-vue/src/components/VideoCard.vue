<template>
  <div class="video-card" @click="handleClick">
    <div class="video-cover">
      <img v-if="video.coverUrl" :src="video.coverUrl" :alt="video.title" />
      <div v-else class="cover-placeholder">
        <span class="play-icon">▶</span>
      </div>
      <div class="video-duration" v-if="video.duration">
        {{ video.duration }}
      </div>
    </div>

    <div class="video-info">
      <h3 class="video-title">{{ video.title }}</h3>
      <div class="uploader-info" @click.stop="goToUserProfile">
        <img v-if="video.avatar" :src="video.avatar" :alt="video.username" class="uploader-avatar-img" />
        <div v-else class="uploader-avatar">
          {{ video.username?.charAt(0) || 'U' }}
        </div>
        <span class="uploader-name">{{ video.username || '未知UP主' }}</span>
      </div>
      <div class="video-stats">
        <span class="stat-item">
          <span class="stat-icon">▶</span>
          {{ formatCount(video.viewCount || 0) }}播放
        </span>
        <span class="stat-item">
          <span class="stat-icon">💬</span>
          {{ formatCount(video.commentCount || video.danmakuCount || 0) }}评论
        </span>
        <span class="stat-item">
          <span class="stat-icon">📅</span>
          {{ formatTime(video.createTime) }}
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const props = defineProps({
  video: {
    type: Object,
    required: true
  }
})

const router = useRouter()

const formatCount = (count) => {
  if (count >= 10000) {
    return (count / 10000).toFixed(1) + 'w'
  }
  if (count >= 1000) {
    return (count / 1000).toFixed(1) + 'k'
  }
  return count.toString()
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const time = new Date(timeStr)
  const year = time.getFullYear()
  const month = String(time.getMonth() + 1).padStart(2, '0')
  const day = String(time.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const handleClick = () => {
  router.push(`/video/${props.video.id}`)
}

const goToUserProfile = () => {
  if (!props.video?.userId) return
  router.push(`/user/${props.video.userId}`)
}
</script>

<style scoped>
.video-card {
  display: flex;
  gap: 16px;
  padding: 16px;
  background: var(--dy-bg-card);
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.video-card:hover {
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.4);
}

.video-card:hover .video-cover img {
  transform: scale(1.05);
}

.video-cover {
  position: relative;
  width: 200px;
  height: 120px;
  flex-shrink: 0;
  background: var(--dy-bg-secondary);
  border-radius: 8px;
  overflow: hidden;
}

.video-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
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
  font-size: 36px;
  color: var(--dy-text-muted);
  opacity: 0.5;
}

.video-duration {
  position: absolute;
  bottom: 6px;
  right: 6px;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 11px;
  z-index: 2;
}

.video-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-width: 0;
}

.video-title {
  font-size: 15px;
  font-weight: 500;
  color: var(--dy-text-primary);
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}

.uploader-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: opacity 0.2s ease;
}

.uploader-info:hover {
  opacity: 0.8;
}

.uploader-info:hover .uploader-name {
  color: var(--dy-accent);
}

.uploader-avatar {
  width: 28px;
  height: 28px;
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
  color: white;
  flex-shrink: 0;
}

.uploader-avatar-img {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.uploader-name {
  font-size: 13px;
  color: var(--dy-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.video-stats {
  display: flex;
  gap: 16px;
  align-items: center;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--dy-text-secondary);
}

.stat-icon {
  font-size: 10px;
}

@media (max-width: 768px) {
  .video-card {
    gap: 12px;
    padding: 12px;
  }

  .video-cover {
    width: 160px;
    height: 96px;
  }

  .video-title {
    font-size: 14px;
  }
}
</style>
