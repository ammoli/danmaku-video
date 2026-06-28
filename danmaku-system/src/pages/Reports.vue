<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between flex-wrap gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-50 tracking-tight">举报管理</h1>
        <p class="text-sm text-slate-500 mt-1">处理用户举报内容，维护平台秩序</p>
      </div>
      <el-select v-model="filterStatus" @change="page = 1; fetchReports()" style="width: 120px" placeholder="状态筛选">
        <el-option label="全部" :value="null" />
        <el-option label="待处理" :value="0" />
        <el-option label="处理中" :value="1" />
        <el-option label="已处理" :value="2" />
        <el-option label="已驳回" :value="3" />
      </el-select>
    </div>

    <div class="glass-card overflow-hidden">
      <el-table :data="reports" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="举报类型" min-width="100">
          <template #default="{ row }">
            <Badge :variant="typeMap[row.type]?.variant || 'default'">
              {{ typeMap[row.type]?.label || '其他' }}
            </Badge>
          </template>
        </el-table-column>
        <el-table-column label="举报内容" min-width="200">
          <template #default="{ row }">
            <p class="text-sm text-slate-200 line-clamp-2">{{ row.content || row.reason }}</p>
          </template>
        </el-table-column>
        <el-table-column label="举报人" min-width="100">
          <template #default="{ row }">{{ row.reporterName || `用户${row.reporterId}` }}</template>
        </el-table-column>
        <el-table-column label="被举报对象" min-width="100">
          <template #default="{ row }">{{ row.targetType === 'danmaku' ? '弹幕' : row.targetType === 'video' ? '视频' : row.targetType || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" min-width="100">
          <template #default="{ row }">
            <Badge :variant="statusMap[row.status]?.variant || 'default'">
              {{ statusMap[row.status]?.label || '未知' }}
            </Badge>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="举报时间" min-width="160" />
        <el-table-column label="操作" min-width="120">
          <template #default="{ row }">
            <el-button v-if="row.status === 0 || row.status === 1" text size="small" type="primary" @click="openHandleDialog(row)">
              处理
            </el-button>
            <span v-else class="text-slate-500 text-sm">已处理</span>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="total > pageSize" class="flex items-center justify-between px-6 py-3 border-t border-surface-light">
        <span class="text-sm text-slate-400">共 {{ total }} 条</span>
        <div class="flex items-center gap-2">
          <el-button size="small" :disabled="page === 1" @click="page--; fetchReports()">上一页</el-button>
          <span class="text-sm text-slate-400">{{ page }} / {{ totalPages }}</span>
          <el-button size="small" :disabled="page >= totalPages" @click="page++; fetchReports()">下一页</el-button>
        </div>
      </div>
    </div>

    <el-dialog v-model="handleDialogVisible" title="处理举报" width="500px">
      <el-form :model="handleForm" label-width="80px">
        <el-form-item label="处理结果">
          <el-select v-model="handleForm.status" style="width: 100%">
            <el-option label="通过（删除违规内容）" :value="2" />
            <el-option label="驳回" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理说明">
          <el-input v-model="handleForm.handleResult" type="textarea" :rows="3" placeholder="请输入处理说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandle">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { adminApi } from '@/services/request'
import Badge from '@/components/common/Badge.vue'

const reports = ref([])
const loading = ref(true)
const filterStatus = ref(null)
const page = ref(1)
const total = ref(0)
const pageSize = 10

const handleDialogVisible = ref(false)
const currentReport = ref(null)
const handleForm = ref({ status: 2, handleResult: '' })

const typeMap = {
  1: { label: '色情低俗', variant: 'danger' },
  2: { label: '广告骚扰', variant: 'warning' },
  3: { label: '违法违规', variant: 'danger' },
  4: { label: '人身攻击', variant: 'warning' },
  5: { label: '垃圾信息', variant: 'info' },
}

const statusMap = {
  0: { label: '待处理', variant: 'warning' },
  1: { label: '处理中', variant: 'info' },
  2: { label: '已处理', variant: 'success' },
  3: { label: '已驳回', variant: 'default' },
}

const totalPages = computed(() => Math.ceil(total.value / pageSize))

const fetchReports = async () => {
  loading.value = true
  try {
    const params = { page: page.value, size: pageSize }
    if (filterStatus.value !== null) params.status = filterStatus.value
    const data = await adminApi.getReportList(params)
    reports.value = data?.records || []
    total.value = data?.total || 0
  } catch (e) {
    console.error('Failed to fetch reports:', e)
  } finally {
    loading.value = false
  }
}

const openHandleDialog = (report) => {
  currentReport.value = report
  handleForm.value = { status: 2, handleResult: '' }
  handleDialogVisible.value = true
}

const submitHandle = async () => {
  if (!currentReport.value) return
  try {
    await adminApi.handleReport(currentReport.value.id, handleForm.value)
    handleDialogVisible.value = false
    fetchReports()
  } catch (e) {
    ElMessage.error(e.message || '处理失败')
  }
}

onMounted(fetchReports)
</script>
