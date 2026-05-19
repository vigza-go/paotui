<template>
  <div class="my-accepted">
    <el-card>
      <template #header>
        <h3>我接的任务</h3>
      </template>
      
      <el-tabs v-model="activeStatus" @tab-change="loadTasks">
        <el-tab-pane label="全部" name="" />
        <el-tab-pane label="待取件" name="1" />
        <el-tab-pane label="取件中" name="2" />
        <el-tab-pane label="配送中" name="3" />
        <el-tab-pane label="已完成" name="4" />
      </el-tabs>
      
      <el-table :data="tasks" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="title" label="任务标题" min-width="150" />
        <el-table-column prop="categoryName" label="类型" width="100" />
        <el-table-column prop="reward" label="赏金" width="100">
          <template #default="{ row }">
            <span style="color: #f56c6c">¥{{ row.reward }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="statusDesc" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusDesc }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="接单时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" text @click="viewDetail(row.id)">查看</el-button>
            <template v-if="row.status === 1">
              <el-button type="success" text @click="handlePickup(row)">确认取件</el-button>
              <el-button type="danger" text @click="handleCancelAccept(row)">取消接单</el-button>
            </template>
            <template v-else-if="row.status === 2">
              <el-button type="success" text @click="handleComplete(row)">确认送达</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadTasks"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyAcceptedTasks, pickupTask, completeTask, cancelAccept } from '@/api/task'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const tasks = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const activeStatus = ref('')

const loadTasks = async () => {
  loading.value = true
  try {
    const res = await getMyAcceptedTasks({
      status: activeStatus.value || undefined,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    tasks.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const viewDetail = (id) => {
  router.push(`/task/${id}`)
}

const handlePickup = async (row) => {
  await ElMessageBox.confirm('确认已取件？', '提示')
  await pickupTask(row.id)
  ElMessage.success('已确认取件')
  loadTasks()
}

const handleComplete = async (row) => {
  await ElMessageBox.confirm('确认已送达？', '提示')
  await completeTask(row.id)
  ElMessage.success('已确认送达')
  loadTasks()
}

const handleCancelAccept = async (row) => {
  await ElMessageBox.confirm('确定要取消接单吗？取消后订单将重新开放给其他跑腿侠', '提示')
  await cancelAccept(row.id)
  ElMessage.success('已取消接单')
  loadTasks()
}

const getStatusType = (status) => {
  const typeMap = { 0: 'info', 1: 'warning', 2: 'primary', 3: 'warning', 4: 'success', 5: 'danger' }
  return typeMap[status] || ''
}

onMounted(() => {
  loadTasks()
})
</script>

<style lang="scss" scoped>
.my-accepted {
  h3 {
    margin: 0;
  }
  
  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
}
</style>
