<template>
  <div class="task-create">
    <el-card>
      <template #header>
        <h2>发布任务</h2>
      </template>
      
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="任务类型" prop="categoryId">
          <el-radio-group v-model="form.categoryId">
            <el-radio-button v-for="cat in categories" :key="cat.id" :value="cat.id">
              {{ cat.name }}
            </el-radio-button>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="任务标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入任务标题" maxlength="50" show-word-limit />
        </el-form-item>
        
        <el-form-item label="任务描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请详细描述任务内容" maxlength="500" show-word-limit />
        </el-form-item>
        
        <el-divider content-position="left">取件信息</el-divider>
        
        <el-form-item label="取件地址" prop="pickupAddress">
          <el-input v-model="form.pickupAddress" placeholder="请输入取件地址" />
        </el-form-item>
        
        <el-form-item label="联系电话" prop="pickupPhone">
          <el-input v-model="form.pickupPhone" placeholder="请输入取件联系电话" />
        </el-form-item>
        
        <el-form-item label="取件码">
          <el-input v-model="form.pickupCode" placeholder="如有取件码请填写" />
        </el-form-item>
        
        <el-divider content-position="left">送达信息</el-divider>
        
        <el-form-item label="送达地址" prop="deliveryAddress">
          <el-input v-model="form.deliveryAddress" placeholder="请输入送达地址" />
        </el-form-item>
        
        <el-form-item label="收件人" prop="deliveryName">
          <el-input v-model="form.deliveryName" placeholder="请输入收件人姓名" />
        </el-form-item>
        
        <el-form-item label="收件电话" prop="deliveryPhone">
          <el-input v-model="form.deliveryPhone" placeholder="请输入收件人电话" />
        </el-form-item>
        
        <el-divider content-position="left">其他信息</el-divider>
        
        <el-form-item label="物品名称">
          <el-input v-model="form.itemName" placeholder="请输入物品名称" />
        </el-form-item>
        
        <el-form-item label="期望时间">
          <el-date-picker v-model="form.expectTime" type="datetime" placeholder="选择期望送达时间" />
        </el-form-item>
        
        <el-form-item label="赏金" prop="reward">
          <el-input-number v-model="form.reward" :min="1" :max="1000" :precision="2" />
          <span style="margin-left: 10px; color: #999">元</span>
        </el-form-item>
        
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="其他需要说明的事项" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" @click="handleSubmit">
            发布任务
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { createTask } from '@/api/task'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  categoryId: null,
  title: '',
  description: '',
  pickupAddress: '',
  pickupPhone: '',
  pickupCode: '',
  deliveryAddress: '',
  deliveryName: '',
  deliveryPhone: '',
  itemName: '',
  expectTime: null,
  reward: 5,
  remark: ''
})

const rules = {
  categoryId: [{ required: true, message: '请选择任务类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入任务标题', trigger: 'blur' }],
  pickupAddress: [{ required: true, message: '请输入取件地址', trigger: 'blur' }],
  pickupPhone: [{ required: true, message: '请输入取件联系电话', trigger: 'blur' }],
  deliveryAddress: [{ required: true, message: '请输入送达地址', trigger: 'blur' }],
  deliveryPhone: [{ required: true, message: '请输入收件人电话', trigger: 'blur' }],
  reward: [{ required: true, message: '请设置赏金', trigger: 'change' }]
}

const categories = ref([
  { id: 1, name: '代取快递' },
  { id: 2, name: '代买商品' },
  { id: 3, name: '代排队' },
  { id: 4, name: '代送物品' },
  { id: 5, name: '代打印' },
  { id: 6, name: '其他跑腿' }
])

const handleSubmit = async () => {
  await formRef.value.validate()
  
  loading.value = true
  try {
    const res = await createTask(form)
    ElMessage.success('任务发布成功')
    router.push(`/task/${res.data}`)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.task-create {
  max-width: 800px;
  margin: 0 auto;
  
  h2 {
    margin: 0;
    color: #333;
  }
}
</style>
