<template>
  <aside
    class="fixed left-0 top-0 h-full border-r transition-all duration-300 z-50"
    :class="collapsed ? 'w-16' : 'w-60'"
    :style="sidebarStyle"
  >
    <!-- Logo 区 -->
    <div class="flex items-center h-16 px-4 border-b border-white/5">
      <div v-show="!collapsed" class="flex items-center gap-2.5 overflow-hidden">
        <div class="w-8 h-8 rounded-lg flex items-center justify-center flex-shrink-0"
          style="background: linear-gradient(135deg, #8B5CF6, #06B6D4); box-shadow: 0 4px 12px rgba(139, 92, 246, 0.4);">
          <el-icon class="text-white" :size="18"><VideoCamera /></el-icon>
        </div>
        <h1 class="text-base font-bold tracking-tight bg-gradient-to-r from-primary to-secondary bg-clip-text text-transparent whitespace-nowrap">
          弹幕管理后台
        </h1>
      </div>
      <div v-show="collapsed" class="w-8 h-8 rounded-lg flex items-center justify-center mx-auto"
        style="background: linear-gradient(135deg, #8B5CF6, #06B6D4); box-shadow: 0 4px 12px rgba(139, 92, 246, 0.4);">
        <el-icon class="text-white" :size="18"><VideoCamera /></el-icon>
      </div>
      <button
        v-show="!collapsed"
        class="ml-auto p-1.5 rounded-lg text-slate-500 hover:text-slate-300 hover:bg-white/5 transition-colors"
        @click="$emit('toggle')"
        title="折叠"
      >
        <el-icon :size="18"><ArrowLeft /></el-icon>
      </button>
    </div>

    <!-- 折叠态展开按钮 -->
    <div v-show="collapsed" class="px-2 pt-3">
      <button
        class="w-full p-2 rounded-lg text-slate-500 hover:text-slate-300 hover:bg-white/5 transition-colors flex justify-center"
        @click="$emit('toggle')"
        title="展开"
      >
        <el-icon :size="18"><ArrowRight /></el-icon>
      </button>
    </div>

    <!-- 导航分组 -->
    <nav class="px-3 py-3 space-y-0.5 overflow-y-auto" style="height: calc(100% - 14rem);">
      <p v-show="!collapsed" class="px-3 pt-2 pb-1.5 text-[11px] font-semibold uppercase tracking-wider text-slate-600">
        主菜单
      </p>
      <router-link
        v-for="item in navItems"
        :key="item.path"
        :to="item.path"
        custom
        v-slot="{ isActive, isExactActive, navigate }"
      >
        <div
          @click="navigate"
          class="relative flex items-center gap-3 px-3 py-2.5 rounded-xl transition-all duration-200 cursor-pointer group"
          :class="isItemActive(item, isActive, isExactActive)
            ? 'text-white'
            : 'text-slate-400 hover:text-slate-200 hover:bg-white/5'"
          :style="isItemActive(item, isActive, isExactActive) ? activeStyle : ''"
          :title="collapsed ? item.label : ''"
        >
          <!-- 激活态左侧光条 -->
          <span
            v-if="isItemActive(item, isActive, isExactActive)"
            class="absolute left-0 top-1/2 -translate-y-1/2 w-1 h-5 rounded-r-full bg-primary"
            style="box-shadow: 0 0 8px rgba(139, 92, 246, 0.6);"
          />
          <el-icon :size="20" class="flex-shrink-0 transition-transform group-hover:scale-110">
            <component :is="item.icon" />
          </el-icon>
          <span v-show="!collapsed" class="text-sm font-medium whitespace-nowrap">{{ item.label }}</span>
        </div>
      </router-link>
    </nav>

    <!-- 底部设置区 -->
    <div class="absolute bottom-0 left-0 right-0 p-3 border-t border-white/5">
      <router-link to="/settings" custom v-slot="{ isActive, navigate }">
        <div
          @click="navigate"
          class="relative flex items-center gap-3 px-3 py-2.5 rounded-xl transition-all duration-200 cursor-pointer group"
          :class="isActive
            ? 'text-white'
            : 'text-slate-400 hover:text-slate-200 hover:bg-white/5'"
          :style="isActive ? activeStyle : ''"
          :title="collapsed ? '系统设置' : ''"
        >
          <span
            v-if="isActive"
            class="absolute left-0 top-1/2 -translate-y-1/2 w-1 h-5 rounded-r-full bg-primary"
            style="box-shadow: 0 0 8px rgba(139, 92, 246, 0.6);"
          />
          <el-icon :size="20" class="flex-shrink-0 transition-transform group-hover:scale-110"><Setting /></el-icon>
          <span v-show="!collapsed" class="text-sm font-medium">系统设置</span>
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

const sidebarStyle = {
  background: 'linear-gradient(180deg, rgba(19, 28, 49, 0.95) 0%, rgba(11, 17, 32, 0.95) 100%)',
  backdropFilter: 'blur(16px)',
  borderColor: 'rgba(148, 163, 184, 0.08)',
}

const activeStyle = {
  background: 'linear-gradient(90deg, rgba(139, 92, 246, 0.18) 0%, rgba(139, 92, 246, 0.06) 100%)',
  boxShadow: 'inset 0 0 0 1px rgba(139, 92, 246, 0.2)',
}

// 根路径 '/' 必须用精确匹配，否则所有子路由都会因包含匹配激活概览仪表盘
const isItemActive = (item, isActive, isExactActive) => {
  return item.path === '/' ? isExactActive : isActive
}

defineProps({
  collapsed: {
    type: Boolean,
    default: false,
  },
})

defineEmits(['toggle'])
</script>
