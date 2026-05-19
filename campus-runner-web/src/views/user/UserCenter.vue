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
            <el-tag v-else-if="userInfo.authStatus === 1" type="warning">认证中</el-tag>
            <el-tag v-else type="danger">未认证</el-tag>
            <el-button v-if="userInfo.authStatus !== 2" type="primary" text size="small" @click="goAuth">
              {{ userInfo.authStatus === 1 ? '查看认证进度' : '去认证' }}
            </el-button>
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
                <el-form-item label="手机号">
                  <el-input v-model="form.phone" readonly>
                    <template #append>
                      <el-button @click="showPhoneDialog = true">修改</el-button>
                    </template>
                  </el-input>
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

            <el-tab-pane label="其他功能">
              <div class="function-links">
                <el-button type="primary" plain @click="goFeedback">意见反馈</el-button>
                <el-button type="primary" plain @click="goAddress">常用地址</el-button>
                <el-button type="primary" plain @click="goNotice">平台公告</el-button>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="showPhoneDialog" title="修改手机号" width="400px">
      <el-form :model="phoneForm" label-width="80px">
        <el-form-item label="新手机号">
          <el-input v-model="phoneForm.phone" placeholder="请输入新手机号" />
        </el-form-item>
        <el-form-item label="验证码">
          <div style="display: flex; gap: 10px;">
            <el-input v-model="phoneForm.code" placeholder="请输入验证码" style="flex: 1;" />
            <el-button @click="handleSendCode" :disabled="codeCooldown > 0">
              {{ codeCooldown > 0 ? `${codeCooldown}s` : '获取验证码' }}
            </el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPhoneDialog = false">取消</el-button>
        <el-button type="primary" @click="handleUpdatePhone">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCurrentUser, updateUser, updatePassword, sendSmsCode, updatePhone } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const userInfo = ref({})
const showPhoneDialog = ref(false)
const codeCooldown = ref(0)
const form = reactive({
  nickname: '',
  phone: '',
  email: '',
  gender: 0
})

const phoneForm = reactive({
  phone: '',
  code: ''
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
    phone: res.data.phone,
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

const handleSendCode = async () => {
  if (!phoneForm.phone || !/^1[3-9]\d{9}$/.test(phoneForm.phone)) {
    ElMessage.warning('请输入正确的手机号')
    return
  }
  await sendSmsCode(phoneForm.phone)
  ElMessage.success('验证码已发送')
  codeCooldown.value = 60
  const timer = setInterval(() => {
    codeCooldown.value--
    if (codeCooldown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
}

const handleUpdatePhone = async () => {
  if (!phoneForm.phone || !phoneForm.code) {
    ElMessage.warning('请填写完整信息')
    return
  }
  await updatePhone({ phone: phoneForm.phone, code: phoneForm.code })
  ElMessage.success('手机号修改成功')
  showPhoneDialog.value = false
  phoneForm.phone = ''
  phoneForm.code = ''
  loadUserInfo()
}

const goAuth = () => {
  router.push('/user/auth')
}

const goFeedback = () => {
  router.push('/feedback')
}

const goAddress = () => {
  router.push('/address')
}

const goNotice = () => {
  router.push('/notice')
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

  .function-links {
    display: flex;
    flex-direction: column;
    gap: 12px;

    a {
      color: #409eff;
      text-decoration: none;

      &:hover {
        text-decoration: underline;
      }
    }
  }
}
</style>
