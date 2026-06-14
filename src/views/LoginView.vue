<template>
  <div class="login-page">
    <!-- 动态背景粒子 -->
    <div class="bg-particles">
      <div v-for="i in 20" :key="i" class="particle" :style="particleStyle(i)"></div>
    </div>

    <!-- 装饰网格线 -->
    <div class="grid-overlay"></div>

    <!-- 登录卡片 -->
    <div class="login-wrapper">
      <div class="login-card">
        <!-- Logo 区域 -->
        <div class="logo-area">
          <div class="logo-icon">
            <svg viewBox="0 0 64 64" fill="none" xmlns="http://www.w3.org/2000/svg">
              <circle cx="32" cy="32" r="30" stroke="currentColor" stroke-width="1.5" opacity="0.3"/>
              <circle cx="32" cy="32" r="20" stroke="currentColor" stroke-width="1" opacity="0.2"/>
              <path d="M32 12 L38 28 L32 24 L26 28 Z" fill="currentColor" opacity="0.8"/>
              <path d="M12 32 L28 26 L24 32 L28 38 Z" fill="currentColor" opacity="0.6"/>
              <path d="M32 52 L26 36 L32 40 L38 36 Z" fill="currentColor" opacity="0.6"/>
              <path d="M52 32 L36 38 L40 32 L36 26 Z" fill="currentColor" opacity="0.8"/>
              <circle cx="32" cy="32" r="4" fill="currentColor"/>
            </svg>
          </div>
          <h1 class="system-title">UAV Management</h1>
          <p class="system-subtitle">无人机智能管理系统</p>
        </div>

        <!-- 分割线 -->
        <div class="divider">
          <span>系统登录</span>
        </div>

        <!-- 表单 -->
        <el-form :model="form" @submit.prevent="handleLogin" class="login-form">
          <el-form-item>
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              size="large"
              :prefix-icon="User"
            />
          </el-form-item>
          <el-form-item>
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              show-password
              :prefix-icon="Lock"
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="login-btn"
              :loading="loading"
              @click="handleLogin"
            >
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <!-- 底部信息 -->
        <div class="footer-info">
          <span>UAV Management System v2.0</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '../api/uav'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const handleLogin = async () => {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    await login(form)
    ElMessage.success('登录成功，欢迎回来！')
    router.push('/uav/list')
  } catch (e) {
    ElMessage.error(e.message || '登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}

const particleStyle = (i) => ({
  left: `${Math.random() * 100}%`,
  top: `${Math.random() * 100}%`,
  animationDelay: `${Math.random() * 6}s`,
  animationDuration: `${4 + Math.random() * 8}s`,
  width: `${2 + Math.random() * 4}px`,
  height: `${2 + Math.random() * 4}px`,
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0a0e27 0%, #1a1f4e 40%, #0d1333 100%);
  position: relative;
  overflow: hidden;
}

.bg-particles {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.particle {
  position: absolute;
  background: rgba(64, 158, 255, 0.6);
  border-radius: 50%;
  animation: float linear infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0) scale(1); opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  50% { transform: translateY(-100px) scale(1.5); opacity: 0.6; }
}

.grid-overlay {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(64, 158, 255, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(64, 158, 255, 0.03) 1px, transparent 1px);
  background-size: 60px 60px;
  pointer-events: none;
}

.login-wrapper {
  position: relative;
  z-index: 10;
  animation: fadeInUp 0.8s ease-out;
}

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

.login-card {
  width: 420px;
  padding: 48px 40px 36px;
  background: rgba(15, 20, 50, 0.7);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(64, 158, 255, 0.15);
  border-radius: 16px;
  box-shadow:
    0 0 60px rgba(64, 158, 255, 0.08),
    0 20px 60px rgba(0, 0, 0, 0.3);
}

.logo-area {
  text-align: center;
  margin-bottom: 32px;
}

.logo-icon {
  width: 72px;
  height: 72px;
  margin: 0 auto 16px;
  color: #409eff;
  animation: pulse 3s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { filter: drop-shadow(0 0 8px rgba(64, 158, 255, 0.4)); }
  50% { filter: drop-shadow(0 0 20px rgba(64, 158, 255, 0.8)); }
}

.system-title {
  font-size: 26px;
  font-weight: 700;
  color: #e8eaf6;
  letter-spacing: 2px;
  margin: 0 0 8px;
}

.system-subtitle {
  font-size: 14px;
  color: rgba(144, 164, 210, 0.7);
  margin: 0;
  letter-spacing: 4px;
}

.divider {
  text-align: center;
  margin-bottom: 32px;
  position: relative;
}

.divider::before,
.divider::after {
  content: '';
  position: absolute;
  top: 50%;
  width: 30%;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(64, 158, 255, 0.3), transparent);
}

.divider::before { left: 0; }
.divider::after { right: 0; }

.divider span {
  color: rgba(144, 164, 210, 0.5);
  font-size: 13px;
  padding: 0 16px;
  position: relative;
}

.login-form :deep(.el-input__wrapper) {
  background: rgba(20, 30, 70, 0.6);
  border: 1px solid rgba(64, 158, 255, 0.15);
  border-radius: 10px;
  box-shadow: none;
  transition: all 0.3s;
}

.login-form :deep(.el-input__wrapper:hover) {
  border-color: rgba(64, 158, 255, 0.4);
}

.login-form :deep(.el-input__wrapper.is-focus) {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.15);
}

.login-form :deep(.el-input__inner) {
  color: #e8eaf6;
}

.login-form :deep(.el-input__inner::placeholder) {
  color: rgba(144, 164, 210, 0.4);
}

.login-form :deep(.el-input__prefix .el-icon) {
  color: rgba(64, 158, 255, 0.6);
}

.login-btn {
  width: 100%;
  height: 48px;
  border-radius: 10px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 6px;
  background: linear-gradient(135deg, #409eff, #337ecc);
  border: none;
  transition: all 0.3s;
}

.login-btn:hover {
  background: linear-gradient(135deg, #66b1ff, #409eff);
  box-shadow: 0 4px 20px rgba(64, 158, 255, 0.4);
  transform: translateY(-1px);
}

.login-btn:active {
  transform: translateY(0);
}

.footer-info {
  text-align: center;
  margin-top: 24px;
  color: rgba(144, 164, 210, 0.3);
  font-size: 12px;
  letter-spacing: 1px;
}
</style>
