<template>
  <div class="flex gap-5 h-[calc(100vh-8rem)]">
    <div class="w-80 flex-shrink-0 flex flex-col glass-card overflow-hidden">
      <div class="p-4 border-b border-white/5">
        <h2 class="text-base font-semibold text-slate-100 flex items-center gap-2">
          <el-icon class="text-primary" :size="18"><VideoCamera /></el-icon>
          视频列表
        </h2>
        <p class="text-xs text-slate-500 mt-1">共 {{ videoTotal }} 个视频</p>
      </div>

      <div class="p-3 border-b border-white/5">
        <div class="relative">
          <el-icon class="absolute left-3 top-1/2 -translate-y-1/2 text-slate-500" :size="16"><Search /></el-icon>
          <input
            type="text"
            placeholder="搜索视频ID或标题..."
            v-model="videoSearchTerm"
            @keydown.enter="videoPage = 1; loadVideos()"
            class="w-full pl-10 pr-4 py-2 rounded-xl text-sm text-slate-200 placeholder:text-slate-500 focus:outline-none transition-all duration-200 page-search-input"
          />
        </div>
      </div>

      <div class="flex-1 overflow-y-auto">
        <div v-if="videoList.length === 0" class="p-4 text-center text-slate-500">暂无视频</div>
        <div v-else class="divide-y divide-white/5">
          <button
            v-for="video in videoList"
            :key="video.id"
            @click="handleSelectVideo(video.id)"
            class="w-full p-3 text-left transition-all duration-200 relative"
            :class="selectedVideoId === video.id
              ? 'bg-primary/10'
              : 'hover:bg-white/5'"
          >
            <span
              v-if="selectedVideoId === video.id"
              class="absolute left-0 top-1/2 -translate-y-1/2 w-1 h-12 rounded-r-full bg-primary"
              style="box-shadow: 0 0 8px rgba(139, 92, 246, 0.6);"
            />
            <div class="flex items-start gap-3">
              <div class="w-20 h-12 flex-shrink-0 rounded overflow-hidden bg-surface-light">
                <img v-if="video.coverUrl" :src="video.coverUrl" :alt="video.title" class="w-full h-full object-cover" />
                <div v-else class="w-full h-full flex items-center justify-center text-slate-500">
                  <el-icon :size="20"><VideoCamera /></el-icon>
                </div>
              </div>
              <div class="flex-1 min-w-0">
                <p class="text-sm font-medium text-slate-200 line-clamp-2 mb-1">{{ video.title }}</p>
                <Badge :variant="videoStatusMap[video.status]?.variant || 'default'">
                  {{ videoStatusMap[video.status]?.label || '未知' }}
                </Badge>
              </div>
            </div>
          </button>
        </div>
      </div>

      <div v-if="videoTotal > videoPageSize" class="p-3 border-t border-white/5 flex items-center justify-between">
        <p class="text-xs text-slate-500">{{ videoPage }}/{{ videoTotalPages }}</p>
        <div class="flex items-center gap-2">
          <el-button text size="small" :disabled="videoPage <= 1" @click="videoPage--; loadVideos()">
            <el-icon><ArrowLeft /></el-icon>
          </el-button>
          <el-button text size="small" :disabled="videoPage >= videoTotalPages" @click="videoPage++; loadVideos()">
            <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
      </div>
    </div>

    <div class="flex-1 flex flex-col min-w-0">
      <div class="flex items-center justify-between mb-4">
        <div>
          <h1 class="text-2xl font-bold text-slate-50 tracking-tight">
            弹幕审核
            <span v-if="selectedVideoId" class="text-base font-normal text-slate-400 ml-2">
              - 视频 #{{ selectedVideoId }}
            </span>
          </h1>
          <p class="text-sm text-slate-500 mt-1">共 {{ total }} 条弹幕</p>
        </div>
      </div>

      <div class="flex gap-3 mb-4 flex-wrap">
        <div class="relative flex-1 min-w-[280px]">
          <el-icon class="absolute left-3 top-1/2 -translate-y-1/2 text-slate-500" :size="16"><Search /></el-icon>
          <input
            type="text"
            placeholder="搜索弹幕内容..."
            v-model="searchContent"
            @keydown.enter="page = 1; loadDanmaku()"
            class="w-full pl-10 pr-4 py-2.5 rounded-xl text-sm text-slate-200 placeholder:text-slate-500 focus:outline-none transition-all duration-200 page-search-input"
          />
        </div>
        <el-button @click="page = 1; loadDanmaku()">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </div>

      <div class="flex-1 glass-card overflow-hidden flex flex-col min-h-0">
        <div class="overflow-auto flex-1 min-h-0">
          <el-table :data="danmakuList" v-loading="loading" style="width: 100%">
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column label="内容" min-width="200">
              <template #default="{ row }">
                <span class="text-sm line-clamp-1 max-w-xs" :style="{ color: row.color || '#F8FAFC' }">
                  {{ row.content }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="类型" width="80">
              <template #default="{ row }">
                <Badge :variant="positionMap[row.position]?.variant || 'default'">
                  {{ positionMap[row.position]?.label || '滚动' }}
                </Badge>
              </template>
            </el-table-column>
            <el-table-column prop="videoId" label="视频ID" width="80" />
            <el-table-column label="用户名" min-width="100">
              <template #default="{ row }">{{ row.username || `用户${row.userId}` }}</template>
            </el-table-column>
            <el-table-column label="时间点" width="80">
              <template #default="{ row }">
                {{ row.timePoint != null ? `${Math.floor(row.timePoint / 60)}:${String(Math.floor(row.timePoint % 60)).padStart(2, '0')}` : '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="发送时间" min-width="160" />
            <el-table-column label="操作" width="60">
              <template #default="{ row }">
                <el-button text size="small" type="danger" @click="handleDelete(row.id)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div v-if="total > 0" class="px-4 py-3 border-t border-white/5 flex items-center justify-between mt-auto">
          <p class="text-sm text-slate-400">第 {{ page }}/{{ danmakuTotalPages }} 页，共 {{ total }} 条</p>
          <div class="flex items-center gap-2">
            <el-button size="small" :disabled="page <= 1" @click="page--; loadDanmaku()">
              <el-icon><ArrowLeft /></el-icon> 上一页
            </el-button>
            <el-button size="small" :disabled="page >= danmakuTotalPages" @click="page++; loadDanmaku()">
              下一页 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { Search, ArrowLeft, ArrowRight, VideoCamera, Delete } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/services/request'
import Badge from '@/components/common/Badge.vue'

const videoList = ref([])
const selectedVideoId = ref(null)
const videoPage = ref(1)
const videoTotal = ref(0)
const videoSearchTerm = ref('')
const videoPageSize = 10

const danmakuList = ref([])
const loading = ref(false)
const searchContent = ref('')
const page = ref(1)
const total = ref(0)
const pageSize = 20

const positionMap = {
  0: { variant: 'default', label: '滚动' },
  1: { variant: 'info', label: '顶部' },
  2: { variant: 'warning', label: '底部' },
}

const videoStatusMap = {
  0: { variant: 'warning', label: '待审核' },
  1: { variant: 'success', label: '已发布' },
  2: { variant: 'danger', label: '已下架' },
  3: { variant: 'info', label: '编辑待审' },
}

const videoTotalPages = computed(() => Math.ceil(videoTotal.value / videoPageSize))
const danmakuTotalPages = computed(() => Math.ceil(total.value / pageSize))

const loadVideos = async () => {
  try {
    const params = { page: videoPage.value, size: videoPageSize }
    if (videoSearchTerm.value.trim()) {
      params.keyword = videoSearchTerm.value.trim()
    }
    const data = await adminApi.getVideoList(params)
    videoList.value = data?.records || []
    videoTotal.value = data?.total || 0
  } catch (e) {
    console.error('Failed to load videos:', e)
  }
}

const loadDanmaku = async () => {
  try {
    loading.value = true
    const params = { page: page.value, size: pageSize }
    if (selectedVideoId.value) params.videoId = selectedVideoId.value
    if (searchContent.value.trim()) params.content = searchContent.value.trim()
    const data = await adminApi.getDanmakuList(params)
    danmakuList.value = data?.records || []
    total.value = data?.total || 0
  } catch (e) {
    console.error('Failed to load danmaku:', e)
  } finally {
    loading.value = false
  }
}

const handleDelete = async (id) => {
  if (!confirm('确定要删除这条弹幕吗？')) return
  try {
    await adminApi.deleteDanmaku(id)
    ElMessage.success('删除成功')
    await loadDanmaku()
  } catch (e) {
    await loadDanmaku()
    if (e.message?.includes('provider available') || e.message?.includes('Dubbo') || e.message?.includes('内部错误')) {
      ElMessage.warning('弹幕已删除，但视频弹幕数更新失败，请稍后刷新')
    } else {
      ElMessage.error(e.message || '删除失败')
    }
  }
}

const handleSelectVideo = (videoId) => {
  selectedVideoId.value = videoId
  page.value = 1
  searchContent.value = ''
  loadDanmaku()
}

onMounted(() => {
  loadVideos()
  loadDanmaku()
})
</script>
