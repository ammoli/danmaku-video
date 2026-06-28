<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between flex-wrap gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-50 tracking-tight">公告管理</h1>
        <p class="text-sm text-slate-500 mt-1">发布、编辑与管理平台公告</p>
      </div>
      <el-button type="primary" @click="openCreateModal">
        <el-icon><Plus /></el-icon>
        发布公告
      </el-button>
    </div>

    <div class="glass-card overflow-hidden">
      <el-table :data="announcements" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <span class="text-sm text-slate-200">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column label="类型" min-width="100">
          <template #default="{ row }">
            <Badge :variant="typeMap[row.type]?.variant || 'default'">
              {{ typeMap[row.type]?.label || '其他' }}
            </Badge>
          </template>
        </el-table-column>
        <el-table-column label="状态" min-width="80">
          <template #default="{ row }">
            <Badge :variant="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </Badge>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" min-width="150">
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <el-button text size="small" @click="openEditModal(row)">编辑</el-button>
              <el-button text size="small" :type="row.status === 1 ? 'danger' : 'primary'" @click="handleToggleStatus(row)">
                {{ row.status === 1 ? '禁用' : '启用' }}
              </el-button>
              <el-button text size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="total > pageSize" class="px-6 py-3 border-t border-surface-light flex items-center justify-between">
        <span class="text-sm text-slate-400">共 {{ total }} 条</span>
        <div class="flex items-center gap-2">
          <el-button size="small" :disabled="page === 1" @click="page--; fetchAnnouncements()">上一页</el-button>
          <span class="text-sm text-slate-400">{{ page }} / {{ Math.ceil(total / pageSize) }}</span>
          <el-button size="small" :disabled="page >= Math.ceil(total / pageSize)" @click="page++; fetchAnnouncements()">下一页</el-button>
        </div>
      </div>
    </div>

    <AnnouncementModal
      :open="modalOpen"
      :mode="modalMode"
      :initial-data="editingItem"
      :saving="saving"
      @close="modalOpen = false"
      @submit="handleModalSubmit"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '@/services/request'
import Badge from '@/components/common/Badge.vue'
import AnnouncementModal from '@/components/common/AnnouncementModal.vue'

const announcements = ref([])
const loading = ref(true)
const saving = ref(false)
const page = ref(1)
const total = ref(0)
const pageSize = 10

const modalOpen = ref(false)
const modalMode = ref('create')
const editingItem = ref(null)

const typeMap = {
  1: { label: '系统公告', variant: 'info' },
  2: { label: '活动公告', variant: 'warning' },
  3: { label: '维护通知', variant: 'danger' },
}

const fetchAnnouncements = async () => {
  loading.value = true
  try {
    const data = await adminApi.getAnnouncementList({ page: page.value, size: pageSize })
    announcements.value = data.records || data.list || []
    total.value = data.total || 0
  } catch (e) {
    console.error('Failed to fetch announcements:', e)
  } finally {
    loading.value = false
  }
}

const openCreateModal = () => {
  modalMode.value = 'create'
  editingItem.value = null
  modalOpen.value = true
}

const openEditModal = (item) => {
  modalMode.value = 'edit'
  editingItem.value = { ...item }
  modalOpen.value = true
}

const handleModalSubmit = async (formData) => {
  saving.value = true
  try {
    if (modalMode.value === 'create') {
      await adminApi.createAnnouncement(formData)
      ElMessage.success('公告发布成功')
    } else {
      await adminApi.updateAnnouncement(formData.id, formData)
      ElMessage.success('公告更新成功')
    }
    modalOpen.value = false
    fetchAnnouncements()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    saving.value = false
  }
}

const handleToggleStatus = async (item) => {
  try {
    await adminApi.updateAnnouncement(item.id, { ...item, status: item.status === 1 ? 0 : 1 })
    ElMessage.success(item.status === 1 ? '已禁用' : '已启用')
    fetchAnnouncements()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该公告吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch {
    return
  }
  try {
    await adminApi.deleteAnnouncement(id)
    ElMessage.success('删除成功')
    fetchAnnouncements()
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}

onMounted(fetchAnnouncements)
</script>
