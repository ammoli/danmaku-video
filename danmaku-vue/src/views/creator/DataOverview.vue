<template>
  <div class="data-overview">
    <div class="page-header">
      <h2 class="page-title">数据概览</h2>
    </div>

    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-header">
          <span class="stat-icon play">▶</span>
          <span class="stat-label">播放量</span>
        </div>
        <div class="stat-value">{{ formatCount(overview.totalViews) }}</div>
        <div class="stat-trend" :class="overview.viewTrend >= 0 ? 'up' : 'down'">
          {{ overview.viewTrend >= 0 ? '↑' : '↓' }} {{ Math.abs(overview.viewTrend) }}%
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-header">
          <span class="stat-icon like">❤️</span>
          <span class="stat-label">点赞数</span>
        </div>
        <div class="stat-value">{{ formatCount(overview.totalLikes) }}</div>
        <div class="stat-trend" :class="overview.likeTrend >= 0 ? 'up' : 'down'">
          {{ overview.likeTrend >= 0 ? '↑' : '↓' }} {{ Math.abs(overview.likeTrend) }}%
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-header">
          <span class="stat-icon comment">💬</span>
          <span class="stat-label">评论数</span>
        </div>
        <div class="stat-value">{{ formatCount(overview.totalComments) }}</div>
        <div class="stat-trend" :class="overview.commentTrend >= 0 ? 'up' : 'down'">
          {{ overview.commentTrend >= 0 ? '↑' : '↓' }} {{ Math.abs(overview.commentTrend) }}%
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-header">
          <span class="stat-icon danmu">🎯</span>
          <span class="stat-label">弹幕数</span>
        </div>
        <div class="stat-value">{{ formatCount(overview.totalDanmus) }}</div>
        <div class="stat-trend" :class="overview.danmuTrend >= 0 ? 'up' : 'down'">
          {{ overview.danmuTrend >= 0 ? '↑' : '↓' }} {{ Math.abs(overview.danmuTrend) }}%
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-header">
          <span class="stat-icon fans">👥</span>
          <span class="stat-label">粉丝数</span>
        </div>
        <div class="stat-value">{{ formatCount(overview.totalFans) }}</div>
        <div class="stat-trend" :class="overview.fansTrend >= 0 ? 'up' : 'down'">
          {{ overview.fansTrend >= 0 ? '↑' : '↓' }} {{ Math.abs(overview.fansTrend) }}%
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-header">
          <span class="stat-icon coin">💰</span>
          <span class="stat-label">投币数</span>
        </div>
        <div class="stat-value">{{ formatCount(overview.totalCoins) }}</div>
        <div class="stat-trend" :class="overview.coinTrend >= 0 ? 'up' : 'down'">
          {{ overview.coinTrend >= 0 ? '↑' : '↓' }} {{ Math.abs(overview.coinTrend) }}%
        </div>
      </div>
    </div>

    <div class="charts-section">
      <div class="chart-card">
        <h3 class="chart-title">近7日播放趋势</h3>
        <div class="chart-container" ref="viewChartRef"></div>
      </div>
      <div class="chart-card">
        <h3 class="chart-title">近7日粉丝变化</h3>
        <div class="chart-container" ref="fansChartRef"></div>
      </div>
    </div>

    <div class="table-section">
      <h3 class="section-title">热门作品TOP5</h3>
      <div class="top-works-table">
        <div class="table-header">
          <div class="col-rank">排名</div>
          <div class="col-cover">封面</div>
          <div class="col-title">标题</div>
          <div class="col-views">播放量</div>
          <div class="col-likes">点赞</div>
          <div class="col-comments">评论</div>
        </div>
        <div class="table-body">
          <div class="table-row" v-for="(work, index) in topWorks" :key="work.id">
            <div class="col-rank">
              <span class="rank-badge" :class="{ 'top3': index < 3 }">{{ index + 1 }}</span>
            </div>
            <div class="col-cover">
              <div class="cover-placeholder" v-if="!work.coverUrl">📹</div>
              <img v-else :src="work.coverUrl" class="cover-img" />
            </div>
            <div class="col-title">
              <span class="title-text">{{ work.title }}</span>
            </div>
            <div class="col-views">{{ formatCount(work.viewCount) }}</div>
            <div class="col-likes">{{ formatCount(work.likeCount) }}</div>
            <div class="col-comments">{{ formatCount(work.commentCount) }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { creatorApi } from '@/services/creatorApi'
import * as echarts from 'echarts'

const overview = ref({
  totalViews: 0,
  totalLikes: 0,
  totalComments: 0,
  totalDanmus: 0,
  totalFans: 0,
  totalCoins: 0,
  viewTrend: 0,
  likeTrend: 0,
  commentTrend: 0,
  danmuTrend: 0,
  fansTrend: 0,
  coinTrend: 0
})

const viewChartData = ref([])
const fansChartData = ref([])
const topWorks = ref([])
const viewChartRef = ref(null)
const fansChartRef = ref(null)
let viewChart = null
let fansChart = null

const formatCount = (count) => {
  if (!count || count === 0) return '0'
  if (count >= 100000000) return (count / 100000000).toFixed(1) + '亿'
  if (count >= 10000) return (count / 10000).toFixed(1) + '万'
  return count.toString()
}

const loadOverviewData = async () => {
  try {
    const res = await creatorApi.getDataOverview()
    if (res) {
      overview.value = res.overview || overview.value
      viewChartData.value = (res.viewChart && res.viewChart.length > 0)
        ? res.viewChart : getDefaultViewChartData()
      fansChartData.value = (res.fansChart && res.fansChart.length > 0)
        ? res.fansChart : getDefaultFansChartData()
      topWorks.value = res.topWorks || []
      initCharts()
    }
  } catch (e) {
    console.error('加载数据概览失败', e)
    loadMockData()
  }
}

const getDefaultViewChartData = () => [
  { date: '周一', views: 12000 },
  { date: '周二', views: 15000 },
  { date: '周三', views: 18000 },
  { date: '周四', views: 16500 },
  { date: '周五', views: 21000 },
  { date: '周六', views: 28000 },
  { date: '周日', views: 25000 }
]

const getDefaultFansChartData = () => [
  { date: '周一', newFans: 120, lostFans: 45 },
  { date: '周二', newFans: 150, lostFans: 38 },
  { date: '周三', newFans: 180, lostFans: 52 },
  { date: '周四', newFans: 145, lostFans: 41 },
  { date: '周五', newFans: 190, lostFans: 48 },
  { date: '周六', newFans: 250, lostFans: 55 },
  { date: '周日', newFans: 220, lostFans: 42 }
]

const loadMockData = () => {
  overview.value = {
    totalViews: 1258000,
    totalLikes: 89500,
    totalComments: 12300,
    totalDanmus: 45600,
    totalFans: 56700,
    totalCoins: 34500,
    viewTrend: 15.2,
    likeTrend: 8.5,
    commentTrend: -3.2,
    danmuTrend: 12.1,
    fansTrend: 22.3,
    coinTrend: 5.7
  }

  viewChartData.value = [
    { date: '周一', views: 12000 },
    { date: '周二', views: 15000 },
    { date: '周三', views: 18000 },
    { date: '周四', views: 16500 },
    { date: '周五', views: 21000 },
    { date: '周六', views: 28000 },
    { date: '周日', views: 25000 }
  ]

  fansChartData.value = [
    { date: '周一', newFans: 120, lostFans: 45 },
    { date: '周二', newFans: 150, lostFans: 38 },
    { date: '周三', newFans: 180, lostFans: 52 },
    { date: '周四', newFans: 145, lostFans: 41 },
    { date: '周五', newFans: 190, lostFans: 48 },
    { date: '周六', newFans: 250, lostFans: 55 },
    { date: '周日', newFans: 220, lostFans: 42 }
  ]

  topWorks.value = [
    { id: 1, title: '【4K】震撼！超燃动作场面合集', viewCount: 520000, likeCount: 45000, commentCount: 3200, coverUrl: '' },
    { id: 2, title: '三分钟学会这个神级操作', viewCount: 380000, likeCount: 32000, commentCount: 2100, coverUrl: '' },
    { id: 3, title: '深度解析这部年度神作', viewCount: 290000, likeCount: 28000, commentCount: 1800, coverUrl: '' },
    { id: 4, title: '搞笑日常：当代年轻人的真实生活', viewCount: 245000, likeCount: 21000, commentCount: 1500, coverUrl: '' },
    { id: 5, title: '教程：从零开始学剪辑', viewCount: 198000, likeCount: 18000, commentCount: 1200, coverUrl: '' }
  ]

  initCharts()
}

const initCharts = () => {
  if (viewChartRef.value) {
    viewChart = echarts.init(viewChartRef.value)
    const option = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: viewChartData.value.map(item => item.date)
      },
      yAxis: {
        type: 'value',
        axisLabel: {
          formatter: (value) => {
            if (value >= 10000) return (value / 10000).toFixed(1) + '万'
            return value
          }
        }
      },
      series: [{
        name: '播放量',
        type: 'line',
        data: viewChartData.value.map(item => item.views),
        smooth: true,
        itemStyle: { color: '#fe2c55' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(254, 44, 85, 0.3)' },
            { offset: 1, color: 'rgba(254, 44, 85, 0.05)' }
          ])
        }
      }]
    }
    viewChart.setOption(option)
  }

  if (fansChartRef.value) {
    fansChart = echarts.init(fansChartRef.value)
    const option = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      legend: {
        data: ['新增粉丝', '取关粉丝']
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: fansChartData.value.map(item => item.date)
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          name: '新增粉丝',
          type: 'bar',
          data: fansChartData.value.map(item => item.newFans),
          itemStyle: { color: '#fe2c55' }
        },
        {
          name: '取关粉丝',
          type: 'bar',
          data: fansChartData.value.map(item => item.lostFans),
          itemStyle: { color: '#ff6b8a' }
        }
      ]
    }
    fansChart.setOption(option)
  }
}

const handleResize = () => {
  viewChart?.resize()
  fansChart?.resize()
}

onMounted(() => {
  loadOverviewData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  viewChart?.dispose()
  fansChart?.dispose()
})
</script>

<style scoped>
.data-overview {
  width: 100%;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: transform 0.2s, box-shadow 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.stat-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.stat-icon {
  font-size: 18px;
}

.stat-icon.play {
  color: #fe2c55;
}

.stat-icon.like {
  color: #ff6b8a;
}

.stat-icon.comment {
  color: #1890ff;
}

.stat-icon.danmu {
  color: #52c41a;
}

.stat-icon.fans {
  color: #722ed1;
}

.stat-icon.coin {
  color: #faad14;
}

.stat-label {
  font-size: 13px;
  color: #666;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 8px;
}

.stat-trend {
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.stat-trend.up {
  color: #52c41a;
}

.stat-trend.down {
  color: #ff4d4f;
}

.charts-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.chart-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 16px;
}

.chart-container {
  width: 100%;
  height: 300px;
}

.table-section {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 16px;
}

.top-works-table {
  border-radius: 8px;
  overflow: hidden;
}

.table-header {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: #fafafa;
  font-size: 13px;
  font-weight: 500;
  color: #666;
  border-bottom: 1px solid #f0f0f0;
}

.table-row {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #f5f5f5;
  transition: background 0.2s;
}

.table-row:last-child {
  border-bottom: none;
}

.table-row:hover {
  background: #fafafa;
}

.col-rank {
  width: 50px;
  flex-shrink: 0;
  display: flex;
  justify-content: center;
}

.col-cover {
  width: 60px;
  flex-shrink: 0;
}

.col-title {
  flex: 1;
  padding: 0 12px;
}

.col-views, .col-likes, .col-comments {
  width: 80px;
  flex-shrink: 0;
  text-align: center;
  color: #666;
  font-size: 13px;
}

.rank-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: bold;
  background: #f0f0f0;
  color: #666;
}

.rank-badge.top3 {
  background: #fe2c55;
  color: white;
}

.cover-placeholder {
  width: 60px;
  height: 34px;
  background: #f0f0f0;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.cover-img {
  width: 60px;
  height: 34px;
  border-radius: 4px;
  object-fit: cover;
}

.title-text {
  font-size: 14px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: block;
}

@media (max-width: 1200px) {
  .charts-section {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }

  .charts-section {
    grid-template-columns: 1fr;
  }
}
</style>
