<template>
  <div class="creator-apply-page">
    <header class="apply-header">
      <router-link to="/home" class="back-link">← 返回首页</router-link>
      <h1 class="apply-title">创作者申请</h1>
    </header>

    <div class="apply-container">
      <div class="apply-card">
        <div class="card-header">
          <span class="header-icon">🎬</span>
          <h2>成为创作者</h2>
          <p class="header-desc">提交申请，开启您的创作之旅</p>
        </div>

        <div class="apply-form">
          <div class="form-item">
            <label class="form-label">真实姓名</label>
            <input
              v-model="form.realName"
              type="text"
              class="form-input"
              placeholder="请输入您的真实姓名"
              maxlength="50"
            />
          </div>

          <div class="form-item">
            <label class="form-label">身份证号码</label>
            <input
              v-model="form.idCard"
              type="text"
              class="form-input"
              placeholder="请输入您的身份证号码"
              maxlength="18"
            />
          </div>

          <div class="form-actions">
            <button class="btn-submit" @click="handleSubmit" :disabled="isSubmitting">
              {{ isSubmitting ? '提交中...' : '提交申请' }}
            </button>
          </div>
        </div>
      </div>

      <div class="apply-tips">
        <h3>申请须知</h3>
        <ul>
          <li>请如实填写申请信息，虚假信息将导致申请被拒绝</li>
          <li>每个用户只能有一个待处理的申请，请勿重复提交</li>
          <li>申请提交后，管理员将在1-3个工作日内审核</li>
          <li>审核通过后，您将获得创作者权限，可以上传和管理视频</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useModalStore } from '@/stores/modal'
import { creatorApi } from '@/services/creatorApi'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const modalStore = useModalStore()

const form = ref({
  realName: '',
  idCard: '',
})

const isSubmitting = ref(false)

const validateForm = () => {
  if (!form.value.realName.trim()) {
    ElMessage.warning('请输入真实姓名')
    return false
  }
  if (!form.value.idCard.trim()) {
    ElMessage.warning('请输入身份证号码')
    return false
  }
  if (!/^\d{17}[\dXx]$/.test(form.value.idCard)) {
    ElMessage.warning('身份证号码格式不正确')
    return false
  }
  return true
}

const handleSubmit = async () => {
  if (!validateForm()) return

  isSubmitting.value = true
  try {
    await creatorApi.applyCreator({
      realName: form.value.realName.trim(),
      idCard: form.value.idCard.trim()
    })
    ElMessage.success('申请已提交，请等待管理员审核')
    await userStore.fetchUserInfo()
    router.push('/home')
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '申请失败，请稍后重试')
  } finally {
    isSubmitting.value = false
  }
}

onMounted(() => {
  if (!userStore.isLoggedIn) {
    modalStore.openLoginModal()
    router.push('/home')
  }
})
</script>

<style scoped>
.creator-apply-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding-top: 60px;
}

.apply-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  padding: 0 24px;
  z-index: 100;
}

.back-link {
  color: var(--dy-accent, #fe2c55);
  text-decoration: none;
  font-size: 14px;
  transition: opacity 0.2s;
}

.back-link:hover {
  opacity: 0.8;
}

.apply-title {
  flex: 1;
  text-align: center;
  font-size: 18px;
  color: var(--dy-text-primary, #333);
  margin: 0;
  font-weight: 600;
}

.apply-container {
  max-width: 800px;
  margin: 40px auto;
  padding: 0 24px;
  display: grid;
  grid-template-columns: 1fr 280px;
  gap: 24px;
}

.apply-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.card-header {
  background: linear-gradient(135deg, var(--dy-accent, #fe2c55) 0%, #ff6b8a 100%);
  padding: 32px;
  text-align: center;
  color: white;
}

.header-icon {
  font-size: 48px;
  display: block;
  margin-bottom: 16px;
}

.card-header h2 {
  margin: 0 0 8px;
  font-size: 24px;
  font-weight: bold;
}

.header-desc {
  margin: 0;
  font-size: 14px;
  opacity: 0.9;
}

.apply-form {
  padding: 32px;
}

.form-item {
  margin-bottom: 24px;
}

.form-label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  font-weight: 500;
  color: var(--dy-text-primary, #333);
}

.form-input,
.form-textarea {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid var(--dy-border, #e5e5e5);
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.2s;
  background: var(--dy-bg-secondary, #f5f5f5);
  color: var(--dy-text-primary, #333);
}

.form-input:focus,
.form-textarea:focus {
  outline: none;
  border-color: var(--dy-accent, #fe2c55);
  background: white;
  box-shadow: 0 0 0 3px rgba(254, 44, 85, 0.1);
}

.form-textarea {
  resize: vertical;
  font-family: inherit;
}

.char-count {
  display: block;
  text-align: right;
  margin-top: 8px;
  font-size: 12px;
  color: var(--dy-text-secondary, #999);
}

.form-actions {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

.btn-submit {
  padding: 14px 48px;
  background: linear-gradient(135deg, var(--dy-accent, #fe2c55) 0%, #ff6b8a 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  min-width: 200px;
}

.btn-submit:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(254, 44, 85, 0.3);
}

.btn-submit:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.apply-tips {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  height: fit-content;
  position: sticky;
  top: 100px;
}

.apply-tips h3 {
  margin: 0 0 16px;
  font-size: 16px;
  color: var(--dy-text-primary, #333);
  font-weight: 600;
}

.apply-tips ul {
  margin: 0;
  padding-left: 20px;
}

.apply-tips li {
  margin-bottom: 12px;
  font-size: 13px;
  color: var(--dy-text-secondary, #666);
  line-height: 1.6;
}

@media (max-width: 768px) {
  .apply-container {
    grid-template-columns: 1fr;
  }

  .apply-tips {
    position: static;
  }
}
</style>
