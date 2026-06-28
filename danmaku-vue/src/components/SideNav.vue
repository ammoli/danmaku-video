<template>
  <!-- 移动端遮罩层 -->
  <div
    class="nav-overlay"
    v-if="sidebarStore.isOpen"
    @click="sidebarStore.close"
  ></div>

  <aside class="side-nav" :class="{ 'nav-open': sidebarStore.isOpen }">
    <div class="nav-logo">
      <router-link to="/home" @click="sidebarStore.close">
        <img :src="logoText" alt="莯郴" class="logo-text-img" />
      </router-link>
    </div>

    <nav class="nav-menu">
      <router-link
        v-for="item in navItems"
        :key="item.path"
        :to="item.path"
        class="nav-item"
        :class="{ active: isActive(item.path) }"
        @click="sidebarStore.close"
      >
        <span class="nav-icon" v-html="item.icon"></span>
        <span class="nav-label">{{ item.label }}</span>
        <button
          v-if="item.path === '/home'"
          class="nav-refresh-btn"
          type="button"
          title="刷新页面"
          aria-label="刷新页面"
          @click.stop.prevent="handleRefresh"
        >
          <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8" />
            <path d="M21 3v5h-5" />
            <path d="M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16" />
            <path d="M8 16H3v5" />
          </svg>
        </button>
      </router-link>
    </nav>

    <div class="nav-theme">
      <ThemeToggle />
    </div>

    <div class="nav-user" v-if="userStore.isLoggedIn">
      <button class="logout-btn" @click="handleLogout">退出</button>
    </div>
    <div class="nav-auth" v-else>
      <button class="auth-btn login-btn" @click="handleLogin">登录</button>
      <button class="auth-btn register-btn" @click="handleRegister">注册</button>
    </div>
  </aside>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useThemeStore } from '@/stores/theme'
import { useModalStore } from '@/stores/modal'
import { useSidebarStore } from '@/stores/sidebar'
import ThemeToggle from './ThemeToggle.vue'
import logoText from '@/assets/logo/logo-text.svg'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const themeStore = useThemeStore()
const modalStore = useModalStore()
const sidebarStore = useSidebarStore()

const homeIcon = computed(() => {
  if (themeStore.isDark) {
    return '<svg t="1776689974792" class="icon" viewBox="0 0 1025 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="11990" width="20" height="20"><path d="M779 1024H595V827.6c0-14.4-11.6-26-26-26h-93.2c-14.4 0-26 11.8-26 26V1024H251c-54.8 0-99.4-44.6-99.4-99.4V600.2l-112.2-35-9-9c-26.6-26.6-26.6-69.6 0-96.2L470 20.4c12.8-12.8 29.8-20 48-20s35.2 7 48 20l439.6 439.8c12.8 12.8 20 30 19.8 48 0 18.2-7.2 35.2-20 48l-9 9L878 600.4v324.2c0.2 54.8-44.2 99.4-99 99.4z" fill="#ffffff" p-id="11991"></path></svg>'
  }
  return '<svg t="1776689974792" class="icon" viewBox="0 0 1025 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="11990" width="20" height="20"><path d="M779 1024H595V827.6c0-14.4-11.6-26-26-26h-93.2c-14.4 0-26 11.8-26 26V1024H251c-54.8 0-99.4-44.6-99.4-99.4V600.2l-112.2-35-9-9c-26.6-26.6-26.6-69.6 0-96.2L470 20.4c12.8-12.8 29.8-20 48-20s35.2 7 48 20l439.6 439.8c12.8 12.8 20 30 19.8 48 0 18.2-7.2 35.2-20 48l-9 9L878 600.4v324.2c0.2 54.8-44.2 99.4-99 99.4z" fill="#666666" p-id="11991"></path></svg>'
})

const historyIcon = computed(() => {
  if (themeStore.isDark) {
    return '<svg t="1776689124445" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="7610" width="20" height="20"><path d="M511.998 64C264.574 64 64 264.574 64 511.998S264.574 960 511.998 960 960 759.422 960 511.998 759.422 64 511.998 64z m353.851 597.438c-82.215 194.648-306.657 285.794-501.306 203.579S78.749 558.36 160.964 363.711 467.621 77.917 662.27 160.132c168.009 70.963 262.57 250.652 225.926 429.313a383.995 383.995 0 0 1-22.347 71.993z" fill="#ffffff" p-id="7611"></path><path d="M543.311 498.639V256.121c0-17.657-14.314-31.97-31.97-31.97s-31.97 14.314-31.97 31.97v269.005l201.481 201.481c12.485 12.485 32.728 12.485 45.213 0s12.485-32.728 0-45.213L543.311 498.639z" fill="#ffffff" p-id="7612"></path></svg>'
  }
  return '<svg t="1776689124445" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="7610" width="20" height="20"><path d="M511.998 64C264.574 64 64 264.574 64 511.998S264.574 960 511.998 960 960 759.422 960 511.998 759.422 64 511.998 64z m353.851 597.438c-82.215 194.648-306.657 285.794-501.306 203.579S78.749 558.36 160.964 363.711 467.621 77.917 662.27 160.132c168.009 70.963 262.57 250.652 225.926 429.313a383.995 383.995 0 0 1-22.347 71.993z" fill="#666666" p-id="7611"></path><path d="M543.311 498.639V256.121c0-17.657-14.314-31.97-31.97-31.97s-31.97 14.314-31.97 31.97v269.005l201.481 201.481c12.485 12.485 32.728 12.485 45.213 0s12.485-32.728 0-45.213L543.311 498.639z" fill="#666666" p-id="7612"></path></svg>'
})

const navItems = computed(() => [
    { path: '/home', label: '首页', icon: homeIcon.value },
    { path: '/hot', label: '热门', icon: '<svg t="1776689814776" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="8804" width="20" height="20"><path d="M854.456 823.017c5.906-8.442 10.995-17.81 15.102-28.309C987.665 491.696 579.58 48.843 537.014 3.807c0.1 0.165 0.207 0.363 0.298 0.529-2.627-2.792-4.105-4.329-4.105-4.329 6.212 28.647 10.144 55.329 12.242 80.458-0.115-0.867-0.189-1.702-0.307-2.569 2.983 33.158 2.553 63.407-0.651 91.353-0.496 4.229-1 8.467-1.62 12.597-0.098 0.668-0.23 1.33-0.33 1.99-20.503 130.632-104.734 208.479-194.253 289.646-23.411-22.543-37.247-55.049-37.238-102.811 0.083-21.742 2.999-46.622 9.186-75.154l-0.207 0.141c0.074-0.354 0.132-0.685 0.207-1.048 0 0-63.854 41.285-116.968 119.19-0.009-0.008-0.017-0.025-0.017-0.025-0.182 0.264-0.355 0.563-0.545 0.827-3.403 5.022-6.766 10.16-10.053 15.48-0.157 0.239-0.298 0.495-0.447 0.735a430.615 430.615 0 0 0-8.847 15.075 376.645 376.645 0 0 0-1.991 3.569c-2.883 5.253-5.716 10.605-8.434 16.116-0.133 0.272-0.281 0.537-0.414 0.809a407.245 407.245 0 0 0-8.095 17.627c-0.627 1.446-1.223 2.917-1.833 4.371a380.69 380.69 0 0 0-5.89 14.935c-0.528 1.421-1.074 2.808-1.586 4.229-1.09 3.058-2.115 6.163-3.139 9.285-0.025 0.066-0.05 0.132-0.066 0.198-1.049 3.172-2.098 6.345-3.064 9.582-0.396 1.306-0.744 2.66-1.123 3.982a368.612 368.612 0 0 0-4.296 16.331 316.228 316.228 0 0 0-1.338 5.69c-1.537 6.873-2.958 13.812-4.122 20.933 0 0.05-0.017 0.1-0.017 0.148a329.55 329.55 0 0 0-1.727 11.696c-0.032 0.266-0.065 0.529-0.099 0.794a352.944 352.944 0 0 0-1.272 11.283c-0.05 0.43-0.083 0.86-0.124 1.298a391.231 391.231 0 0 0-0.884 11.044c-0.033 0.545-0.066 1.106-0.091 1.651a358.25 358.25 0 0 0-0.504 10.922l-0.05 1.949a366.226 366.226 0 0 0-0.124 10.87v2.164c0.033 3.618 0.115 7.253 0.256 10.912 0.025 0.769 0.042 1.545 0.083 2.313 0.157 3.659 0.363 7.344 0.62 11.044 0.074 0.793 0.115 1.57 0.173 2.362 0.281 3.733 0.636 7.492 1.024 11.268 0.083 0.784 0.157 1.553 0.248 2.33 0.413 3.849 0.917 7.734 1.537 11.634 0.124 0.802 0.264 1.586 0.396 2.38 0.685 4.039 1.461 8.103 2.312 12.167 0.181 0.884 0.338 1.776 0.528 2.66a373.112 373.112 0 0 0 3.139 13.896 322.31 322.31 0 0 0 1.81 7.237c0.727 2.769 1.495 5.53 2.279 8.308 0.091 0.314 0.157 0.644 0.24 0.958 0 0.017 0.009 0.041 0.009 0.058a371.168 371.168 0 0 0 4.213 13.516c0.165 0.512 0.338 1.024 0.511 1.537 0.686 2.082 1.404 4.155 2.122 6.245 0.297 0.843 0.594 1.686 0.899 2.53a375.188 375.188 0 0 0 6.294 16.265c0.091 0.222 0.165 0.455 0.256 0.668 21.287 52.454 51.221 91.769 89.008 120.434-2.501-5.3-4.675-10.801-6.658-16.468-0.066-0.182-0.124-0.363-0.19-0.545a288.696 288.696 0 0 1-3.948-12.589c-0.025-0.091-0.058-0.182-0.083-0.272a292.383 292.383 0 0 1-4.27-15.38c-0.05-0.19-0.091-0.38-0.132-0.569a283.565 283.565 0 0 1-2.353-9.799c-0.05-0.231-0.107-0.463-0.157-0.694a295.956 295.956 0 0 1-2.791-13.063c-0.05-0.256-0.099-0.52-0.148-0.776a288.18 288.18 0 0 1-1.81-10.39c-0.05-0.322-0.099-0.652-0.14-0.974-0.256-1.794-0.512-3.597-0.744-5.417-0.025-0.198-0.05-0.405-0.074-0.602a288.55 288.55 0 0 1-1.107-10.218c-0.017-0.165-0.033-0.33-0.05-0.495a287.905 287.905 0 0 1-0.85-10.656c-0.017-0.281-0.042-0.553-0.058-0.843a290.76 290.76 0 0 1-0.512-10.821c-0.009-0.38-0.033-0.752-0.041-1.132-0.05-1.396-0.083-2.8-0.107-4.204l-0.05-1.628a290.505 290.505 0 0 1 0-21.982l0.05-1.628c0.025-1.404 0.058-2.808 0.107-4.204 0.009-0.38 0.033-0.752 0.041-1.132 0.091-3.623 0.256-7.27 0.512-10.821 0.017-0.29 0.042-0.562 0.058-0.843 0.19-3.541 0.454-7.099 0.85-10.656 0.017-0.165 0.033-0.33 0.05-0.495 0.306-3.42 0.686-6.856 1.107-10.218 0.025-0.198 0.05-0.405 0.074-0.602 0.231-1.82 0.487-3.623 0.744-5.417 0.041-0.322 0.091-0.652 0.14-0.974 0.545-3.47 1.139-6.948 1.81-10.39 0.05-0.256 0.099-0.52 0.148-0.776 0.859-4.362 1.81-8.734 2.791-13.063 0.05-0.231 0.107-0.463 0.157-0.694 0.744-3.27 1.537-6.536 2.353-9.799 0.041-0.19 0.083-0.38 0.132-0.569 1.328-5.163 2.769-10.341 4.27-15.38 0.025-0.091 0.058-0.182 0.083-0.272 1.263-4.23 2.569-8.458 3.948-12.589 0.066-0.182 0.124-0.363 0.19-0.545 1.984-5.667 4.157-11.169 6.658-16.468 0.57 0.421 1.14 0.851 1.719 1.264 29.693 20.952 62.224 35.904 96.041 45.78 0.702 1.248 1.404 2.505 2.114 3.746 22.162 38.724 52.183 68.497 88.393 91.411z" fill="#EA5A47" p-id="8805"></path></svg>' },
    { path: '/follow', label: '关注', icon: '<svg t="1776689732917" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="7638" width="20" height="20"><path d="M512 901.746939c-13.583673 0-26.122449-4.179592-37.093878-13.061225-8.881633-7.314286-225.697959-175.020408-312.424489-311.379592C133.746939 532.37551 94.040816 471.24898 94.040816 384.522449c0-144.718367 108.146939-262.269388 240.326531-262.269388 67.395918 0 131.657143 30.82449 177.632653 84.636735 45.453061-54.334694 109.191837-84.636735 177.110204-84.636735 132.702041 0 240.326531 117.55102 240.326531 262.269388 0 85.159184-37.093878 143.673469-67.395919 191.216327l-1.044898 1.567346c-86.726531 136.359184-303.542857 304.587755-312.424489 311.379592-10.44898 8.359184-22.987755 13.061224-36.571429 13.061225z" fill="#E5404F" p-id="7639"></path></svg>' },
    { path: '/history', label: '历史', icon: historyIcon.value },
  ])

const isActive = (path) => {
  return route.path === path || route.fullPath.startsWith(path)
}

const handleLogout = () => {
  sidebarStore.close()
  userStore.logout()
  router.push('/home')
}

const handleLogin = () => {
  sidebarStore.close()
  modalStore.openLoginModal()
}

const handleRegister = () => {
  sidebarStore.close()
  modalStore.openRegisterModal()
}

const handleRefresh = () => {
  sidebarStore.close()
  window.location.reload()
}
</script>

<style scoped>
.side-nav {
  position: fixed;
  left: 0;
  top: 0;
  width: 100px;
  height: 100vh;
  background: var(--dy-bg-secondary);
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
  z-index: var(--dy-z-modal);
  border-right: 1px solid var(--dy-border);
  transition: transform var(--dy-duration-normal) var(--dy-ease-standard);
}

.nav-logo {
  margin-bottom: 20px;
}

.nav-logo a {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.logo-text-img {
  width: 100%;
  max-width: 70px;
  height: auto;
  display: block;
}

.nav-menu {
  display: flex;
  flex-direction: column;
  gap: var(--dy-space-2);
  flex: 1;
}

.nav-divider {
  height: 1px;
  background: var(--dy-border);
  margin: var(--dy-space-2) var(--dy-space-2);
}

.nav-theme {
  margin: var(--dy-space-4) 0;
}

.nav-item {
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 4px;
  text-align: left;
  padding: 6px var(--dy-space-2);
  border-radius: var(--dy-radius-md);
  transition: all var(--dy-duration-fast) var(--dy-ease-standard);
  text-decoration: none;
}

.nav-item:hover {
  background: var(--dy-bg-hover);
}

.nav-item.active {
  background: var(--dy-bg-card);
}

.nav-item.active .nav-icon {
  transform: scale(1.1);
}

.nav-icon {
  font-size: var(--dy-text-3xl);
  transition: transform var(--dy-duration-fast) var(--dy-ease-standard);
}

.nav-label {
  font-size: var(--dy-text-lg);
  color: var(--dy-text-secondary);
}

.nav-item.active .nav-label {
  color: var(--dy-text-primary);
}

.nav-refresh-btn {
  margin-left: auto;
  background: transparent;
  border: none;
  padding: 4px;
  border-radius: 50%;
  cursor: pointer;
  color: var(--dy-text-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: background var(--dy-duration-fast) var(--dy-ease-standard),
    color var(--dy-duration-fast) var(--dy-ease-standard);
}

.nav-refresh-btn:hover {
  background: var(--dy-bg-hover);
  color: var(--dy-accent);
}

.nav-user,
.nav-auth {
  margin-top: auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--dy-space-2);
}

.user-avatar {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: var(--dy-radius-full);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--dy-text-md);
  font-weight: var(--dy-font-bold);
  color: white;
}

.user-avatar-img {
  width: 36px;
  height: 36px;
  border-radius: var(--dy-radius-full);
  object-fit: cover;
}

.user-name {
  font-size: 10px;
  color: var(--dy-text-secondary);
  max-width: 60px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.logout-btn {
  background: transparent;
  border: 1px solid var(--dy-border);
  color: var(--dy-text-secondary);
  padding: var(--dy-space-1) var(--dy-space-3);
  border-radius: var(--dy-radius-sm);
  font-size: var(--dy-text-xs);
  cursor: pointer;
  transition: all var(--dy-duration-fast) var(--dy-ease-standard);
}

.logout-btn:hover {
  border-color: var(--dy-accent);
  color: var(--dy-accent);
}

.auth-btn {
  padding: var(--dy-space-1) var(--dy-space-4);
  border-radius: var(--dy-radius-sm);
  font-size: var(--dy-text-sm);
  cursor: pointer;
  transition: all var(--dy-duration-fast) var(--dy-ease-standard);
  border: none;
  text-decoration: none;
  display: inline-block;
  text-align: center;
}

.login-btn {
  background: var(--dy-accent);
  color: white;
}

.login-btn:hover {
  background: var(--dy-accent-hover);
}

.register-btn {
  background: transparent;
  border: 1px solid var(--dy-border);
  color: var(--dy-text-secondary);
}

.register-btn:hover {
  border-color: var(--dy-text-secondary);
  color: var(--dy-text-primary);
}

/* ============================================================
   移动端抽屉化：默认隐藏，汉堡按钮唤出
   ============================================================ */
.nav-overlay {
  display: none;
}

@media (max-width: 768px) {
  .side-nav {
    transform: translateX(-100%);
    box-shadow: var(--dy-shadow-xl);
  }

  .side-nav.nav-open {
    transform: translateX(0);
  }

  .nav-overlay {
    display: block;
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.5);
    z-index: calc(var(--dy-z-modal) - 1);
    backdrop-filter: blur(4px);
    -webkit-backdrop-filter: blur(4px);
    animation: navOverlayFadeIn var(--dy-duration-fast) var(--dy-ease-standard);
  }
}

@keyframes navOverlayFadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}
</style>
