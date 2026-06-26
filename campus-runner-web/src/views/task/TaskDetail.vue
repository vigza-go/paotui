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
        <!-- 待接单：显示接单按钮（对发布者不显示） -->
        <template v-if="task.status === 0 && !isPublisher">
          <el-button type="primary" size="large" @click="handleAccept">接单</el-button>
        </template>
        <!-- 已接单：仅对接单者显示确认取件 -->
        <template v-else-if="task.status === 1 && isRunner">
          <el-button type="primary" size="large" @click="handlePickup">确认取件</el-button>
          <el-button size="large" @click="goChat">联系对方</el-button>
        </template>
        <!-- 执行中：仅对接单者显示确认送达 -->
        <template v-else-if="task.status === 2 && isRunner">
          <el-button type="primary" size="large" @click="handleComplete">确认送达</el-button>
          <el-button size="large" @click="goChat">联系对方</el-button>
        </template>
        <!-- 待确认：仅对发布者显示确认收货 -->
        <template v-else-if="task.status === 3 && isPublisher">
          <el-button type="primary" size="large" @click="handleConfirm">确认收货</el-button>
          <el-button size="large" @click="goChat">联系对方</el-button>
        </template>
        <!-- 已完成：仅对发布者显示评价（只有发布者能评价接单者） -->
        <template v-else-if="task.status === 4 && isPublisher">
          <el-button size="large" @click="goChat">联系对方</el-button>
          <el-button v-if="!hasEvaluated" type="success" size="large" @click="showEvaluateDialog">立即评价</el-button>
          <el-tag v-else type="success" size="large">已评价</el-tag>
        </template>
        <!-- 举报按钮 -->
        <el-button v-if="showReportBtn" type="danger" text size="large" @click="showReportDialog">举报</el-button>
      </div>
    </el-card>

    <el-dialog v-model="evaluateVisible" title="服务评价" width="500px">
      <el-form :model="evaluateForm" label-width="80px">
        <el-form-item label="综合评分">
          <el-rate v-model="evaluateForm.rating" show-text :texts="['极差', '较差', '一般', '满意', '非常满意']" />
        </el-form-item>
        <el-form-item label="服务态度">
          <el-rate v-model="evaluateForm.serviceScore" />
        </el-form-item>
        <el-form-item label="完成速度">
          <el-rate v-model="evaluateForm.speedScore" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="evaluateForm.content" type="textarea" :rows="3" placeholder="请输入评价内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="evaluateVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitEvaluation">提交评价</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reportVisible" title="举报投诉" width="500px">
      <el-form :model="reportForm" label-width="100px">
        <el-form-item label="举报类型" required>
          <el-select v-model="reportForm.type" placeholder="请选择举报类型" style="width: 100%;">
            <el-option :value="1" label="虚假订单" />
            <el-option :value="2" label="恶意取消" />
            <el-option :value="3" label="服务态度差" />
            <el-option :value="4" label="物品损坏" />
            <el-option :value="5" label="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="详细描述">
          <el-input v-model="reportForm.description" type="textarea" :rows="4" placeholder="请详细描述举报原因..." maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reportVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitReport">提交举报</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getTaskDetail, acceptTask, pickupTask, completeTask, confirmTask } from '@/api/task'
import { submitEvaluation, getOrderEvaluation } from '@/api/evaluation'
import { submitReport } from '@/api/report'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const task = ref(null)
const hasEvaluated = ref(false)
const evaluateVisible = ref(false)
const reportVisible = ref(false)

// 当前用户是否是发布者
const isPublisher = computed(() => {
  return task.value?.publisher?.id === userStore.userInfo.userId
})

// 当前用户是否是接单者（跑腿侠）
const isRunner = computed(() => {
  return task.value?.runner?.id === userStore.userInfo.userId
})

const reportForm = reactive({
  type: null,
  description: ''
})

const showReportBtn = computed(() => {
  if (!task.value || !task.value.runner || !task.value.publisher) return false
  const uid = userStore.userInfo.userId
  const status = task.value.status
  // 只有订单参与者（发布者或接单者）才能举报，且只能在状态1-4举报
  const isParticipant = uid === task.value.publisher.id || uid === task.value.runner.id
  if (status >= 1 && status <= 4 && isParticipant) {
    return true
  }
  return false
})

const showReportDialog = () => {
  reportVisible.value = true
}

const handleSubmitReport = async () => {
  if (!reportForm.type) {
    ElMessage.warning('请选择举报类型')
    return
  }
  const uid = userStore.userInfo.userId
  const reportedId = uid === task.value.publisher.id ? task.value.runner.id : task.value.publisher.id
  await submitReport({
    orderId: task.value.id,
    reportedId,
    type: reportForm.type,
    description: reportForm.description
  })
  ElMessage.success('举报已提交')
  reportVisible.value = false
  reportForm.type = null
  reportForm.description = ''
}

const evaluateForm = reactive({
  rating: 5,
  serviceScore: 5,
  speedScore: 5,
  content: ''
})

const loadDetail = async () => {
  loading.value = true
  try {
    const res = await getTaskDetail(route.params.id)
    task.value = res.data
    if (task.value.status === 4) {
      checkEvaluation()
    }
  } finally {
    loading.value = false
  }
}

const checkEvaluation = async () => {
  try {
    const res = await getOrderEvaluation(route.params.id)
    hasEvaluated.value = !!res.data
  } catch {
    hasEvaluated.value = false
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
  setTimeout(() => {
    showEvaluateDialog()
  }, 500)
}

const showEvaluateDialog = () => {
  evaluateVisible.value = true
}

const handleSubmitEvaluation = async () => {
  if (evaluateForm.rating === 0) {
    ElMessage.warning('请选择评分')
    return
  }
  await submitEvaluation({
    orderId: task.value.id,
    evaluatedId: task.value.runner.id,
    score: evaluateForm.rating,
    attitudeScore: evaluateForm.serviceScore,
    speedScore: evaluateForm.speedScore,
    content: evaluateForm.content
  })
  ElMessage.success('评价成功')
  evaluateVisible.value = false
  hasEvaluated.value = true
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
