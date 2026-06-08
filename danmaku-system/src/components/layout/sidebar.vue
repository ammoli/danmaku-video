<template>
  <aside
    class="fixed left-0 top-0 h-full bg-surface border-r border-surface-light transition-all duration-300 z-50"
    :class="collapsed ? 'w-16' : 'w-60'"
  >
    <div class="flex items-center h-16 px-4 border-b border-surface-light">
      <h1
        v-show="!collapsed"
        class="text-lg font-bold bg-gradient-to-r from-primary to-secondary bg-clip-text text-transparent"
      >
        弹幕管理后台
      </h1>
      <button
        class="ml-auto p-2 rounded-lg hover:bg-surface-light transition-colors"
        @click="$emit('toggle')"
      >
        <el-icon class="text-slate-400" :size="20">
          <ArrowRight v-if="collapsed" />
          <ArrowLeft v-else />
        </el-icon>
      </button>
    </div>

    <nav class="p-3 space-y-1">
      <router-link
        v-for="item in navItems"
        :key="item.path"
        :to="item.path"
        custom
        v-slot="{ isActive, navigate }"
      >
        <div
          @click="navigate"
          class="flex items-center gap-3 px-3 py-2.5 rounded-lg transition-all duration-200 cursor-pointer"
          :class="isActive
            ? 'bg-primary/20 text-primary border-l-2 border-primary'
            : 'text-slate-400 hover:bg-surface-light hover:text-slate-200'"
        >
          <el-icon :size="20" class="flex-shrink-0">
            <component :is="item.icon" />
          </el-icon>
          <span v-show="!collapsed" class="text-sm">{{ item.label }}</span>
        </div>
      </router-link>
    </nav>

    <div class="absolute bottom-0 left-0 right-0 p-3 border-t border-surface-light">
      <router-link to="/settings" custom v-slot="{ isActive, navigate }">
        <div
          @click="navigate"
          class="flex items-center gap-3 px-3 py-2.5 rounded-lg transition-all duration-200 cursor-pointer"
          :class="isActive
            ? 'bg-primary/20 text-primary border-l-2 border-primary'
            : 'text-slate-400 hover:bg-surface-light hover:text-slate-200'"
        >
          <el-icon :size="20" class="flex-shrink-0"><Setting /></el-icon>
          <span v-show="!collapsed" class="text-sm">系统设置</span>
        </div>
      </router-link>
    </div>
  </aside>
</template>

<script setup>
import {
  ArrowLeft,
  ArrowRight,
  Setting,
  Odometer,
  VideoCamera,
  ChatDotSquare,
  User,
  UserFilled,
  Warning,
  Bell,
  Key,
  DataAnalysis,
} from '@element-plus/icons-vue'

const navItems = [
  { path: '/', icon: 'Odometer', label: '概览仪表盘' },
  { path: '/videos', icon: 'VideoCamera', label: '视频管理' },
  { path: '/danmaku', icon: 'ChatDotSquare', label: '弹幕审核' },
  { path: '/users', icon: 'User', label: '用户管理' },
  { path: '/creator-applications', icon: 'UserFilled', label: '创作者审核' },
  { path: '/reports', icon: 'Warning', label: '举报管理' },
  { path: '/announcements', icon: 'Bell', label: '公告管理' },
  { path: '/roles', icon: 'Key', label: '角色管理' },
  { path: '/analytics', icon: 'DataAnalysis', label: '数据分析' },
]

defineProps({
  collapsed: {
    type: Boolean,
    default: false,
  },
})

defineEmits(['toggle'])
</script>
