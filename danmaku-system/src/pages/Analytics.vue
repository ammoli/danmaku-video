<template>
  <div class="space-y-6">
    <div>
      <h1 class="text-2xl font-bold text-slate-50 tracking-tight">数据分析</h1>
      <p class="text-sm text-slate-500 mt-1">平台运营数据可视化分析</p>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
      <StatCard label="总用户数" :value="stats.totalUsers?.toLocaleString() || '0'" color="#06B6D4">
        <template #icon><el-icon :size="24"><User /></el-icon></template>
      </StatCard>
      <StatCard label="总视频数" :value="stats.totalVideos?.toLocaleString() || '0'" color="#10B981">
        <template #icon><el-icon :size="24"><VideoCamera /></el-icon></template>
      </StatCard>
      <StatCard label="总弹幕数" :value="stats.totalDanmaku?.toLocaleString() || '0'" color="#8B5CF6">
        <template #icon><el-icon :size="24"><ChatDotSquare /></el-icon></template>
      </StatCard>
      <StatCard label="今日弹幕" :value="stats.todayDanmaku?.toLocaleString() || '0'" color="#F59E0B">
        <template #icon><el-icon :size="24"><Clock /></el-icon></template>
      </StatCard>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-5">
      <div class="glass-card p-6">
        <div class="flex items-center justify-between mb-4">
          <h3 class="text-base font-semibold text-slate-100">弹幕趋势（近7天）</h3>
          <span class="text-xs text-slate-500 px-2 py-0.5 rounded-md bg-white/5">7D</span>
        </div>
        <TrendChart v-if="trendData.length" :data="trendData" />
        <div v-else class="h-[280px] flex items-center justify-center text-slate-500">暂无数据</div>
      </div>
      <div class="glass-card p-6">
        <div class="flex items-center justify-between mb-4">
          <h3 class="text-base font-semibold text-slate-100">弹幕类型分布</h3>
          <span class="text-xs text-slate-500 px-2 py-0.5 rounded-md bg-white/5">PIE</span>
        </div>
        <PieChartComponent v-if="pieData.length" :data="pieData" />
        <div v-else class="h-[280px] flex items-center justify-center text-slate-500">暂无数据</div>
      </div>
    </div>

    <div class="glass-card p-6">
      <div class="flex items-center justify-between mb-4">
        <h3 class="text-base font-semibold text-slate-100">视频弹幕排行</h3>
        <span class="text-xs text-slate-500 px-2 py-0.5 rounded-md bg-white/5">RANK</span>
      </div>
      <BarChartComponent v-if="barData.length" :data="barData" />
      <div v-else class="h-[280px] flex items-center justify-center text-slate-500">暂无数据</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { User, VideoCamera, ChatDotSquare, Clock } from '@element-plus/icons-vue'
import StatCard from '@/components/common/StatCard.vue'
import TrendChart from '@/components/charts/TrendChart.vue'
import PieChartComponent from '@/components/charts/PieChartComponent.vue'
import BarChartComponent from '@/components/charts/BarChartComponent.vue'
import { statsApi } from '@/services/request'

const stats = ref({})
const trendData = ref([])
const pieData = ref([])
const barData = ref([])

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
    barData.value = (data || []).map((v) => ({
      name: v.title || `视频${v.videoId || v.id}`,
      value: v.danmakuCount || v.count || 0,
    }))
  } catch (e) {
    console.error('Failed to load top videos:', e)
  }
}

const loadUserActivity = async () => {
  try {
    const data = await statsApi.getUserActivity()
    if (data && data.distribution) {
      pieData.value = data.distribution
    } else {
      pieData.value = [
        { name: '滚动弹幕', value: 65 },
        { name: '顶部弹幕', value: 20 },
        { name: '底部弹幕', value: 15 },
      ]
    }
  } catch (e) {
    console.error('Failed to load user activity:', e)
    pieData.value = [
      { name: '滚动弹幕', value: 65 },
      { name: '顶部弹幕', value: 20 },
      { name: '底部弹幕', value: 15 },
    ]
  }
}

onMounted(() => {
  loadStats()
  loadTrend()
  loadTopVideos()
  loadUserActivity()
})
</script>
