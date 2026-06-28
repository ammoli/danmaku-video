<template>
  <div class="fans-manage-page" v-loading="loading">
    <div class="page-header">
      <h2 class="page-title">粉丝管理</h2>
      <div class="header-actions">
        <el-select v-model="filterActivity" placeholder="活跃度" class="filter-select" @change="handleFilter">
          <el-option label="全部" value="all" />
          <el-option label="活跃粉丝" value="active" />
          <el-option label="普通粉丝" value="normal" />
          <el-option label="沉默粉丝" value="inactive" />
        </el-select>
        <el-select v-model="sortBy" placeholder="排序方式" class="filter-select" @change="handleSort">
          <el-option label="关注时间" value="followTime" />
          <el-option label="互动次数" value="interactions" />
          <el-option label="粉丝数" value="fansCount" />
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
        <button class="refresh-btn" @click="loadFansList" title="刷新">
          <el-icon><Refresh /></el-icon>
        </button>
      </div>
    </div>

    <div class="stats-bar">
      <div class="stat-item">
        <span class="stat-label">粉丝总数</span>
        <span class="stat-value">{{ stats.total }}</span>
      </div>
      <div class="stat-item today">
        <span class="stat-label">今日新增</span>
        <span class="stat-value">{{ stats.today }}</span>
      </div>
      <div class="stat-item active">
        <span class="stat-label">活跃粉丝</span>
        <span class="stat-value">{{ stats.active }}</span>
      </div>
      <div class="stat-item inactive">
        <span class="stat-label">沉默粉丝</span>
        <span class="stat-value">{{ stats.inactive }}</span>
      </div>
    </div>

    <div class="table-section">
      <div class="table-wrapper">
        <div class="table-header">
          <div class="col-rank">序号</div>
          <div class="col-avatar">用户</div>
          <div class="col-fans">粉丝数</div>
          <div class="col-follow-time">关注时间</div>
          <div class="col-interactions">互动次数</div>
          <div class="col-activity">活跃度</div>
          <div class="col-actions">操作</div>
        </div>
        <div class="table-body" v-if="paginatedData.length > 0">
          <div class="table-row" v-for="(fan, index) in paginatedData" :key="fan.id">
            <div class="col-rank">{{ (currentPage - 1) * pageSize + index + 1 }}</div>
            <div class="col-avatar">
              <div class="avatar-wrapper">
                <img v-if="fan.avatar" :src="fan.avatar" class="avatar-img" />
                <div v-else class="avatar-placeholder">{{ fan.username?.charAt(0) || 'U' }}</div>
                <div class="user-info">
                  <span class="username">{{ fan.username }}</span>
                  <span class="user-sign" v-if="fan.signature">{{ fan.signature }}</span>
                </div>
              </div>
            </div>
            <div class="col-fans">{{ fan.fansCount ?? '-' }}</div>
            <div class="col-follow-time">{{ formatTime(fan.followTime) }}</div>
            <div class="col-interactions">
              <span class="interaction-count" :class="getActivityLevel(fan.interactions)">{{ fan.interactions ?? 0 }}</span>
            </div>
            <div class="col-activity">
              <span class="activity-badge" :class="getActivityLevel(fan.interactions)">
                {{ getActivityLabel(fan.interactions) }}
              </span>
            </div>
            <div class="col-actions">
              <button class="action-btn view-btn" @click="handleView(fan)">详情</button>
              <button class="action-btn message-btn" @click="handleMessage(fan)">私信</button>
              <button class="action-btn remove-btn" @click="handleRemove(fan)">移除</button>
            </div>
          </div>
        </div>
        <div class="empty-state" v-else-if="!loading">
          <svg viewBox="0 0 24 24" width="64" height="64" fill="none" class="empty-icon">
            <path d="M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5z" fill="#e0e0e0"/>
          </svg>
          <p class="empty-text">暂无粉丝数据</p>
        </div>
      </div>

      <div class="pagination" v-if="filteredData.length > pageSize">
        <button class="page-btn" :disabled="currentPage === 1" @click="currentPage--">上一页</button>
        <span class="page-info">第 {{ currentPage }} / {{ totalPages }} 页 (共 {{ filteredData.length }} 条)</span>
        <button class="page-btn" :disabled="currentPage === totalPages" @click="currentPage++">下一页</button>
      </div>
    </div>

    <div class="view-dialog" v-if="viewingFan" @click.self="viewingFan = null">
      <div class="dialog-content">
        <h3 class="dialog-title">粉丝详情</h3>
        <div class="dialog-body">
          <div class="detail-header">
            <img v-if="viewingFan.avatar" :src="viewingFan.avatar" class="detail-avatar" />
            <div v-else class="detail-avatar-placeholder">{{ viewingFan.username?.charAt(0) || 'U' }}</div>
            <div class="detail-user-info">
              <span class="detail-username">{{ viewingFan.username }}</span>
              <span class="detail-signature" v-if="viewingFan.signature">{{ viewingFan.signature }}</span>
            </div>
          </div>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="detail-label">关注时间</span>
              <span class="detail-value">{{ formatTime(viewingFan.followTime) }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">互动次数</span>
              <span class="detail-value">{{ viewingFan.interactions ?? 0 }} 次</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">粉丝数</span>
              <span class="detail-value">{{ viewingFan.fansCount ?? '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">活跃度</span>
              <span class="detail-value">
                <span class="activity-badge" :class="getActivityLevel(viewingFan.interactions)">
                  {{ getActivityLabel(viewingFan.interactions) }}
                </span>
              </span>
            </div>
          </div>
          <div class="detail-section" v-if="viewingFan.lastComment">
            <span class="detail-section-title">最近互动</span>
            <p class="detail-comment">{{ viewingFan.lastComment }}</p>
          </div>
        </div>
        <div class="dialog-footer">
          <button class="dialog-btn message-dialog-btn" @click="handleMessage(viewingFan); viewingFan = null">发私信</button>
          <button class="dialog-btn close-btn" @click="viewingFan = null">关闭</button>
        </div>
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
const filterActivity = ref('all')
const sortBy = ref('followTime')
const sortOrder = ref('desc')
const currentPage = ref(1)
const pageSize = 10
const fansList = ref([])
const viewingFan = ref(null)
const loading = ref(false)

const getActivityLevel = (interactions) => {
  const count = interactions ?? 0
  if (count > 10) return 'active'
  if (count > 3) return 'normal'
  return 'inactive'
}

const getActivityLabel = (interactions) => {
  const count = interactions ?? 0
  if (count > 10) return '活跃'
  if (count > 3) return '普通'
  return '沉默'
}

const stats = computed(() => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return {
    total: fansList.value.length,
    today: fansList.value.filter(f => new Date(f.followTime) >= today).length,
    active: fansList.value.filter(f => (f.interactions ?? 0) > 10).length,
    inactive: fansList.value.filter(f => (f.interactions ?? 0) <= 3).length
  }
})

const filteredData = computed(() => {
  let list = [...fansList.value]
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    list = list.filter(fan => fan.username?.toLowerCase().includes(query))
  }
  if (filterActivity.value !== 'all') {
    list = list.filter(f => getActivityLevel(f.interactions) === filterActivity.value)
  }
  list.sort((a, b) => {
    let valA = a[sortBy.value]
    let valB = b[sortBy.value]
    if (sortBy.value === 'followTime') {
      valA = new Date(valA).getTime()
      valB = new Date(valB).getTime()
    }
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

const handleSearch = () => {
  currentPage.value = 1
}

const handleFilter = () => {
  currentPage.value = 1
}

const handleSort = () => {
  currentPage.value = 1
}

const handleView = (fan) => {
  viewingFan.value = fan
}

const handleMessage = (fan) => {
  router.push({ path: '/creator/messages', query: { userId: fan.id, username: fan.username } })
}

const handleRemove = async (fan) => {
  try {
    await ElMessageBox.confirm(`确定要移除粉丝 ${fan.username} 吗？移除后对方将不再关注你。`, '移除粉丝', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await followApi.removeFollower(fan.id)
    const index = fansList.value.findIndex(f => f.id === fan.id)
    if (index > -1) {
      fansList.value.splice(index, 1)
    }
    ElMessage.success('已移除粉丝')
  } catch (e) {
    console.error('移除粉丝失败', e)
    ElMessage.error('移除粉丝失败')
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

const loadFansList = async () => {
  loading.value = true
  try {
    const res = await followApi.getFollowersListCreator()
    fansList.value = Array.isArray(res) ? res : (res?.records || res?.list || [])
  } catch (e) {
    console.error('加载粉丝列表失败', e)
    ElMessage.error('加载粉丝列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadFansList()
})
</script>

<style scoped>
.fans-manage-page {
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

.stat-item.today {
  background: var(--dy-color-info-bg);
}

.stat-item.active {
  background: var(--dy-color-success-bg);
}

.stat-item.inactive {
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

.stat-item.today .stat-value {
  color: var(--dy-color-info);
}

.stat-item.active .stat-value {
  color: var(--dy-color-success);
}

.stat-item.inactive .stat-value {
  color: var(--dy-color-warning);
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

.col-rank {
  width: 50px;
  flex-shrink: 0;
  text-align: center;
  color: var(--dy-text-muted);
  font-size: 12px;
}

.col-avatar {
  width: 200px;
  flex-shrink: 0;
}

.avatar-wrapper {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar-img {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.avatar-placeholder {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 600;
  font-size: 14px;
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
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-sign {
  font-size: 11px;
  color: var(--dy-text-muted);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.col-fans {
  width: 80px;
  flex-shrink: 0;
  text-align: center;
  color: var(--dy-text-secondary);
  font-size: 13px;
}

.col-follow-time {
  width: 120px;
  flex-shrink: 0;
  text-align: center;
  color: var(--dy-text-secondary);
  font-size: 13px;
}

.col-interactions {
  width: 80px;
  flex-shrink: 0;
  text-align: center;
}

.interaction-count {
  font-size: 13px;
  font-weight: 500;
}

.interaction-count.active {
  color: var(--dy-color-success);
}

.interaction-count.normal {
  color: var(--dy-color-info);
}

.interaction-count.inactive {
  color: var(--dy-text-muted);
}

.col-activity {
  width: 80px;
  flex-shrink: 0;
  text-align: center;
}

.activity-badge {
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: 500;
}

.activity-badge.active {
  background: var(--dy-color-success-bg);
  color: var(--dy-color-success);
}

.activity-badge.normal {
  background: var(--dy-color-info-bg);
  color: var(--dy-color-info);
}

.activity-badge.inactive {
  background: var(--dy-bg-secondary);
  color: var(--dy-text-muted);
}

.col-actions {
  width: 180px;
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

.view-btn {
  background: var(--dy-color-info);
}

.message-btn {
  background: #722ed1;
}

.remove-btn {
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

.view-dialog {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.dialog-content {
  background: var(--dy-bg-card, #fff);
  border-radius: 12px;
  padding: 24px;
  width: 90%;
  max-width: 500px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.dialog-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--dy-text-primary, #333);
  margin: 0 0 20px;
}

.dialog-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.detail-avatar {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.detail-avatar-placeholder {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 600;
  font-size: 22px;
  flex-shrink: 0;
}

.detail-user-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.detail-username {
  font-size: 18px;
  font-weight: 600;
  color: var(--dy-text-primary, #333);
}

.detail-signature {
  font-size: 13px;
  color: var(--dy-text-muted);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 10px;
  background: var(--dy-bg-secondary);
  border-radius: 8px;
}

.detail-label {
  font-size: 12px;
  color: var(--dy-text-secondary, #666);
}

.detail-value {
  font-size: 14px;
  color: var(--dy-text-primary, #333);
  font-weight: 500;
}

.detail-section {
  padding: 12px;
  background: var(--dy-bg-secondary);
  border-radius: 8px;
}

.detail-section-title {
  font-size: 12px;
  color: var(--dy-text-secondary, #666);
  display: block;
  margin-bottom: 6px;
}

.detail-comment {
  font-size: 13px;
  color: var(--dy-text-primary, #333);
  line-height: 1.5;
  margin: 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.dialog-btn {
  padding: 8px 20px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.message-dialog-btn {
  background: #722ed1;
  color: white;
}

.message-dialog-btn:hover {
  background: #531dab;
}

.close-btn {
  background: var(--dy-bg-secondary, #f0f0f0);
  color: var(--dy-text-primary, #333);
}

.close-btn:hover {
  background: var(--dy-border-strong);
}
</style>
