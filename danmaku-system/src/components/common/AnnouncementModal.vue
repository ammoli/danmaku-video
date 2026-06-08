<template>
  <Modal v-model="isOpen" :title="mode === 'create' ? '发布公告' : '编辑公告'" size="lg">
    <div class="space-y-4">
      <Input
        label="公告标题"
        placeholder="请输入公告标题"
        v-model="formData.title"
        :error="errors.title"
      />

      <div class="space-y-1.5">
        <label class="block text-sm font-medium text-slate-300">公告内容</label>
        <textarea
          placeholder="请输入公告内容"
          v-model="formData.content"
          rows="5"
          class="w-full px-4 py-2 bg-background border rounded-lg text-sm text-slate-200 placeholder:text-slate-500 focus:outline-none focus:border-primary/50 focus:ring-1 focus:ring-primary/30 transition-all resize-none"
          :class="errors.content ? 'border-accent' : 'border-surface-light'"
        />
        <p v-if="errors.content" class="text-xs text-accent">{{ errors.content }}</p>
      </div>

      <div class="grid grid-cols-2 gap-4">
        <div class="space-y-1.5">
          <label class="block text-sm font-medium text-slate-300">公告类型</label>
          <el-select v-model="formData.type" class="w-full">
            <el-option
              v-for="opt in TYPE_OPTIONS"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </div>

        <div v-if="mode === 'edit'" class="space-y-1.5">
          <label class="block text-sm font-medium text-slate-300">状态</label>
          <el-select v-model="formData.status" class="w-full">
            <el-option
              v-for="opt in STATUS_OPTIONS"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </div>
      </div>

      <div class="flex justify-end gap-3 pt-4">
        <el-button @click="handleClose" :disabled="saving">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="saving">
          {{ mode === 'create' ? '发布' : '保存' }}
        </el-button>
      </div>
    </div>
  </Modal>
</template>

<script setup>
import { ref, watch } from 'vue'
import Modal from './Modal.vue'
import Input from './Input.vue'

const TYPE_OPTIONS = [
  { value: 1, label: '系统公告' },
  { value: 2, label: '活动公告' },
  { value: 3, label: '维护通知' },
]

const STATUS_OPTIONS = [
  { value: 1, label: '启用' },
  { value: 0, label: '禁用' },
]

const props = defineProps({
  open: {
    type: Boolean,
    default: false,
  },
  initialData: {
    type: Object,
    default: null,
  },
  mode: {
    type: String,
    default: 'create',
  },
  saving: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['close', 'submit'])

const isOpen = ref(false)
const formData = ref({
  title: '',
  content: '',
  type: 1,
  status: 1,
})
const errors = ref({})

watch(() => props.open, (val) => {
  isOpen.value = val
  if (val) {
    if (props.initialData) {
      formData.value = { ...props.initialData }
    } else {
      formData.value = { title: '', content: '', type: 1, status: 1 }
    }
    errors.value = {}
  }
})

watch(isOpen, (val) => {
  if (!val) emit('close')
})

const handleClose = () => {
  isOpen.value = false
}

const validate = () => {
  const newErrors = {}
  if (!formData.value.title.trim()) {
    newErrors.title = '请输入公告标题'
  }
  if (!formData.value.content.trim()) {
    newErrors.content = '请输入公告内容'
  }
  errors.value = newErrors
  return Object.keys(newErrors).length === 0
}

const handleSubmit = () => {
  if (!validate()) return
  emit('submit', { ...formData.value })
}
</script>
