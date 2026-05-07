<template>
  <div class="auth-apply">
    <el-card>
      <template #header>
        <div class="header">
          <el-page-header @back="goBack" title="返回">
            <template #content>
              <span class="title">身份认证</span>
            </template>
          </el-page-header>
        </div>
      </template>

      <div v-if="authInfo && authInfo.authStatus === 1" class="status-card pending">
        <el-icon class="icon" :size="48"><Clock /></el-icon>
        <h3>认证申请正在审核中</h3>
        <p>请耐心等待管理员审核您的认证申请</p>
        <p class="time">申请时间：{{ authInfo.createTime }}</p>
      </div>

      <div v-else-if="authInfo && authInfo.authStatus === 2" class="status-card success">
        <el-icon class="icon" :size="48"><CircleCheck /></el-icon>
        <h3>您已完成身份认证</h3>
        <p>感谢您的认证！您可以享受更多服务</p>
      </div>

      <div v-else-if="authInfo && authInfo.authStatus === 3" class="status-card failed">
        <el-icon class="icon" :size="48"><CircleClose /></el-icon>
        <h3>认证申请被拒绝</h3>
        <p>拒绝原因：{{ authInfo.rejectReason }}</p>
        <el-button type="primary" @click="showForm = true">重新申请</el-button>
      </div>

      <el-form v-else ref="formRef" :model="form" :rules="rules" label-width="100px" class="auth-form">
        <el-form-item label="学号" prop="userNo">
          <el-input v-model="form.userNo" placeholder="请输入学号" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="form.idCard" placeholder="请输入身份证号" />
        </el-form-item>
        <el-form-item label="学院" prop="college">
          <el-input v-model="form.college" placeholder="请输入学院名称" />
        </el-form-item>
        <el-form-item label="专业" prop="major">
          <el-input v-model="form.major" placeholder="请输入专业名称" />
        </el-form-item>
        <el-form-item label="年级" prop="grade">
          <el-input v-model="form.grade" placeholder="如：2024级" />
        </el-form-item>
        <el-form-item label="班级" prop="className">
          <el-input v-model="form.className" placeholder="请输入班级" />
        </el-form-item>
        <el-form-item label="edu邮箱" prop="eduEmail">
          <el-input v-model="form.eduEmail" placeholder="请输入学校edu邮箱" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">提交认证申请</el-button>
          <el-button @click="goBack">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { getMyAuthInfo, applyAuth } from '@/api/user'

const router = useRouter()
const loading = ref(false)
const showForm = ref(false)
const authInfo = ref(null)

const form = reactive({
  userNo: '',
  realName: '',
  idCard: '',
  college: '',
  major: '',
  grade: '',
  className: '',
  eduEmail: ''
})

const rules = {
  userNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  idCard: [{ required: true, message: '请输入身份证号', trigger: 'blur' }],
  college: [{ required: true, message: '请输入学院', trigger: 'blur' }],
  major: [{ required: true, message: '请输入专业', trigger: 'blur' }],
  grade: [{ required: true, message: '请输入年级', trigger: 'blur' }],
  eduEmail: [
    { required: true, message: '请输入edu邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const loadAuthInfo = async () => {
  try {
    const res = await getMyAuthInfo()
    authInfo.value = res.data
    if (res.data) {
      Object.assign(form, {
        userNo: res.data.userNo || '',
        realName: res.data.realName || '',
        idCard: res.data.idCard || '',
        college: res.data.college || '',
        major: res.data.major || '',
        grade: res.data.grade || '',
        className: res.data.className || '',
        eduEmail: res.data.eduEmail || ''
      })
    }
  } catch (e) {
    // 还没有认证信息
    authInfo.value = null
  }
}

const handleSubmit = async () => {
  if (!form.eduEmail.endsWith('.edu.cn') && !form.eduEmail.includes('edu.cn')) {
    ElMessage.warning('请输入有效的学校edu邮箱')
    return
  }
  
  loading.value = true
  try {
    await applyAuth(form)
    ElMessage.success('认证申请已提交，请等待审核')
    await loadAuthInfo()
  } catch (e) {
    ElMessage.error(e.message || '提交失败')
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  loadAuthInfo()
})
</script>

<style lang="scss" scoped>
.auth-apply {
  padding: 20px;
  max-width: 600px;
  margin: 0 auto;

  .header {
    .title {
      font-size: 18px;
      font-weight: 500;
    }
  }

  .status-card {
    text-align: center;
    padding: 40px 20px;

    .icon {
      margin-bottom: 16px;
    }

    h3 {
      margin: 16px 0 8px;
    }

    p {
      color: #666;
    }

    .time {
      color: #999;
      font-size: 12px;
      margin-top: 12px;
    }

    &.pending .icon {
      color: #e6a23c;
    }

    &.success .icon {
      color: #67c23a;
    }

    &.failed .icon {
      color: #f56c6c;
    }
  }

  .auth-form {
    max-width: 500px;
  }
}
</style>
