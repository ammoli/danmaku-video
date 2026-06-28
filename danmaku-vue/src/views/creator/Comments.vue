<template>
  <div class="comments-page" v-loading="loading">
    <div class="page-header">
      <h2 class="page-title">评论管理</h2>
      <div class="header-actions">
        <el-select v-model="filterStatus" placeholder="状态筛选" class="filter-select" @change="handleFilter">
          <el-option label="全部" value="all" />
          <el-option label="待审核" value="pending" />
          <el-option label="已通过" value="approved" />
          <el-option label="已拒绝" value="rejected" />
        </el-select>
        <input
          type="text"
          class="search-input"
          placeholder="搜索评论内容或用户名..."
          v-model="searchQuery"
          @input="handleSearch"
        />
        <button class="refresh-btn" @click="loadCommentsList" title="刷新">
          <el-icon><Refresh /></el-icon>
        </button>
      </div>
    </div>

    <div class="stats-bar">
      <div class="stat-item">
        <span class="stat-label">评论总数</span>
        <span class="stat-value">{{ stats.total }}</span>
      </div>
      <div class="stat-item pending">
        <span class="stat-label">待审核</span>
        <span class="stat-value">{{ stats.pending }}</span>
      </div>
      <div class="stat-item approved">
        <span class="stat-label">已通过</span>
        <span class="stat-value">{{ stats.approved }}</span>
      </div>
      <div class="stat-item rejected">
        <span class="stat-label">已拒绝</span>
        <span class="stat-value">{{ stats.rejected }}</span>
      </div>
    </div>

    <div class="batch-bar" v-if="selectedIds.length > 0">
      <span class="batch-info">已选择 {{ selectedIds.length }} 条评论</span>
      <button class="batch-btn approve-batch-btn" @click="handleBatchApprove">批量通过</button>
      <button class="batch-btn reject-batch-btn" @click="handleBatchReject">批量拒绝</button>
      <button class="batch-btn delete-batch-btn" @click="handleBatchDelete">批量删除</button>
      <button class="batch-btn cancel-batch-btn" @click="selectedIds = []">取消选择</button>
    </div>

    <div class="table-section">
      <div class="table-wrapper">
        <div class="table-header">
          <div class="col-check">
            <input type="checkbox" :checked="isAllSelected" @change="toggleSelectAll" class="checkbox" />
          </div>
          <div class="col-content">评论内容</div>
          <div class="col-user">用户</div>
          <div class="col-video">作品</div>
          <div class="col-time">时间</div>
          <div class="col-status">状态</div>
          <div class="col-actions">操作</div>
        </div>
        <div class="table-body" v-if="paginatedData.length > 0">
          <div class="table-row" v-for="comment in paginatedData" :key="comment.id">
            <div class="col-check">
              <input type="checkbox" :value="comment.id" v-model="selectedIds" class="checkbox" />
            </div>
            <div class="col-content">
              <div class="comment-text">{{ comment.content }}</div>
              <div class="comment-reply" v-if="comment.replyTo">
                回复 {{ comment.replyTo }}
              </div>
            </div>
            <div class="col-user">
              <div class="avatar-wrapper">
                <div class="avatar-placeholder">{{ comment.username?.charAt(0) || 'U' }}</div>
                <span class="username">{{ comment.username }}</span>
              </div>
            </div>
            <div class="col-video">
              <span class="video-title" :title="comment.videoTitle">{{ comment.videoTitle }}</span>
            </div>
            <div class="col-time">{{ formatTime(comment.time) }}</div>
            <div class="col-status">
              <span class="status-badge" :class="comment.status || 'approved'">
                {{ statusMap[comment.status] || '已通过' }}
              </span>
            </div>
            <div class="col-actions">
              <button class="action-btn reply-btn" @click="openReplyDialog(comment)">回复</button>
              <template v-if="comment.status === 'pending'">
                <button class="action-btn approve-btn" @click="handleApprove(comment)">通过</button>
                <button class="action-btn reject-btn" @click="handleReject(comment)">拒绝</button>
              </template>
              <button class="action-btn delete-btn" @click="handleDelete(comment)">删除</button>
            </div>
          </div>
        </div>
        <div class="empty-state" v-else-if="!loading">
          <svg viewBox="0 0 24 24" width="64" height="64" fill="none" class="empty-icon">
            <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" stroke="#e0e0e0" stroke-width="2" fill="none"/>
          </svg>
          <p class="empty-text">暂无评论数据</p>
        </div>
      </div>

      <div class="pagination" v-if="filteredData.length > pageSize">
        <button class="page-btn" :disabled="currentPage === 1" @click="currentPage--">上一页</button>
        <span class="page-info">第 {{ currentPage }} / {{ totalPages }} 页 (共 {{ filteredData.length }} 条)</span>
        <button class="page-btn" :disabled="currentPage === totalPages" @click="currentPage++">下一页</button>
      </div>
    </div>

    <div class="reply-dialog" v-if="replyingTo" @click.self="replyingTo = null">
      <div class="dialog-content">
        <h3 class="dialog-title">回复评论</h3>
        <div class="reply-original">
          <div class="reply-original-header">
            <span class="reply-original-user">{{ replyingTo.username }}</span>
            <span class="reply-original-time">{{ formatTime(replyingTo.time) }}</span>
          </div>
          <p class="reply-original-text">{{ replyingTo.content }}</p>
        </div>
        <div class="reply-input-area">
          <textarea
            class="reply-textarea"
            v-model="replyContent"
            placeholder="输入回复内容..."
            rows="4"
          ></textarea>
        </div>
        <div class="dialog-footer">
          <button class="dialog-btn cancel-btn" @click="replyingTo = null">取消</button>
          <button class="dialog-btn submit-btn" :disabled="!replyContent.trim()" @click="handleReply">发送回复</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { commentApi } from '@/services/commentApi'

const searchQuery = ref('')
const filterStatus = ref('all')
const currentPage = ref(1)
const pageSize = 20
const commentsList = ref([])
const loading = ref(false)
const selectedIds = ref([])
const replyingTo = ref(null)
const replyContent = ref('')

const statusMap = {
  pending: '待审核',
  approved: '已通过',
  rejected: '已拒绝'
}

const stats = computed(() => ({
  total: commentsList.value.length,
  pending: commentsList.value.filter(c => c.status === 'pending').length,
  approved: commentsList.value.filter(c => c.status === 'approved' || !c.status).length,
  rejected: commentsList.value.filter(c => c.status === 'rejected').length
}))

const filteredData = computed(() => {
  let list = commentsList.value
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    list = list.filter(c =>
      c.content?.toLowerCase().includes(query) ||
      c.username?.toLowerCase().includes(query)
    )
  }
  if (filterStatus.value !== 'all') {
    if (filterStatus.value === 'approved') {
      list = list.filter(c => c.status === 'approved' || !c.status)
    } else {
      list = list.filter(c => c.status === filterStatus.value)
    }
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
  return paginatedData.value.every(c => selectedIds.value.includes(c.id))
})

const toggleSelectAll = () => {
  if (isAllSelected.value) {
    const pageIds = paginatedData.value.map(c => c.id)
    selectedIds.value = selectedIds.value.filter(id => !pageIds.includes(id))
  } else {
    const pageIds = paginatedData.value.map(c => c.id)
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

const openReplyDialog = (comment) => {
  replyingTo.value = comment
  replyContent.value = ''
}

const handleReply = async () => {
  if (!replyContent.value.trim()) return
  try {
    await commentApi.replyComment(replyingTo.value.id, {
      content: replyContent.value.trim()
    })
    ElMessage.success('回复成功')
    replyingTo.value = null
    replyContent.value = ''
  } catch (e) {
    console.error('回复评论失败', e)
    ElMessage.error('回复评论失败')
  }
}

const handleApprove = async (comment) => {
  try {
    await commentApi.approveComment(comment.id)
    comment.status = 'approved'
    ElMessage.success('已通过审核')
  } catch (e) {
    console.error('审核通过失败', e)
    ElMessage.error('审核操作失败')
  }
}

const handleReject = async (comment) => {
  try {
    await commentApi.rejectComment(comment.id)
    comment.status = 'rejected'
    ElMessage.success('已拒绝该评论')
  } catch (e) {
    console.error('拒绝评论失败', e)
    ElMessage.error('审核操作失败')
  }
}

const handleDelete = async (comment) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？此操作不可恢复。', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await commentApi.deleteComment(comment.id)
    const index = commentsList.value.findIndex(c => c.id === comment.id)
    if (index > -1) {
      commentsList.value.splice(index, 1)
    }
    selectedIds.value = selectedIds.value.filter(id => id !== comment.id)
    ElMessage.success('已删除评论')
  } catch (e) {
    console.error('删除评论失败', e)
    ElMessage.error('删除评论失败')
  }
}

const handleBatchApprove = async () => {
  try {
    await ElMessageBox.confirm(`确定要通过选中的 ${selectedIds.value.length} 条评论吗？`, '批量通过', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await Promise.all(selectedIds.value.map(id => commentApi.approveComment(id)))
    commentsList.value.forEach(c => {
      if (selectedIds.value.includes(c.id)) {
        c.status = 'approved'
      }
    })
    ElMessage.success(`已通过 ${selectedIds.value.length} 条评论`)
    selectedIds.value = []
  } catch (e) {
    console.error('批量审核失败', e)
    ElMessage.error('批量审核失败')
  }
}

const handleBatchReject = async () => {
  try {
    await ElMessageBox.confirm(`确定要拒绝选中的 ${selectedIds.value.length} 条评论吗？`, '批量拒绝', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await Promise.all(selectedIds.value.map(id => commentApi.rejectComment(id)))
    commentsList.value.forEach(c => {
      if (selectedIds.value.includes(c.id)) {
        c.status = 'rejected'
      }
    })
    ElMessage.success(`已拒绝 ${selectedIds.value.length} 条评论`)
    selectedIds.value = []
  } catch (e) {
    console.error('批量拒绝失败', e)
    ElMessage.error('批量拒绝失败')
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 条评论吗？此操作不可恢复。`, '批量删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await Promise.all(selectedIds.value.map(id => commentApi.deleteComment(id)))
    commentsList.value = commentsList.value.filter(c => !selectedIds.value.includes(c.id))
    ElMessage.success(`已删除 ${selectedIds.value.length} 条评论`)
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

const loadCommentsList = async () => {
  loading.value = true
  try {
    const res = await commentApi.getCreatorComments()
    commentsList.value = Array.isArray(res) ? res : (res?.records || res?.list || [])
  } catch (e) {
    console.error('加载评论列表失败', e)
    ElMessage.error('加载评论列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadCommentsList()
})
</script>

<style scoped>
.comments-page {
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

/* placeholder 默认灰色看不清，改为跟随主题主文本色（light 近黑，dark 自适应反色） */
.filter-select :deep(.el-select__placeholder.is-transparent) {
  color: var(--dy-text-primary);
}

.search-input {
  padding: 8px 16px;
  border: 1px solid var(--dy-border, #e0e0e0);
  border-radius: 8px;
  font-size: 13px;
  width: 240px;
  outline: none;
  background: var(--dy-bg-card, #fff);
  color: var(--dy-text-primary, #333);
  transition: border-color 0.2s;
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

.stat-item.pending {
  background: var(--dy-color-warning-bg);
}

.stat-item.approved {
  background: var(--dy-color-success-bg);
}

.stat-item.rejected {
  background: var(--dy-color-danger-bg);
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

.stat-item.pending .stat-value {
  color: var(--dy-color-warning);
}

.stat-item.approved .stat-value {
  color: var(--dy-color-success);
}

.stat-item.rejected .stat-value {
  color: var(--dy-color-danger);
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

.approve-batch-btn {
  background: var(--dy-color-success);
}

.reject-batch-btn {
  background: var(--dy-color-warning);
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
  min-width: 900px;
}

.table-row {
  display: flex;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f5f5f5;
  transition: background 0.2s;
  min-width: 900px;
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

.col-content {
  flex: 1;
  min-width: 200px;
  padding-right: 16px;
}

.comment-text {
  font-size: 14px;
  color: var(--dy-text-primary);
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.comment-reply {
  font-size: 12px;
  color: var(--dy-text-muted);
  margin-top: 4px;
}

.col-user {
  width: 120px;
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
  font-size: 13px;
  color: var(--dy-text-primary);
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
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 500;
}

.status-badge.pending {
  background: var(--dy-color-warning-bg);
  color: var(--dy-color-warning);
}

.status-badge.approved {
  background: var(--dy-color-success-bg);
  color: var(--dy-color-success);
}

.status-badge.rejected {
  background: var(--dy-color-danger-bg);
  color: var(--dy-color-danger);
}

.col-actions {
  width: 200px;
  flex-shrink: 0;
  display: flex;
  gap: 6px;
  justify-content: flex-end;
  flex-wrap: wrap;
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

.reply-btn {
  background: var(--dy-color-info);
}

.approve-btn {
  background: var(--dy-color-success);
}

.reject-btn {
  background: var(--dy-color-warning);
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
  padding: 60px 0;
}

.empty-icon {
  margin-bottom: 16px;
  opacity: 0.6;
}

.empty-text {
  font-size: 14px;
  color: var(--dy-text-muted);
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

.reply-dialog {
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
  max-width: 520px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.dialog-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--dy-text-primary, #333);
  margin: 0 0 20px;
}

.reply-original {
  padding: 12px;
  background: var(--dy-bg-secondary);
  border-radius: 8px;
  margin-bottom: 16px;
}

.reply-original-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.reply-original-user {
  font-size: 13px;
  font-weight: 500;
  color: var(--dy-text-primary, #333);
}

.reply-original-time {
  font-size: 12px;
  color: var(--dy-text-muted);
}

.reply-original-text {
  font-size: 13px;
  color: var(--dy-text-secondary);
  line-height: 1.5;
  margin: 0;
}

.reply-input-area {
  margin-bottom: 16px;
}

.reply-textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid var(--dy-border, #e0e0e0);
  border-radius: 8px;
  font-size: 14px;
  resize: vertical;
  outline: none;
  font-family: inherit;
  color: var(--dy-text-primary, #333);
  background: var(--dy-bg-card, #fff);
  box-sizing: border-box;
}

.reply-textarea:focus {
  border-color: var(--dy-accent, #e63946);
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.dialog-btn {
  padding: 8px 20px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.cancel-btn {
  background: var(--dy-bg-secondary, #f0f0f0);
  color: var(--dy-text-primary, #333);
}

.cancel-btn:hover {
  background: var(--dy-border-strong);
}

.submit-btn {
  background: var(--dy-accent, #e63946);
  color: white;
}

.submit-btn:hover:not(:disabled) {
  opacity: 0.9;
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
