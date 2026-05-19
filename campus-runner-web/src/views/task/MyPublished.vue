<template>
  <div class="my-published">
    <el-card>
      <template #header>
        <div class="header-row">
          <el-radio-group v-model="orderType" @change="handleOrderTypeChange">
            <el-radio-button value="published">我发布的</el-radio-button>
            <el-radio-button value="accepted">我接的</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <el-tabs v-model="activeStatus" @tab-change="loadTasks">
        <el-tab-pane label="全部" name="" />
        <el-tab-pane label="待接单" name="0" />
        <el-tab-pane label="待取件" name="1" />
        <el-tab-pane label="取件中" name="2" />
        <el-tab-pane label="配送中" name="3" />
        <el-tab-pane label="已完成" name="4" />
        <el-tab-pane label="已取消" name="5" />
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
        <el-table-column prop="createTime" :label="orderType === 'accepted' ? '接单时间' : '发布时间'" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" text @click="viewDetail(row.id)">查看</el-button>
            <el-button v-if="row.status === 0" type="danger" text @click="handleCancel(row)">取消</el-button>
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
import { getMyPublishedTasks, getMyAcceptedTasks, cancelTask } from '@/api/task'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const tasks = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const activeStatus = ref('')
const orderType = ref('published')

const loadTasks = async () => {
  loading.value = true
  try {
    const params = {
      status: activeStatus.value || undefined,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    const res = orderType.value === 'accepted'
      ? await getMyAcceptedTasks(params)
      : await getMyPublishedTasks(params)
    tasks.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const handleOrderTypeChange = () => {
  pageNum.value = 1
  activeStatus.value = ''
  loadTasks()
}

const viewDetail = (id) => {
  router.push(`/task/${id}`)
}

const handleCancel = async (row) => {
  await ElMessageBox.confirm('确定要取消这个任务吗？', '提示')
  const { value } = await ElMessageBox.prompt('请输入取消原因（选填）', '取消任务', {
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).catch(() => {})
  if (value === undefined) return
  await cancelTask(row.id, value || '')
  ElMessage.success('任务已取消')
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
.my-published {
  .header-row {
    display: flex;
    align-items: center;
  }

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
