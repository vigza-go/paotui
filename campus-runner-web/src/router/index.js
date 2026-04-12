import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/task/TaskList.vue'),
        meta: { title: '首页', requiresAuth: false }
      },
      {
        path: 'task/create',
        name: 'TaskCreate',
        component: () => import('@/views/task/TaskCreate.vue'),
        meta: { title: '发布任务', requiresAuth: true }
      },
      {
        path: 'task/:id',
        name: 'TaskDetail',
        component: () => import('@/views/task/TaskDetail.vue'),
        meta: { title: '任务详情', requiresAuth: false }
      },
      {
        path: 'my/published',
        name: 'MyPublished',
        component: () => import('@/views/task/MyPublished.vue'),
        meta: { title: '我发布的', requiresAuth: true }
      },
      {
        path: 'my/accepted',
        name: 'MyAccepted',
        component: () => import('@/views/task/MyAccepted.vue'),
        meta: { title: '我接的任务', requiresAuth: true }
      },
      {
        path: 'user',
        name: 'UserCenter',
        component: () => import('@/views/user/UserCenter.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: 'wallet',
        name: 'Wallet',
        component: () => import('@/views/wallet/Wallet.vue'),
        meta: { title: '我的钱包', requiresAuth: true }
      },
      {
        path: 'address',
        name: 'AddressList',
        component: () => import('@/views/user/AddressList.vue'),
        meta: { title: '我的地址', requiresAuth: true }
      },
      {
        path: 'chat/:orderId',
        name: 'ChatRoom',
        component: () => import('@/views/chat/ChatRoom.vue'),
        meta: { title: '聊天', requiresAuth: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 校园跑腿` : '校园跑腿互助平台'
  
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else {
    next()
  }
})

export default router
