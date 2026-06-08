<template>
  <div class="space-y-6">
    <h1 class="text-2xl font-bold text-slate-100">系统设置</h1>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <div class="bg-surface rounded-xl p-6 border border-surface-light">
        <h2 class="text-lg font-semibold text-slate-200 mb-4">个人信息</h2>
        <div class="space-y-4">
          <Input label="用户名" v-model="profileForm.username" disabled />
          <Input label="昵称" v-model="profileForm.nickname" placeholder="请输入昵称" />
          <Input label="邮箱" v-model="profileForm.email" placeholder="请输入邮箱" />
          <el-button type="primary" @click="handleUpdateProfile">保存修改</el-button>
        </div>
      </div>

      <div class="bg-surface rounded-xl p-6 border border-surface-light">
        <h2 class="text-lg font-semibold text-slate-200 mb-4">修改密码</h2>
        <div class="space-y-4">
          <Input label="当前密码" type="password" v-model="passwordForm.oldPassword" placeholder="请输入当前密码" />
          <Input label="新密码" type="password" v-model="passwordForm.newPassword" placeholder="请输入新密码" />
          <Input label="确认密码" type="password" v-model="passwordForm.confirmPassword" placeholder="请再次输入新密码" />
          <el-button type="primary" @click="handleChangePassword">修改密码</el-button>
        </div>
      </div>
    </div>

    <div class="bg-surface rounded-xl p-6 border border-surface-light">
      <h2 class="text-lg font-semibold text-slate-200 mb-4">系统配置</h2>
      <div class="space-y-4">
        <div class="flex items-center justify-between py-3 border-b border-surface-light">
          <div>
            <p class="text-sm text-slate-200">弹幕自动审核</p>
            <p class="text-xs text-slate-500">开启后，弹幕将自动通过审核</p>
          </div>
          <el-switch v-model="systemConfig.autoApproveDanmaku" />
        </div>
        <div class="flex items-center justify-between py-3 border-b border-surface-light">
          <div>
            <p class="text-sm text-slate-200">弹幕过滤</p>
            <p class="text-xs text-slate-500">开启后，将自动过滤敏感词弹幕</p>
          </div>
          <el-switch v-model="systemConfig.danmakuFilter" />
        </div>
        <div class="flex items-center justify-between py-3 border-b border-surface-light">
          <div>
            <p class="text-sm text-slate-200">视频自动审核</p>
            <p class="text-xs text-slate-500">开启后，视频将自动通过审核</p>
          </div>
          <el-switch v-model="systemConfig.autoApproveVideo" />
        </div>
        <div class="flex items-center justify-between py-3">
          <div>
            <p class="text-sm text-slate-200">用户注册</p>
            <p class="text-xs text-slate-500">关闭后，新用户将无法注册</p>
          </div>
          <el-switch v-model="systemConfig.allowRegister" />
        </div>
        <el-button type="primary" @click="handleSaveConfig">保存配置</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { authApi } from '@/services/request'
import Input from '@/components/common/Input.vue'

const userStore = useUserStore()

const profileForm = ref({
  username: '',
  nickname: '',
  email: '',
})

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const systemConfig = ref({
  autoApproveDanmaku: false,
  danmakuFilter: true,
  autoApproveVideo: false,
  allowRegister: true,
})

const handleUpdateProfile = async () => {
  try {
    await userStore.updateAdminInfo({
      nickname: profileForm.value.nickname,
      email: profileForm.value.email,
    })
    ElMessage.success('个人信息更新成功')
  } catch (e) {
    ElMessage.error(e.message || '更新失败')
  }
}

const handleChangePassword = async () => {
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  try {
    await userStore.updatePassword(passwordForm.value.oldPassword, passwordForm.value.newPassword)
    ElMessage.success('密码修改成功')
    passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  } catch (e) {
    ElMessage.error(e.message || '修改失败')
  }
}

const handleSaveConfig = () => {
  ElMessage.info('系统配置功能开发中')
}

onMounted(() => {
  profileForm.value = {
    username: userStore.adminInfo.username || '',
    nickname: userStore.adminInfo.nickname || '',
    email: userStore.adminInfo.email || '',
  }
})
</script>
