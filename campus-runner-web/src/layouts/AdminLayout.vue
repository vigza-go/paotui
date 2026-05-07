<template>
  <div class="admin-layout">
    <el-container>
      <el-aside width="200px">
        <div class="logo">
          <h2>后台管理</h2>
        </div>
        <el-menu
          :default-active="activeMenu"
          router
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409eff"
        >
          <el-menu-item index="/admin/dashboard">
            <el-icon><DataAnalysis /></el-icon>
            <span>数据概览</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/orders">
            <el-icon><Document /></el-icon>
            <span>订单管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/withdraws">
            <el-icon><Wallet /></el-icon>
            <span>提现管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/auth">
            <el-icon><Setting /></el-icon>
            <span>认证管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/notice">
            <el-icon><Bell /></el-icon>
            <span>公告管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/report">
            <el-icon><Warning /></el-icon>
            <span>举报申诉</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <el-container>
        <el-header>
          <div class="header-right">
            <span>{{ adminInfo.realName || '管理员' }}</span>
            <el-button type="primary" text @click="logout">退出</el-button>
          </div>
        </el-header>
        
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { DataAnalysis, User, Document, Wallet, Setting, Bell, Warning } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => route.path)

const adminInfo = ref({
  realName: localStorage.getItem('adminName') || '管理员'
})

const logout = () => {
  localStorage.removeItem('adminToken')
  localStorage.removeItem('adminName')
  ElMessage.success('已退出登录')
  router.push('/admin/login')
}
</script>

<style lang="scss" scoped>
.admin-layout {
  height: 100vh;
  
  .el-container {
    height: 100%;
  }
  
  .el-aside {
    background: #304156;
    
    .logo {
      height: 60px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      
      h2 {
        margin: 0;
        font-size: 18px;
      }
    }
    
    .el-menu {
      border: none;
    }
  }
  
  .el-header {
    background: #fff;
    display: flex;
    align-items: center;
    justify-content: flex-end;
    padding: 0 20px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
    
    .header-right {
      display: flex;
      align-items: center;
      gap: 15px;
    }
  }
  
  .el-main {
    background: #f0f2f5;
    padding: 20px;
  }
}
</style>
