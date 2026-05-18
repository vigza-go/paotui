<template>
  <div class="feedback-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>意见反馈</span>
        </div>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="反馈类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择反馈类型" style="width: 100%;">
            <el-option :value="1" label="功能建议" />
            <el-option :value="2" label="问题反馈" />
            <el-option :value="3" label="投诉" />
            <el-option :value="4" label="其他" />
          </el-select>
        </el-form-item>

        <el-form-item label="反馈内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="5"
            maxlength="500"
            show-word-limit
            placeholder="请详细描述您的问题或建议..."
          />
        </el-form-item>

        <el-form-item label="图片凭证">
          <div class="upload-area">
            <el-upload
              action="/api/upload"
              list-type="picture-card"
              :auto-upload="false"
              :on-change="handleImageChange"
              :on-remove="handleImageRemove"
              :file-list="fileList"
              :limit="5"
            >
              <el-icon><Plus /></el-icon>
            </el-upload>
            <div class="upload-tip">最多上传5张图片</div>
          </div>
        </el-form-item>

        <el-form-item label="联系方式">
          <el-input v-model="form.contact" placeholder="手机号/邮箱/微信号（选填）" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">提交反馈</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { submitFeedback } from '@/api/feedback'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const fileList = ref([])

const form = reactive({
  type: null,
  content: '',
  images: [],
  contact: ''
})

const rules = {
  type: [{ required: true, message: '请选择反馈类型', trigger: 'change' }],
  content: [
    { required: true, message: '请输入反馈内容', trigger: 'blur' },
    { min: 10, message: '反馈内容至少10个字', trigger: 'blur' }
  ]
}

const handleImageChange = (file, files) => {
  fileList.value = files
}

const handleImageRemove = (file, files) => {
  fileList.value = files
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    form.images = fileList.value.map(f => f.url || f.response?.url || '')
    await submitFeedback(form)
    ElMessage.success('反馈已提交，感谢您的建议！')
    router.back()
  } catch (error) {
    ElMessage.error(error.message || '提交失败')
  } finally {
    submitting.value = false
  }
}

const handleReset = () => {
  formRef.value.resetFields()
  form.images = []
  fileList.value = []
}
</script>

<style lang="scss" scoped>
.feedback-page {
  max-width: 600px;
  margin: 0 auto;

  .card-header {
    font-size: 18px;
    font-weight: bold;
  }

  .upload-area {
    .upload-tip {
      color: #999;
      font-size: 12px;
      margin-top: 8px;
    }
  }
}
</style>
