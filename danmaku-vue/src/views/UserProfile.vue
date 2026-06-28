<template>
  <div class="user-profile-container">
    <SideNav />

    <main class="main-content">
      <AppHeader />

      <div class="profile-layout" v-if="userInfo">
        <aside class="profile-sidebar">
          <div class="user-card">
            <div class="avatar-section">
              <div class="avatar" v-if="!userInfo?.avatar">
                {{ userInfo?.username?.charAt(0) || 'U' }}
              </div>
              <img v-else :src="userInfo.avatar" alt="头像" class="avatar-img" />
              <div class="avatar-decoration"></div>
            </div>

            <div class="user-info">
              <h1 class="username">{{ userInfo?.username }}</h1>
              <p class="user-handle">@{{ userInfo?.username }}</p>
              <p class="user-bio" v-if="userInfo?.bio">{{ userInfo.bio }}</p>
            </div>

            <div class="user-stats">
              <div class="stat-item">
                <span class="stat-value">{{ formatCount(userInfo?.videoCount || 0) }}</span>
                <span class="stat-label">作品</span>
              </div>
              <div class="stat-divider"></div>
              <div class="stat-item">
                <span class="stat-value">{{ formatCount(userInfo?.followCount || 0) }}</span>
                <span class="stat-label">关注</span>
              </div>
              <div class="stat-divider"></div>
              <div class="stat-item">
                <span class="stat-value">{{ formatCount(userInfo?.fanCount || 0) }}</span>
                <span class="stat-label">粉丝</span>
              </div>
            </div>

            <div class="user-actions" v-if="!isCurrentUser">
              <button class="action-btn primary" v-if="!isFollowing" @click="handleFollow">
                <span class="btn-icon">+</span>
                <span>关注</span>
              </button>
              <button class="action-btn secondary" v-else @click="handleFollow">
                <span>已关注</span>
              </button>
              <button class="action-btn icon-btn" @click="handleMessage">
                <span>✉️</span>
              </button>
            </div>
          </div>

          <div class="edit-section" v-if="isCurrentUser">
            <button class="edit-btn" @click="openEditModal">
              <span class="edit-icon">✏️</span>
              <span>编辑资料</span>
            </button>
            <button class="edit-btn" style="margin-top: 8px" @click="showPasswordModal = true">
              <span class="edit-icon">🔑</span>
              <span>修改密码</span>
            </button>
          </div>

          <div class="data-card">
            <h3 class="card-title">数据概览</h3>
            <div class="data-list">
              <div class="data-item">
                <span class="data-label">累计播放</span>
                <span class="data-value">{{ formatCount(userStats.totalView) }}</span>
              </div>
              <div class="data-item">
                <span class="data-label">累计获赞</span>
                <span class="data-value">{{ formatCount(userStats.totalLike) }}</span>
              </div>
              <div class="data-item">
                <span class="data-label">累计收藏</span>
                <span class="data-value">{{ formatCount(userStats.totalFavorite) }}</span>
              </div>
            </div>
          </div>
        </aside>

        <section class="profile-main">
          <div class="content-tabs">
            <button
              v-for="tab in tabs"
              :key="tab.value"
              class="tab-item"
              :class="{ active: currentTab === tab.value }"
              @click="handleTabChange(tab.value)"
            >
              <span class="tab-icon">{{ tab.icon }}</span>
              <span class="tab-label">{{ tab.label }}</span>
              <span class="tab-count" v-if="tab.count">{{ tab.count }}</span>
            </button>
          </div>

          <div class="content-body">
            <div v-if="loading" class="content-loading">
              <el-icon class="is-loading"><Loading /></el-icon>
              <p>加载中...</p>
            </div>

            <div v-else-if="currentTab === 'video'">
              <div v-if="userVideos.length > 0" class="video-grid">
                <div
                  v-for="video in userVideos"
                  :key="video.id"
                  class="video-item"
                  @click="goToVideoDetail(video.id)"
                >
                  <div class="video-cover">
                    <img :src="video.coverUrl" :alt="video.title" />
                    <div class="video-duration">{{ formatDuration(video.duration) }}</div>
                    <div class="video-stats">
                      <span>▶ {{ formatCount(video.viewCount || 0) }}</span>
                      <span>💬 {{ formatCount(video.danmakuCount || 0) }}</span>
                    </div>
                  </div>
                  <h4 class="video-title">{{ video.title }}</h4>
                </div>
              </div>
              <div v-else class="content-empty">
                <span class="empty-icon">📭</span>
                <p>还没有投稿作品</p>
              </div>
            </div>

            <div v-else-if="currentTab === 'favorite' && isCurrentUser" class="favorite-content">
              <div class="favorite-header">
                <div class="favorite-tabs">
                  <button
                    v-for="sort in favoriteSorts"
                    :key="sort.value"
                    class="sort-btn"
                    :class="{ active: favoriteSort === sort.value }"
                    @click="handleFavoriteSortChange(sort.value)"
                  >
                    {{ sort.label }}
                  </button>
                </div>
                <span class="favorite-count">共 {{ favoriteTotal }} 个收藏</span>
              </div>

              <div v-if="loadingFavorites" class="content-loading">
                <el-icon class="is-loading"><Loading /></el-icon>
                <p>加载中...</p>
              </div>

              <div v-else-if="myFavorites.length > 0" class="video-grid">
                <div
                  v-for="video in myFavorites"
                  :key="video.id"
                  class="video-item favorite-item"
                  @click="goToVideoDetail(video.id)"
                >
                  <div class="video-cover">
                    <img :src="video.coverUrl" :alt="video.title" />
                    <div class="video-duration">{{ formatDuration(video.duration) }}</div>
                    <div class="video-stats">
                      <span>▶ {{ formatCount(video.viewCount || 0) }}</span>
                      <span>💬 {{ formatCount(video.danmakuCount || 0) }}</span>
                    </div>
                    <button
                      class="unfavorite-btn"
                      @click.stop="handleUnfavorite(video)"
                      title="取消收藏"
                    >
                      ⭐
                    </button>
                  </div>
                  <div class="video-info">
                    <h4 class="video-title">{{ video.title }}</h4>
                    <div class="video-meta">
                      <span class="uploader-name">{{ video.username || '未知UP主' }}</span>
                      <span class="favorite-time" v-if="video.favoriteTime">{{ formatTime(video.favoriteTime) }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <div v-else class="content-empty">
                <span class="empty-icon">⭐</span>
                <p>还没有收藏内容</p>
                <router-link to="/home" class="empty-action">去首页看看</router-link>
              </div>

              <div class="pagination-wrapper" v-if="favoriteTotal > pageSize">
                <el-pagination
                  v-model:current-page="favoritePage"
                  :page-size="pageSize"
                  :total="favoriteTotal"
                  layout="prev, pager, next"
                  @current-change="handleFavoritePageChange"
                />
              </div>
            </div>

            <div v-else-if="currentTab === 'history' && isCurrentUser" class="content-list">
              <div class="list-item" v-for="video in myHistory" :key="video.id" @click="goToVideoDetail(video.id)">
                <img :src="video.coverUrl" class="list-cover" />
                <div class="list-info">
                  <h4 class="list-title">{{ video.title }}</h4>
                  <p class="list-meta">{{ video.username }} · 观看至 {{ formatDuration(video.watchProgress || 0) }}</p>
                </div>
                <span class="list-time">{{ formatTime(video.watchTime) }}</span>
              </div>
              <div v-if="myHistory.length === 0" class="content-empty">
                <span class="empty-icon">📭</span>
                <p>还没有观看记录</p>
              </div>
            </div>
          </div>
        </section>
      </div>

      <el-empty v-else-if="!loading" description="用户不存在" />

      <el-dialog
        v-model="showEditModal"
        title="编辑资料"
        width="500px"
        class="edit-dialog"
      >
        <div class="edit-form">
          <div class="form-item avatar-upload">
            <label class="form-label">头像</label>
            <div class="avatar-upload-wrapper">
              <div class="avatar-preview" @click="triggerAvatarUpload">
                <img v-if="avatarPreview" :src="avatarPreview" alt="头像预览" class="preview-img" />
                <div v-else class="preview-placeholder">
                  {{ profileForm.username?.charAt(0) || 'U' }}
                </div>
                <div class="avatar-overlay">
                  <span class="upload-icon">📷</span>
                  <span class="upload-text">点击更换</span>
                </div>
              </div>
              <input
                ref="avatarInputRef"
                type="file"
                accept="image/*"
                class="hidden-input"
                @change="handleAvatarChange"
              />
              <div class="upload-hint">
                <p>支持 JPG、PNG 格式</p>
                <p>文件小于 2MB</p>
              </div>
            </div>
          </div>
          <div class="form-item">
            <label class="form-label">用户名</label>
            <input
              v-model="profileForm.username"
              type="text"
              class="form-input"
              placeholder="请输入用户名(4-20个字符)"
              @blur="checkUsernameAvailability"
            />
            <span class="form-hint">用户名注册后可修改一次</span>
          </div>
          <div class="form-item">
            <label class="form-label">个人简介</label>
            <textarea
              v-model="profileForm.bio"
              class="form-textarea"
              placeholder="介绍一下自己..."
              rows="4"
            ></textarea>
          </div>
        </div>
        <template #footer>
          <button class="dialog-btn cancel" @click="handleCancelEdit">取消</button>
          <button class="dialog-btn confirm" @click="handleUpdateProfile" :disabled="uploading">保存</button>
        </template>
      </el-dialog>

      <el-dialog v-model="showPasswordModal" title="修改密码" width="400px">
        <div class="edit-form">
          <div class="form-item">
            <label class="form-label">旧密码</label>
            <input v-model="passwordForm.oldPassword" type="password" class="form-input" placeholder="请输入旧密码" />
          </div>
          <div class="form-item">
            <label class="form-label">新密码</label>
            <input v-model="passwordForm.newPassword" type="password" class="form-input" placeholder="请输入新密码" />
          </div>
          <div class="form-item">
            <label class="form-label">确认新密码</label>
            <input v-model="passwordForm.confirmPassword" type="password" class="form-input" placeholder="请再次输入新密码" />
          </div>
        </div>
        <template #footer>
          <button class="dialog-btn cancel" @click="showPasswordModal = false">取消</button>
          <button class="dialog-btn confirm" @click="handleChangePassword" :disabled="passwordSubmitting">
            {{ passwordSubmitting ? '修改中...' : '确认修改' }}
          </button>
        </template>
      </el-dialog>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useRequireAuth } from '@/composables/useRequireAuth'
import { useModalStore } from '@/stores/modal'
import { userApi } from '@/services/userApi'
import { ossApi } from '@/services/ossApi'
import { videoApi } from '@/services/videoApi'
import { followApi } from '@/services/followApi'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import SideNav from '@/components/SideNav.vue'
import AppHeader from '@/components/AppHeader.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const { requireAuth } = useRequireAuth()
const modalStore = useModalStore()

const targetUserId = computed(() => route.params.userId)
const isCurrentUser = computed(() => userStore.userInfo && userStore.userInfo.id === targetUserId.value)

const userInfo = ref(null)
const userStats = reactive({
  totalView: 0,
  totalLike: 0,
  totalFavorite: 0
})
const showEditModal = ref(false)
const currentTab = ref('video')
const isFollowing = ref(false)
const avatarPreview = ref('')
const avatarFile = ref(null)
const uploading = ref(false)
const avatarInputRef = ref(null)
const userVideos = ref([])
const myFavorites = ref([])
const myHistory = ref([])
const loading = ref(false)
const loadingFavorites = ref(false)
const favoritePage = ref(1)
const favoriteTotal = ref(0)
const favoriteSort = ref('latest')
const pageSize = 20
const favoriteSorts = [
  { label: '最近收藏', value: 'latest' },
  { label: '最多播放', value: 'play' },
  { label: '最近投稿', value: 'newest' }
]
const showPasswordModal = ref(false)
const passwordSubmitting = ref(false)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const profileForm = reactive({
  username: '',
  bio: ''
})

const tabs = computed(() => {
  const baseTabs = [
    { label: '投稿', value: 'video', icon: '📹', count: userVideos.value.length }
  ]
  
  if (isCurrentUser.value) {
    baseTabs.push(
      { label: '收藏', value: 'favorite', icon: '⭐', count: favoriteTotal.value },
      { label: '历史', value: 'history', icon: '📜', count: myHistory.value.length }
    )
  }
  
  return baseTabs
})

const formatCount = (count) => {
  if (count >= 10000) {
    return (count / 10000).toFixed(1) + 'w'
  }
  if (count >= 1000) {
    return (count / 1000).toFixed(1) + 'k'
  }
  return count.toString()
}

const formatDuration = (seconds) => {
  if (!seconds) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const time = new Date(timeStr)
  const now = new Date()
  const diff = Math.floor((now - time) / 1000)

  if (diff < 60) return '刚刚'
  if (diff < 3600) return `${Math.floor(diff / 60)}分钟前`
  if (diff < 86400) return `${Math.floor(diff / 3600)}小时前`
  if (diff < 2592000) return `${Math.floor(diff / 86400)}天前`

  return time.toLocaleDateString('zh-CN')
}

const loadUserInfo = async () => {
  try {
    loading.value = true
    userInfo.value = await userApi.getUserById(targetUserId.value)
    profileForm.username = userInfo.value.username || ''
    profileForm.bio = userInfo.value.bio || ''
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadUserVideos = async () => {
  try {
    loading.value = true
    const data = await videoApi.getVideosByUserId(targetUserId.value)
    userVideos.value = data || []
    
    userStats.totalView = 0
    userStats.totalLike = 0
    userStats.totalFavorite = 0
    
    userVideos.value.forEach(video => {
      userStats.totalView += video.viewCount || 0
      userStats.totalLike += video.likeCount || 0
      userStats.totalFavorite += video.favoriteCount || 0
    })
  } catch (e) {
    console.error('加载用户视频失败:', e)
    userVideos.value = []
  } finally {
    loading.value = false
  }
}

const loadTabContent = async (tab) => {
  if (tab === 'video' && userVideos.value.length === 0) {
    await loadUserVideos()
  } else if (tab === 'favorite') {
    await loadMyFavorites()
  } else if (tab === 'history' && myHistory.value.length === 0) {
    myHistory.value = []
  }
}

const loadMyFavorites = async () => {
  try {
    loadingFavorites.value = true
    const params = {
      page: favoritePage.value,
      size: pageSize,
      sort: favoriteSort.value
    }
    const data = await videoApi.getMyFavorites(params)
    if (data?.records) {
      myFavorites.value = data.records
      favoriteTotal.value = data.total || data.records.length
    } else if (Array.isArray(data)) {
      myFavorites.value = data
      favoriteTotal.value = data.length
    } else {
      myFavorites.value = []
      favoriteTotal.value = 0
    }
  } catch (e) {
    console.error('加载收藏列表失败:', e)
    myFavorites.value = []
    favoriteTotal.value = 0
  } finally {
    loadingFavorites.value = false
  }
}

const handleFavoriteSortChange = async (sort) => {
  favoriteSort.value = sort
  favoritePage.value = 1
  await loadMyFavorites()
}

const handleFavoritePageChange = async (page) => {
  favoritePage.value = page
  await loadMyFavorites()
}

const handleUnfavorite = async (video) => {
  try {
    await videoApi.unfavoriteVideo(video.id)
    ElMessage.success('已取消收藏')
    await loadMyFavorites()
  } catch (e) {
    console.error('取消收藏失败:', e)
    ElMessage.error('操作失败')
  }
}

const handleTabChange = async (tab) => {
  currentTab.value = tab
  await loadTabContent(tab)
}

const goToVideoDetail = (videoId) => {
  router.push(`/video/${videoId}`)
}

const handleUpdateProfile = async () => {
  try {
    uploading.value = true
    let avatarUrl = userInfo.value?.avatar || ''

    if (avatarFile.value) {
      avatarUrl = await ossApi.uploadAvatar(avatarFile.value)
    }

    if (profileForm.username !== userInfo.value.username) {
      await userApi.updateUsername(profileForm.username)
    }

    await userApi.updateUserInfo({
      avatar: avatarUrl,
      bio: profileForm.bio
    })
    await userStore.fetchUserInfo()
    ElMessage.success('修改成功')
    showEditModal.value = false
    await loadUserInfo()
  } catch (e) {
    console.error(e)
  } finally {
    uploading.value = false
  }
}

const triggerAvatarUpload = () => {
  avatarInputRef.value?.click()
}

const handleAvatarChange = (event) => {
  const file = event.target.files?.[0]
  if (!file) return

  if (file.size > 2 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 2MB')
    return
  }

  if (!file.type.startsWith('image/')) {
    ElMessage.error('请上传图片文件')
    return
  }

  avatarFile.value = file
  avatarPreview.value = URL.createObjectURL(file)
}

const checkUsernameAvailability = () => {
  const username = profileForm.username
  if (username.length < 4 || username.length > 20) {
    ElMessage.warning('用户名为4-20个字符')
    return false
  }
  return true
}

const handleCancelEdit = () => {
  showEditModal.value = false
  avatarPreview.value = ''
  avatarFile.value = null
  profileForm.username = userInfo.value?.username || ''
  profileForm.bio = userInfo.value?.bio || ''
}

const handleFollow = async () => {
  if (!requireAuth()) return
  try {
    if (isFollowing.value) {
      await followApi.unfollowUser(userInfo.value.id)
      isFollowing.value = false
      ElMessage.success('已取消关注')
    } else {
      await followApi.followUser(userInfo.value.id)
      isFollowing.value = true
      ElMessage.success('关注成功')
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('操作失败')
  }
}

const openEditModal = () => {
  avatarPreview.value = userInfo.value?.avatar || ''
  profileForm.username = userInfo.value?.username || ''
  profileForm.bio = userInfo.value?.bio || ''
  showEditModal.value = true
}

const handleMessage = () => {
  ElMessage.info('私信功能开发中')
}

const handleChangePassword = async () => {
  if (!passwordForm.oldPassword || !passwordForm.newPassword) {
    ElMessage.warning('请填写完整密码信息')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  if (passwordForm.newPassword.length < 6) {
    ElMessage.warning('新密码长度不能少于6位')
    return
  }
  passwordSubmitting.value = true
  try {
    await userApi.updatePassword(passwordForm.oldPassword, passwordForm.newPassword)
    ElMessage.success('密码修改成功，请重新登录')
    showPasswordModal.value = false
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    userStore.logout()
    modalStore.openLoginModal()
  } catch (e) {
    console.error(e)
  } finally {
    passwordSubmitting.value = false
  }
}

const loadFollowStatus = async () => {
  if (!userStore.isLoggedIn || isCurrentUser.value || !userInfo.value?.id) return
  try {
    const followStatus = await followApi.getFollowStatus(userInfo.value.id)
    isFollowing.value = followStatus.isFollowing || false
  } catch (e) {
    console.error('加载关注状态失败:', e)
  }
}

onMounted(async () => {
  await loadUserInfo()
  if (userInfo.value) {
    await loadUserVideos()
    await loadFollowStatus()
  }
})
</script>

<style scoped>
.user-profile-container {
  min-height: 100vh;
  background: var(--dy-bg-primary);
}

.main-content {
  margin-left: var(--dy-sidebar-width);
  padding: 0 24px 24px;
  max-width: calc(100vw - var(--dy-sidebar-width));
}

.profile-layout {
  display: flex;
  gap: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.profile-sidebar {
  width: 280px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.user-card {
  background: var(--dy-bg-card);
  border-radius: 16px;
  padding: 24px;
  text-align: center;
}

.avatar-section {
  position: relative;
  display: inline-block;
  margin-bottom: 16px;
}

.avatar {
  width: 96px;
  height: 96px;
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
  font-weight: bold;
  color: white;
  position: relative;
  z-index: 1;
}

.avatar-img {
  width: 96px;
  height: 96px;
  border-radius: 50%;
  object-fit: cover;
  position: relative;
  z-index: 1;
}

.avatar-decoration {
  position: absolute;
  top: -4px;
  left: -4px;
  right: -4px;
  bottom: -4px;
  border: 3px solid transparent;
  border-top-color: var(--dy-accent);
  border-right-color: var(--dy-accent-secondary);
  border-radius: 50%;
  animation: rotate 3s linear infinite;
}

@keyframes rotate {
  to { transform: rotate(360deg); }
}

.user-info {
  margin-bottom: 20px;
}

.username {
  font-size: 20px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin-bottom: 4px;
}

.user-handle {
  font-size: 13px;
  color: var(--dy-text-secondary);
}

.user-bio {
  font-size: 13px;
  color: var(--dy-text-secondary);
  margin-top: 8px;
  line-height: 1.6;
  text-align: center;
  max-width: 200px;
  word-wrap: break-word;
}

.user-stats {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
  border-top: 1px solid var(--dy-border);
  border-bottom: 1px solid var(--dy-border);
  margin-bottom: 20px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-value {
  font-size: 16px;
  font-weight: 600;
  color: var(--dy-text-primary);
}

.stat-label {
  font-size: 11px;
  color: var(--dy-text-secondary);
}

.stat-divider {
  width: 1px;
  height: 24px;
  background: var(--dy-border);
}

.user-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}

.action-btn {
  padding: 8px 20px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: 6px;
  border: none;
}

.action-btn.primary {
  background: var(--dy-accent);
  color: white;
}

.action-btn.primary:hover {
  background: #e6264d;
}

.action-btn.secondary {
  background: var(--dy-bg-hover);
  color: var(--dy-text-secondary);
}

.action-btn.secondary:hover {
  color: var(--dy-accent);
}

.action-btn.icon-btn {
  padding: 8px 12px;
  background: var(--dy-bg-secondary);
  color: var(--dy-text-secondary);
}

.action-btn.icon-btn:hover {
  background: var(--dy-bg-hover);
  color: var(--dy-text-primary);
}

.btn-icon {
  font-size: 16px;
  font-weight: bold;
}

.edit-section {
  background: var(--dy-bg-card);
  border-radius: 16px;
  padding: 12px;
}

.edit-btn {
  width: 100%;
  padding: 12px;
  background: var(--dy-bg-secondary);
  border: 1px dashed var(--dy-border);
  border-radius: 8px;
  color: var(--dy-text-secondary);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.edit-btn:hover {
  border-color: var(--dy-accent);
  color: var(--dy-accent);
  background: var(--dy-bg-hover);
}

.edit-icon {
  font-size: 16px;
}

.data-card {
  background: var(--dy-bg-card);
  border-radius: 16px;
  padding: 20px;
}

.card-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--dy-text-primary);
  margin-bottom: 16px;
  text-align: left;
}

.data-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.data-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid var(--dy-border);
}

.data-item:last-child {
  border-bottom: none;
}

.data-label {
  font-size: 13px;
  color: var(--dy-text-secondary);
}

.data-value {
  font-size: 14px;
  font-weight: 600;
  color: var(--dy-text-primary);
}

.profile-main {
  flex: 1;
  min-width: 0;
}

.content-tabs {
  display: flex;
  gap: 8px;
  background: var(--dy-bg-card);
  border-radius: 12px;
  padding: 8px;
  margin-bottom: 20px;
}

.tab-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 16px;
  background: transparent;
  border: none;
  border-radius: 8px;
  color: var(--dy-text-secondary);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.tab-item:hover {
  background: var(--dy-bg-hover);
  color: var(--dy-text-primary);
}

.tab-item.active {
  background: var(--dy-accent);
  color: white;
}

.tab-icon {
  font-size: 16px;
}

.tab-count {
  background: rgba(255, 255, 255, 0.2);
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 11px;
}

.tab-item:not(.active) .tab-count {
  background: var(--dy-bg-secondary);
}

.content-body {
  background: var(--dy-bg-card);
  border-radius: 16px;
  padding: 20px;
  min-height: 400px;
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 20px;
}

.video-item {
  cursor: pointer;
}

.video-item:hover .video-cover img {
  transform: scale(1.05);
}

.video-cover {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  background: var(--dy-bg-secondary);
  margin-bottom: 10px;
}

.video-cover img {
  width: 100%;
  aspect-ratio: 16/9;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.video-duration {
  position: absolute;
  bottom: 8px;
  right: 8px;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 11px;
}

.video-stats {
  position: absolute;
  bottom: 8px;
  left: 8px;
  display: flex;
  gap: 8px;
  font-size: 11px;
  color: white;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
}

.video-title {
  font-size: 13px;
  color: var(--dy-text-primary);
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.content-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.favorite-content {
  min-height: 400px;
}

.favorite-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--dy-border);
}

.favorite-tabs {
  display: flex;
  gap: 8px;
}

.sort-btn {
  padding: 6px 16px;
  background: var(--dy-bg-secondary);
  border: 1px solid var(--dy-border);
  border-radius: 16px;
  color: var(--dy-text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.sort-btn:hover {
  border-color: var(--dy-accent);
  color: var(--dy-accent);
}

.sort-btn.active {
  background: var(--dy-accent);
  border-color: var(--dy-accent);
  color: white;
}

.favorite-count {
  font-size: 13px;
  color: var(--dy-text-secondary);
}

.favorite-item {
  position: relative;
}

.favorite-item:hover .unfavorite-btn {
  opacity: 1;
}

.unfavorite-btn {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 32px;
  height: 32px;
  background: rgba(0, 0, 0, 0.6);
  border: none;
  border-radius: 50%;
  color: #FFD700;
  font-size: 16px;
  cursor: pointer;
  opacity: 0;
  transition: all 0.2s ease;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: center;
}

.unfavorite-btn:hover {
  background: rgba(230, 38, 54, 0.9);
  color: white;
  transform: scale(1.1);
}

.video-info {
  padding: 12px;
}

.video-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 6px;
}

.uploader-name {
  font-size: 12px;
  color: var(--dy-text-secondary);
}

.favorite-time {
  font-size: 11px;
  color: var(--dy-text-muted);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid var(--dy-border);
}

.empty-action {
  display: inline-block;
  margin-top: 16px;
  padding: 8px 20px;
  background: var(--dy-accent);
  color: white;
  border-radius: 20px;
  font-size: 14px;
  text-decoration: none;
  transition: all 0.2s ease;
}

.empty-action:hover {
  background: #e6264d;
}

.list-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px;
  background: var(--dy-bg-secondary);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.list-item:hover {
  background: var(--dy-bg-hover);
}

.list-cover {
  width: 120px;
  height: 68px;
  object-fit: cover;
  border-radius: 8px;
  flex-shrink: 0;
}

.list-info {
  flex: 1;
  min-width: 0;
}

.list-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--dy-text-primary);
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.list-meta {
  font-size: 12px;
  color: var(--dy-text-secondary);
}

.list-time {
  font-size: 12px;
  color: var(--dy-text-muted);
  flex-shrink: 0;
}

.content-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: var(--dy-text-secondary);
  gap: 12px;
}

.content-loading .el-icon {
  font-size: 32px;
}

.content-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: var(--dy-text-secondary);
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.edit-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-item.avatar-upload {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.avatar-upload-wrapper {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar-preview {
  position: relative;
  width: 96px;
  height: 96px;
  border-radius: 50%;
  overflow: hidden;
  cursor: pointer;
  border: 2px dashed var(--dy-border);
  transition: all 0.2s ease;
}

.avatar-preview:hover {
  border-color: var(--dy-accent);
}

.avatar-preview:hover .avatar-overlay {
  opacity: 1;
}

.preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--dy-accent) 0%, var(--dy-accent-secondary) 100%);
  font-size: 36px;
  font-weight: bold;
  color: white;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.upload-icon {
  font-size: 24px;
  margin-bottom: 4px;
}

.upload-text {
  font-size: 12px;
  color: white;
}

.hidden-input {
  display: none;
}

.upload-hint {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.upload-hint p {
  font-size: 12px;
  color: var(--dy-text-muted);
  margin: 0;
}

.form-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  font-size: 14px;
  font-weight: 500;
  color: var(--dy-text-secondary);
}

.form-hint {
  font-size: 12px;
  color: var(--dy-text-muted);
  margin-top: 4px;
}

.form-input,
.form-textarea {
  padding: 12px 16px;
  background: var(--dy-bg-secondary);
  border: 1px solid var(--dy-border);
  border-radius: 8px;
  color: var(--dy-text-primary);
  font-size: 14px;
  transition: all 0.2s ease;
}

.form-input:focus,
.form-textarea:focus {
  outline: none;
  border-color: var(--dy-accent);
}

.form-textarea {
  resize: none;
}

.dialog-btn {
  padding: 10px 24px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  border: none;
}

.dialog-btn.cancel {
  background: var(--dy-bg-secondary);
  color: var(--dy-text-secondary);
}

.dialog-btn.cancel:hover {
  background: var(--dy-bg-hover);
}

.dialog-btn.confirm {
  background: var(--dy-accent);
  color: white;
}

.dialog-btn.confirm:hover {
  background: #e6264d;
}

@media (max-width: 1024px) {
  .profile-layout {
    flex-direction: column;
  }

  .profile-sidebar {
    width: 100%;
  }

  .video-grid {
    grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
    gap: 12px;
  }
}

@media (max-width: 768px) {
  .main-content {
    margin-left: 0;
    max-width: 100vw;
  }

  .content-tabs {
    overflow-x: auto;
  }

  .tab-item {
    flex-shrink: 0;
  }

  .video-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
