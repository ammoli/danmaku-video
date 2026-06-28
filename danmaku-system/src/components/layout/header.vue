<template>
  <header
    class="fixed top-0 right-0 h-16 border-b transition-all duration-300 z-40"
    :class="sidebarCollapsed ? 'left-16' : 'left-60'"
    :style="headerStyle"
  >
    <div class="flex items-center justify-between h-full px-6 gap-4">
      <div class="flex items-center gap-3 flex-shrink-0">
        <h2 class="text-lg font-semibold text-slate-100">{{ pageTitle }}</h2>
      </div>

      <div class="flex items-center flex-1 max-w-md">
        <div class="relative w-full group">
          <el-icon class="absolute left-3 top-1/2 -translate-y-1/2 text-slate-500 group-focus-within:text-primary transition-colors" :size="16">
            <Search />
          </el-icon>
          <input
            type="text"
            placeholder="搜索视频、用户、弹幕..."
            class="w-full pl-10 pr-4 py-2 rounded-xl text-sm text-slate-200 placeholder:text-slate-500 transition-all duration-200 focus:outline-none search-input"
          />
        </div>
      </div>

      <div class="flex items-center gap-3 pl-3 border-l border-white/5">
        <div class="flex items-center gap-2.5 px-2 py-1.5 rounded-xl hover:bg-white/5 transition-colors cursor-pointer">
          <img
            v-if="userStore.avatar"
            :src="userStore.avatar"
            :alt="userStore.nickname"
            class="w-8 h-8 rounded-full object-cover ring-2 ring-white/10"
          />
          <div
            v-else
            class="w-8 h-8 rounded-full flex items-center justify-center ring-2 ring-white/10"
            style="background: linear-gradient(135deg, #8B5CF6, #06B6D4);"
          >
            <el-icon class="text-white" :size="16"><User /></el-icon>
          </div>
          <div class="hidden md:block">
            <p class="text-sm font-medium text-slate-200 leading-tight">{{ userStore.nickname }}</p>
            <p v-if="userStore.email" class="text-xs text-slate-500 leading-tight">{{ userStore.email }}</p>
          </div>
        </div>
        <button
          v-if="userStore.isLoggedIn"
          type="button"
          class="w-9 h-9 rounded-xl flex items-center justify-center text-slate-400 hover:text-red-400 hover:bg-red-500/10 transition-all"
          title="退出登录"
          aria-label="退出登录"
          @click="handleLogout"
        >
          <el-icon :size="16">
            <SwitchButton />
          </el-icon>
        </button>
      </div>
    </div>
  </header>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search, User, SwitchButton } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗?', '提示', {
      confirmButtonText: '退出',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch {
    return
  }
  try {
    await userStore.logout()
    ElMessage.success('已退出登录')
  } catch {
    ElMessage.warning('已清除本地会话')
  } finally {
    router.push('/login')
  }
}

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

const headerStyle = {
  background: 'rgba(11, 17, 32, 0.7)',
  backdropFilter: 'blur(16px)',
  borderColor: 'rgba(148, 163, 184, 0.08)',
}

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

<style scoped>
.search-input {
  background: rgba(19, 28, 49, 0.6);
  border: 1px solid rgba(148, 163, 184, 0.12);
}
.search-input:hover {
  border-color: rgba(148, 163, 184, 0.22);
}
.search-input:focus {
  background: rgba(19, 28, 49, 0.8);
  border-color: rgba(139, 92, 246, 0.5);
  box-shadow: 0 0 0 4px rgba(139, 92, 246, 0.1);
}
</style>
