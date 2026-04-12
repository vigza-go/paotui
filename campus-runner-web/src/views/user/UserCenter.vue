<template>
  <div class="user-center">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <div class="user-info">
            <el-avatar :size="80" :src="userInfo.avatar">
              {{ userInfo.nickname?.charAt(0) }}
            </el-avatar>
            <h3>{{ userInfo.nickname }}</h3>
            <p>{{ userInfo.phone }}</p>
            <el-tag v-if="userInfo.authStatus === 2" type="success">已认证</el-tag>
            <el-tag v-else type="warning">未认证</el-tag>
          </div>
          
          <el-divider />
          
          <div class="stats">
            <div class="stat-item">
              <div class="value">{{ userInfo.creditScore || 100 }}</div>
              <div class="label">信用分</div>
            </div>
            <div class="stat-item">
              <div class="value">{{ userInfo.creditLevel || 1 }}</div>
              <div class="label">信用等级</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="16">
        <el-card>
          <el-tabs>
            <el-tab-pane label="基本信息">
              <el-form :model="form" label-width="80px">
                <el-form-item label="昵称">
                  <el-input v-model="form.nickname" />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="form.email" />
                </el-form-item>
                <el-form-item label="性别">
                  <el-radio-group v-model="form.gender">
                    <el-radio :value="0">保密</el-radio>
                    <el-radio :value="1">男</el-radio>
                    <el-radio :value="2">女</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdate">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            
            <el-tab-pane label="修改密码">
              <el-form :model="passwordForm" label-width="100px">
                <el-form-item label="原密码">
                  <el-input v-model="passwordForm.oldPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="新密码">
                  <el-input v-model="passwordForm.newPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="确认新密码">
                  <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handlePasswordUpdate">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getCurrentUser, updateUser, updatePassword } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const userInfo = ref({})
const form = reactive({
  nickname: '',
  email: '',
  gender: 0
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const loadUserInfo = async () => {
  const res = await getCurrentUser()
  userInfo.value = res.data
  Object.assign(form, {
    nickname: res.data.nickname,
    email: res.data.email,
    gender: res.data.gender || 0
  })
}

const handleUpdate = async () => {
  await updateUser(form)
  ElMessage.success('修改成功')
  userStore.setUserInfo({ ...userStore.userInfo, ...form })
  loadUserInfo()
}

const handlePasswordUpdate = async () => {
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.error('两次密码输入不一致')
    return
  }
  await updatePassword(passwordForm.oldPassword, passwordForm.newPassword)
  ElMessage.success('密码修改成功')
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style lang="scss" scoped>
.user-center {
  .user-info {
    text-align: center;
    padding: 20px 0;
    
    h3 {
      margin: 16px 0 8px;
    }
    
    p {
      color: #999;
      margin-bottom: 12px;
    }
  }
  
  .stats {
    display: flex;
    justify-content: space-around;
    text-align: center;
    
    .stat-item {
      .value {
        font-size: 24px;
        font-weight: bold;
        color: #409eff;
      }
      
      .label {
        color: #999;
        margin-top: 4px;
      }
    }
  }
}
</style>
