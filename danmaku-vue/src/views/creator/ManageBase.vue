<template>
  <div class="creator-manage-page">
    <div class="page-header">
      <h2 class="page-title">{{ title }}</h2>
      <div class="header-actions">
        <input
          type="text"
          class="search-input"
          placeholder="搜索..."
          v-model="searchQuery"
          @input="handleSearch"
        />
      </div>
    </div>

    <div class="table-section">
      <div class="table-wrapper">
        <div class="table-header">
          <div class="col-rank">序号</div>
          <div class="col-avatar">头像</div>
          <div class="col-name">用户名</div>
          <div class="col-content">内容</div>
          <div class="col-time">时间</div>
          <div class="col-actions">操作</div>
        </div>
        <div class="table-body" v-if="filteredData.length > 0">
          <div class="table-row" v-for="(item, index) in paginatedData" :key="item.id">
            <div class="col-rank">{{ (currentPage - 1) * pageSize + index + 1 }}</div>
            <div class="col-avatar">
              <div class="avatar-placeholder">{{ item.username?.charAt(0) || 'U' }}</div>
            </div>
            <div class="col-name">{{ item.username }}</div>
            <div class="col-content">
              <span class="content-text">{{ item.content }}</span>
            </div>
            <div class="col-time">{{ formatTime(item.time) }}</div>
            <div class="col-actions">
              <button class="action-btn view-btn" @click="handleView(item)">查看</button>
              <button class="action-btn delete-btn" @click="handleDelete(item)">删除</button>
            </div>
          </div>
        </div>
        <div class="empty-state" v-else>
          <svg viewBox="0 0 24 24" width="64" height="64" fill="none" class="empty-icon">
            <path d="M20 2H4c-1.1 0-2 .9-2 2v18l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2z" fill="#e0e0e0"/>
          </svg>
          <p class="empty-text">暂无{{ title }}</p>
        </div>
      </div>

      <div class="pagination" v-if="filteredData.length > pageSize">
        <button class="page-btn" :disabled="currentPage === 1" @click="currentPage--">上一页</button>
        <span class="page-info">第 {{ currentPage }} / {{ totalPages }} 页</span>
        <button class="page-btn" :disabled="currentPage === totalPages" @click="currentPage++">下一页</button>
      </div>
    </div>

    <div class="view-dialog" v-if="viewingItem" @click.self="viewingItem = null">
      <div class="dialog-content">
        <h3 class="dialog-title">查看详情</h3>
        <div class="dialog-body">
          <div class="detail-row">
            <span class="detail-label">用户名：</span>
            <span class="detail-value">{{ viewingItem.username }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">内容：</span>
            <span class="detail-value">{{ viewingItem.content }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">时间：</span>
            <span class="detail-value">{{ formatTime(viewingItem.time) }}</span>
          </div>
        </div>
        <div class="dialog-footer">
          <button class="close-btn" @click="viewingItem = null">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'

const props = defineProps({
  title: {
    type: String,
    default: '管理页面'
  },
  dataList: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['delete', 'view'])

const searchQuery = ref('')
const currentPage = ref(1)
const pageSize = 10
const viewingItem = ref(null)

const filteredData = computed(() => {
  if (!searchQuery.value) return props.dataList
  const query = searchQuery.value.toLowerCase()
  return props.dataList.filter(item =>
    item.username?.toLowerCase().includes(query) ||
    item.content?.toLowerCase().includes(query)
  )
})

const totalPages = computed(() => Math.ceil(filteredData.value.length / pageSize))

const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filteredData.value.slice(start, start + pageSize)
})

const handleSearch = () => {
  currentPage.value = 1
}

const handleView = (item) => {
  viewingItem.value = item
  emit('view', item)
}

const handleDelete = (item) => {
  if (confirm('确定要删除这条记录吗？')) {
    emit('delete', item)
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

onMounted(() => {
  currentPage.value = 1
})
</script>

<style scoped>
.creator-manage-page {
  padding: 24px;
  background: var(--dy-bg-primary, #f5f5f5);
  min-height: 100vh;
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
  color: var(--dy-text-primary, #333);
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 12px;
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
  width: 40px;
  flex-shrink: 0;
}

.avatar-placeholder {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 600;
  font-size: 12px;
}

.col-name {
  width: 120px;
  flex-shrink: 0;
  color: var(--dy-text-primary, #333);
  font-size: 14px;
}

.col-content {
  flex: 1;
  padding: 0 12px;
}

.content-text {
  font-size: 13px;
  color: var(--dy-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: block;
}

.col-time {
  width: 100px;
  flex-shrink: 0;
  text-align: center;
  color: var(--dy-text-muted);
  font-size: 12px;
}

.col-actions {
  width: 120px;
  flex-shrink: 0;
  display: flex;
  gap: 8px;
  justify-content: center;
}

.action-btn {
  padding: 4px 12px;
  border: none;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  transition: opacity 0.2s;
}

.view-btn {
  background: var(--dy-color-info);
  color: white;
}

.delete-btn {
  background: var(--dy-color-danger);
  color: white;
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

.detail-row {
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.detail-label {
  font-size: 14px;
  color: var(--dy-text-secondary, #666);
  font-weight: 500;
  min-width: 80px;
}

.detail-value {
  font-size: 14px;
  color: var(--dy-text-primary, #333);
  flex: 1;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.close-btn {
  padding: 8px 20px;
  background: var(--dy-bg-secondary, #f0f0f0);
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  color: var(--dy-text-primary, #333);
  transition: background 0.2s;
}

.close-btn:hover {
  background: var(--dy-border-strong);
}
</style>
