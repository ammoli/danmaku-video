<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between flex-wrap gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-50 tracking-tight">用户管理</h1>
        <p class="text-sm text-slate-500 mt-1">管理平台用户、分配角色与状态</p>
      </div>
      <div class="flex items-center gap-3">
        <el-select v-model="filterRole" @change="page = 1; fetchUsers()" style="width: 120px" placeholder="角色筛选">
          <el-option label="全部" :value="null" />
          <el-option label="普通用户" :value="0" />
          <el-option label="UP主" :value="1" />
          <el-option label="管理员" :value="2" />
        </el-select>
        <el-select v-model="filterStatus" @change="page = 1; fetchUsers()" style="width: 120px" placeholder="状态筛选">
          <el-option label="全部" :value="null" />
          <el-option label="正常" :value="0" />
          <el-option label="禁用" :value="1" />
        </el-select>
      </div>
    </div>

    <div class="glass-card overflow-hidden">
      <el-table :data="users" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="用户" min-width="200">
          <template #default="{ row }">
            <div class="flex items-center gap-3">
              <el-avatar :size="32" :src="row.avatar">
                {{ row.username?.charAt(0) }}
              </el-avatar>
              <div>
                <p class="text-sm font-medium text-slate-200">{{ row.username }}</p>
                <p class="text-xs text-slate-500">{{ row.bio || '暂无简介' }}</p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="角色" min-width="100">
          <template #default="{ row }">
            <Badge :variant="roleMap[row.role]?.variant || 'default'">
              {{ roleMap[row.role]?.label || '未知' }}
            </Badge>
          </template>
        </el-table-column>
        <el-table-column label="创作者状态" min-width="100">
          <template #default="{ row }">
            <Badge v-if="row.role === 1" :variant="creatorStatusMap[row.creatorStatus]?.variant || 'default'">
              {{ creatorStatusMap[row.creatorStatus]?.label || '-' }}
            </Badge>
            <span v-else class="text-slate-500">-</span>
          </template>
        </el-table-column>
        <el-table-column label="账号状态" min-width="100">
          <template #default="{ row }">
            <Badge :variant="row.status === 0 ? 'success' : 'danger'">
              {{ row.status === 0 ? '禁用' : '正常' }}
            </Badge>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" min-width="160" />
        <el-table-column label="操作" min-width="180">
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <el-button text size="small" @click="openRoleModal(row)">分配角色</el-button>
              <el-button text size="small" @click="handleStatusChange(row.id, row.status === 0 ? 1 : 0)">
                {{ row.status === 0 ? '启用' : '禁止' }}
              </el-button>
              <el-button text size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="total > pageSize" class="flex items-center justify-between px-6 py-3 border-t border-surface-light">
        <span class="text-sm text-slate-400">共 {{ total }} 条</span>
        <div class="flex items-center gap-2">
          <el-button size="small" :disabled="page === 1" @click="page--; fetchUsers()">上一页</el-button>
          <span class="text-sm text-slate-400">{{ page }} / {{ totalPages }}</span>
          <el-button size="small" :disabled="page >= totalPages" @click="page++; fetchUsers()">下一页</el-button>
        </div>
      </div>
    </div>

    <Modal v-model="roleModalOpen" title="分配角色" size="lg">
      <div class="space-y-4">
        <div class="flex items-center gap-3 p-3 bg-background border border-surface-light rounded-lg">
          <el-avatar :size="40" :src="currentUser?.avatar">
            {{ currentUser?.username?.charAt(0) }}
          </el-avatar>
          <div>
            <p class="text-sm font-medium text-slate-200">{{ currentUser?.username }}</p>
            <p class="text-xs text-slate-500">当前角色：{{ roleMap[currentUser?.role]?.label || '未知' }}</p>
          </div>
        </div>

        <div class="space-y-1.5">
          <label class="block text-sm font-medium text-slate-300">选择角色</label>
          <div class="space-y-2 max-h-64 overflow-y-auto p-3 bg-background border border-surface-light rounded-lg">
            <label
              v-for="role in roleList"
              :key="role.id"
              class="flex items-start gap-3 p-3 rounded-lg cursor-pointer transition-colors border"
              :class="selectedRoleId === role.id
                ? 'bg-primary/10 border-primary/30'
                : 'border-transparent hover:bg-surface-light/50'"
              @click="selectedRoleId = role.id"
            >
              <input
                type="radio"
                :value="role.id"
                v-model="selectedRoleId"
                class="mt-0.5 border-surface-light text-primary focus:ring-primary/30"
              />
              <div class="flex-1 min-w-0">
                <div class="flex items-center gap-2">
                  <span class="text-sm font-medium text-slate-200">{{ role.name }}</span>
                  <code class="text-xs text-secondary bg-secondary/10 px-1.5 py-0.5 rounded">{{ role.code }}</code>
                </div>
                <p v-if="role.description" class="text-xs text-slate-500 mt-0.5">{{ role.description }}</p>
                <div v-if="selectedRoleId === role.id && role.permissions?.length" class="flex flex-wrap gap-1.5 mt-2">
                  <Badge
                    v-for="perm in role.permissions"
                    :key="perm"
                    variant="info"
                  >
                    {{ permissionNameMap[perm] || perm }}
                  </Badge>
                </div>
              </div>
            </label>
          </div>
        </div>

        <div class="flex justify-end gap-3 pt-4">
          <el-button @click="roleModalOpen = false">取消</el-button>
          <el-button type="primary" :loading="assignLoading" @click="handleAssignRole">确认分配</el-button>
        </div>
      </div>
    </Modal>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/services/request'
import Badge from '@/components/common/Badge.vue'
import Modal from '@/components/common/Modal.vue'

const users = ref([])
const loading = ref(true)
const filterRole = ref(null)
const filterStatus = ref(null)
const page = ref(1)
const total = ref(0)
const pageSize = 10

const roleModalOpen = ref(false)
const currentUser = ref(null)
const selectedRoleId = ref(null)
const roleList = ref([])
const assignLoading = ref(false)

const roleMap = {
  0: { label: '普通用户', variant: 'default' },
  1: { label: 'UP主', variant: 'info' },
  2: { label: '管理员', variant: 'warning' },
}

const creatorStatusMap = {
  0: { label: '非创作者', variant: 'default' },
  1: { label: '申请中', variant: 'warning' },
  2: { label: '已认证', variant: 'success' },
}

const permissionNameMap = {
  'video:read': '查看视频',
  'video:write': '管理视频',
  'danmaku:read': '查看弹幕',
  'danmaku:write': '管理弹幕',
  'user:read': '查看用户',
  'user:write': '管理用户',
  'report:read': '查看举报',
  'report:write': '处理举报',
  'announcement:read': '查看公告',
  'announcement:write': '管理公告',
  'role:read': '查看角色',
  'role:write': '管理角色',
  'stats:read': '查看统计',
}

const totalPages = computed(() => Math.ceil(total.value / pageSize))

const fetchUsers = async () => {
  loading.value = true
  try {
    const params = { page: page.value, size: pageSize }
    if (filterRole.value !== null) params.role = filterRole.value
    if (filterStatus.value !== null) params.status = filterStatus.value
    const data = await adminApi.getUserList(params)
    users.value = data?.records || []
    total.value = data?.total || 0
  } catch (e) {
    console.error('Failed to fetch users:', e)
  } finally {
    loading.value = false
  }
}

const fetchRoles = async () => {
  try {
    const data = await adminApi.getRoleList()
    roleList.value = data.records || data.list || data || []
  } catch (e) {
    console.error('Failed to fetch roles:', e)
  }
}

const openRoleModal = async (user) => {
  currentUser.value = user
  selectedRoleId.value = null
  roleModalOpen.value = true
  await fetchRoles()
}

const handleAssignRole = async () => {
  if (!selectedRoleId.value) {
    ElMessage.warning('请选择要分配的角色')
    return
  }
  assignLoading.value = true
  try {
    await adminApi.assignUserRole(currentUser.value.id, selectedRoleId.value)
    ElMessage.success('角色分配成功')
    roleModalOpen.value = false
    fetchUsers()
  } catch (e) {
    ElMessage.error(e.message || '角色分配失败')
  } finally {
    assignLoading.value = false
  }
}

const handleStatusChange = async (id, status) => {
  try {
    await adminApi.updateUserStatus(id, status)
    fetchUsers()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

const handleDelete = async (id) => {
  if (!confirm('确定要删除该用户吗？')) return
  try {
    await adminApi.deleteUser(id)
    fetchUsers()
  } catch (e) {
    ElMessage.error(e.message || '删除失败')
  }
}

onMounted(fetchUsers)
</script>
