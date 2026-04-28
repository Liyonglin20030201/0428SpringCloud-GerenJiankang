import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表盘', requiresAuth: true }
      },
      {
        path: 'health-archive',
        name: 'HealthArchive',
        component: () => import('@/views/health-archive/index.vue'),
        meta: { title: '健康档案', requiresAuth: true }
      },
      {
        path: 'vital-signs',
        name: 'VitalSigns',
        component: () => import('@/views/vital-signs/index.vue'),
        meta: { title: '体征数据', requiresAuth: true }
      },
      {
        path: 'diet-exercise',
        name: 'DietExercise',
        component: () => import('@/views/diet-exercise/index.vue'),
        meta: { title: '饮食运动', requiresAuth: true }
      },
      {
        path: 'medication',
        name: 'Medication',
        component: () => import('@/views/medication/index.vue'),
        meta: { title: '用药提醒', requiresAuth: true }
      },
      {
        path: 'medical-report',
        name: 'MedicalReport',
        component: () => import('@/views/medical-report/index.vue'),
        meta: { title: '体检报告', requiresAuth: true }
      },
      {
        path: 'health-assessment',
        name: 'HealthAssessment',
        component: () => import('@/views/health-assessment/index.vue'),
        meta: { title: '健康评估', requiresAuth: true }
      },
      {
        path: 'consultation',
        name: 'Consultation',
        component: () => import('@/views/consultation/index.vue'),
        meta: { title: '在线咨询', requiresAuth: true }
      },
      {
        path: 'user-center',
        name: 'UserCenter',
        component: () => import('@/views/user-center/index.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 个人健康管理平台` : '个人健康管理平台'
  
  const userStore = useUserStore()
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAuth !== false && !token) {
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && token) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
