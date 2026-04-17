<template>
  <div class="task-detail" v-loading="loading">
    <el-card v-if="task">
      <div class="detail-header">
        <div class="title-row">
          <el-tag :type="getCategoryType(task.categoryName)">{{ task.categoryName }}</el-tag>
          <h2>{{ task.title }}</h2>
        </div>
        <div class="reward">赏金: ¥{{ task.reward }}</div>
      </div>
      
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(task.status)">{{ task.statusDesc }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ task.createTime }}</el-descriptions-item>
        <el-descriptions-item label="取件地址">{{ task.pickupAddress }}</el-descriptions-item>
        <el-descriptions-item label="取件电话">{{ task.pickupPhone }}</el-descriptions-item>
        <el-descriptions-item label="送达地址">{{ task.deliveryAddress }}</el-descriptions-item>
        <el-descriptions-item label="收件电话">{{ task.deliveryPhone }}</el-descriptions-item>
        <el-descriptions-item label="期望时间" v-if="task.expectTime">{{ task.expectTime }}</el-descriptions-item>
        <el-descriptions-item label="物品名称" v-if="task.itemName">{{ task.itemName }}</el-descriptions-item>
      </el-descriptions>
      
      <div class="description" v-if="task.description">
        <h4>任务描述</h4>
        <p>{{ task.description }}</p>
      </div>
      
      <div class="remark" v-if="task.remark">
        <h4>备注</h4>
        <p>{{ task.remark }}</p>
      </div>
      
      <div class="actions">
        <template v-if="task.status === 0">
          <el-button type="primary" size="large" @click="handleAccept">接单</el-button>
        </template>
        <template v-else-if="task.status === 1">
          <el-button type="primary" size="large" @click="handlePickup">确认取件</el-button>
          <el-button size="large" @click="goChat">联系对方</el-button>
        </template>
        <template v-else-if="task.status === 2">
          <el-button type="primary" size="large" @click="handleComplete">确认送达</el-button>
          <el-button size="large" @click="goChat">联系对方</el-button>
        </template>
        <template v-else-if="task.status === 3">
          <el-button type="primary" size="large" @click="handleConfirm">确认收货</el-button>
          <el-button size="large" @click="goChat">联系对方</el-button>
        </template>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getTaskDetail, acceptTask, pickupTask, completeTask, confirmTask } from '@/api/task'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const task = ref(null)

const loadDetail = async () => {
  loading.value = true
  try {
    const res = await getTaskDetail(route.params.id)
    task.value = res.data
  } finally {
    loading.value = false
  }
}

const handleAccept = async () => {
  await ElMessageBox.confirm('确定要接这个任务吗？', '提示')
  await acceptTask(task.value.id)
  ElMessage.success('接单成功')
  loadDetail()
}

const handlePickup = async () => {
  await ElMessageBox.confirm('确认已取件？', '提示')
  await pickupTask(task.value.id)
  ElMessage.success('已确认取件')
  loadDetail()
}

const handleComplete = async () => {
  await ElMessageBox.confirm('确认已送达？', '提示')
  await completeTask(task.value.id)
  ElMessage.success('已确认送达')
  loadDetail()
}

const handleConfirm = async () => {
  await ElMessageBox.confirm('确认已收到物品？', '提示')
  await confirmTask(task.value.id)
  ElMessage.success('已确认收货')
  loadDetail()
}

const goChat = () => {
  router.push(`/chat/${task.value.id}`)
}

const getCategoryType = (name) => {
  const typeMap = {
    '代取快递': 'primary',
    '代买商品': 'success',
    '代排队': 'warning',
    '代送物品': 'info'
  }
  return typeMap[name] || ''
}

const getStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'warning',
    2: 'primary',
    3: 'warning',
    4: 'success',
    5: 'danger'
  }
  return typeMap[status] || ''
}

onMounted(() => {
  loadDetail()
})
</script>

<style lang="scss" scoped>
.task-detail {
  max-width: 900px;
  margin: 0 auto;
  
  .detail-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 20px;
    
    .title-row {
      display: flex;
      align-items: center;
      gap: 12px;
      
      h2 {
        margin: 0;
      }
    }
    
    .reward {
      font-size: 24px;
      font-weight: bold;
      color: #f56c6c;
    }
  }
  
  .description, .remark {
    margin-top: 20px;
    
    h4 {
      margin-bottom: 10px;
      color: #333;
    }
    
    p {
      color: #666;
      line-height: 1.6;
      background: #f5f7fa;
      padding: 12px;
      border-radius: 4px;
    }
  }
  
  .actions {
    margin-top: 30px;
    text-align: center;
  }
}
</style>
