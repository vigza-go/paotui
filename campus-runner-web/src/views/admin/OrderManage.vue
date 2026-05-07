<template>
  <div class="order-manage">
    <el-card>
      <template #header>
        <div class="header">
          <span>订单管理</span>
        </div>
      </template>
      
      <div class="filter-bar">
        <el-input v-model="keyword" placeholder="搜索订单" style="width: 300px" clearable @keyup.enter="loadOrders" />
        <el-select v-model="orderStatus" placeholder="状态" clearable style="width: 120px" @change="loadOrders">
          <el-option label="待接单" :value="0" />
          <el-option label="已接单" :value="1" />
          <el-option label="执行中" :value="2" />
          <el-option label="待确认" :value="3" />
          <el-option label="已完成" :value="4" />
          <el-option label="已取消" :value="5" />
        </el-select>
        <el-button type="primary" @click="loadOrders">搜索</el-button>
        <el-button type="success" @click="handleExport">导出</el-button>
      </div>
      
      <el-table :data="orders" v-loading="loading">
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
        <el-table-column prop="createTime" label="发布时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" text @click="viewDetail(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadOrders"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="订单详情" width="700px">
      <el-descriptions v-if="currentOrder" :column="2" border>
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(currentOrder.status)">{{ currentOrder.statusDesc }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="任务类型">{{ currentOrder.categoryName }}</el-descriptions-item>
        <el-descriptions-item label="赏金">¥{{ currentOrder.reward }}</el-descriptions-item>
        <el-descriptions-item label="取件地址" :span="2">{{ currentOrder.pickupAddress }}</el-descriptions-item>
        <el-descriptions-item label="取件电话">{{ currentOrder.pickupPhone }}</el-descriptions-item>
        <el-descriptions-item label="送达地址" :span="2">{{ currentOrder.deliveryAddress }}</el-descriptions-item>
        <el-descriptions-item label="收件电话">{{ currentOrder.deliveryPhone }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ currentOrder.createTime }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ currentOrder.completeTime || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getOrderList, exportOrders } from '@/api/admin'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const orders = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const orderStatus = ref(null)
const categories = ref([])
const detailVisible = ref(false)
const currentOrder = ref(null)

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await getOrderList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value,
      status: orderStatus.value
    })
    orders.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'warning', 2: 'primary', 3: 'warning', 4: 'success', 5: 'danger' }
  return types[status] || ''
}

const viewDetail = (row) => {
  currentOrder.value = row
  detailVisible.value = true
}

const handleExport = async () => {
  try {
    ElMessage.info('正在导出...')
    const res = await exportOrders({ status: orderStatus.value })
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `订单数据_${new Date().toLocaleDateString()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) {
    // error handled by api interceptor
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style lang="scss" scoped>
.order-manage {
  .filter-bar {
    display: flex;
    gap: 16px;
    margin-bottom: 20px;
  }
  
  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
}
</style>
