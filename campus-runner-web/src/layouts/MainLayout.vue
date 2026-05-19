<template>
  <div class="main-layout">
    <el-container>
      <el-header class="header">
        <div class="header-content">
          <div class="logo" @click="router.push('/home')">
            <el-icon><Box /></el-icon>
            <span>校园跑腿</span>
          </div>
          
          <div class="header-actions">
            <el-button type="primary" @click="router.push('/task/create')">
              <el-icon><Plus /></el-icon>
              发布任务
            </el-button>
            
            <template v-if="userStore.token">
              <el-dropdown @command="handleCommand">
                <span class="user-info">
                  <el-avatar :size="32" :src="userStore.userInfo.avatar">
                    {{ userStore.userInfo.nickname?.charAt(0) }}
                  </el-avatar>
                  <span class="nickname">{{ userStore.userInfo.nickname }}</span>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="user">
                      <el-icon><User /></el-icon>
                      个人中心
                    </el-dropdown-item>
                    <el-dropdown-item command="wallet">
                      <el-icon><Wallet /></el-icon>
                      我的钱包
                    </el-dropdown-item>
                    <el-dropdown-item command="logout" divided>
                      <el-icon><SwitchButton /></el-icon>
                      退出登录
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
            <template v-else>
              <el-button text @click="router.push('/login')">登录</el-button>
              <el-button type="primary" @click="router.push('/register')">注册</el-button>
            </template>
          </div>
        </div>
      </el-header>
      
      <el-main class="main">
        <router-view />
      </el-main>
      
      <el-footer class="footer">
        <p>© 2026 校园跑腿互助平台 | 服务于本校师生</p>
      </el-footer>

      <div class="bottom-nav">
        <div class="nav-item" :class="{ active: route.path === '/home' }" @click="router.push('/home')">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </div>
        <div class="nav-item" :class="{ active: route.path === '/notifications' }" @click="router.push('/notifications')">
          <el-icon><Bell /></el-icon>
          <span>通知</span>
        </div>
        <div class="nav-item publish-btn" :class="{ active: route.path === '/task/create' }" @click="router.push('/task/create')">
          <el-icon><Plus /></el-icon>
          <span>发布</span>
        </div>
        <div class="nav-item" :class="{ active: route.path.startsWith('/my') }" @click="router.push('/my/published')">
          <el-icon><List /></el-icon>
          <span>订单</span>
        </div>
        <div class="nav-item" :class="{ active: route.path === '/user' }" @click="router.push('/user')">
          <el-icon><UserFilled /></el-icon>
          <span>我的</span>
        </div>
      </div>
    </el-container>
  </div>
</template>

<script setup>
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const handleCommand = (command) => {
  switch (command) {
    case 'user':
      router.push('/user')
      break
    case 'wallet':
      router.push('/wallet')
      break
    case 'logout':
      userStore.logout()
      ElMessage.success('已退出登录')
      break
  }
}
</script>

<style lang="scss" scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 100;
  
  .header-content {
    max-width: 1200px;
    margin: 0 auto;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
  
  .logo {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 20px;
    font-weight: bold;
    color: #409eff;
    cursor: pointer;
    
    .el-icon {
      font-size: 28px;
    }
  }
  
  .header-actions {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      
      .nickname {
        color: #333;
      }
    }
  }
}

.main {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 20px;
  padding-bottom: 80px;
}

.footer {
  background: #fff;
  text-align: center;
  color: #999;
  font-size: 12px;
  border-top: 1px solid #eee;
}

.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  display: flex;
  justify-content: space-around;
  align-items: center;
  padding: 8px 0;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.08);
  z-index: 1000;

  .nav-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 4px;
    color: #999;
    font-size: 12px;
    cursor: pointer;
    flex: 1;

    .el-icon {
      font-size: 22px;
    }

    &.active {
      color: #409eff;
    }
  }

  .publish-btn {
    .el-icon {
      font-size: 28px;
      color: #409eff;
    }
  }
}
</style>
