<template>
  <div class="min-h-screen bg-background flex items-center justify-center p-4">
    <div class="w-full max-w-md">
      <div class="text-center mb-8">
        <h1 class="text-3xl font-bold bg-gradient-to-r from-primary to-secondary bg-clip-text text-transparent">
          弹幕管理后台
        </h1>
        <p class="text-slate-400 mt-2">登录您的管理账户</p>
      </div>

      <div class="bg-surface rounded-xl p-8 border border-surface-light">
        <form @submit.prevent="handleSubmit" class="space-y-6">
          <div class="space-y-2">
            <label class="block text-sm font-medium text-slate-300">用户名</label>
            <input
              type="text"
              v-model="form.username"
              placeholder="请输入用户名"
              class="w-full px-4 py-3 bg-background border border-surface-light rounded-lg text-slate-200 placeholder:text-slate-500 focus:outline-none focus:border-primary/50 focus:ring-1 focus:ring-primary/30 transition-all"
            />
          </div>

          <div class="space-y-2">
            <label class="block text-sm font-medium text-slate-300">密码</label>
            <div class="relative">
              <input
                :type="showPassword ? 'text' : 'password'"
                v-model="form.password"
                placeholder="请输入密码"
                class="w-full px-4 py-3 pr-12 bg-background border border-surface-light rounded-lg text-slate-200 placeholder:text-slate-500 focus:outline-none focus:border-primary/50 focus:ring-1 focus:ring-primary/30 transition-all"
              />
              <button
                type="button"
                @click="showPassword = !showPassword"
                class="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-300 transition-colors"
              >
                <el-icon :size="20">
                  <Hide v-if="showPassword" />
                  <View v-else />
                </el-icon>
              </button>
            </div>
          </div>

          <div v-if="error" class="p-3 bg-accent/10 border border-accent/20 rounded-lg">
            <p class="text-sm text-accent">{{ error }}</p>
          </div>

          <button
            type="submit"
            :disabled="loading"
            class="w-full py-3 bg-primary hover:bg-primary/90 disabled:bg-primary/50 text-white font-medium rounded-lg transition-all flex items-center justify-center gap-2"
          >
            <el-icon v-if="loading" class="animate-spin" :size="20"><Loading /></el-icon>
            {{ loading ? '登录中...' : '登录' }}
          </button>
        </form>
      </div>

      <p class="text-center text-slate-500 text-sm mt-6">
        © 2024 弹幕管理后台. All rights reserved.
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { View, Hide, Loading } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const form = ref({ username: '', password: '' })
const showPassword = ref(false)
const loading = ref(false)
const error = ref('')

const handleSubmit = async () => {
  error.value = ''

  if (!form.value.username.trim()) {
    error.value = '请输入用户名'
    return
  }
  if (!form.value.password) {
    error.value = '请输入密码'
    return
  }

  loading.value = true
  try {
    await userStore.login(form.value.username, form.value.password)
    router.push('/')
  } catch (e) {
    error.value = e.message || '登录失败'
  } finally {
    loading.value = false
  }
}
</script>
