<template>
  <el-dialog
    v-model="visible"
    width="850px"
    :show-close="false"
    :close-on-click-modal="true"
    :close-on-press-escape="true"
    class="login-modal"
    @close="handleClose"
    destroy-on-close
  >
    <div class="modal-content">
      <div class="modal-layout">
        <div class="modal-left">
          <video ref="videoBg" class="video-bg" autoplay muted loop playsinline>
            <source :src="'/13300026.mp4'" type="video/mp4" />
          </video>
          <div class="left-content">
            <h2 class="brand-text">莯郴</h2>
            <p class="brand-slogan">让分享与发现更有趣</p>
          </div>
        </div>

        <div class="modal-right">
          <div class="right-content">
                      <button class="close-btn" @click="handleClose" aria-label="关闭">
            <svg width="14" height="14" viewBox="0 0 14 14" fill="none">
              <path d="M1 1L13 13M1 13L13 1" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            </svg>
          </button>
            <h1 class="title">欢迎回来</h1>
            <p class="subtitle">登录你的账户继续探索精彩内容</p>

            <el-form ref="loginFormRef" :model="loginForm" :rules="rules" label-width="0" class="login-form">
              <el-form-item prop="username">
                <el-input
                  v-model="loginForm.username"
                  placeholder="请输入用户名"
                  size="large"
                  :prefix-icon="User"
                  clearable
                  class="form-input"
                />
              </el-form-item>
              <el-form-item prop="password">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="请输入密码"
                  size="large"
                  :prefix-icon="Lock"
                  show-password
                  @keyup.enter="handleLogin"
                  class="form-input"
                />
              </el-form-item>
              <el-form-item class="form-actions">
                <button type="button" class="login-btn" @click="handleLogin" :disabled="loading">
                  <span v-if="!loading">登录</span>
                  <span v-else class="loading-spinner"></span>
                </button>
              </el-form-item>
            </el-form>

            <div class="footer">
              <span class="footer-text">还没有账号？</span>
              <button type="button" class="link-btn" @click="handleRegister">立即注册</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { reactive, ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useModalStore } from '@/stores/modal'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const modalStore = useModalStore()

const loginFormRef = ref(null)
const loading = ref(false)
const videoBg = ref(null)

const visible = computed({
  get: () => modalStore.showLoginModal,
  set: (value) => {
    if (!value) {
      modalStore.closeLoginModal()
    }
  }
})

watch(visible, (newVal) => {
  if (newVal && videoBg.value) {
    videoBg.value.playbackRate = 1.5
  }
})

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await userStore.login(loginForm)
        ElMessage.success('登录成功')
        modalStore.closeLoginModal()
        resetForm()
      } catch (e) {
        console.error(e)
      } finally {
        loading.value = false
      }
    }
  })
}

const handleRegister = () => {
  modalStore.closeLoginModal()
  modalStore.openRegisterModal()
}

const handleClose = () => {
  modalStore.closeLoginModal()
  resetForm()
}

const resetForm = () => {
  loginForm.username = ''
  loginForm.password = ''
  loginFormRef.value?.clearValidate()
}
</script>

<style scoped>
.login-modal :deep(.el-dialog) {
  border-radius: 20px;
  background: var(--dy-bg-card);
  border: 1px solid var(--dy-border);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.4), 0 0 0 1px rgba(255, 255, 255, 0.05);
  animation: modalFadeIn 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
}

@keyframes modalFadeIn {
  from {
    opacity: 0;
    transform: scale(0.95) translateY(-10px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

.login-modal :deep(.el-dialog__header) {
  display: none;
}

.login-modal :deep(.el-dialog__body) {
  padding: 0;
}

.modal-content {
  position: relative;
}

.modal-layout {
  display: flex;
  min-height: 480px;
}

.modal-left {
  flex: 0 0 280px;
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 30px;
  overflow: hidden;
  color: white;
}

.video-bg {
  position: absolute;
  top: 50%;
  left: 50%;
  min-width: 100%;
  min-height: 100%;
  width: auto;
  height: auto;
  transform: translate(-50%, -50%);
  object-fit: cover;
  z-index: 0;
}

.close-btn {
  position: absolute;
  top: 16px;
  right: 16px;
  width: 32px;
  height: 32px;
  background: rgba(255, 255, 255, 0.2);
  border: none;
  border-radius: 50%;
  color: black;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2;
}

.close-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: rotate(90deg);
}

.close-btn:focus {
  outline: 2px solid white;
  outline-offset: 2px;
}

.left-content {
  text-align: center;
  position: relative;
  z-index: 2;
}

.brand-text {
  font-size: 28px;
  font-weight: 700;
  color: white;
  margin-bottom: 12px;
  letter-spacing: 1px;
}

.brand-slogan {
  font-size: 14px;
  color: white;
  line-height: 1.6;
}

.modal-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 56px 48px 48px;
}

.right-content {
  width: 100%;
  max-width: 360px;
}

.title {
  color: var(--dy-text-primary);
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
  letter-spacing: -0.5px;
}

.subtitle {
  color: var(--dy-text-secondary);
  font-size: 14px;
  line-height: 1.5;
  margin-bottom: 36px;
}

.login-form {
  margin-bottom: 8px;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.login-form :deep(.el-form-item:last-child) {
  margin-bottom: 0;
}

.form-input :deep(.el-input__wrapper) {
  background: var(--dy-bg-secondary);
  border: 1.5px solid var(--dy-border);
  border-radius: 12px;
  padding: 12px 16px;
  transition: all 0.25s ease;
  box-shadow: none;
}

.form-input :deep(.el-input__wrapper:hover) {
  border-color: var(--dy-text-muted);
}

.form-input :deep(.el-input__wrapper.is-focus) {
  border-color: var(--dy-accent);
  background: var(--dy-bg-card);
  box-shadow: 0 0 0 3px rgba(254, 44, 85, 0.1);
}

.form-input :deep(.el-input__inner) {
  color: var(--dy-text-primary);
  font-size: 15px;
}

.form-input :deep(.el-input__inner::placeholder) {
  color: var(--dy-text-muted);
}

.form-input :deep(.el-input__prefix) {
  color: var(--dy-text-secondary);
  margin-right: 8px;
}

.form-actions {
  margin-top: 28px;
}

.login-btn {
  width: 100%;
  padding: 16px;
  background: linear-gradient(135deg, var(--dy-accent) 0%, #e6264d 100%);
  border: none;
  border-radius: 12px;
  color: white;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.25s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 52px;
  position: relative;
  overflow: hidden;
}

.login-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.2) 0%, transparent 100%);
  opacity: 0;
  transition: opacity 0.25s ease;
}

.login-btn:hover:not(:disabled)::before {
  opacity: 1;
}

.login-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 12px 28px rgba(254, 44, 85, 0.35);
}

.login-btn:active:not(:disabled) {
  transform: translateY(0);
}

.login-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.login-btn:focus {
  outline: 2px solid var(--dy-accent);
  outline-offset: 2px;
}

.loading-spinner {
  width: 20px;
  height: 20px;
  border: 2.5px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.footer {
  text-align: center;
  margin-top: 28px;
  padding-top: 24px;
  border-top: 1px solid var(--dy-border);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.footer-text {
  color: var(--dy-text-secondary);
  font-size: 14px;
}

.link-btn {
  color: var(--dy-accent);
  font-weight: 600;
  transition: all 0.2s ease;
  background: none;
  border: none;
  cursor: pointer;
  font-size: 14px;
  padding: 4px 8px;
  border-radius: 6px;
}

.link-btn:hover {
  color: var(--dy-accent-secondary);
  background: rgba(254, 44, 85, 0.1);
}

.link-btn:focus {
  outline: 2px solid var(--dy-accent);
  outline-offset: 2px;
}

@media (max-width: 768px) {
  .login-modal :deep(.el-dialog) {
    width: 90% !important;
    margin: 20px auto;
  }

  .modal-layout {
    flex-direction: column;
    min-height: auto;
  }

  .modal-left {
    flex: none;
    padding: 32px 24px;
    min-height: auto;
  }

  .brand-text {
    font-size: 22px;
  }

  .modal-right {
    padding: 32px 24px 40px;
  }

  .title {
    font-size: 24px;
  }
}
</style>
