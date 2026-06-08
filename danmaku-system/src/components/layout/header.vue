<template>
  <header
    class="fixed top-0 right-0 h-16 bg-surface/80 backdrop-blur-xl border-b border-surface-light transition-all duration-300 z-40"
    :class="sidebarCollapsed ? 'left-16' : 'left-60'"
  >
    <div class="flex items-center justify-between h-full px-6">
      <div class="flex items-center gap-4">
        <h2 class="text-lg font-medium text-slate-200">{{ pageTitle }}</h2>
      </div>

      <div class="flex items-center flex-1 max-w-md">
        <div class="relative w-full">
          <el-icon class="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" :size="16">
            <Search />
          </el-icon>
          <input
            type="text"
            placeholder="搜索视频、用户、弹幕..."
            class="w-full pl-10 pr-4 py-2 bg-background border border-surface-light rounded-lg text-sm text-slate-200 placeholder:text-slate-500 focus:outline-none focus:border-primary/50 focus:ring-1 focus:ring-primary/30 transition-all"
          />
        </div>
      </div>

      <div class="flex items-center gap-3 pl-4 border-l border-surface-light">
        <img
          v-if="userStore.avatar"
          :src="userStore.avatar"
          :alt="userStore.nickname"
          class="w-8 h-8 rounded-full object-cover"
        />
        <div
          v-else
          class="w-8 h-8 rounded-full bg-gradient-to-br from-primary to-secondary flex items-center justify-center"
        >
          <el-icon class="text-white" :size="16"><User /></el-icon>
        </div>
        <div class="hidden md:block">
          <p class="text-sm font-medium text-slate-200">{{ userStore.nickname }}</p>
          <p v-if="userStore.email" class="text-xs text-slate-500">{{ userStore.email }}</p>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Search, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const userStore = useUserStore()

const PATH_TITLES = {
  '/': '概览仪表盘',
  '/videos': '视频管理',
  '/danmaku': '弹幕审核',
  '/users': '用户管理',
  '/reports': '举报管理',
  '/creator-applications': '创作者审核',
  '/announcements': '公告管理',
  '/roles': '角色管理',
  '/analytics': '数据分析',
  '/settings': '系统设置',
}

const pageTitle = computed(() => PATH_TITLES[route.path] || '弹幕管理后台')

onMounted(() => {
  if (userStore.isLoggedIn && !userStore.adminInfo.id) {
    userStore.fetchAdminInfo().catch(() => {})
  }
})

defineProps({
  sidebarCollapsed: {
    type: Boolean,
    default: false,
  },
})
</script>
