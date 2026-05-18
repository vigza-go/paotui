<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <h2>登录</h2>
        </div>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="0">
        <el-form-item prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" prefix-icon="Phone" size="large" />
        </el-form-item>

        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" prefix-icon="Lock" size="large" show-password />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" @click="handleLogin" style="width: 100%">
            登录
          </el-button>
        </el-form-item>

        <div class="test-mode-tip">
          <el-icon><InfoFilled /></el-icon>
          <span>测试模式：测试账号 13800138000 / 123456</span>
        </div>

        <div class="footer-links">
          <span>还没有账号？</span>
          <el-button type="primary" text @click="router.push('/register')">立即注册</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  phone: '',
  password: ''
})

const rules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  await formRef.value.validate()

  loading.value = true
  try {
    await userStore.login({
      loginType: 'password',
      phone: form.phone,
      password: form.password
    })
    ElMessage.success('登录成功')

    const redirect = route.query.redirect || '/home'
    router.push(redirect)
  } catch (e) {
    // 后端返回的错误已由 request.js 的 ElMessage.error 展示，此处不重复提示
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-container {
  min-height: calc(100vh - 60px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.login-card {
  width: 100%;
  max-width: 400px;
  
  .card-header {
    text-align: center;
    
    h2 {
      margin: 0;
      color: #333;
    }
  }
}

.code-input {
  display: flex;
  gap: 10px;
  width: 100%;
  
  .el-input {
    flex: 1;
  }
}

.footer-links {
  text-align: center;
  color: #999;
}

.test-mode-tip {
  background: #f4f4f5;
  border-radius: 4px;
  padding: 8px 12px;
  margin-bottom: 16px;
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 6px;

  .el-icon {
    color: #409eff;
  }
}
</style>
