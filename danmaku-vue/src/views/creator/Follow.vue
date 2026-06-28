<template>
  <div class="follow-manage-page" v-loading="loading">
    <div class="page-header">
      <h2 class="page-title">关注管理</h2>
      <div class="header-actions">
        <el-select v-model="filterRelation" placeholder="关系筛选" class="filter-select" @change="handleFilter">
          <el-option label="全部" value="all" />
          <el-option label="互相关注" value="mutual" />
          <el-option label="单向关注" value="followed" />
        </el-select>
        <el-select v-model="sortBy" placeholder="排序方式" class="filter-select" @change="handleSort">
          <el-option label="关注时间" value="followTime" />
          <el-option label="作品数" value="worksCount" />
        </el-select>
        <el-select v-model="sortOrder" placeholder="排序" class="filter-select-sm" @change="handleSort">
          <el-option label="降序" value="desc" />
          <el-option label="升序" value="asc" />
        </el-select>
        <input
          type="text"
          class="search-input"
          placeholder="搜索用户名..."
          v-model="searchQuery"
          @input="handleSearch"
        />
        <button class="refresh-btn" @click="loadFollowList" title="刷新">
          <el-icon><Refresh /></el-icon>
        </button>
      </div>
    </div>

    <div class="stats-bar">
      <div class="stat-item">
        <span class="stat-label">关注总数</span>
        <span class="stat-value">{{ stats.total }}</span>
      </div>
      <div class="stat-item mutual">
        <span class="stat-label">互相关注</span>
        <span class="stat-value">{{ stats.mutual }}</span>
      </div>
      <div class="stat-item one-way">
        <span class="stat-label">单向关注</span>
        <span class="stat-value">{{ stats.oneWay }}</span>
      </div>
      <div class="stat-item active">
        <span class="stat-label">活跃UP主</span>
        <span class="stat-value">{{ stats.active }}</span>
      </div>
    </div>

    <div class="batch-bar" v-if="selectedIds.length > 0">
      <span class="batch-info">已选择 {{ selectedIds.length }} 位用户</span>
      <button class="batch-btn unfollow-batch-btn" @click="handleBatchUnfollow">批量取消关注</button>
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
          <div class="col-works">作品数</div>
          <div class="col-follow-time">关注时间</div>
          <div class="col-relation">关系</div>
          <div class="col-actions">操作</div>
        </div>
        <div class="table-body" v-if="paginatedData.length > 0">
          <div class="table-row" v-for="(follow, index) in paginatedData" :key="follow.id">
            <div class="col-check">
              <input type="checkbox" :value="follow.id" v-model="selectedIds" class="checkbox" />
            </div>
            <div class="col-rank">{{ (currentPage - 1) * pageSize + index + 1 }}</div>
            <div class="col-avatar">
              <div class="avatar-wrapper">
                <img v-if="follow.avatar" :src="follow.avatar" class="avatar-img" />
                <div v-else class="avatar-placeholder">{{ follow.username?.charAt(0) || 'U' }}</div>
                <div class="user-info">
                  <span class="username">{{ follow.username }}</span>
                  <span class="user-desc" v-if="follow.description">{{ follow.description }}</span>
                </div>
              </div>
            </div>
            <div class="col-works">
              <span class="works-count">{{ follow.worksCount ?? 0 }}</span>
            </div>
            <div class="col-follow-time">{{ formatTime(follow.followTime) }}</div>
            <div class="col-relation">
              <span class="relation-badge" :class="follow.relation">
                {{ relationMap[follow.relation] || '已关注' }}
              </span>
            </div>
            <div class="col-actions">
              <button class="action-btn visit-btn" @click="handleVisit(follow)">访问</button>
              <button class="action-btn unfollow-btn" @click="handleUnfollow(follow)">取消关注</button>
            </div>
          </div>
        </div>
        <div class="empty-state" v-else-if="!loading">
          <svg viewBox="0 0 24 24" width="64" height="64" fill="none" class="empty-icon">
            <path d="M15 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm-9-2V7H4v3H1v2h3v3h2v-3h3v-2H6zm9 4c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z" fill="#e0e0e0"/>
          </svg>
          <p class="empty-text">暂无关注数据</p>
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { followApi } from '@/services/followApi'

const router = useRouter()
const searchQuery = ref('')
const filterRelation = ref('all')
const sortBy = ref('followTime')
const sortOrder = ref('desc')
const currentPage = ref(1)
const pageSize = 10
const followList = ref([])
const loading = ref(false)
const selectedIds = ref([])

const relationMap = {
  followed: '已关注',
  mutual: '互相关注'
}

const stats = computed(() => ({
  total: followList.value.length,
  mutual: followList.value.filter(f => f.relation === 'mutual').length,
  oneWay: followList.value.filter(f => f.relation !== 'mutual').length,
  active: followList.value.filter(f => (f.worksCount ?? 0) > 10).length
}))

const filteredData = computed(() => {
  let list = [...followList.value]
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    list = list.filter(f =>
      f.username?.toLowerCase().includes(query) ||
      f.description?.toLowerCase().includes(query)
    )
  }
  if (filterRelation.value !== 'all') {
    list = list.filter(f => {
      if (filterRelation.value === 'mutual') return f.relation === 'mutual'
      return f.relation !== 'mutual'
    })
  }
  list.sort((a, b) => {
    let valA = a[sortBy.value]
    let valB = b[sortBy.value]
    if (sortBy.value === 'followTime') {
      valA = new Date(valA).getTime()
      valB = new Date(valB).getTime()
    }
    valA = valA ?? 0
    valB = valB ?? 0
    if (sortOrder.value === 'desc') {
      return valB - valA
    }
    return valA - valB
  })
  return list
})

const totalPages = computed(() => Math.ceil(filteredData.value.length / pageSize))

const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filteredData.value.slice(start, start + pageSize)
})

const isAllSelected = computed(() => {
  if (paginatedData.value.length === 0) return false
  return paginatedData.value.every(f => selectedIds.value.includes(f.id))
})

const toggleSelectAll = () => {
  if (isAllSelected.value) {
    const pageIds = paginatedData.value.map(f => f.id)
    selectedIds.value = selectedIds.value.filter(id => !pageIds.includes(id))
  } else {
    const pageIds = paginatedData.value.map(f => f.id)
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

const handleSort = () => {
  currentPage.value = 1
}

const handleVisit = (follow) => {
  router.push(`/user/${follow.userId}`)
}

const handleUnfollow = async (follow) => {
  try {
    await ElMessageBox.confirm(`确定要取消关注 ${follow.username} 吗？`, '取消关注', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await followApi.unfollowUser(follow.userId)
    const index = followList.value.findIndex(f => f.id === follow.id)
    if (index > -1) {
      followList.value.splice(index, 1)
    }
    selectedIds.value = selectedIds.value.filter(id => id !== follow.id)
    ElMessage.success(`已取消关注 ${follow.username}`)
  } catch (e) {
    console.error('取消关注失败', e)
    ElMessage.error('取消关注失败')
  }
}

const handleBatchUnfollow = async () => {
  try {
    await ElMessageBox.confirm(`确定要取消关注选中的 ${selectedIds.value.length} 位用户吗？`, '批量取消关注', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    const selectedFollows = followList.value.filter(f => selectedIds.value.includes(f.id))
    await Promise.all(selectedFollows.map(f => followApi.unfollowUser(f.userId)))
    followList.value = followList.value.filter(f => !selectedIds.value.includes(f.id))
    ElMessage.success(`已取消关注 ${selectedIds.value.length} 位用户`)
    selectedIds.value = []
  } catch (e) {
    console.error('批量取消关注失败', e)
    ElMessage.error('批量取消关注失败')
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

const loadFollowList = async () => {
  loading.value = true
  try {
    const res = await followApi.getFollowingListCreator()
    followList.value = Array.isArray(res) ? res : (res?.records || res?.list || [])
  } catch (e) {
    console.error('加载关注列表失败', e)
    ElMessage.error('加载关注列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadFollowList()
})
</script>

<style scoped>
.follow-manage-page {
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
  width: 120px;
}

.filter-select-sm {
  width: 90px;
}

.search-input {
  padding: 8px 16px;
  border: 1px solid var(--dy-border, #e0e0e0);
  border-radius: 8px;
  font-size: 13px;
  width: 200px;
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

.stat-item.mutual {
  background: var(--dy-color-success-bg);
}

.stat-item.one-way {
  background: var(--dy-color-info-bg);
}

.stat-item.active {
  background: var(--dy-color-warning-bg);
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

.stat-item.mutual .stat-value {
  color: var(--dy-color-success);
}

.stat-item.one-way .stat-value {
  color: var(--dy-color-info);
}

.stat-item.active .stat-value {
  color: var(--dy-color-warning);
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

.unfollow-batch-btn {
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
  overflow: hidden;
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
  width: 220px;
  flex-shrink: 0;
}

.avatar-wrapper {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar-img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.avatar-placeholder {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 600;
  font-size: 16px;
  flex-shrink: 0;
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.username {
  font-size: 14px;
  color: var(--dy-text-primary, #333);
  font-weight: 500;
}

.user-desc {
  font-size: 12px;
  color: var(--dy-text-muted);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.col-works {
  width: 80px;
  flex-shrink: 0;
  text-align: center;
}

.works-count {
  font-size: 13px;
  color: var(--dy-text-secondary);
  font-weight: 500;
}

.col-follow-time {
  width: 120px;
  flex-shrink: 0;
  text-align: center;
  color: var(--dy-text-secondary);
  font-size: 13px;
}

.col-relation {
  width: 100px;
  flex-shrink: 0;
  text-align: center;
}

.relation-badge {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.relation-badge.mutual {
  background: var(--dy-color-success-bg);
  color: var(--dy-color-success);
}

.relation-badge.followed {
  background: var(--dy-bg-hover);
  color: var(--dy-text-secondary);
}

.col-actions {
  width: 180px;
  flex-shrink: 0;
  display: flex;
  gap: 8px;
  justify-content: center;
}

.action-btn {
  padding: 6px 14px;
  border: none;
  border-radius: 6px;
  font-size: 12px;
  cursor: pointer;
  transition: opacity 0.2s;
  color: white;
}

.visit-btn {
  background: var(--dy-color-info);
}

.unfollow-btn {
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
