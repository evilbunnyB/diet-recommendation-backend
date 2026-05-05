import { createRouter, createWebHistory } from 'vue-router'
import UserAuth from '../views/UserAuth.vue'
import Home from '../views/Home.vue'
import AdminLayout from '@/layouts/AdminLayout.vue'
import AdminDashboard from '@/views/admin/AdminDashboard.vue'
import AdminFoods from '@/views/admin/AdminFoods.vue'
import AdminUsers from '@/views/admin/AdminUsers.vue'
import AdminUserProfile from '@/views/admin/AdminUserProfile.vue'
import AdminFoodManagement from '@/views/admin/AdminFoodManagement.vue'
import AdminFoodForm from '@/views/admin/AdminFoodForm.vue'
import { recordVisit } from '@/api/visit'
import EditFood from '@/views/EditFood.vue'
const routes = [
  // 导入 EditFood 组件


// 在 routes 数组中添加
  {
    path: '/edit-food/:id',
    name: 'EditFood',
    component: EditFood
  },
  {
    path: '/',
    name: 'Login',
    component: UserAuth
  },
  {
    path: '/home',
    name: 'Home',
    component: Home
  },
  {
    path: '/login',
    name: 'LoginPage',
    component: UserAuth
  },
  {
    path: '/register',
    name: 'Register',
    component: UserAuth
  },
  {
    path: '/food/:id',
    name: 'FoodDetail',
    component: () => import('../views/FoodDetail.vue')
  },
  {
    path: '/publish',
    name: 'Publish',
    component: () => import('../views/Publish.vue')
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue')
  },
  {
    path: '/admin',
    component: AdminLayout,
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', component: AdminDashboard },
      { path: 'foods', component: AdminFoods },
      { path: 'food-management', component: AdminFoodManagement },
      { path: 'foods/add', component: AdminFoodForm },
      { path: 'foods/edit/:id', component: AdminFoodForm },
      { path: 'users', component: AdminUsers },
      { path: 'users/:userId/profile', component: AdminUserProfile }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  // 登录相关页面
  const loginPages = ['Login', 'LoginPage', 'Register']
  
  // 如果没有token且访问的不是登录相关页面，跳转到登录页
  if (!token && !loginPages.includes(to.name)) {
    next('/')
  } else {
    next()
  }
})

// 路由守卫：记录页面访问
router.afterEach((to, from) => {
  // 延迟一下，避免阻塞路由跳转
  setTimeout(() => {
    recordVisit(to.path).catch(err => {
      console.error('记录访问失败:', err)
    })
  }, 0)
})

export default router