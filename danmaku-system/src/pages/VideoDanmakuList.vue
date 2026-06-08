<template>
  <div class="max-w-6xl mx-auto">
    <div class="flex items-center gap-4 mb-6">
      <el-button @click="$router.push('/danmaku')">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <div>
        <h1 class="text-2xl font-bold text-slate-100">
          弹幕列表
          <span v-if="video" class="text-base font-normal text-slate-400 ml-2">- {{ video.title }}</span>
        </h1>
        <p class="text-sm text-slate-400 mt-1">共 {{ total }} 条弹幕</p>
      </div>
    </div>

    <div class="flex gap-4 mb-4">
      <div class="relative flex-1">
        <el-icon class="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" :size="16"><Search /></el-icon>
        <input
          type="text"
          placeholder="搜索弹幕内容..."
          v-model="searchContent"
          @keydown.enter="page = 1; loadDanmaku()"
          class="w-full pl-10 pr-4 py-2.5 bg-surface border border-surface-light rounded-lg text-sm text-slate-200 placeholder:text-slate-500 focus:outline-none focus:border-primary/50 transition-all"
        />
      </div>
      <el-button @click="page = 1; loadDanmaku()">
        <el-icon><Search /></el-icon>
        搜索
      </el-button>
    </div>

    <div class="bg-surface rounded-xl border border-surface-light overflow-hidden">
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

      <div v-if="total > 0" class="px-4 py-3 border-t border-surface-light flex items-center justify-between">
        <p class="text-sm text-slate-400">第 {{ page }}/{{ totalPages }} 页，共 {{ total }} 条</p>
        <div class="flex items-center gap-2">
          <el-button size="small" :disabled="page <= 1" @click="page--; loadDanmaku()">
            <el-icon><ArrowLeft /></el-icon> 上一页
          </el-button>
          <el-button size="small" :disabled="page >= totalPages" @click="page++; loadDanmaku()">
            下一页 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft, ArrowRight, Search, Delete } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/services/request'
import Badge from '@/components/common/Badge.vue'

const route = useRoute()
const vid = Number(route.params.videoId)

const video = ref(null)
const danmakuList = ref([])
const loading = ref(true)
const searchContent = ref('')
const page = ref(1)
const total = ref(0)
const pageSize = 20

const positionMap = {
  0: { variant: 'default', label: '滚动' },
  1: { variant: 'info', label: '顶部' },
  2: { variant: 'warning', label: '底部' },
}

const totalPages = computed(() => Math.ceil(total.value / pageSize))

const loadVideo = async () => {
  try {
    const data = await adminApi.getVideoById(vid)
    video.value = data
  } catch (e) {
    console.error('Failed to load video:', e)
  }
}

const loadDanmaku = async () => {
  try {
    loading.value = true
    const params = { page: page.value, size: pageSize, videoId: vid }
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

onMounted(() => {
  loadVideo()
  loadDanmaku()
})
</script>
