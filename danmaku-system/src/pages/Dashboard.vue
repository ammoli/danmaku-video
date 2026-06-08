<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-slate-100">概览仪表盘</h1>
      <p class="text-sm text-slate-400">数据更新于 {{ currentTime }}</p>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
      <StatCard label="用户总数" :value="stats.totalUsers?.toLocaleString() || '-'" color="#06B6D4">
        <template #icon><el-icon :size="24"><User /></el-icon></template>
      </StatCard>
      <StatCard label="视频总数" :value="stats.totalVideos?.toLocaleString() || '-'" color="#10B981">
        <template #icon><el-icon :size="24"><VideoCamera /></el-icon></template>
      </StatCard>
      <StatCard label="弹幕总数" :value="stats.totalDanmaku?.toLocaleString() || '-'" color="#8B5CF6">
        <template #icon><el-icon :size="24"><ChatDotSquare /></el-icon></template>
      </StatCard>
      <StatCard label="今日弹幕" :value="stats.todayDanmaku?.toLocaleString() || '-'" color="#F59E0B">
        <template #icon><el-icon :size="24"><Clock /></el-icon></template>
      </StatCard>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <div class="bg-surface rounded-xl p-6 border border-surface-light">
        <h3 class="text-base font-medium text-slate-200 mb-4">弹幕趋势（近7天）</h3>
        <TrendChart v-if="trendData.length" :data="trendData" />
        <div v-else class="h-[280px] flex items-center justify-center text-slate-500">暂无数据</div>
      </div>

      <div class="bg-surface rounded-xl p-6 border border-surface-light">
        <h3 class="text-base font-medium text-slate-200 mb-4">热门视频 TOP10</h3>
        <BarChartComponent v-if="topVideosData.length" :data="topVideosData" />
        <div v-else class="h-[280px] flex items-center justify-center text-slate-500">暂无数据</div>
      </div>
    </div>

    <div class="bg-surface rounded-xl p-6 border border-surface-light">
      <h3 class="text-base font-medium text-slate-200 mb-4">快捷操作</h3>
      <div class="grid grid-cols-2 md:grid-cols-4 gap-3">
        <router-link
          v-for="action in quickActions"
          :key="action.to"
          :to="action.to"
          class="flex items-center gap-3 p-4 rounded-xl hover:bg-surface-light/50 transition-all group"
        >
          <div class="w-10 h-10 rounded-lg bg-primary/10 flex items-center justify-center text-primary group-hover:bg-primary/20 transition-colors">
            <el-icon :size="20"><component :is="action.icon" /></el-icon>
          </div>
          <div>
            <h4 class="text-sm font-medium text-slate-200">{{ action.title }}</h4>
            <p class="text-xs text-slate-500">{{ action.desc }}</p>
          </div>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { User, VideoCamera, ChatDotSquare, Clock } from '@element-plus/icons-vue'
import StatCard from '@/components/common/StatCard.vue'
import TrendChart from '@/components/charts/TrendChart.vue'
import BarChartComponent from '@/components/charts/BarChartComponent.vue'
import { statsApi } from '@/services/request'

const currentTime = ref(new Date().toLocaleString())
const stats = ref({})
const trendData = ref([])
const topVideosData = ref([])

const quickActions = [
  { icon: 'VideoCamera', title: '视频管理', desc: '审核和管理视频', to: '/videos' },
  { icon: 'ChatDotSquare', title: '弹幕审核', desc: '管理弹幕内容', to: '/danmaku' },
  { icon: 'User', title: '用户管理', desc: '管理平台用户', to: '/users' },
  { icon: 'DataAnalysis', title: '数据分析', desc: '查看运营数据', to: '/analytics' },
]

const loadStats = async () => {
  try {
    const data = await statsApi.getSummary()
    stats.value = data || {}
  } catch (e) {
    console.error('Failed to load stats:', e)
  }
}

const loadTrend = async () => {
  try {
    const data = await statsApi.getDanmakuTrend('7d')
    trendData.value = (data || []).map((d) => ({
      name: d.date || d.day,
      value: d.count || d.total,
    }))
  } catch (e) {
    console.error('Failed to load trend:', e)
  }
}

const loadTopVideos = async () => {
  try {
    const data = await statsApi.getTopVideos(10)
    topVideosData.value = (data || []).map((v) => ({
      name: v.title || `视频${v.videoId || v.id}`,
      value: v.danmakuCount || v.count || 0,
    }))
  } catch (e) {
    console.error('Failed to load top videos:', e)
  }
}

onMounted(() => {
  loadStats()
  loadTrend()
  loadTopVideos()
})
</script>
