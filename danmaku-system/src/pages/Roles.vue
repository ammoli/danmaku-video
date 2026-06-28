<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between flex-wrap gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-50 tracking-tight">角色管理</h1>
        <p class="text-sm text-slate-500 mt-1">创建角色、配置权限与分配</p>
      </div>
      <el-button type="primary" @click="openCreateModal">
        <el-icon><Plus /></el-icon>
        创建角色
      </el-button>
    </div>

    <div class="glass-card overflow-hidden">
      <el-table :data="roles" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="角色名称" min-width="150">
          <template #default="{ row }">
            <span class="text-sm text-slate-200 font-medium">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="code" label="角色标识" min-width="120">
          <template #default="{ row }">
            <code class="text-xs text-secondary bg-secondary/10 px-2 py-0.5 rounded">{{ row.code }}</code>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200">
          <template #default="{ row }">
            <span class="text-sm text-slate-400">{{ row.description || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="权限数" min-width="80">
          <template #default="{ row }">
            <span class="text-sm text-slate-300">{{ row.permissions?.length || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="150">
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <el-button text size="small" @click="openEditModal(row)">编辑</el-button>
              <el-button text size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <Modal v-model="modalOpen" :title="modalMode === 'create' ? '创建角色' : '编辑角色'" size="lg">
      <div class="space-y-4">
        <Input label="角色名称" placeholder="请输入角色名称" v-model="formData.name" />
        <Input label="角色标识" placeholder="请输入角色标识（如 admin）" v-model="formData.code" />
        <div class="space-y-1.5">
          <label class="block text-sm font-medium text-slate-300">描述</label>
          <textarea
            v-model="formData.description"
            placeholder="请输入角色描述"
            rows="3"
            class="w-full px-4 py-2 bg-background border border-surface-light rounded-lg text-sm text-slate-200 placeholder:text-slate-500 focus:outline-none focus:border-primary/50 focus:ring-1 focus:ring-primary/30 transition-all resize-none"
          />
        </div>
        <div class="space-y-1.5">
          <label class="block text-sm font-medium text-slate-300">权限</label>
          <div class="grid grid-cols-2 gap-2 max-h-48 overflow-y-auto p-3 bg-background border border-surface-light rounded-lg">
            <label
              v-for="perm in availablePermissions"
              :key="perm.code"
              class="flex items-center gap-2 cursor-pointer"
            >
              <input
                type="checkbox"
                :value="perm.code"
                v-model="formData.permissions"
                class="rounded border-surface-light text-primary focus:ring-primary/30"
              />
              <span class="text-sm text-slate-300">{{ perm.name }}</span>
            </label>
          </div>
        </div>
        <div class="flex justify-end gap-3 pt-4">
          <el-button @click="modalOpen = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">
            {{ modalMode === 'create' ? '创建' : '保存' }}
          </el-button>
        </div>
      </div>
    </Modal>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { adminApi } from '@/services/request'
import Modal from '@/components/common/Modal.vue'
import Input from '@/components/common/Input.vue'

const roles = ref([])
const loading = ref(true)

const modalOpen = ref(false)
const modalMode = ref('create')
const formData = ref({ name: '', code: '', description: '', permissions: [] })

const availablePermissions = [
  { code: 'video:read', name: '查看视频' },
  { code: 'video:write', name: '管理视频' },
  { code: 'danmaku:read', name: '查看弹幕' },
  { code: 'danmaku:write', name: '管理弹幕' },
  { code: 'user:read', name: '查看用户' },
  { code: 'user:write', name: '管理用户' },
  { code: 'report:read', name: '查看举报' },
  { code: 'report:write', name: '处理举报' },
  { code: 'announcement:read', name: '查看公告' },
  { code: 'announcement:write', name: '管理公告' },
  { code: 'role:read', name: '查看角色' },
  { code: 'role:write', name: '管理角色' },
  { code: 'stats:read', name: '查看统计' },
]

const fetchRoles = async () => {
  loading.value = true
  try {
    const data = await adminApi.getRoleList()
    roles.value = data.records || data.list || data || []
  } catch (e) {
    console.error('Failed to fetch roles:', e)
  } finally {
    loading.value = false
  }
}

const openCreateModal = () => {
  modalMode.value = 'create'
  formData.value = { name: '', code: '', description: '', permissions: [] }
  modalOpen.value = true
}

const openEditModal = (role) => {
  modalMode.value = 'edit'
  formData.value = {
    id: role.id,
    name: role.name,
    code: role.code,
    description: role.description || '',
    permissions: role.permissions || [],
  }
  modalOpen.value = true
}

const handleSubmit = async () => {
  try {
    if (modalMode.value === 'create') {
      await adminApi.createRole(formData.value)
    } else {
      await adminApi.updateRole(formData.value.id, formData.value)
    }
    modalOpen.value = false
    fetchRoles()
  } catch (e) {
    console.error('Failed to save role:', e)
  }
}

const handleDelete = async (id) => {
  if (!confirm('确定要删除该角色吗？')) return
  try {
    await adminApi.deleteRole(id)
    fetchRoles()
  } catch (e) {
    console.error('Failed to delete role:', e)
  }
}

onMounted(fetchRoles)
</script>
