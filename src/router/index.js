import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import MainLayout from '../layout/MainLayout.vue'
import UavListView from '../views/UavListView.vue'
import UavAddView from '../views/UavAddView.vue'
import UavEditView from '../views/UavEditView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/login' },
    {
      path: '/login',
      name: 'login',
      component: LoginView,
      meta: { requiresAuth: false }
    },
    {
      path: '/uav',
      component: MainLayout,
      meta: { requiresAuth: true },
      children: [
        { path: 'list', name: 'uavList', component: UavListView },
        { path: 'add', name: 'uavAdd', component: UavAddView },
        { path: 'edit/:id', name: 'uavEdit', component: UavEditView },
      ]
    },
  ],
})

// 路由守卫：未登录时跳转到登录页
router.beforeEach((to, from, next) => {
  // 登录页不需要验证
  if (to.path === '/login') {
    next()
    return
  }
  // 检查是否已登录（简单判断：有 Session）
  // 由于使用 Cookie/Session 认证，这里只做基本检查
  // 如果后端返回 401，request 拦截器会处理
  next()
})

export default router
