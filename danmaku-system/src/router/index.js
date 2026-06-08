import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/pages/Login.vue')
  },
  {
    path: '/',
    component: () => import('@/components/layout/Layout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('@/pages/Dashboard.vue')
      },
      {
        path: 'videos',
        name: 'Videos',
        component: () => import('@/pages/Videos.vue')
      },
      {
        path: 'danmaku',
        name: 'DanmakuModeration',
        component: () => import('@/pages/DanmakuModeration.vue')
      },
      {
        path: 'danmaku/video/:videoId',
        name: 'VideoDanmakuList',
        component: () => import('@/pages/VideoDanmakuList.vue')
      },
      {
        path: 'video-review/:videoId',
        name: 'VideoReview',
        component: () => import('@/pages/VideoReview.vue')
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/pages/Users.vue')
      },
      {
        path: 'reports',
        name: 'Reports',
        component: () => import('@/pages/Reports.vue')
      },
      {
        path: 'creator-applications',
        name: 'CreatorApplications',
        component: () => import('@/pages/CreatorApplications.vue')
      },
      {
        path: 'announcements',
        name: 'Announcements',
        component: () => import('@/pages/Announcements.vue')
      },
      {
        path: 'roles',
        name: 'Roles',
        component: () => import('@/pages/Roles.vue')
      },
      {
        path: 'analytics',
        name: 'Analytics',
        component: () => import('@/pages/Analytics.vue')
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('@/pages/Settings.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('admin_token')

  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
