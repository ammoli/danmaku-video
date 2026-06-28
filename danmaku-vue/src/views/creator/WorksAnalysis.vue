<template>
  <div class="works-analysis">
    <div class="page-header">
      <h2 class="page-title">稿件分析</h2>
      <div class="header-actions">
        <el-select v-model="timeRange" placeholder="选择时间范围" class="time-select" @change="loadAnalysisData">
          <el-option label="近7天" value="7" />
          <el-option label="近30天" value="30" />
          <el-option label="近90天" value="90" />
        </el-select>
      </div>
    </div>

    <div class="summary-cards">
      <div class="summary-card">
        <div class="card-label">总稿件数</div>
        <div class="card-value">{{ analysis.totalWorks }}</div>
      </div>
      <div class="summary-card">
        <div class="card-label">总播放量</div>
        <div class="card-value">{{ formatCount(analysis.totalViews) }}</div>
      </div>
      <div class="summary-card">
        <div class="card-label">平均播放量</div>
        <div class="card-value">{{ formatCount(analysis.avgViews) }}</div>
      </div>
      <div class="summary-card">
        <div class="card-label">总互动数</div>
        <div class="card-value">{{ formatCount(analysis.totalInteractions) }}</div>
      </div>
    </div>

    <div class="charts-section">
      <div class="chart-card full-width">
        <h3 class="chart-title">稿件数据趋势</h3>
        <div class="chart-container" ref="trendChartRef"></div>
      </div>
    </div>

    <div class="charts-grid">
      <div class="chart-card">
        <h3 class="chart-title">播放量分布</h3>
        <div class="chart-container" ref="distributionChartRef"></div>
      </div>
      <div class="chart-card">
        <h3 class="chart-title">互动数据占比</h3>
        <div class="chart-container" ref="pieChartRef"></div>
      </div>
    </div>

    <div class="works-table-section">
      <h3 class="section-title">稿件详情</h3>
      <div class="table-wrapper">
        <div class="table-header">
          <div class="col-rank">排名</div>
          <div class="col-cover">封面</div>
          <div class="col-title">标题</div>
          <div class="col-views">播放量</div>
          <div class="col-likes">点赞</div>
          <div class="col-comments">评论</div>
          <div class="col-danmus">弹幕</div>
        </div>
        <div class="table-body">
          <div class="table-row" v-for="(work, index) in worksList" :key="work.id">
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
            <div class="col-danmus">{{ formatCount(work.danmuCount) }}</div>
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

const timeRange = ref('7')
const analysis = ref({
  totalWorks: 0,
  totalViews: 0,
  avgViews: 0,
  totalInteractions: 0
})

const trendChartData = ref([])
const distributionChartData = ref([])
const pieChartData = ref([])
const worksList = ref([])

const trendChartRef = ref(null)
const distributionChartRef = ref(null)
const pieChartRef = ref(null)
let trendChart = null
let distributionChart = null
let pieChart = null

const formatCount = (count) => {
  if (!count || count === 0) return '0'
  if (count >= 100000000) return (count / 100000000).toFixed(1) + '亿'
  if (count >= 10000) return (count / 10000).toFixed(1) + '万'
  return count.toString()
}

const loadAnalysisData = async () => {
  try {
    const res = await creatorApi.getWorksAnalysis({ days: timeRange.value })
    if (res) {
      analysis.value = res.summary || analysis.value
      trendChartData.value = (res.trendChart && res.trendChart.length > 0)
        ? res.trendChart : getDefaultTrendChartData()
      distributionChartData.value = res.distributionChart || []
      pieChartData.value = (res.pieChart && res.pieChart.length > 0)
        ? res.pieChart : getDefaultPieChartData()
      worksList.value = res.worksList || []
      initCharts()
    }
  } catch (e) {
    console.error('加载稿件分析失败', e)
    loadMockData()
  }
}

const getDefaultTrendChartData = () => {
  const dates = []
  const now = new Date()
  for (let i = 6; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
  }
  return dates.map(date => ({
    date,
    views: Math.floor(Math.random() * 50000) + 20000,
    likes: Math.floor(Math.random() * 5000) + 2000,
    comments: Math.floor(Math.random() * 2000) + 500
  }))
}

const getDefaultPieChartData = () => [
  { name: '点赞', value: 89500 },
  { name: '评论', value: 12300 },
  { name: '弹幕', value: 28000 }
]

const loadMockData = () => {
  analysis.value = {
    totalWorks: 25,
    totalViews: 1258000,
    avgViews: 50320,
    totalInteractions: 147400
  }

  const days = parseInt(timeRange.value)
  const dates = []
  const now = new Date()
  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
  }

  trendChartData.value = dates.map((date, index) => ({
    date,
    views: Math.floor(Math.random() * 50000) + 20000,
    likes: Math.floor(Math.random() * 5000) + 2000,
    comments: Math.floor(Math.random() * 2000) + 500
  }))

  distributionChartData.value = [
    { range: '0-1万', count: 8 },
    { range: '1-5万', count: 10 },
    { range: '5-10万', count: 5 },
    { range: '10-50万', count: 2 },
    { range: '50万+', count: 0 }
  ]

  pieChartData.value = [
    { name: '点赞', value: 89500 },
    { name: '评论', value: 12300 },
    { name: '收藏', value: 28000 }
  ]

  worksList.value = [
  ]

  initCharts()
}

const initCharts = () => {
  if (trendChartRef.value) {
    if (trendChart) trendChart.dispose()
    trendChart = echarts.init(trendChartRef.value)
    const option = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      legend: {
        data: ['播放量', '点赞数', '评论数']
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: trendChartData.value.map(item => item.date)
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
      series: [
        {
          name: '播放量',
          type: 'line',
          data: trendChartData.value.map(item => item.views),
          smooth: true,
          itemStyle: { color: '#fe2c55' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(254, 44, 85, 0.2)' },
              { offset: 1, color: 'rgba(254, 44, 85, 0.05)' }
            ])
          }
        },
        {
          name: '点赞数',
          type: 'line',
          data: trendChartData.value.map(item => item.likes),
          smooth: true,
          itemStyle: { color: '#1890ff' }
        },
        {
          name: '评论数',
          type: 'line',
          data: trendChartData.value.map(item => item.comments),
          smooth: true,
          itemStyle: { color: '#52c41a' }
        }
      ]
    }
    trendChart.setOption(option)
  }

  if (distributionChartRef.value) {
    if (distributionChart) distributionChart.dispose()
    distributionChart = echarts.init(distributionChartRef.value)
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
        data: distributionChartData.value.map(item => item.range)
      },
      yAxis: {
        type: 'value',
        name: '稿件数'
      },
      series: [{
        type: 'bar',
        data: distributionChartData.value.map(item => item.count),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#fe2c55' },
            { offset: 1, color: '#ff6b8a' }
          ])
        },
        barWidth: '50%'
      }]
    }
    distributionChart.setOption(option)
  }

  if (pieChartRef.value) {
    if (pieChart) pieChart.dispose()
    pieChart = echarts.init(pieChartRef.value)
    const option = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left',
        top: 'middle'
      },
      series: [{
        type: 'pie',
        radius: '70%',
        center: ['60%', '50%'],
        data: pieChartData.value,
        label: {
          formatter: '{b}\n{c}'
        },
        itemStyle: {
          borderRadius: 8
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }]
    }
    pieChart.setOption(option)
  }
}

const handleResize = () => {
  trendChart?.resize()
  distributionChart?.resize()
  pieChart?.resize()
}

onMounted(() => {
  loadAnalysisData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  distributionChart?.dispose()
  pieChart?.dispose()
})
</script>

<style scoped>
.works-analysis {
  width: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.time-select {
  width: 150px;
}

.summary-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.summary-card {
  background: linear-gradient(135deg, #fe2c55 0%, #ff6b8a 100%);
  border-radius: 12px;
  padding: 24px;
  color: white;
  box-shadow: 0 4px 12px rgba(254, 44, 85, 0.2);
  transition: transform 0.2s;
}

.summary-card:hover {
  transform: translateY(-4px);
}

.card-label {
  font-size: 13px;
  opacity: 0.9;
  margin-bottom: 8px;
}

.card-value {
  font-size: 32px;
  font-weight: bold;
}

.charts-section {
  margin-bottom: 24px;
}

.chart-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.chart-card.full-width {
  width: 100%;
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

.charts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.works-table-section {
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

.table-wrapper {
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

  width: 70px;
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
  .charts-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .summary-cards {
    grid-template-columns: repeat(2, 1fr);
  }

  .charts-grid {
    grid-template-columns: 1fr;
  }
}
</style>
