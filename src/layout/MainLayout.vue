<template>
  <div class="app-layout">
    <!-- 侧边栏 -->
    <aside class="sidebar" :class="{ collapsed: isCollapsed }">
      <div class="sidebar-header">
        <div class="sidebar-logo">
          <svg viewBox="0 0 40 40" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="20" cy="20" r="18" stroke="currentColor" stroke-width="1.5" opacity="0.4"/>
            <path d="M20 6 L24 16 L20 14 L16 16 Z" fill="currentColor" opacity="0.8"/>
            <path d="M6 20 L16 16 L14 20 L16 24 Z" fill="currentColor" opacity="0.6"/>
            <path d="M20 34 L16 24 L20 26 L24 24 Z" fill="currentColor" opacity="0.6"/>
            <path d="M34 20 L24 24 L26 20 L24 16 Z" fill="currentColor" opacity="0.8"/>
            <circle cx="20" cy="20" r="3" fill="currentColor"/>
          </svg>
        </div>
        <span v-show="!isCollapsed" class="sidebar-title">UAV System</span>
      </div>

      <nav class="sidebar-nav">
        <router-link to="/uav/list" class="nav-item" active-class="active">
          <el-icon><Monitor /></el-icon>
          <span v-show="!isCollapsed">设备管理</span>
        </router-link>
        <router-link to="/uav/add" class="nav-item" active-class="active">
          <el-icon><Plus /></el-icon>
          <span v-show="!isCollapsed">新增设备</span>
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <div class="nav-item" @click="toggleCollapse">
          <el-icon><Fold v-if="!isCollapsed" /><Expand v-else /></el-icon>
          <span v-show="!isCollapsed">收起菜单</span>
        </div>
      </div>
    </aside>

    <!-- 主内容区 -->
    <div class="main-area">
      <!-- 顶部栏 -->
      <header class="top-bar">
        <div class="top-left">
          <h2 class="page-title">{{ pageTitle }}</h2>
        </div>
        <div class="top-right">
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" class="user-avatar">
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
              <span class="user-name">管理员</span>
              <el-icon class="arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- 内容区域 -->
      <main class="content-area">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Monitor, Plus, Fold, Expand, UserFilled, ArrowDown, SwitchButton
} from '@element-plus/icons-vue'
import { logout } from '../api/uav'

const route = useRoute()
const router = useRouter()
const isCollapsed = ref(false)

const pageTitle = computed(() => {
  const titles = {
    '/uav/list': '设备管理',
    '/uav/add': '新增设备',
  }
  return titles[route.path] || '设备管理'
})

const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
}

const handleCommand = async (command) => {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
      await logout()
      ElMessage.success('已退出登录')
      router.push('/login')
    } catch (e) {
      // 取消退出
    }
  }
}
</script>

<style scoped>
.app-layout {
  display: flex;
  min-height: 100vh;
  background: #0d1117;
}

/* ====== 侧边栏 ====== */
.sidebar {
  width: 220px;
  background: linear-gradient(180deg, #111827 0%, #0f172a 100%);
  border-right: 1px solid rgba(64, 158, 255, 0.08);
  display: flex;
  flex-direction: column;
  transition: width 0.3s ease;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 100;
}

.sidebar.collapsed {
  width: 64px;
}

.sidebar-header {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 16px;
  gap: 12px;
  border-bottom: 1px solid rgba(64, 158, 255, 0.08);
}

.sidebar-logo {
  width: 32px;
  height: 32px;
  color: #409eff;
  flex-shrink: 0;
}

.sidebar-title {
  font-size: 16px;
  font-weight: 700;
  color: #e8eaf6;
  letter-spacing: 1px;
  white-space: nowrap;
}

.sidebar-nav {
  flex: 1;
  padding: 12px 8px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 8px;
  color: rgba(144, 164, 210, 0.7);
  text-decoration: none;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}

.nav-item:hover {
  background: rgba(64, 158, 255, 0.08);
  color: #e8eaf6;
}

.nav-item.active {
  background: rgba(64, 158, 255, 0.15);
  color: #409eff;
  box-shadow: inset 3px 0 0 #409eff;
}

.nav-item .el-icon {
  font-size: 18px;
  flex-shrink: 0;
}

.sidebar-footer {
  padding: 8px;
  border-top: 1px solid rgba(64, 158, 255, 0.08);
}

/* ====== 主内容区 ====== */
.main-area {
  flex: 1;
  margin-left: 220px;
  transition: margin-left 0.3s ease;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.sidebar.collapsed ~ .main-area,
.sidebar.collapsed + .main-area {
  margin-left: 64px;
}

/* ====== 顶部栏 ====== */
.top-bar {
  height: 64px;
  background: rgba(17, 24, 39, 0.8);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(64, 158, 255, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  position: sticky;
  top: 0;
  z-index: 50;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #e8eaf6;
  margin: 0;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 8px;
  transition: background 0.2s;
}

.user-info:hover {
  background: rgba(64, 158, 255, 0.08);
}

.user-avatar {
  background: linear-gradient(135deg, #409eff, #337ecc);
}

.user-name {
  color: rgba(144, 164, 210, 0.9);
  font-size: 14px;
}

.arrow {
  color: rgba(144, 164, 210, 0.5);
  font-size: 12px;
}

/* ====== 内容区域 ====== */
.content-area {
  flex: 1;
  padding: 24px;
}

/* ====== 过渡动画 ====== */
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-10px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(10px);
}
</style>
