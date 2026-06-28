<template>
  <div class="works-manage-page">
    <div class="page-header">
      <h2 class="page-title">作品管理</h2>
      <div class="header-actions">
        <button class="refresh-btn" @click="loadWorks" :disabled="loading">
          <svg viewBox="0 0 24 24" width="16" height="16" fill="currentColor" :class="{ spinning: loading }">
            <path d="M17.65 6.35A7.958 7.958 0 0012 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08A5.99 5.99 0 0112 18c-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z"/>
          </svg>
        </button>
        <input
          type="text"
          class="search-input"
          placeholder="搜索作品标题"
          v-model="searchQuery"
          @input="handleSearch"
        />
      </div>
    </div>

    <div class="tab-bar">
      <div
        class="tab-item"
        :class="{ active: activeTab === 'all' }"
        @click="switchTab('all')"
      >
        全部作品 <span class="tab-count">{{ totalCount }}</span>
      </div>
      <div
        class="tab-item"
        :class="{ active: activeTab === 'published' }"
        @click="switchTab('published')"
      >
        已发布 <span class="tab-count">{{ publishedCount }}</span>
      </div>
      <div
        class="tab-item"
        :class="{ active: activeTab === 'reviewing' }"
        @click="switchTab('reviewing')"
      >
        待审核 <span class="tab-count">{{ reviewingCount }}</span>
      </div>
      <div
        class="tab-item"
        :class="{ active: activeTab === 'rejected' }"
        @click="switchTab('rejected')"
      >
        未通过 <span class="tab-count">{{ rejectedCount }}</span>
      </div>
    </div>

    <div class="batch-bar" v-if="selectedIds.length > 0">
      <span class="batch-info">已选择 {{ selectedIds.length }} 项</span>
      <button class="batch-btn cancel-select" @click="clearSelection">取消选择</button>
      <button class="batch-btn batch-delete" @click="handleBatchDelete">批量删除</button>
    </div>

    <div class="table-section">
      <div class="table-header">
        <div class="col-check">
          <input type="checkbox" class="checkbox" :checked="isAllSelected" @change="toggleSelectAll" />
        </div>
        <div class="col-cover">封面</div>
        <div class="col-title sortable" @click="toggleSort('title')">
          标题
          <span class="sort-icon" v-if="sortField === 'title'">{{ sortOrder === 'asc' ? '↑' : '↓' }}</span>
        </div>
        <div class="col-status">状态</div>
        <div class="col-stats sortable" @click="toggleSort('playCount')">
          数据
          <span class="sort-icon" v-if="sortField === 'playCount'">{{ sortOrder === 'asc' ? '↑' : '↓' }}</span>
        </div>
        <div class="col-time sortable" @click="toggleSort('publishTime')">
          发布时间
          <span class="sort-icon" v-if="sortField === 'publishTime'">{{ sortOrder === 'asc' ? '↑' : '↓' }}</span>
        </div>
        <div class="col-actions">操作</div>
      </div>

      <div class="table-loading" v-if="loading">
        <div class="loading-spinner"></div>
        <span class="loading-text">加载中...</span>
      </div>

      <div class="table-body" v-else-if="filteredData.length > 0">
        <div class="table-row" v-for="work in paginatedData" :key="work.id" :class="{ selected: selectedIds.includes(work.id) }">
          <div class="col-check">
            <input type="checkbox" class="checkbox" :checked="selectedIds.includes(work.id)" @change="toggleSelect(work.id)" />
          </div>
          <div class="col-cover">
            <div class="cover-thumb">
              <img v-if="work.cover || work.coverUrl" :src="work.cover || work.coverUrl" :alt="work.title" />
              <span v-else class="cover-placeholder">无封面</span>
            </div>
          </div>
          <div class="col-title">
            <span class="title-text">{{ work.title }}</span>
            <span class="title-desc" v-if="work.description">{{ work.description }}</span>
          </div>
          <div class="col-status">
            <span class="status-badge" :class="getStatusClass(work.status)">
              {{ getStatusText(work.status) }}
            </span>
          </div>
          <div class="col-stats">
            <span class="stat-item">
              <svg viewBox="0 0 24 24" width="14" height="14" fill="currentColor"><path d="M8 5v14l11-7z"/></svg>
              {{ formatCount(work.playCount || work.viewCount || 0) }}
            </span>
            <span class="stat-item">
              <svg viewBox="0 0 24 24" width="14" height="14" fill="currentColor"><path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"/></svg>
              {{ formatCount(work.likeCount || 0) }}
            </span>
            <span class="stat-item">
              <svg viewBox="0 0 24 24" width="14" height="14" fill="currentColor"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
              {{ formatCount(work.commentCount || work.danmakuCount || 0) }}
            </span>
          </div>
          <div class="col-time">{{ formatTime(work.publishTime || work.createTime) }}</div>
          <div class="col-actions">
            <button class="action-btn edit-btn" @click="openEditDialog(work)">编辑</button>
            <button class="action-btn delete-btn" @click="handleDelete(work)">删除</button>
          </div>
        </div>
      </div>

      <div class="empty-state" v-else>
        <svg viewBox="0 0 24 24" width="64" height="64" fill="none" class="empty-icon">
          <path d="M4 6H2v14c0 1.1.9 2 2 2h14v-2H4V6zm16-4H8c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm-1 9H9V9h10v2zm-4 4H9v-2h6v2zm4-8H9V5h10v2z" fill="currentColor"/>
        </svg>
        <p class="empty-text">暂无作品数据</p>
      </div>
    </div>

    <div class="pagination" v-if="filteredData.length > pageSize">
      <button class="page-btn" :disabled="currentPage === 1" @click="currentPage--">上一页</button>
      <span class="page-info">第 {{ currentPage }} / {{ totalPages }} 页 (共 {{ filteredData.length }} 条)</span>
      <button class="page-btn" :disabled="currentPage === totalPages" @click="currentPage++">下一页</button>
    </div>

    <div class="edit-dialog-overlay" v-if="editingWork" @click.self="closeEditDialog">
      <div class="edit-dialog">
        <div class="dialog-header">
          <h3 class="dialog-title">编辑作品信息</h3>
          <button class="dialog-close" @click="closeEditDialog">&times;</button>
        </div>
        <div class="dialog-body">
          <div class="form-group">
            <label class="form-label">视频标题</label>
            <input
              type="text"
              class="form-input"
              v-model="editForm.title"
              maxlength="100"
              placeholder="请输入视频标题"
            />
            <span class="char-count">{{ editForm.title.length }} / 100</span>
          </div>
          <div class="form-group">
            <label class="form-label">视频简介</label>
            <textarea
              class="form-textarea"
              v-model="editForm.description"
              maxlength="500"
              rows="4"
              placeholder="请输入视频简介"
            ></textarea>
            <span class="char-count">{{ editForm.description.length }} / 500</span>
          </div>
          <div class="form-group">
            <label class="form-label">分区</label>
            <select class="form-select" v-model="editForm.categoryId">
              <option :value="null">请选择分区</option>
              <option v-for="cat in categories" :key="cat.id" :value="cat.id">{{ cat.name }}</option>
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">标签</label>
            <input
              type="text"
              class="form-input"
              v-model="editForm.tags"
              placeholder="多个标签用逗号分隔"
            />
          </div>
          <div class="form-group">
            <label class="form-label">封面</label>
            <div class="cover-edit-area" @click="triggerCoverInput">
              <input ref="editCoverInput" type="file" accept="image/*" class="file-input-hidden" @change="handleEditCoverChange" />
              <div class="cover-preview" v-if="editForm.coverPreview">
                <img :src="editForm.coverPreview" alt="封面预览" />
              </div>
              <div class="cover-placeholder" v-else>
                <svg viewBox="0 0 24 24" width="32" height="32" fill="currentColor">
                  <path d="M21 19V5c0-1.1-.9-2-2-2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2zM8.5 13.5l2.5 3.01L14.5 12l4.5 6H5l3.5-4.5z"/>
                </svg>
                <span>点击更换封面</span>
              </div>
            </div>
          </div>
        </div>
        <div class="dialog-footer">
          <button class="dialog-btn cancel" @click="closeEditDialog">取消</button>
          <button class="dialog-btn confirm" @click="submitEdit" :disabled="saving">
            {{ saving ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { videoApi } from '@/services/videoApi'
import { ossApi } from '@/services/ossApi'

const router = useRouter()
const searchQuery = ref('')
const activeTab = ref('all')
const currentPage = ref(1)
const pageSize = 10
const worksList = ref([])
const loading = ref(false)
const saving = ref(false)
const selectedIds = ref([])
const sortField = ref('')
const sortOrder = ref('desc')
const categories = ref([])
const editCoverInput = ref(null)

const editingWork = ref(null)
const editForm = ref({
  title: '',
  description: '',
  categoryId: null,
  tags: '',
  coverPreview: '',
  coverFile: null
})

const getStatusText = (status) => {
  const map = {
    0: '待审核', 1: '已发布', 2: '未通过',
    published: '已发布', reviewing: '待审核', rejected: '未通过'
  }
  return map[status] ?? '未知'
}

const getStatusClass = (status) => {
  const map = {
    0: 'reviewing', 1: 'published', 2: 'rejected',
    published: 'published', reviewing: 'reviewing', rejected: 'rejected'
  }
  return map[status] ?? ''
}

const normalizeStatus = (status) => {
  const map = { 0: 'reviewing', 1: 'published', 2: 'rejected' }
  return map[status] ?? status
}

const totalCount = computed(() => worksList.value.length)
const publishedCount = computed(() => worksList.value.filter(w => normalizeStatus(w.status) === 'published').length)
const reviewingCount = computed(() => worksList.value.filter(w => normalizeStatus(w.status) === 'reviewing').length)
const rejectedCount = computed(() => worksList.value.filter(w => normalizeStatus(w.status) === 'rejected').length)

const filteredData = computed(() => {
  let list = worksList.value
  if (activeTab.value !== 'all') {
    list = list.filter(w => normalizeStatus(w.status) === activeTab.value)
  }
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    list = list.filter(w => w.title?.toLowerCase().includes(query))
  }
  if (sortField.value) {
    const field = sortField.value
    const order = sortOrder.value === 'asc' ? 1 : -1
    list = [...list].sort((a, b) => {
      const va = a[field] ?? ''
      const vb = b[field] ?? ''
      if (typeof va === 'number' && typeof vb === 'number') return (va - vb) * order
      return String(va).localeCompare(String(vb)) * order
    })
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
  return paginatedData.value.every(w => selectedIds.value.includes(w.id))
})

const switchTab = (tab) => {
  activeTab.value = tab
  currentPage.value = 1
  clearSelection()
}

const handleSearch = () => {
  currentPage.value = 1
}

const toggleSort = (field) => {
  if (sortField.value === field) {
    sortOrder.value = sortOrder.value === 'asc' ? 'desc' : 'asc'
  } else {
    sortField.value = field
    sortOrder.value = 'desc'
  }
}

const toggleSelect = (id) => {
  const idx = selectedIds.value.indexOf(id)
  if (idx > -1) {
    selectedIds.value.splice(idx, 1)
  } else {
    selectedIds.value.push(id)
  }
}

const toggleSelectAll = () => {
  if (isAllSelected.value) {
    const pageIds = paginatedData.value.map(w => w.id)
    selectedIds.value = selectedIds.value.filter(id => !pageIds.includes(id))
  } else {
    const pageIds = paginatedData.value.map(w => w.id)
    const existing = new Set(selectedIds.value)
    pageIds.forEach(id => { if (!existing.has(id)) selectedIds.value.push(id) })
  }
}

const clearSelection = () => {
  selectedIds.value = []
}

const formatCount = (count) => {
  if (count >= 10000) return (count / 10000).toFixed(1) + '万'
  if (count >= 1000) return (count / 1000).toFixed(1) + 'k'
  return String(count)
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getFullYear()}/${String(date.getMonth() + 1).padStart(2, '0')}/${String(date.getDate()).padStart(2, '0')}`
}

const openEditDialog = (work) => {
  editingWork.value = work
  editForm.value = {
    title: work.title || '',
    description: work.description || '',
    categoryId: work.categoryId || work.category || null,
    tags: work.tags || '',
    coverPreview: work.cover || work.coverUrl || '',
    coverFile: null
  }
}

const closeEditDialog = () => {
  editingWork.value = null
}

const triggerCoverInput = () => {
  editCoverInput.value?.click()
}

const handleEditCoverChange = (e) => {
  const file = e.target.files[0]
  if (file) {
    editForm.value.coverFile = file
    editForm.value.coverPreview = URL.createObjectURL(file)
  }
}

const submitEdit = async () => {
  if (!editForm.value.title.trim()) {
    ElMessage.warning('请输入视频标题')
    return
  }
  saving.value = true
  try {
    let coverUrl = editingWork.value.cover || editingWork.value.coverUrl || ''
    if (editForm.value.coverFile) {
      coverUrl = await ossApi.uploadCover(editForm.value.coverFile)
    }
    await videoApi.updateVideo(editingWork.value.id, {
      title: editForm.value.title,
      description: editForm.value.description,
      categoryId: editForm.value.categoryId,
      tags: editForm.value.tags,
      coverUrl
    })
    const idx = worksList.value.findIndex(w => w.id === editingWork.value.id)
    if (idx > -1) {
      worksList.value[idx] = {
        ...worksList.value[idx],
        title: editForm.value.title,
        description: editForm.value.description,
        categoryId: editForm.value.categoryId,
        tags: editForm.value.tags,
        cover: coverUrl,
        coverUrl
      }
    }
    ElMessage.success('保存成功')
    closeEditDialog()
  } catch (e) {
    console.error('保存失败', e)
    ElMessage.error('保存失败，请重试')
  } finally {
    saving.value = false
  }
}

const handleDelete = async (work) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除作品「${work.title}」吗？此操作不可恢复。`,
      '删除确认',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
    await videoApi.deleteVideo(work.id)
    const idx = worksList.value.findIndex(w => w.id === work.id)
    if (idx > -1) worksList.value.splice(idx, 1)
    selectedIds.value = selectedIds.value.filter(id => id !== work.id)
    ElMessage.success('删除成功')
  } catch {
    // cancelled
  }
}

const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) return
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedIds.value.length} 个作品吗？此操作不可恢复。`,
      '批量删除确认',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' }
    )
    const ids = [...selectedIds.value]
    await Promise.all(ids.map(id => videoApi.deleteVideo(id)))
    worksList.value = worksList.value.filter(w => !ids.includes(w.id))
    selectedIds.value = []
    ElMessage.success('批量删除成功')
  } catch {
    // cancelled
  }
}

const loadCategories = async () => {
  try {
    const res = await videoApi.getCategories()
    categories.value = Array.isArray(res) ? res : []
  } catch (e) {
    console.error('加载分类失败', e)
  }
}

const loadWorks = async () => {
  loading.value = true
  try {
    const res = await videoApi.getMyVideos()
    worksList.value = Array.isArray(res) ? res : []
  } catch (e) {
    console.error('加载作品列表失败', e)
    ElMessage.error('加载作品列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadWorks()
  loadCategories()
})
</script>

<style scoped>
.works-manage-page {
  padding: 24px 32px;
  min-height: 100vh;
  background: var(--dy-bg-primary, #f5f5f5);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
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

.refresh-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border: 1px solid var(--dy-border, #e5e5e5);
  border-radius: 8px;
  background: var(--dy-bg-card, #fff);
  color: var(--dy-text-secondary, #666);
  cursor: pointer;
  transition: all 0.2s;
}

.refresh-btn:hover:not(:disabled) {
  border-color: var(--dy-accent, #fe2c55);
  color: var(--dy-accent, #fe2c55);
}

.refresh-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.refresh-btn .spinning {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.search-input {
  padding: 8px 16px;
  border: 1px solid var(--dy-border, #e5e5e5);
  border-radius: 8px;
  font-size: 13px;
  width: 200px;
  outline: none;
  background: var(--dy-bg-card, #fff);
  color: var(--dy-text-primary, #333);
  transition: border-color 0.2s;
}

.search-input:focus {
  border-color: var(--dy-accent, #fe2c55);
}

.search-input::placeholder {
  color: var(--dy-text-muted, #999);
}

.tab-bar {
  display: flex;
  gap: 0;
  margin-bottom: 16px;
  border-bottom: 1px solid var(--dy-border, #e5e5e5);
}

.tab-item {
  padding: 8px 16px;
  font-size: 13px;
  color: var(--dy-text-secondary, #666);
  cursor: pointer;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
  margin-bottom: -1px;
}

.tab-item:hover {
  color: var(--dy-text-primary, #333);
}

.tab-item.active {
  color: var(--dy-accent, #fe2c55);
  border-bottom-color: var(--dy-accent, #fe2c55);
  font-weight: 500;
}

.tab-count {
  display: inline-block;
  padding: 0 4px;
  font-size: 11px;
  color: var(--dy-text-muted, #999);
  background: var(--dy-bg-secondary, #f0f0f0);
  border-radius: 8px;
  margin-left: 4px;
}

.tab-item.active .tab-count {
  background: rgba(254, 44, 85, 0.1);
  color: var(--dy-accent, #fe2c55);
}

.batch-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 16px;
  margin-bottom: 12px;
  background: var(--dy-bg-card, #fff);
  border-radius: 8px;
  border: 1px solid var(--dy-accent, #fe2c55);
  box-shadow: 0 2px 8px rgba(254, 44, 85, 0.08);
}

.batch-info {
  font-size: 13px;
  color: var(--dy-accent, #fe2c55);
  font-weight: 500;
}

.batch-btn {
  padding: 4px 12px;
  border: none;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.cancel-select {
  background: var(--dy-bg-secondary, #f5f5f5);
  color: var(--dy-text-secondary, #666);
}

.cancel-select:hover {
  background: var(--dy-bg-hover, #e5e5e5);
}

.batch-delete {
  background: var(--dy-color-danger);
  color: #fff;
}

.batch-delete:hover {
  background: var(--dy-color-danger);
}

.table-section {
  background: var(--dy-bg-card, #fff);
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.table-header {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  background: var(--dy-bg-secondary, #fafafa);
  font-size: 13px;
  color: var(--dy-text-muted, #999);
  border-bottom: 1px solid var(--dy-border, #e5e5e5);
}

.sortable {
  cursor: pointer;
  user-select: none;
  display: flex;
  align-items: center;
  gap: 4px;
}

.sortable:hover {
  color: var(--dy-text-primary, #333);
}

.sort-icon {
  font-size: 12px;
  color: var(--dy-accent, #fe2c55);
}

.table-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  gap: 12px;
}

.loading-spinner {
  width: 32px;
  height: 32px;
  border: 3px solid var(--dy-border, #e5e5e5);
  border-top-color: var(--dy-accent, #fe2c55);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.loading-text {
  font-size: 13px;
  color: var(--dy-text-muted, #999);
}

.table-row {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  border-bottom: 1px solid var(--dy-border, #f0f0f0);
  transition: background 0.2s;
}

.table-row:last-child {
  border-bottom: none;
}

.table-row:hover {
  background: var(--dy-bg-hover, #fafafa);
}

.table-row.selected {
  background: rgba(254, 44, 85, 0.04);
}

.col-check {
  width: 40px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.checkbox {
  width: 16px;
  height: 16px;
  cursor: pointer;
  accent-color: var(--dy-accent, #fe2c55);
}

.col-cover {
  width: 80px;
  flex-shrink: 0;
}

.cover-thumb {
  width: 64px;
  height: 40px;
  border-radius: 4px;
  overflow: hidden;
  background: var(--dy-bg-secondary, #f0f0f0);
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  font-size: 10px;
  color: var(--dy-text-muted, #999);
}

.col-title {
  flex: 1;
  min-width: 0;
  padding-right: 16px;
}

.title-text {
  font-size: 14px;
  color: var(--dy-text-primary, #333);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: block;
}

.title-desc {
  font-size: 12px;
  color: var(--dy-text-muted, #999);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: block;
  margin-top: 2px;
}

.col-status {
  width: 80px;
  flex-shrink: 0;
  text-align: center;
}

.status-badge {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-badge.published {
  background: rgba(82, 196, 26, 0.15);
  color: var(--dy-color-success);
}

.status-badge.reviewing {
  background: rgba(250, 173, 20, 0.15);
  color: var(--dy-color-warning);
}

.status-badge.rejected {
  background: rgba(245, 34, 45, 0.15);
  color: #f5222d;
}

.col-stats {
  width: 180px;
  flex-shrink: 0;
  display: flex;
  gap: 16px;
  align-items: center;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--dy-text-secondary, #666);
}

.col-time {
  width: 100px;
  flex-shrink: 0;
  text-align: center;
  color: var(--dy-text-muted, #999);
  font-size: 13px;
}

.col-actions {
  width: 120px;
  flex-shrink: 0;
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

.action-btn {
  padding: 4px 12px;
  border: none;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.edit-btn {
  background: var(--dy-bg-secondary, #f5f5f5);
  color: var(--dy-text-secondary, #666);
  border: 1px solid var(--dy-border, #e5e5e5);
}

.edit-btn:hover {
  background: var(--dy-accent, #fe2c55);
  color: #fff;
  border-color: var(--dy-accent, #fe2c55);
}

.delete-btn {
  background: transparent;
  color: var(--dy-color-danger);
  border: 1px solid rgba(255, 77, 79, 0.3);
}

.delete-btn:hover {
  background: var(--dy-color-danger);
  color: #fff;
  border-color: var(--dy-color-danger);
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
  opacity: 0.4;
  color: var(--dy-text-muted, #999);
}

.empty-text {
  font-size: 14px;
  color: var(--dy-text-muted, #999);
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-top: 24px;
}

.page-btn {
  padding: 6px 16px;
  background: var(--dy-bg-card, #fff);
  border: 1px solid var(--dy-border, #e5e5e5);
  border-radius: 6px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
  color: var(--dy-text-primary, #333);
}

.page-btn:hover:not(:disabled) {
  border-color: var(--dy-accent, #fe2c55);
  color: var(--dy-accent, #fe2c55);
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  font-size: 13px;
  color: var(--dy-text-muted, #999);
}

.edit-dialog-overlay {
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

.edit-dialog {
  background: var(--dy-bg-card, #fff);
  border-radius: 12px;
  width: 90%;
  max-width: 560px;
  max-height: 85vh;
  overflow-y: auto;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px 0;
}

.dialog-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--dy-text-primary, #333);
  margin: 0;
}

.dialog-close {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  background: transparent;
  font-size: 20px;
  color: var(--dy-text-muted, #999);
  cursor: pointer;
  border-radius: 6px;
  transition: all 0.2s;
}

.dialog-close:hover {
  background: var(--dy-bg-secondary, #f5f5f5);
  color: var(--dy-text-primary, #333);
}

.dialog-body {
  padding: 20px 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-group {
  position: relative;
}

.form-label {
  display: block;
  font-size: 13px;
  color: var(--dy-text-secondary, #666);
  margin-bottom: 8px;
  font-weight: 500;
}

.form-input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid var(--dy-border, #e5e5e5);
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  background: var(--dy-bg-card, #fff);
  color: var(--dy-text-primary, #333);
  transition: border-color 0.2s;
}

.form-input:focus {
  border-color: var(--dy-accent, #fe2c55);
}

.form-textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid var(--dy-border, #e5e5e5);
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  resize: vertical;
  font-family: inherit;
  background: var(--dy-bg-card, #fff);
  color: var(--dy-text-primary, #333);
  transition: border-color 0.2s;
}

.form-textarea:focus {
  border-color: var(--dy-accent, #fe2c55);
}

.form-select {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid var(--dy-border, #e5e5e5);
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  background: var(--dy-bg-card, #fff);
  color: var(--dy-text-primary, #333);
  cursor: pointer;
  transition: border-color 0.2s;
}

.form-select:focus {
  border-color: var(--dy-accent, #fe2c55);
}

.char-count {
  position: absolute;
  right: 0;
  bottom: -16px;
  font-size: 11px;
  color: var(--dy-text-muted, #999);
}

.cover-edit-area {
  border: 2px dashed var(--dy-border, #e5e5e5);
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
  min-height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-edit-area:hover {
  border-color: var(--dy-accent, #fe2c55);
  background: rgba(254, 44, 85, 0.04);
}

.cover-preview img {
  max-width: 200px;
  max-height: 120px;
  border-radius: 4px;
  object-fit: cover;
}

.cover-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: var(--dy-text-muted, #999);
  font-size: 13px;
}

.file-input-hidden {
  display: none;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid var(--dy-border, #f0f0f0);
}

.dialog-btn {
  padding: 8px 20px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.dialog-btn.cancel {
  background: var(--dy-bg-secondary, #f5f5f5);
  color: var(--dy-text-secondary, #666);
}

.dialog-btn.cancel:hover {
  background: var(--dy-bg-hover, #e5e5e5);
}

.dialog-btn.confirm {
  background: linear-gradient(135deg, var(--dy-accent, #fe2c55) 0%, #e6264d 100%);
  color: #fff;
}

.dialog-btn.confirm:hover {
  opacity: 0.9;
}

.dialog-btn.confirm:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
