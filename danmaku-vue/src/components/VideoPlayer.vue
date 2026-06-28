<template>
  <div class="video-player-wrapper" ref="wrapperRef">
    <video
      ref="videoRef"
      class="video-element"
      :src="videoUrl"
      @timeupdate="handleTimeUpdate"
      @loadedmetadata="handleLoadedMetadata"
      @play="isPlaying = true"
      @pause="isPlaying = false"
      @click="togglePlay"
    />

    <div class="danmaku-layer" ref="danmakuLayerRef">
      <div
        v-for="danmaku in visibleDanmaku"
        :key="danmaku.id"
        class="danmaku-item"
        :class="[getDanmakuClass(danmaku), { 'danmaku-hovered': hoveredDanmakuId === danmaku.id }]"
        :style="getDanmakuStyle(danmaku)"
        @mouseenter="handleDanmakuHover(danmaku)"
        @mouseleave="handleDanmakuLeave"
      >
        {{ danmaku.content }}
        <button
          v-show="hoveredDanmakuId === danmaku.id"
          class="danmaku-report-btn"
          @click.stop="handleReportDanmaku(danmaku)"
        >举报</button>
      </div>
    </div>

    <div class="danmaku-input-area" v-if="showDanmakuInput">
      <div class="danmaku-controls">
        <el-color-picker v-model="danmakuColor" size="small" />
        <el-select v-model="danmakuPosition" size="small" style="width: 100px">
          <el-option :value="1" label="滚动" />
          <el-option :value="2" label="顶部" />
          <el-option :value="3" label="底部" />
        </el-select>
        <el-select v-model="sendDanmakuSpeed" size="small" style="width: 100px">
          <el-option :value="50" label="慢速" />
          <el-option :value="100" label="正常" />
          <el-option :value="150" label="快速" />
        </el-select>
        <el-select v-model="danmakuFontSize" size="small" style="width: 100px">
          <el-option :value="16" label="小" />
          <el-option :value="20" label="中" />
          <el-option :value="24" label="大" />
        </el-select>
        <el-button size="small" @click="showDanmakuInput = false">取消</el-button>
        <el-button type="primary" size="small" @click="sendDanmaku" :disabled="danmakuSending || !danmakuText.trim()" :loading="danmakuSending">
          {{ danmakuSending ? '发送中...' : '发送' }}
        </el-button>
      </div>
      <input
        ref="danmakuInputRef"
        v-model="danmakuText"
        class="danmaku-input"
        placeholder="发个弹幕吧..."
        maxlength="200"
        @keyup.enter="sendDanmaku"
      />
    </div>

    <div class="video-controls" v-show="!isFullscreen || true">
      <div class="progress-bar-wrapper" @click="seekProgressBar">
        <div class="progress-bar-bg">
          <div class="progress-bar-buffer" :style="{ width: getBufferedPercent() * 100 + '%' }"></div>
          <div class="progress-bar-fill" :style="{ width: (currentTime / duration) * 100 + '%' }"></div>
          <div class="progress-bar-thumb" :style="{ left: (currentTime / duration) * 100 + '%' }"></div>
        </div>
      </div>

      <div class="controls-main">
        <div class="control-left">
          <el-button :icon="isPlaying ? VideoPause : VideoPlay" circle @click="togglePlay" class="control-btn" />
          <span class="time-display">{{ formatTime(currentTime) }} / {{ formatTime(duration) }}</span>
          
          <div class="playback-rate-control">
            <el-dropdown trigger="click" placement="top" :teleported="false" @command="handlePlaybackRateChange">
              <el-button size="small" class="rate-btn">
                {{ playbackRate }}x
                <el-icon class="el-icon--right"><Setting /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item :command="0.5">0.5x</el-dropdown-item>
                  <el-dropdown-item :command="0.75">0.75x</el-dropdown-item>
                  <el-dropdown-item :command="1">1.0x</el-dropdown-item>
                  <el-dropdown-item :command="1.25">1.25x</el-dropdown-item>
                  <el-dropdown-item :command="1.5">1.5x</el-dropdown-item>
                  <el-dropdown-item :command="2">2.0x</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>

        <div class="control-center">
          <input
            v-if="showDanmakuInputInline"
            v-model="danmakuText"
            class="danmaku-inline-input"
            placeholder="发个弹幕吧..."
            maxlength="200"
            @keyup.enter="sendDanmaku"
            @blur="handleInputBlur"
          />
          <el-button v-else :icon="ChatDotRound" size="small" class="danmaku-toggle-btn" @click="showDanmakuInputInline = true">
            弹幕
          </el-button>
        </div>

        <div class="control-right">
          <el-popover
            v-model:visible="showDanmakuSettings"
            trigger="click"
            placement="top"
            width="440"
            :teleported="false"
          >
            <template #reference>
              <el-button :icon="Setting" circle class="control-btn" title="弹幕设置" />
            </template>
            <div class="danmaku-settings-panel">
              <div class="settings-two-columns">
                <div class="settings-column">
                  <div class="setting-item">
                    <span class="setting-label">弹幕开关</span>
                    <el-switch v-model="isDanmakuVisible" size="small" />
                  </div>
                  <div class="setting-item">
                    <span class="setting-label">弹幕颜色</span>
                    <div class="color-picker-row">
                      <div 
                        class="color-option" 
                        :class="{ active: danmakuColor === '#FFFFFF' }"
                        style="background: #FFFFFF; border: 1px solid #ddd;"
                        @click="danmakuColor = '#FFFFFF'"
                      ></div>
                      <div 
                        class="color-option" 
                        :class="{ active: danmakuColor === '#FF0000' }"
                        style="background: #FF0000;"
                        @click="danmakuColor = '#FF0000'"
                      ></div>
                      <div 
                        class="color-option" 
                        :class="{ active: danmakuColor === '#FF8C00' }"
                        style="background: #FF8C00;"
                        @click="danmakuColor = '#FF8C00'"
                      ></div>
                      <div 
                        class="color-option" 
                        :class="{ active: danmakuColor === '#FFD700' }"
                        style="background: #FFD700;"
                        @click="danmakuColor = '#FFD700'"
                      ></div>
                      <div 
                        class="color-option" 
                        :class="{ active: danmakuColor === '#00FF00' }"
                        style="background: #00FF00;"
                        @click="danmakuColor = '#00FF00'"
                      ></div>
                      <div 
                        class="color-option" 
                        :class="{ active: danmakuColor === '#00BFFF' }"
                        style="background: #00BFFF;"
                        @click="danmakuColor = '#00BFFF'"
                      ></div>
                      <div 
                        class="color-option" 
                        :class="{ active: danmakuColor === '#9370DB' }"
                        style="background: #9370DB;"
                        @click="danmakuColor = '#9370DB'"
                      ></div>
                    </div>
                  </div>
                  <div class="setting-item">
                    <span class="setting-label">显示区域</span>
                    <div class="position-buttons">
                      <el-button 
                        size="small" 
                        :type="danmakuPositionType === 'top' ? 'primary' : ''"
                        @click="danmakuPositionType = 'top'"
                      >顶部</el-button>
                      <el-button 
                        size="small" 
                        :type="danmakuPositionType === 'scroll' ? 'primary' : ''"
                        @click="danmakuPositionType = 'scroll'"
                      >滚动</el-button>
                      <el-button 
                        size="small" 
                        :type="danmakuPositionType === 'bottom' ? 'primary' : ''"
                        @click="danmakuPositionType = 'bottom'"
                      >底部</el-button>
                    </div>
                  </div>
                  <div class="setting-item">
                    <span class="setting-label">字体大小</span>
                    <div class="font-size-buttons">
                      <el-button 
                        size="small" 
                        :type="danmakuFontSize === 14 ? 'primary' : ''"
                        @click="danmakuFontSize = 14"
                      >极小</el-button>
                      <el-button 
                        size="small" 
                        :type="danmakuFontSize === 18 ? 'primary' : ''"
                        @click="danmakuFontSize = 18"
                      >小</el-button>
                      <el-button 
                        size="small" 
                        :type="danmakuFontSize === 24 ? 'primary' : ''"
                        @click="danmakuFontSize = 24"
                      >中</el-button>
                      <el-button 
                        size="small" 
                        :type="danmakuFontSize === 30 ? 'primary' : ''"
                        @click="danmakuFontSize = 30"
                      >大</el-button>
                      <el-button 
                        size="small" 
                        :type="danmakuFontSize === 36 ? 'primary' : ''"
                        @click="danmakuFontSize = 36"
                      >极大</el-button>
                    </div>
                  </div>
                </div>
                <div class="settings-column">
                  <div class="setting-item">
                    <span class="setting-label">弹幕速度</span>
                    <div class="slider-control">
                      <el-slider v-model="screenDanmakuSpeed" :min="50" :max="200" :step="10" :show-tooltip="true" size="small" @input="handleSpeedChange" />
                      <span class="setting-value">{{ screenDanmakuSpeed }}%</span>
                    </div>
                  </div>
                  <div class="setting-item">
                    <span class="setting-label">弹幕透明度</span>
                    <div class="slider-control">
                      <el-slider v-model="danmakuOpacity" :min="30" :max="100" :step="5" :show-tooltip="true" size="small" />
                      <span class="setting-value">{{ danmakuOpacity }}%</span>
                    </div>
                  </div>
                  <div class="setting-item">
                    <span class="setting-label">区域大小</span>
                    <div class="slider-control">
                      <el-slider v-model="danmakuArea" :min="50" :max="100" :step="5" :show-tooltip="true" size="small" />
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </el-popover>

          <el-button
            :icon="isDanmakuVisible ? View : Hide"
            circle
            class="control-btn"
            @click="toggleDanmakuVisibility"
            :title="isDanmakuVisible ? '隐藏弹幕' : '显示弹幕'"
          />

          <el-button
            circle
            class="control-btn"
            @click="toggleFullscreen"
            :title="isFullscreen ? '退出全屏' : '全屏'"
          >
            <i class="el-icon">
              <svg v-if="!isFullscreen" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor">
                <path d="M7 14H5v5h5v-2H7v-3zm-2-4h2V7h3V5H5v5zm12 7h-3v2h5v-5h-2v3zM14 5v2h3v3h2V5h-5z"/>
              </svg>
              <svg v-else xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor">
                <path d="M5 16h3v3h2v-5H5v2zm3-8H5v2h5V5H8v3zm6 11h2v-3h3v-2h-5v5zm2-11V5h-2v5h5V8h-3z"/>
              </svg>
            </i>
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { useRequireAuth } from '@/composables/useRequireAuth'
import danmakuWs from '@/services/danmakuWs'
import { VideoPlay, VideoPause, View, Hide, Setting, ChatDotRound } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const { requireAuth } = useRequireAuth()

const props = defineProps({
  videoUrl: {
    type: String,
    required: true
  },
  danmakuList: {
    type: Array,
    default: () => []
  },
  videoId: {
    type: [Number, String],
    default: 0
  }
})

const emit = defineEmits(['timeupdate', 'loaded', 'reportDanmaku'])

const wrapperRef = ref(null)
const videoRef = ref(null)
const danmakuLayerRef = ref(null)
const danmakuInputRef = ref(null)

const isPlaying = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const isDanmakuVisible = ref(true)
const showDanmakuInput = ref(false)
const danmakuText = ref('')
const danmakuColor = ref('#FFFFFF')
const danmakuPosition = ref(1)
const danmakuPositionType = ref('scroll')
const sendDanmakuSpeed = ref(100)
const danmakuFontSize = ref(24)
const screenDanmakuSpeed = ref(100)
const danmakuSending = ref(false)
const lastSendTime = ref(0)
const playbackRate = ref(1)
const isFullscreen = ref(false)
const showDanmakuSettings = ref(false)
const isDraggingProgress = ref(false)
const showDanmakuInputInline = ref(true)
const danmakuOpacity = ref(100)
const danmakuArea = ref(100)

const activeDanmaku = ref([])
const danmakuPool = ref([])
const processedDanmakuIds = ref(new Set())
const hoveredDanmakuId = ref(null)
let danmakuAnimationFrameId = null
let lastAnimationTime = 0

watch(() => props.danmakuList, (newList, oldList) => {
  if (newList && newList.length > 0) {
    const oldLength = oldList?.length || 0
    if (oldLength === 0 || !oldList) {
      processedDanmakuIds.value = new Set()
      danmakuPool.value = [...newList]
    } else {
      const existingIds = new Set(danmakuPool.value.map(d => d.id))
      const newItems = newList.filter(d => !existingIds.has(d.id))
      if (newItems.length > 0) {
        danmakuPool.value = [...danmakuPool.value, ...newItems]
      }
    }
  } else {
    danmakuPool.value = []
  }
}, { deep: true, immediate: true })

watch(() => props.videoUrl, () => {
  processedDanmakuIds.value = new Set()
  activeDanmaku.value = []
  danmakuPool.value = []
})

watch(() => danmakuPositionType, (newType) => {
  if (newType === 'top') {
    danmakuPosition.value = 2
  } else if (newType === 'bottom') {
    danmakuPosition.value = 3
  } else {
    danmakuPosition.value = 1
  }
})

const getPositionFromType = (type) => {
  if (type === 'top') return 2
  if (type === 'bottom') return 3
  return 1
}

const visibleDanmaku = computed(() => {
  if (!isDanmakuVisible.value) return []
  return activeDanmaku.value
})

const getDanmakuClass = (danmaku) => {
  const classes = []
  if (danmaku.position === 2) classes.push('danmaku-top')
  if (danmaku.position === 3) classes.push('danmaku-bottom')
  return classes.join(' ')
}

const getDanmakuStyle = (danmaku) => {
  const style = {
    color: danmaku.color || '#FFFFFF',
    fontSize: (danmaku.fontSize || 20) + 'px'
  }

  if (danmaku.position === 1) {
    style.left = danmaku.left + 'px'
    style.top = danmaku.top + 'px'
  } else if (danmaku.position === 2) {
    style.top = danmaku.top + 'px'
  } else if (danmaku.position === 3) {
    style.bottom = '20px'
  }
  return style
}

const handleTimeUpdate = () => {
  if (!videoRef.value) return

  currentTime.value = videoRef.value.currentTime
  emit('timeupdate', currentTime.value)

  if (danmakuPool.value.length === 0) {
    return
  }

  const currentTimeFloat = parseFloat(currentTime.value.toFixed(1))

  const newDanmaku = danmakuPool.value.filter(d => {
    if (processedDanmakuIds.value.has(d.id)) return false

    const danmakuTime = parseFloat(d.timePoint)
    const timeDiff = Math.abs(danmakuTime - currentTimeFloat)
    return timeDiff < 1.0
  })

  if (newDanmaku.length > 0) {
  }

  newDanmaku.forEach(d => {
    processedDanmakuIds.value.add(d.id)

    const baseSpeed = d.speed || 100
    const speedMultiplier = (screenDanmakuSpeed.value / 100) * (baseSpeed / 100)

    const danmakuItem = {
      ...d,
      showTime: currentTime.value,
      left: danmakuLayerRef.value?.offsetWidth || 800,
      top: getRandomTop(),
      speed: baseSpeed,
      moveSpeed: 3 * speedMultiplier,
      fontSize: d.fontSize || 20,
      color: d.color || '#FFFFFF'
    }

    if (danmakuItem.position === 2) {
      danmakuItem.top = 20
    } else if (danmakuItem.position === 3) {
      danmakuItem.top = (danmakuLayerRef.value?.offsetHeight || 450) - 40
    }

    activeDanmaku.value.push(danmakuItem)
  })
}

const danmakuAnimationLoop = (timestamp) => {
  if (!lastAnimationTime) lastAnimationTime = timestamp
  const deltaTime = timestamp - lastAnimationTime
  lastAnimationTime = timestamp

  activeDanmaku.value = activeDanmaku.value.filter(d => {
    const elapsed = currentTime.value - d.showTime
    if (d.position === 2 || d.position === 3) {
      return elapsed < 3
    }
    return elapsed < 15 && d.left > -500
  })

  activeDanmaku.value.forEach(d => {
    if (d.position === 1 && d.id !== hoveredDanmakuId.value) {
      d.left -= (d.moveSpeed * deltaTime) / 16.67
    }
  })

  danmakuAnimationFrameId = requestAnimationFrame(danmakuAnimationLoop)
}

const startDanmakuAnimation = () => {
  if (danmakuAnimationFrameId) return
  lastAnimationTime = 0
  danmakuAnimationFrameId = requestAnimationFrame(danmakuAnimationLoop)
}

const stopDanmakuAnimation = () => {
  if (danmakuAnimationFrameId) {
    cancelAnimationFrame(danmakuAnimationFrameId)
    danmakuAnimationFrameId = null
  }
}

const getRandomTop = () => {
  const layerHeight = danmakuLayerRef.value?.offsetHeight || 450
  const availableHeight = layerHeight - 100
  return 30 + Math.random() * availableHeight
}

const handleLoadedMetadata = () => {
  if (!videoRef.value) return
  duration.value = videoRef.value.duration
  emit('loaded')
  console.log('视频元数据加载完成，时长:', duration.value)
}

const togglePlay = () => {
  if (!videoRef.value) return
  if (isPlaying.value) {
    videoRef.value.pause()
    stopDanmakuAnimation()
  } else {
    videoRef.value.play()
    startDanmakuAnimation()
  }
}

const handleSpeedChange = () => {
  const speedMultiplier = screenDanmakuSpeed.value / 100
  activeDanmaku.value.forEach(d => {
    if (d.position === 1) {
      const baseSpeed = (d.speed || 100) / 100
      d.moveSpeed = 3 * speedMultiplier * baseSpeed
    }
  })
}

const toggleDanmakuVisibility = () => {
  isDanmakuVisible.value = !isDanmakuVisible.value
}

const handleDanmakuHover = (danmaku) => {
  hoveredDanmakuId.value = danmaku.id
}

const handleDanmakuLeave = () => {
  hoveredDanmakuId.value = null
}

const handleReportDanmaku = (danmaku) => {
  emit('reportDanmaku', danmaku)
}

const openDanmakuInput = () => {
  if (!requireAuth()) return
  showDanmakuInput.value = true
  nextTick(() => {
    danmakuInputRef.value?.focus()
  })
}

const sendDanmaku = () => {
  if (!danmakuText.value.trim()) {
    ElMessage.warning('请输入弹幕内容')
    return
  }

  if (!requireAuth()) {
    showDanmakuInput.value = false
    return
  }

  if (danmakuText.value.trim().length > 100) {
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

  const danmaku = {
    videoId: props.videoId || 0,
    content: danmakuText.value.trim(),
    color: danmakuColor.value,
    position: getPositionFromType(danmakuPositionType.value),
    timePoint: currentTime.value,
    speed: sendDanmakuSpeed.value,
    fontSize: danmakuFontSize.value
  }

  try {
    danmakuWs.send(
      danmaku.content,
      danmaku.color,
      danmaku.position,
      danmaku.timePoint,
      danmaku.speed,
      danmaku.fontSize
    )

    const danmakuItem = {
      id: 'local-' + Date.now(),
      content: danmaku.content,
      color: danmaku.color,
      position: danmaku.position,
      timePoint: danmaku.timePoint,
      speed: danmaku.speed,
      fontSize: danmaku.fontSize,
      showTime: currentTime.value,
      left: danmakuLayerRef.value?.offsetWidth || 800,
      top: danmaku.position === 2 ? 20 : danmaku.position === 3 ? (danmakuLayerRef.value?.offsetHeight || 450) - 40 : Math.random() * ((danmakuLayerRef.value?.offsetHeight || 450) * danmakuArea.value / 100),
      moveSpeed: 3 * (screenDanmakuSpeed.value / 100)
    }

    activeDanmaku.value.push(danmakuItem)

    danmakuText.value = ''
    showDanmakuInput.value = false
    ElMessage.success('弹幕发送成功')
  } catch (e) {
    ElMessage.error('弹幕发送失败')
  } finally {
    danmakuSending.value = false
  }
}

const formatTime = (seconds) => {
  if (!seconds || isNaN(seconds)) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const testDanmaku = () => {
  const testDanmakuItem = {
    id: 'test-' + Date.now(),
    content: '这是一条测试弹幕',
    color: '#FF0000',
    position: 1,
    fontSize: 24,
    showTime: currentTime.value,
    left: danmakuLayerRef.value?.offsetWidth || 800,
    top: 100,
    speed: 100,
    moveSpeed: 3
  }

  activeDanmaku.value.push(testDanmakuItem)
  ElMessage.success('已添加测试弹幕')
}

const handlePlaybackRateChange = (rate) => {
  playbackRate.value = rate
  if (videoRef.value) {
    videoRef.value.playbackRate = rate
  }
}

const getBufferedPercent = () => {
  if (!videoRef.value || !videoRef.value.buffered.length) return 0
  const bufferedEnd = videoRef.value.buffered.end(videoRef.value.buffered.length - 1)
  return bufferedEnd / videoRef.value.duration || 0
}

const seekProgressBar = (event) => {
  if (!videoRef.value || !duration.value) return
  const rect = event.currentTarget.getBoundingClientRect()
  const percent = (event.clientX - rect.left) / rect.width
  const seekTime = percent * duration.value
  videoRef.value.currentTime = seekTime
  currentTime.value = seekTime
}

const handleInputBlur = () => {
  setTimeout(() => {
    if (!danmakuText.value.trim()) {
      showDanmakuInputInline.value = false
    }
  }, 200)
}

const toggleFullscreen = () => {
  if (!wrapperRef.value) return
  
  if (!isFullscreen.value) {
    if (wrapperRef.value.requestFullscreen) {
      wrapperRef.value.requestFullscreen()
    } else if (wrapperRef.value.webkitRequestFullscreen) {
      wrapperRef.value.webkitRequestFullscreen()
    } else if (wrapperRef.value.mozRequestFullscreen) {
      wrapperRef.value.mozRequestFullscreen()
    } else if (wrapperRef.value.msRequestFullscreen) {
      wrapperRef.value.msRequestFullscreen()
    }
  } else {
    if (document.exitFullscreen) {
      document.exitFullscreen()
    } else if (document.webkitExitFullscreen) {
      document.webkitExitFullscreen()
    } else if (document.mozCancelFullscreen) {
      document.mozCancelFullscreen()
    } else if (document.msExitFullscreen) {
      document.msExitFullscreen()
    }
  }
}

const addLiveDanmaku = (danmaku) => {
  if (!danmaku || !danmaku.id) return

  if (processedDanmakuIds.value.has(danmaku.id)) return
  processedDanmakuIds.value.add(danmaku.id)

  const existingIds = new Set(danmakuPool.value.map(d => d.id))
  if (!existingIds.has(danmaku.id)) {
    danmakuPool.value.push(danmaku)
  }

  const baseSpeed = danmaku.speed || 100
  const speedMultiplier = (screenDanmakuSpeed.value / 100) * (baseSpeed / 100)

  const danmakuItem = {
    ...danmaku,
    showTime: currentTime.value,
    left: danmakuLayerRef.value?.offsetWidth || 800,
    top: getRandomTop(),
    speed: baseSpeed,
    moveSpeed: 3 * speedMultiplier,
    fontSize: danmaku.fontSize || 20,
    color: danmaku.color || '#FFFFFF'
  }

  if (danmakuItem.position === 2) {
    danmakuItem.top = 20
  } else if (danmakuItem.position === 3) {
    danmakuItem.top = (danmakuLayerRef.value?.offsetHeight || 450) - 40
  }

  activeDanmaku.value.push(danmakuItem)
}

onMounted(() => {
  startDanmakuAnimation()
  
  document.addEventListener('fullscreenchange', handleFullscreenChange)
  document.addEventListener('webkitfullscreenchange', handleFullscreenChange)
  document.addEventListener('mozfullscreenchange', handleFullscreenChange)
  document.addEventListener('msfullscreenchange', handleFullscreenChange)
})

const handleFullscreenChange = () => {
  isFullscreen.value = !!(
    document.fullscreenElement ||
    document.webkitFullscreenElement ||
    document.mozFullScreenElement ||
    document.msFullscreenElement
  )
}

onUnmounted(() => {
  console.log('VideoPlayer unmounted')
  stopDanmakuAnimation()
  
  document.removeEventListener('fullscreenchange', handleFullscreenChange)
  document.removeEventListener('webkitfullscreenchange', handleFullscreenChange)
  document.removeEventListener('mozfullscreenchange', handleFullscreenChange)
  document.removeEventListener('msfullscreenchange', handleFullscreenChange)
})

defineExpose({
  addLiveDanmaku,
  seek: (time) => {
    if (videoRef.value) {
      videoRef.value.currentTime = time
    }
  }
})
</script>

<style scoped>
.video-player-wrapper {
  position: relative;
  width: 100%;
  background: #000;
  border-radius: 8px;
  overflow: hidden;
  aspect-ratio: 16 / 9;
}

.video-element {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: contain;
}

.danmaku-layer {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  user-select: none;
  z-index: 10;
  overflow: hidden;
}

.danmaku-item {
  position: absolute;
  white-space: nowrap;
  font-weight: bold;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.8), -1px -1px 2px rgba(0, 0, 0, 0.8);
  transition: none;
  will-change: transform;
  z-index: 5;
  line-height: 1;
  padding: 2px 4px;
  pointer-events: auto;
  cursor: pointer;
  border-radius: 2px;
}

.danmaku-item.danmaku-hovered {
  background: rgba(255, 255, 255, 0.2);
  z-index: 6;
}

.danmaku-report-btn {
  display: inline-block;
  margin-left: 6px;
  padding: 1px 6px;
  font-size: 11px;
  color: #fff;
  background: rgba(255, 77, 79, 0.85);
  border: none;
  border-radius: 3px;
  cursor: pointer;
  pointer-events: auto;
  line-height: 1.4;
  vertical-align: middle;
}

.danmaku-report-btn:hover {
  background: rgba(255, 77, 79, 1);
}

.danmaku-item.danmaku-top {
  left: 50%;
  transform: translateX(-50%);
  animation: danmakuFadeIn 3s ease-out forwards;
}

.danmaku-item.danmaku-bottom {
  left: 50%;
  transform: translateX(-50%);
  animation: danmakuFadeIn 3s ease-out forwards;
}

@keyframes danmakuFadeIn {
  0% {
    opacity: 0;
    transform: translateX(-50%) scale(0.8);
  }
  10% {
    opacity: 1;
    transform: translateX(-50%) scale(1);
  }
  85% {
    opacity: 1;
  }
  100% {
    opacity: 0;
    transform: translateX(-50%) scale(0.9);
  }
}

.video-controls {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  flex-direction: column;
  padding: 0 15px 10px;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.8));
  z-index: 15;
}

.progress-bar-wrapper {
  width: 100%;
  height: 16px;
  display: flex;
  align-items: center;
  cursor: pointer;
  margin-bottom: 8px;
  padding: 6px 0;
}

.progress-bar-bg {
  width: 100%;
  height: 4px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 2px;
  position: relative;
  transition: height 0.1s;
}

.progress-bar-wrapper:hover .progress-bar-bg {
  height: 6px;
}

.progress-bar-buffer {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 2px;
  transition: width 0.1s;
}

.progress-bar-fill {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background: #409eff;
  border-radius: 2px;
  transition: width 0.1s;
}

.progress-bar-thumb {
  position: absolute;
  top: 50%;
  width: 12px;
  height: 12px;
  background: #fff;
  border-radius: 50%;
  transform: translate(-50%, -50%);
  opacity: 0;
  transition: opacity 0.1s;
  box-shadow: 0 0 4px rgba(0, 0, 0, 0.3);
}

.progress-bar-wrapper:hover .progress-bar-thumb {
  opacity: 1;
}

.controls-main {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.control-left,
.control-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.control-center {
  flex: 1;
  min-width: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 0 16px;
}

.time-display {
  color: white;
  font-size: 13px;
  white-space: nowrap;
}

.control-btn {
  background: transparent !important;
  border: none !important;
  color: white !important;
}

.control-btn:hover {
  background: rgba(255, 255, 255, 0.1) !important;
}

.rate-btn {
  color: white;
  border-color: rgba(255, 255, 255, 0.3);
  background: rgba(255, 255, 255, 0.1);
}

.rate-btn:hover {
  border-color: rgba(255, 255, 255, 0.5);
  background: rgba(255, 255, 255, 0.15);
}

.playback-rate-control {
  margin-left: 8px;
}

.danmaku-toggle-btn {
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.3);
  color: white;
}

.danmaku-toggle-btn:hover {
  background: rgba(255, 255, 255, 0.15);
  border-color: rgba(255, 255, 255, 0.5);
}

.danmaku-inline-input {
  width: 100%;
  max-width: 220px;
  padding: 8px 12px;
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 4px;
  background: rgba(255, 255, 255, 0.1);
  color: white;
  font-size: 14px;
  outline: none;
}

.danmaku-inline-input::placeholder {
  color: rgba(255, 255, 255, 0.5);
}

.danmaku-inline-input:focus {
  border-color: #409eff;
  background: rgba(255, 255, 255, 0.15);
}

.danmaku-settings-panel {
  padding: 8px 0;
}

.settings-two-columns {
  display: flex;
  gap: 12px;
}

.settings-column {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 0;
}

.setting-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 12px 16px;
}

.setting-item:first-child {
  flex-direction: row;
  justify-content: space-between;
  align-items: center;
}

.setting-label {
  color: #606266;
  font-size: 12px;
  font-weight: 500;
}

.setting-value {
  color: #909399;
  font-size: 11px;
  min-width: 36px;
  text-align: right;
}

.slider-control {
  display: flex;
  align-items: center;
  gap: 8px;
}

.danmaku-input-area {
  position: absolute;
  bottom: 60px;
  left: 50%;
  transform: translateX(-50%);
  background: white;
  padding: 15px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
  width: 500px;
  max-width: 90%;
  z-index: 20;
}

.danmaku-controls {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.danmaku-input {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  outline: none;
}

.danmaku-input:focus {
  border-color: #667eea;
}

.position-buttons {
  display: flex;
  gap: 8px;
}

.font-size-buttons {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

.color-picker-row {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.color-option {
  width: 32px;
  height: 32px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
}

.color-option:hover {
  transform: scale(1.1);
}

.color-option.active {
  box-shadow: 0 0 0 2px #409eff;
}
</style>
