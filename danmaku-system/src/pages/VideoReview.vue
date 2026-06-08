<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <div class="flex items-center gap-4">
        <el-button text @click="$router.push('/videos')">
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        <div>
          <h1 class="text-2xl font-bold text-slate-100">视频审核</h1>
          <p v-if="video" class="text-sm text-slate-400 mt-1">视频ID: {{ video.id }}</p>
        </div>
      </div>
    </div>

    <div v-if="loading" class="flex items-center justify-center min-h-[400px] text-slate-400">
      <div class="text-center">
        <el-icon class="animate-spin" :size="48"><Loading /></el-icon>
        <p class="mt-4">加载中...</p>
      </div>
    </div>

    <div v-else-if="!video" class="text-center py-12 text-slate-400">
      <p>视频不存在</p>
      <el-button class="mt-4" @click="$router.push('/videos')">返回视频管理</el-button>
    </div>

    <template v-else>
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div class="lg:col-span-2">
          <div ref="videoContainerRef" class="relative bg-black rounded-xl overflow-hidden group">
            <video
              ref="videoRef"
              :src="video.videoUrl || ''"
              :poster="video.coverUrl || ''"
              class="w-full aspect-video"
              @click="togglePlay"
              @timeupdate="currentTime = $event.target.currentTime"
              @durationchange="duration = $event.target.duration"
              @play="isPlaying = true"
              @pause="isPlaying = false"
            />

            <div class="absolute bottom-0 left-0 right-0 bg-gradient-to-t from-black/80 to-transparent p-4 opacity-0 group-hover:opacity-100 transition-opacity">
              <input
                type="range"
                :min="0"
                :max="duration || 0"
                step="0.1"
                :value="currentTime"
                @input="handleSeek"
                class="w-full h-2 bg-slate-600 rounded-lg appearance-none cursor-pointer accent-primary mb-4"
              />

              <div class="flex items-center justify-between">
                <div class="flex items-center gap-2">
                  <button @click="handleSkip(-10)" class="p-2 text-white hover:text-primary transition-colors">
                    <el-icon :size="16"><DArrowLeft /></el-icon>
                  </button>
                  <button @click="togglePlay" class="p-2 text-white hover:text-primary transition-colors">
                    <el-icon :size="20"><VideoPause v-if="isPlaying" /><VideoPlay v-else /></el-icon>
                  </button>
                  <button @click="handleSkip(10)" class="p-2 text-white hover:text-primary transition-colors">
                    <el-icon :size="16"><DArrowRight /></el-icon>
                  </button>
                  <button @click="toggleMute" class="p-2 text-white hover:text-primary transition-colors">
                    <el-icon :size="16"><Mute v-if="isMuted" /><Microphone v-else /></el-icon>
                  </button>
                  <input
                    type="range"
                    min="0"
                    max="1"
                    step="0.1"
                    :value="isMuted ? 0 : volume"
                    @input="handleVolumeChange"
                    class="w-20 h-1 bg-slate-600 rounded-lg appearance-none cursor-pointer accent-primary"
                  />
                  <span class="text-white text-sm ml-2">{{ formatTime(currentTime) }} / {{ formatTime(duration) }}</span>
                </div>

                <div class="flex items-center gap-2">
                  <div class="relative">
                    <button @click="showSpeedMenu = !showSpeedMenu" class="px-2 py-1 text-white text-sm hover:text-primary transition-colors">
                      {{ playbackRate }}x
                    </button>
                    <div v-if="showSpeedMenu" class="absolute bottom-full right-0 mb-2 bg-slate-800 rounded-lg shadow-xl overflow-hidden">
                      <button
                        v-for="rate in playbackRates"
                        :key="rate"
                        @click="handlePlaybackRate(rate)"
                        class="block w-full px-4 py-2 text-sm text-left hover:bg-slate-700"
                        :class="playbackRate === rate ? 'text-primary' : 'text-white'"
                      >
                        {{ rate }}x
                      </button>
                    </div>
                  </div>
                  <button @click="toggleFullscreen" class="p-2 text-white hover:text-primary transition-colors">
                    <el-icon :size="16"><FullScreen /></el-icon>
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="space-y-4">
          <div class="bg-surface rounded-xl border border-surface-light p-6">
            <h2 class="text-lg font-semibold text-slate-200 mb-4">视频信息</h2>
            <div class="space-y-4">
              <div>
                <label class="block text-sm text-slate-400 mb-1">视频标题</label>
                <p class="text-slate-200">{{ video.title }}</p>
              </div>
              <div v-if="video.description">
                <label class="block text-sm text-slate-400 mb-1">视频描述</label>
                <p class="text-slate-200 text-sm">{{ video.description }}</p>
              </div>
              <div v-if="video.username">
                <label class="block text-sm text-slate-400 mb-1">上传者</label>
                <p class="text-slate-200">{{ video.username }}</p>
              </div>
              <div>
                <label class="block text-sm text-slate-400 mb-1">上传时间</label>
                <p class="text-slate-200 text-sm">{{ video.createTime }}</p>
              </div>
              <div v-if="video.tags">
                <label class="block text-sm text-slate-400 mb-1">标签</label>
                <div class="flex flex-wrap gap-2">
                  <span
                    v-for="(tag, index) in video.tags.split(',')"
                    :key="index"
                    class="px-2 py-1 bg-surface-light text-slate-300 text-xs rounded-full"
                  >
                    {{ tag.trim() }}
                  </span>
                </div>
              </div>
            </div>
          </div>

          <div class="bg-surface rounded-xl border border-surface-light p-6">
            <h2 class="text-lg font-semibold text-slate-200 mb-4">审核操作</h2>
            <div class="space-y-3">
              <el-button type="primary" class="w-full" @click="handleApprove">
                <el-icon><CircleCheck /></el-icon>
                通过审核
              </el-button>
              <el-button type="danger" class="w-full" @click="showRejectModal = true">
                <el-icon><CircleClose /></el-icon>
                拒绝
              </el-button>
              <el-button class="w-full" @click="$router.push('/videos')">返回</el-button>
            </div>
          </div>
        </div>
      </div>
    </template>

    <Modal v-model="showRejectModal" title="拒绝原因">
      <div class="space-y-4">
        <p class="text-slate-300">请填写拒绝该视频的原因：</p>
        <textarea
          v-model="rejectReason"
          placeholder="请输入拒绝原因..."
          rows="4"
          class="w-full px-4 py-2 bg-background border border-surface-light rounded-lg text-sm text-slate-200 placeholder:text-slate-500 focus:outline-none focus:border-primary/50 focus:ring-1 focus:ring-primary/30 transition-all resize-none"
        />
        <div class="flex gap-3">
          <el-button class="flex-1" @click="showRejectModal = false; rejectReason = ''">取消</el-button>
          <el-button type="danger" class="flex-1" @click="handleReject">确认拒绝</el-button>
        </div>
      </div>
    </Modal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Loading, CircleCheck, CircleClose, FullScreen, DArrowLeft, DArrowRight, VideoPlay, VideoPause, Mute, Microphone } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/services/request'
import Modal from '@/components/common/Modal.vue'

const route = useRoute()
const router = useRouter()
const videoId = Number(route.params.videoId)

const videoRef = ref(null)
const videoContainerRef = ref(null)
const video = ref(null)
const loading = ref(true)
const isPlaying = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const playbackRate = ref(1)
const isMuted = ref(false)
const volume = ref(1)
const showRejectModal = ref(false)
const rejectReason = ref('')
const showSpeedMenu = ref(false)

const playbackRates = [0.5, 0.75, 1, 1.25, 1.5, 2]

const togglePlay = () => {
  const v = videoRef.value
  if (!v) return
  if (isPlaying.value) v.pause()
  else v.play()
}

const handleSeek = (e) => {
  const v = videoRef.value
  if (!v) return
  v.currentTime = Number(e.target.value)
  currentTime.value = Number(e.target.value)
}

const handleSkip = (seconds) => {
  const v = videoRef.value
  if (!v) return
  v.currentTime = Math.max(0, Math.min(v.duration, v.currentTime + seconds))
}

const handleVolumeChange = (e) => {
  const v = videoRef.value
  if (!v) return
  const vol = Number(e.target.value)
  v.volume = vol
  volume.value = vol
  isMuted.value = vol === 0
}

const toggleMute = () => {
  const v = videoRef.value
  if (!v) return
  v.muted = !isMuted.value
  isMuted.value = !isMuted.value
}

const handlePlaybackRate = (rate) => {
  const v = videoRef.value
  if (!v) return
  v.playbackRate = rate
  playbackRate.value = rate
  showSpeedMenu.value = false
}

const toggleFullscreen = () => {
  const container = videoContainerRef.value
  if (!container) return
  if (!document.fullscreenElement) container.requestFullscreen()
  else document.exitFullscreen()
}

const formatTime = (time) => {
  if (isNaN(time)) return '0:00'
  const minutes = Math.floor(time / 60)
  const seconds = Math.floor(time % 60)
  return `${minutes}:${seconds.toString().padStart(2, '0')}`
}

const handleApprove = async () => {
  try {
    await adminApi.updateVideoStatus(videoId, 1)
    ElMessage.success('审核通过')
    router.push('/videos')
  } catch (e) {
    console.error('Failed to approve:', e)
  }
}

const handleReject = async () => {
  if (!rejectReason.value.trim()) {
    ElMessage.error('请填写拒绝原因')
    return
  }
  try {
    await adminApi.updateVideoStatus(videoId, 2)
    ElMessage.success('已拒绝')
    showRejectModal.value = false
    rejectReason.value = ''
    router.push('/videos')
  } catch (e) {
    console.error('Failed to reject:', e)
  }
}

onMounted(async () => {
  try {
    loading.value = true
    const data = await adminApi.getVideoById(videoId)
    video.value = data
  } catch (e) {
    console.error('Failed to load video:', e)
  } finally {
    loading.value = false
  }
})
</script>
