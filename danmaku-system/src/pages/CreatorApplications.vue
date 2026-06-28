<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between flex-wrap gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-50 tracking-tight">创作者申请</h1>
        <p class="text-sm text-slate-500 mt-1">审核用户提交的创作者认证申请</p>
      </div>
      <el-select v-model="filterStatus" @change="page = 1; fetchApplications()" style="width: 120px" placeholder="状态筛选">
        <el-option label="全部" :value="null" />
        <el-option label="待审核" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="已拒绝" :value="2" />
      </el-select>
    </div>

    <div class="glass-card overflow-hidden">
      <el-table :data="applications" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="申请人" min-width="120">
          <template #default="{ row }">{{ row.username || `用户${row.userId}` }}</template>
        </el-table-column>
        <el-table-column label="状态" min-width="100">
          <template #default="{ row }">
            <Badge :variant="statusMap[row.status]?.variant || 'default'">
              {{ statusMap[row.status]?.label || '未知' }}
            </Badge>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" min-width="160" />
        <el-table-column label="操作" min-width="120">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" text size="small" type="primary" @click="openReviewDialog(row)">
              审核
            </el-button>
            <span v-else class="text-slate-500 text-sm">
              {{ row.status === 1 ? '已通过' : row.status === 2 ? '已拒绝' : '-' }}
            </span>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="total > pageSize" class="flex items-center justify-between px-6 py-3 border-t border-surface-light">
        <span class="text-sm text-slate-400">共 {{ total }} 条</span>
        <div class="flex items-center gap-2">
          <el-button size="small" :disabled="page === 1" @click="page--; fetchApplications()">上一页</el-button>
          <span class="text-sm text-slate-400">{{ page }} / {{ totalPages }}</span>
          <el-button size="small" :disabled="page >= totalPages" @click="page++; fetchApplications()">下一页</el-button>
        </div>
      </div>
    </div>

    <el-dialog v-model="reviewDialogVisible" title="审核创作者申请" width="500px">
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="审核结果">
          <el-select v-model="reviewForm.status" style="width: 100%">
            <el-option label="通过" :value="1" />
            <el-option label="拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="审核意见">
          <el-input v-model="reviewForm.reviewComment" type="textarea" :rows="3" placeholder="请输入审核意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/services/request'
import Badge from '@/components/common/Badge.vue'

const applications = ref([])
const loading = ref(true)
const filterStatus = ref(null)
const page = ref(1)
const total = ref(0)
const pageSize = 10

const reviewDialogVisible = ref(false)
const currentApp = ref(null)
const reviewForm = ref({ status: 1, reviewComment: '' })

const statusMap = {
  0: { label: '待审核', variant: 'warning' },
  1: { label: '已通过', variant: 'success' },
  2: { label: '已拒绝', variant: 'danger' },
}

const totalPages = computed(() => Math.ceil(total.value / pageSize))

const fetchApplications = async () => {
  loading.value = true
  try {
    const params = { page: page.value, size: pageSize }
    if (filterStatus.value !== null) params.status = filterStatus.value
    const data = await adminApi.getCreatorApplicationList(params)
    applications.value = data?.records || []
    total.value = data?.total || 0
  } catch (e) {
    console.error('Failed to fetch applications:', e)
    ElMessage.error(e.message || '获取申请列表失败')
  } finally {
    loading.value = false
  }
}

const openReviewDialog = (app) => {
  currentApp.value = app
  reviewForm.value = { status: 1, reviewComment: '' }
  reviewDialogVisible.value = true
}

const submitReview = async () => {
  if (!currentApp.value) return
  try {
    await adminApi.reviewCreatorApplication(currentApp.value.id, reviewForm.value)
    reviewDialogVisible.value = false
    fetchApplications()
  } catch (e) {
    ElMessage.error(e.message || '审核失败')
  }
}

onMounted(fetchApplications)
</script>
