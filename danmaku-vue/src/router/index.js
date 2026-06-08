import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useModalStore } from '@/stores/modal'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/hot',
    name: 'Hot',
    component: () => import('@/views/Hot.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/follow',
    name: 'Follow',
    component: () => import('@/views/Follow.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/history',
    name: 'History',
    component: () => import('@/views/History.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/video/:id',
    name: 'VideoDetail',
    component: () => import('@/views/VideoDetail.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/manage',
    name: 'VideoManage',
    component: () => import('@/views/VideoManage.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/creator',
    name: 'CreatorCenter',
    component: () => import('@/views/CreatorCenter.vue'),
    meta: { requiresAuth: true },
    redirect: '/creator/home',
    children: [
      {
        path: 'home',
        name: 'CreatorHome',
        component: () => import('@/views/creator/Home.vue')
      },
      {
        path: 'overview',
        name: 'CreatorOverview',
        component: () => import('@/views/creator/DataOverview.vue')
      },
      {
        path: 'works',
        name: 'CreatorWorks',
        component: () => import('@/views/creator/WorksAnalysis.vue')
      },
      {
        path: 'works-manage',
        name: 'CreatorWorksManage',
        component: () => import('@/views/creator/WorksManage.vue')
      },
      {
        path: 'fans',
        name: 'CreatorFans',
        component: () => import('@/views/creator/Fans.vue')
      },
      {
        path: 'fans-analysis',
        name: 'CreatorFansAnalysis',
        component: () => import('@/views/creator/FansAnalysis.vue')
      },
      {
        path: 'follow',
        name: 'CreatorFollow',
        component: () => import('@/views/creator/Follow.vue')
      },
      {
        path: 'comments',
        name: 'CreatorComments',
        component: () => import('@/views/creator/Comments.vue')
      },
      {
        path: 'danmaku',
        name: 'CreatorDanmaku',
        component: () => import('@/views/creator/Danmaku.vue')
      },
      {
        path: 'messages',
        name: 'CreatorMessages',
        component: () => import('@/views/creator/MessagesWrapper.vue')
      },
      {
        path: 'upload',
        name: 'CreatorUpload',
        component: () => import('@/views/creator/Upload.vue')
      }
    ]
  },
  {
    path: '/creator-apply',
    name: 'CreatorApply',
    component: () => import('@/views/CreatorApply.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/notifications',
    redirect: '/messages'
  },
  {
    path: '/message',
    redirect: () => {
      return { path: '/messages', query: { tab: 'private' } }
    }
  },
  {
    path: '/messages',
    name: 'Messages',
    component: () => import('@/views/Favorites.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('@/views/FavoritesPage.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/user/:userId',
    name: 'UserProfile',
    component: () => import('@/views/UserProfile.vue'),
    meta: { requiresAuth: false }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  const modalStore = useModalStore()

  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    modalStore.openLoginModal()
    next(false)
    return
  }

  if (to.path.startsWith('/creator') && !to.path.startsWith('/creator-apply')) {
    if (!userStore.isLoggedIn) {
      modalStore.openLoginModal()
      next(false)
      return
    }
    if (userStore.userInfo === null) {
      await userStore.fetchUserInfo()
    }
    if (!userStore.isCreator) {
      next('/creator-apply')
      return
    }
  }

  next()
})

export default router
