/**
 * 前端路由配置
 * 负责定义应用的路由规则和路由守卫
 */
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Login',
    component: () => import('../components/common/Login.vue')
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue')
  },
  {
    path: '/food',
    name: 'FoodRecord',
    component: () => import('../views/FoodRecord.vue')
  },
  {
    path: '/exercise',
    name: 'ExerciseRecord',
    component: () => import('../views/ExerciseRecord.vue')
  },
  {
    path: '/sleep',
    name: 'SleepRecord',
    component: () => import('../views/SleepRecord.vue')
  },
  {
    path: '/weight',
    name: 'WeightRecord',
    component: () => import('../views/WeightRecord.vue')
  },
  {
    path: '/mood',
    name: 'MoodRecord',
    component: () => import('../views/MoodRecord.vue')
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue')
  },
  {
    path: '/settings',
    name: 'Settings',
    component: () => import('../views/Settings.vue')
  },
  {
    path: '/analysis',
    name: 'Analysis',
    component: () => import('../views/Analysis.vue')
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('../views/Favorites.vue')
  },
  {
    path: '/notifications',
    name: 'Notifications',
    component: () => import('../views/Notifications.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from) => {
  const isLoggedIn = localStorage.getItem('token')
  if (to.path !== '/' && !isLoggedIn) {
    return '/'
  }
  return true
})

export default router