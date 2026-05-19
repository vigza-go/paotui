import { createRouter, createWebHistory } from 'vue-router'
import { setupPermissionGuard, setupAdminPermissionGuard } from '@/utils/permission'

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
        meta: { title: '发布任务', requiresAuth: true, requireVerified: true }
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
        meta: { title: '我接的任务', requiresAuth: true, requireVerified: true }
      },
      {
        path: 'user',
        name: 'UserCenter',
        component: () => import('@/views/user/UserCenter.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: 'user/auth',
        name: 'AuthApply',
        component: () => import('@/views/user/AuthApply.vue'),
        meta: { title: '身份认证', requiresAuth: true }
      },
      {
        path: 'feedback',
        name: 'Feedback',
        component: () => import('@/views/user/Feedback.vue'),
        meta: { title: '意见反馈', requiresAuth: true }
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
      },
      {
        path: 'notifications',
        name: 'NotificationList',
        component: () => import('@/views/notification/NotificationList.vue'),
        meta: { title: '通知中心', requiresAuth: true }
      },
      {
        path: 'notice',
        name: 'NoticeList',
        component: () => import('@/views/notice/NoticeList.vue'),
        meta: { title: '平台公告', requiresAuth: false }
      }
    ]
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/Login.vue'),
    meta: { title: '管理员登录' }
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { requiresAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '数据概览' }
      },
      {
        path: 'users',
        name: 'UserManage',
        component: () => import('@/views/admin/UserManage.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'orders',
        name: 'OrderManage',
        component: () => import('@/views/admin/OrderManage.vue'),
        meta: { title: '订单管理' }
      },
      {
        path: 'withdraws',
        name: 'WithdrawManage',
        component: () => import('@/views/admin/WithdrawManage.vue'),
        meta: { title: '提现管理' }
      },
      {
        path: 'auth',
        name: 'AuthManage',
        component: () => import('@/views/admin/AuthManage.vue'),
        meta: { title: '认证管理' }
      },
      {
        path: 'notice',
        name: 'NoticeManage',
        component: () => import('@/views/admin/NoticeManage.vue'),
        meta: { title: '公告管理' }
      },
      {
        path: 'report',
        name: 'ReportManage',
        component: () => import('@/views/admin/ReportManage.vue'),
        meta: { title: '举报申诉' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/NotFound.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

setupPermissionGuard(router)
setupAdminPermissionGuard(router)

export default router
