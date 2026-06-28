<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between flex-wrap gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-50 tracking-tight">视频管理</h1>
        <p class="text-sm text-slate-500 mt-1">审核、上下架与管理平台所有视频</p>
      </div>
      <div class="flex items-center gap-3 flex-wrap">
        <div class="relative w-72">
          <el-icon class="absolute left-3 top-1/2 -translate-y-1/2 text-slate-500" :size="16"><Search /></el-icon>
          <input
            type="text"
            v-model="keyword"
            @keydown.enter="page = 1; fetchVideos()"
            placeholder="搜索视频ID或标题..."
            class="w-full pl-9 pr-4 py-2 rounded-xl text-sm text-slate-200 placeholder:text-slate-500 focus:outline-none transition-all duration-200 page-search-input"
          />
        </div>
        <el-button @click="page = 1; fetchVideos()">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-select v-model="filterStatus" @change="page = 1; fetchVideos()" style="width: 120px" placeholder="状态筛选">
          <el-option label="全部" :value="null" />
          <el-option label="待审核" :value="0" />
          <el-option label="已发布" :value="1" />
          <el-option label="已下架" :value="2" />
        </el-select>
      </div>
    </div>

    <div class="glass-card overflow-hidden">
      <el-table :data="videos" v-loading="loading" style="width: 100%">
        <el-table-column label="标题" min-width="250">
          <template #default="{ row }">
            <div class="flex items-center gap-3">
              <img v-if="row.coverUrl" :src="row.coverUrl" alt="" class="w-16 h-10 object-cover rounded" />
              <span class="text-sm text-slate-200 max-w-xs truncate">{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="UP主" min-width="120">
          <template #default="{ row }">{{ row.username || row.uploader || row.nickName || row.nickname || row.creatorName || '-' }}</template>
        </el-table-column>
        <el-table-column label="弹幕数" min-width="100">
          <template #default="{ row }">{{ row.danmakuCount ?? row.danmaku_count ?? 0 }}</template>
        </el-table-column>
        <el-table-column label="播放量" min-width="100">
          <template #default="{ row }">{{ row.viewCount ?? row.view_count ?? 0 }}</template>
        </el-table-column>
        <el-table-column label="状态" min-width="100">
          <template #default="{ row }">
            <Badge :variant="statusMap[row.status]?.variant || 'default'">
              {{ statusMap[row.status]?.label || '未知' }}
            </Badge>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="180">
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <el-button text size="small" @click="$router.push(`/danmaku/video/${row.id}`)" title="查看弹幕">
                <el-icon><ChatDotSquare /></el-icon>
              </el-button>
              <el-button text size="small" @click="$router.push(`/video-review/${row.id}`)" title="审核">
                <el-icon><VideoCamera /></el-icon>
              </el-button>
              <el-button text size="small" @click="handleStatusChange(row.id, row.status === 1 ? 2 : 1)" :title="row.status === 1 ? '下架' : '上架'">
                <el-icon><View /></el-icon>
              </el-button>
              <el-button text size="small" type="danger" @click="handleDelete(row.id)" title="删除">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="total > size" class="flex items-center justify-between px-6 py-3 border-t border-surface-light">
        <span class="text-sm text-slate-400">共 {{ total }} 条</span>
        <div class="flex items-center gap-2">
          <el-button size="small" :disabled="page === 1" @click="page--; fetchVideos()">上一页</el-button>
          <span class="text-sm text-slate-400">{{ page }} / {{ totalPages }}</span>
          <el-button size="small" :disabled="page >= totalPages" @click="page++; fetchVideos()">下一页</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Search, ChatDotSquare, VideoCamera, View, Delete } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/services/request'
import Badge from '@/components/common/Badge.vue'

const videos = ref([])
const loading = ref(true)
const keyword = ref('')
const filterStatus = ref(null)
const page = ref(1)
const total = ref(0)
const size = 10

const statusMap = {
  0: { label: '待审核', variant: 'warning' },
  1: { label: '已发布', variant: 'success' },
  2: { label: '已下架', variant: 'danger' },
  3: { label: '编辑待审', variant: 'info' },
}

const totalPages = computed(() => Math.ceil(total.value / size))

const fetchVideos = async () => {
  loading.value = true
  try {
    const params = { page: page.value, size }
    if (keyword.value.trim()) {
      params.keyword = keyword.value.trim()
    }
    if (filterStatus.value !== null) params.status = filterStatus.value
    const data = await adminApi.getVideoList(params)
    videos.value = data?.records || []
    total.value = data?.total || 0
  } catch (e) {
    console.error('Failed to fetch videos:', e)
  } finally {
    loading.value = false
  }
}

const handleDelete = async (id) => {
  if (!confirm('确定要删除该视频吗？')) return
  try {
    await adminApi.deleteVideo(id)
    fetchVideos()
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}

const handleStatusChange = async (id, status) => {
  try {
    await adminApi.updateVideoStatus(id, status)
    fetchVideos()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

onMounted(fetchVideos)
</script>
