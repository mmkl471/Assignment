import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
//路由配置表
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',      //url路径
      name: 'home',   //对应名字
      component: HomeView,
    },
    {
      path: '/about',
      name: 'about',
      // route level code-splitting
      // this generates a separate chunk (About.[hash].js) for this route
      // which is lazy-loaded when the route is visited.
      component: () => import('../views/AboutView.vue'),
      //懒加载，点了才加载
    },
  ],
})

export default router
//导出使用