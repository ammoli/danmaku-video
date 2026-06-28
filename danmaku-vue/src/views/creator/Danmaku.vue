<template>
  <div class="danmaku-manage-page" v-loading="loading">
    <div class="page-header">
      <h2 class="page-title">弹幕管理</h2>
      <div class="header-actions">
        <el-select v-model="filterType" placeholder="类型筛选" class="filter-select" @change="handleFilter">
          <el-option label="全部" value="all" />
          <el-option label="正常" value="normal" />
          <el-option label="已屏蔽" value="blocked" />
        </el-select>
        <el-select v-model="filterVideo" placeholder="视频筛选" class="filter-select" @change="handleFilter">
          <el-option label="全部视频" value="all" />
          <el-option v-for="video in videoList" :key="video.id" :label="video.title" :value="video.id" />
        </el-select>
        <input
          type="text"
          class="search-input"
          placeholder="搜索用户名或弹幕内容..."
          v-model="searchQuery"
          @input="handleSearch"
        />
        <button class="refresh-btn" @click="loadDanmakuList" title="刷新">
          <el-icon><Refresh /></el-icon>
        </button>
      </div>
    </div>

    <div class="stats-bar">
      <div class="stat-item">
        <span class="stat-label">总弹幕数</span>
        <span class="stat-value">{{ stats.total }}</span>
      </div>
      <div class="stat-item normal">
        <span class="stat-label">正常</span>
        <span class="stat-value">{{ stats.normal }}</span>
      </div>
      <div class="stat-item blocked">
        <span class="stat-label">已屏蔽</span>
        <span class="stat-value">{{ stats.blocked }}</span>
      </div>
      <div class="stat-item today">
        <span class="stat-label">今日新增</span>
        <span class="stat-value">{{ stats.today }}</span>
      </div>
    </div>

    <div class="batch-bar" v-if="selectedIds.length > 0">
      <span class="batch-info">已选择 {{ selectedIds.length }} 条弹幕</span>
      <button class="batch-btn block-batch-btn" @click="handleBatchBlock">批量屏蔽</button>
      <button class="batch-btn unblock-batch-btn" @click="handleBatchUnblock">批量取消屏蔽</button>
      <button class="batch-btn delete-batch-btn" @click="handleBatchDelete">批量删除</button>
      <button class="batch-btn cancel-batch-btn" @click="selectedIds = []">取消选择</button>
    </div>

    <div class="table-section">
      <div class="table-wrapper">
        <div class="table-header">
          <div class="col-check">
            <input type="checkbox" :checked="isAllSelected" @change="toggleSelectAll" class="checkbox" />
          </div>
          <div class="col-rank">序号</div>
          <div class="col-avatar">用户</div>
          <div class="col-video">关联视频</div>
          <div class="col-time-point">时间点</div>
          <div class="col-content">弹幕内容</div>
          <div class="col-type">类型</div>
          <div class="col-time">发送时间</div>
          <div class="col-status">状态</div>
          <div class="col-actions">操作</div>
        </div>
        <div class="table-body" v-if="paginatedData.length > 0">
          <div class="table-row" v-for="(danmaku, index) in paginatedData" :key="danmaku.id">
            <div class="col-check">
              <input type="checkbox" :value="danmaku.id" v-model="selectedIds" class="checkbox" />
            </div>
            <div class="col-rank">{{ (currentPage - 1) * pageSize + index + 1 }}</div>
            <div class="col-avatar">
              <div class="avatar-wrapper">
                <div class="avatar-placeholder">{{ danmaku.username?.charAt(0) || 'U' }}</div>
                <span class="username">{{ danmaku.username }}</span>
              </div>
            </div>
            <div class="col-video">
              <span class="video-title" :title="danmaku.videoTitle">{{ danmaku.videoTitle }}</span>
            </div>
            <div class="col-time-point">
              <span class="time-point">{{ formatDanmakuTime(danmaku.timePoint) }}</span>
            </div>
            <div class="col-content">
              <span class="content-text" :class="{ 'blocked-content': danmaku.status === 'blocked' }">{{ danmaku.content }}</span>
            </div>
            <div class="col-type">
              <span class="type-tag" :class="danmaku.type">{{ typeMap[danmaku.type] }}</span>
            </div>
            <div class="col-time">{{ formatTime(danmaku.sendTime) }}</div>
            <div class="col-status">
              <span class="status-badge" :class="danmaku.status">
                {{ statusMap[danmaku.status] }}
              </span>
            </div>
            <div class="col-actions">
              <template v-if="danmaku.status === 'normal'">
                <button class="action-btn block-btn" @click="handleBlock(danmaku)">屏蔽</button>
              </template>
              <template v-else>
                <button class="action-btn unblock-btn" @click="handleUnblock(danmaku)">取消屏蔽</button>
              </template>
              <button class="action-btn delete-btn" @click="handleDelete(danmaku)">删除</button>
            </div>
          </div>
        </div>
        <div class="empty-state" v-else-if="!loading">
          <svg viewBox="0 0 24 24" width="64" height="64" fill="none" class="empty-icon">
            <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" stroke="#e0e0e0" stroke-width="2" fill="none"/>
          </svg>
          <p class="empty-text">暂无弹幕数据</p>
        </div>
      </div>

      <div class="pagination" v-if="filteredData.length > pageSize">
        <button class="page-btn" :disabled="currentPage === 1" @click="currentPage--">上一页</button>
        <span class="page-info">第 {{ currentPage }} / {{ totalPages }} 页 (共 {{ filteredData.length }} 条)</span>
        <button class="page-btn" :disabled="currentPage === totalPages" @click="currentPage++">下一页</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { danmakuApi } from '@/services/danmakuApi'
import { videoApi } from '@/services/videoApi'

const searchQuery = ref('')
const filterType = ref('all')
const filterVideo = ref('all')
const currentPage = ref(1)
const pageSize = 10
const danmakuList = ref([])
const videoList = ref([])
const loading = ref(false)
const selectedIds = ref([])

const typeMap = {
  scroll: '滚动',
  top: '顶部',
  bottom: '底部'
}

const statusMap = {
  normal: '正常',
  blocked: '已屏蔽'
}

const stats = computed(() => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return {
    total: danmakuList.value.length,
    normal: danmakuList.value.filter(d => d.status === 'normal').length,
    blocked: danmakuList.value.filter(d => d.status === 'blocked').length,
    today: danmakuList.value.filter(d => new Date(d.sendTime) >= today).length
  }
})

const filteredData = computed(() => {
  let list = danmakuList.value
  if (filterType.value !== 'all') {
    list = list.filter(d => d.status === filterType.value)
  }
  if (filterVideo.value !== 'all') {
    list = list.filter(d => d.videoId === filterVideo.value)
  }
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    list = list.filter(d =>
      d.username?.toLowerCase().includes(query) ||
      d.content?.toLowerCase().includes(query) ||
      d.videoTitle?.toLowerCase().includes(query)
    )
  }
  return list
})

const totalPages = computed(() => Math.ceil(filteredData.value.length / pageSize))

const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filteredData.value.slice(start, start + pageSize)
})

const isAllSelected = computed(() => {
  if (paginatedData.value.length === 0) return false
  return paginatedData.value.every(d => selectedIds.value.includes(d.id))
})

const toggleSelectAll = () => {
  if (isAllSelected.value) {
    const pageIds = paginatedData.value.map(d => d.id)
    selectedIds.value = selectedIds.value.filter(id => !pageIds.includes(id))
  } else {
    const pageIds = paginatedData.value.map(d => d.id)
    const existing = new Set(selectedIds.value)
    pageIds.forEach(id => existing.add(id))
    selectedIds.value = [...existing]
  }
}

const handleSearch = () => {
  currentPage.value = 1
}

const handleFilter = () => {
  currentPage.value = 1
}

const handleBlock = async (danmaku) => {
  try {
    await danmakuApi.blockDanmaku(danmaku.id)
    danmaku.status = 'blocked'
    ElMessage.success('已屏蔽该弹幕')
  } catch (e) {
    console.error('屏蔽弹幕失败', e)
    ElMessage.error('屏蔽弹幕失败')
  }
}

const handleUnblock = async (danmaku) => {
  try {
    await danmakuApi.unblockDanmaku(danmaku.id)
    danmaku.status = 'normal'
    ElMessage.success('已取消屏蔽')
  } catch (e) {
    console.error('取消屏蔽失败', e)
    ElMessage.error('取消屏蔽失败')
  }
}

const handleDelete = async (danmaku) => {
  try {
    await ElMessageBox.confirm('确定要删除这条弹幕吗？此操作不可恢复。', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await danmakuApi.deleteDanmaku(danmaku.id)
    const index = danmakuList.value.findIndex(d => d.id === danmaku.id)
    if (index > -1) {
      danmakuList.value.splice(index, 1)
    }
    selectedIds.value = selectedIds.value.filter(id => id !== danmaku.id)
    ElMessage.success('已删除弹幕')
  } catch (e) {
    console.error('删除弹幕失败', e)
    ElMessage.error('删除弹幕失败')
  }
}

const handleBatchBlock = async () => {
  try {
    await ElMessageBox.confirm(`确定要屏蔽选中的 ${selectedIds.value.length} 条弹幕吗？`, '批量屏蔽', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await Promise.all(selectedIds.value.map(id => danmakuApi.blockDanmaku(id)))
    danmakuList.value.forEach(d => {
      if (selectedIds.value.includes(d.id)) {
        d.status = 'blocked'
      }
    })
    ElMessage.success(`已屏蔽 ${selectedIds.value.length} 条弹幕`)
    selectedIds.value = []
  } catch (e) {
    console.error('批量屏蔽失败', e)
    ElMessage.error('批量屏蔽失败')
  }
}

const handleBatchUnblock = async () => {
  try {
    await ElMessageBox.confirm(`确定要取消屏蔽选中的 ${selectedIds.value.length} 条弹幕吗？`, '批量取消屏蔽', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await Promise.all(selectedIds.value.map(id => danmakuApi.unblockDanmaku(id)))
    danmakuList.value.forEach(d => {
      if (selectedIds.value.includes(d.id)) {
        d.status = 'normal'
      }
    })
    ElMessage.success(`已取消屏蔽 ${selectedIds.value.length} 条弹幕`)
    selectedIds.value = []
  } catch (e) {
    console.error('批量取消屏蔽失败', e)
    ElMessage.error('批量取消屏蔽失败')
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 条弹幕吗？此操作不可恢复。`, '批量删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await Promise.all(selectedIds.value.map(id => danmakuApi.deleteDanmaku(id)))
    danmakuList.value = danmakuList.value.filter(d => !selectedIds.value.includes(d.id))
    ElMessage.success(`已删除 ${selectedIds.value.length} 条弹幕`)
    selectedIds.value = []
  } catch (e) {
    console.error('批量删除失败', e)
    ElMessage.error('批量删除失败')
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`

  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const formatDanmakuTime = (seconds) => {
  if (!seconds && seconds !== 0) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
}

const loadVideoList = async () => {
  try {
    const res = await videoApi.getMyVideos()
    videoList.value = Array.isArray(res) ? res : (res?.records || res?.list || [])
  } catch (e) {
    console.error('加载视频列表失败', e)
  }
}

const loadDanmakuList = async () => {
  loading.value = true
  try {
    const params = {}
    if (filterVideo.value !== 'all') {
      params.videoId = filterVideo.value
    }
    const res = await danmakuApi.getCreatorDanmaku(params)
    danmakuList.value = Array.isArray(res) ? res : (res?.records || res?.list || [])
  } catch (e) {
    console.error('加载弹幕列表失败', e)
    ElMessage.error('加载弹幕列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadVideoList()
  loadDanmakuList()
})
</script>

<style scoped>
.danmaku-manage-page {
  padding: 24px;
  background: var(--dy-bg-primary, #f5f5f5);
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--dy-text-primary, #333);
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.filter-select {
  width: 130px;
}

.search-input {
  padding: 8px 16px;
  border: 1px solid var(--dy-border, #e0e0e0);
  border-radius: 8px;
  font-size: 13px;
  width: 250px;
  outline: none;
  background: var(--dy-bg-card, #fff);
  color: var(--dy-text-primary, #333);
}

.search-input:focus {
  border-color: var(--dy-accent, #e63946);
}

.refresh-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border: 1px solid var(--dy-border, #e0e0e0);
  border-radius: 8px;
  background: var(--dy-bg-card, #fff);
  cursor: pointer;
  transition: all 0.2s;
  color: var(--dy-text-secondary, #666);
}

.refresh-btn:hover {
  border-color: var(--dy-accent, #e63946);
  color: var(--dy-accent, #e63946);
}

.stats-bar {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  padding: 16px;
  background: var(--dy-bg-card, #fff);
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 24px;
  background: var(--dy-bg-secondary);
  border-radius: 8px;
  flex: 1;
}

.stat-item.normal {
  background: var(--dy-color-success-bg);
}

.stat-item.blocked {
  background: var(--dy-color-danger-bg);
}

.stat-item.today {
  background: var(--dy-color-info-bg);
}

.stat-label {
  font-size: 12px;
  color: var(--dy-text-secondary, #666);
  margin-bottom: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: var(--dy-text-primary, #333);
}

.stat-item.normal .stat-value {
  color: var(--dy-color-success);
}

.stat-item.blocked .stat-value {
  color: var(--dy-color-danger);
}

.stat-item.today .stat-value {
  color: var(--dy-color-info);
}

.batch-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  padding: 12px 16px;
  background: var(--dy-color-info-bg);
  border-radius: 8px;
  border: 1px solid var(--dy-color-info-border);
}

.batch-info {
  font-size: 13px;
  color: var(--dy-color-info);
  font-weight: 500;
  margin-right: auto;
}

.batch-btn {
  padding: 6px 14px;
  border: none;
  border-radius: 6px;
  font-size: 12px;
  cursor: pointer;
  transition: opacity 0.2s;
  color: white;
}

.block-batch-btn {
  background: var(--dy-color-warning);
}

.unblock-batch-btn {
  background: var(--dy-color-success);
}

.delete-batch-btn {
  background: var(--dy-color-danger);
}

.cancel-batch-btn {
  background: var(--dy-border-strong);
}

.batch-btn:hover {
  opacity: 0.8;
}

.table-section {
  background: var(--dy-bg-card, #fff);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.table-wrapper {
  border-radius: 8px;
  overflow-x: auto;
}

.table-header {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: var(--dy-bg-secondary);
  font-size: 13px;
  font-weight: 500;
  color: var(--dy-text-secondary);
  border-bottom: 1px solid #f0f0f0;
  min-width: 960px;
}

.table-row {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #f5f5f5;
  transition: background 0.2s;
  min-width: 960px;
}

.table-row:last-child {
  border-bottom: none;
}

.table-row:hover {
  background: var(--dy-bg-secondary);
}

.col-check {
  width: 40px;
  flex-shrink: 0;
  display: flex;
  justify-content: center;
}

.checkbox {
  width: 16px;
  height: 16px;
  cursor: pointer;
  accent-color: var(--dy-accent, #e63946);
}

.col-rank {
  width: 50px;
  flex-shrink: 0;
  text-align: center;
  color: var(--dy-text-muted);
  font-size: 12px;
}

.col-avatar {
  width: 110px;
  flex-shrink: 0;
}

.avatar-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.avatar-placeholder {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 600;
  font-size: 11px;
  flex-shrink: 0;
}

.username {
  font-size: 12px;
  color: var(--dy-text-primary, #333);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.col-video {
  width: 140px;
  flex-shrink: 0;
}

.video-title {
  font-size: 12px;
  color: var(--dy-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: block;
}

.col-time-point {
  width: 60px;
  flex-shrink: 0;
  text-align: center;
}

.time-point {
  font-size: 12px;
  color: var(--dy-color-info);
  font-family: monospace;
  background: var(--dy-color-info-bg);
  padding: 2px 6px;
  border-radius: 4px;
}

.col-content {
  flex: 1;
  padding: 0 12px;
  min-width: 150px;
}

.content-text {
  font-size: 13px;
  color: var(--dy-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: block;
}

.blocked-content {
  text-decoration: line-through;
  color: var(--dy-text-muted);
}

.col-type {
  width: 60px;
  flex-shrink: 0;
  text-align: center;
}

.type-tag {
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 4px;
  background: var(--dy-bg-secondary);
  color: var(--dy-text-secondary);
}

.type-tag.scroll {
  background: var(--dy-color-info-bg);
  color: var(--dy-color-info);
}

.type-tag.top {
  background: var(--dy-color-success-bg);
  color: var(--dy-color-success);
}

.type-tag.bottom {
  background: var(--dy-color-warning-bg);
  color: var(--dy-color-warning);
}

.col-time {
  width: 90px;
  flex-shrink: 0;
  text-align: center;
  color: var(--dy-text-muted);
  font-size: 12px;
}

.col-status {
  width: 70px;
  flex-shrink: 0;
  text-align: center;
}

.status-badge {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 500;
}

.status-badge.normal {
  background: var(--dy-color-success-bg);
  color: var(--dy-color-success);
}

.status-badge.blocked {
  background: var(--dy-color-danger-bg);
  color: var(--dy-color-danger);
}

.col-actions {
  width: 140px;
  flex-shrink: 0;
  display: flex;
  gap: 6px;
  justify-content: center;
}

.action-btn {
  padding: 4px 10px;
  border: none;
  border-radius: 4px;
  font-size: 11px;
  cursor: pointer;
  transition: opacity 0.2s;
  color: white;
}

.block-btn {
  background: var(--dy-color-warning);
}

.unblock-btn {
  background: var(--dy-color-success);
}

.delete-btn {
  background: var(--dy-color-danger);
}

.action-btn:hover {
  opacity: 0.8;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
}

.empty-icon {
  margin-bottom: 16px;
  opacity: 0.6;
}

.empty-text {
  font-size: 16px;
  color: var(--dy-text-secondary, #666);
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.page-btn {
  padding: 6px 16px;
  background: var(--dy-bg-card, #fff);
  border: 1px solid var(--dy-border, #e0e0e0);
  border-radius: 6px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
  color: var(--dy-text-primary, #333);
}

.page-btn:hover:not(:disabled) {
  border-color: var(--dy-accent, #e63946);
  color: var(--dy-accent, #e63946);
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  font-size: 13px;
  color: var(--dy-text-secondary, #666);
}
</style>
