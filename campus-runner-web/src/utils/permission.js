import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const whiteList = ['/login', '/register', '/home', '/', '/admin/login']

export function setupPermissionGuard(router) {
  router.beforeEach(async (to, from, next) => {
    document.title = to.meta.title ? `${to.meta.title} - 校园跑腿` : '校园跑腿互助平台'
    
    const userStore = useUserStore()
    const token = userStore.token
    
    if (token) {
      if (to.path === '/login') {
        next({ path: '/home' })
      } else {
        if (Object.keys(userStore.userInfo).length === 0) {
          try {
            await userStore.fetchUserInfo()
            next()
          } catch (error) {
            await userStore.logout()
            ElMessage.error('登录已过期，请重新登录')
            next({ path: '/login', query: { redirect: to.fullPath } })
          }
        } else {
          next()
        }
      }
    } else {
      if (whiteList.includes(to.path) || !to.meta.requiresAuth) {
        next()
      } else {
        ElMessage.warning('请先登录')
        next({ path: '/login', query: { redirect: to.fullPath } })
      }
    }
  })
}

export function setupAdminPermissionGuard(router) {
  router.beforeEach((to, from, next) => {
    if (to.path.startsWith('/admin') && to.path !== '/admin/login') {
      const adminToken = localStorage.getItem('adminToken')
      if (!adminToken) {
        next({ path: '/admin/login' })
        return
      }
    }
    next()
  })
}

export function checkAuth() {
  const userStore = useUserStore()
  return !!userStore.token
}

export function checkVerified() {
  const userStore = useUserStore()
  return userStore.userInfo.authStatus === 'VERIFIED'
}

export function requireAuth(to, from, next) {
  if (!checkAuth()) {
    ElMessage.warning('请先登录')
    next({ path: '/login', query: { redirect: to.fullPath } })
    return false
  }
  return true
}

export function requireVerified(to, from, next) {
  if (!requireAuth(to, from, next)) {
    return false
  }
  
  if (!checkVerified()) {
    ElMessage.warning('请先完成身份认证')
    next({ path: '/user' })
    return false
  }
  
  return true
}
