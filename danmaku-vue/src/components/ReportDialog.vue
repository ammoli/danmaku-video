<template>
  <el-dialog
    :model-value="modelValue"
    title="举报"
    width="480px"
    @update:model-value="$emit('update:modelValue', $event)"
    @close="handleClose"
  >
    <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
      <el-form-item label="举报类型" prop="category">
        <el-select v-model="form.category" placeholder="请选择举报类型" style="width: 100%">
          <el-option label="色情低俗" value="色情" />
          <el-option label="暴力血腥" value="暴力" />
          <el-option label="恶意广告" value="广告" />
          <el-option label="引战谩骂" value="恶意" />
          <el-option label="其他" value="其他" />
        </el-select>
      </el-form-item>
      <el-form-item label="举报原因" prop="reason">
        <el-input
          v-model="form.reason"
          type="textarea"
          :rows="4"
          placeholder="请详细描述举报原因..."
          maxlength="500"
          show-word-limit
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { reportApi } from '@/services/reportApi'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  targetId: {
    type: [Number, String],
    default: null
  },
  targetType: {
    type: Number,
    default: 1
  }
})

const emit = defineEmits(['update:modelValue', 'submitted'])

const formRef = ref(null)
const submitting = ref(false)
const form = ref({
  category: '',
  reason: ''
})

const rules = {
  category: [
    { required: true, message: '请选择举报类型', trigger: 'change' }
  ],
  reason: [
    { required: true, message: '请输入举报原因', trigger: 'blur' },
    { min: 1, message: '举报原因至少1个字符', trigger: 'blur' }
  ]
}

watch(() => props.modelValue, (val) => {
  if (val) {
    form.value = { category: '', reason: '' }
  }
})

const handleClose = () => {
  emit('update:modelValue', false)
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      await reportApi.submitReport({
        targetType: props.targetType,
        targetId: props.targetId,
        category: form.value.category,
        reason: form.value.reason
      })
      ElMessage.success('举报已提交，我们会尽快处理')
      emit('submitted')
      handleClose()
    } catch (e) {
      console.error(e)
      ElMessage.error('举报提交失败')
    } finally {
      submitting.value = false
    }
  })
}
</script>

<style scoped>
</style>
