import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, getCurrentUser } from '@/api/user'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUserInfo = (info) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  const login = async (loginForm) => {
    const res = await loginApi(loginForm)
    setToken(res.data.token)
    setUserInfo({
      userId: res.data.userId,
      nickname: res.data.nickname,
      avatar: res.data.avatar,
      phone: res.data.phone,
      authStatus: res.data.authStatus
    })
    return res
  }

  const logout = () => {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    router.push('/login')
  }

  const fetchUserInfo = async () => {
    try {
      const res = await getCurrentUser()
      setUserInfo(res.data)
      return res.data
    } catch (error) {
      logout()
      throw error
    }
  }

  return {
    token,
    userInfo,
    setToken,
    setUserInfo,
    login,
    logout,
    fetchUserInfo
  }
})
