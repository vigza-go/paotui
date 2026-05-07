<template>
  <div class="withdraw-manage">
    <el-card>
      <template #header>
        <div class="header">
          <span>提现管理</span>
        </div>
      </template>
      
      <div class="filter-bar">
        <el-select v-model="status" placeholder="状态" clearable style="width: 120px" @change="loadWithdraws">
          <el-option label="待审核" :value="0" />
          <el-option label="审核通过" :value="1" />
          <el-option label="审核拒绝" :value="2" />
          <el-option label="已打款" :value="3" />
        </el-select>
        <el-button type="primary" @click="loadWithdraws">搜索</el-button>
      </div>
      
      <el-table :data="withdraws" v-loading="loading">
        <el-table-column prop="applyNo" label="提现单号" width="180" />
        <el-table-column prop="realName" label="真实姓名" width="100" />
        <el-table-column prop="amount" label="金额" width="100">
          <template #default="{ row }">
            <span style="color: #f56c6c">¥{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="accountType" label="提现方式" width="100">
          <template #default="{ row }">
            {{ row.accountType === 1 ? '微信' : row.accountType === 2 ? '支付宝' : '银行卡' }}
          </template>
        </el-table-column>
        <el-table-column prop="accountNo" label="账号" width="150" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="primary" text @click="handleApprove(row)">通过</el-button>
              <el-button type="danger" text @click="handleReject(row)">拒绝</el-button>
            </template>
            <template v-else-if="row.status === 1">
              <el-button type="success" text @click="handleTransfer(row)">确认打款</el-button>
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
          @current-change="loadWithdraws"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getWithdrawList, approveWithdraw, rejectWithdraw, transferWithdraw } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const withdraws = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const status = ref(null)

const loadWithdraws = async () => {
  loading.value = true
  try {
    const res = await getWithdrawList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: status.value
    })
    withdraws.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'success' }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = { 0: '待审核', 1: '审核通过', 2: '审核拒绝', 3: '已打款' }
  return texts[status] || ''
}

const handleApprove = async (row) => {
  await ElMessageBox.confirm('确定通过该提现申请？', '提示')
  await approveWithdraw(row.id)
  ElMessage.success('已通过')
  loadWithdraws()
}

const handleReject = async (row) => {
  const { value } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝提现')
  await rejectWithdraw(row.id, value)
  ElMessage.success('已拒绝')
  loadWithdraws()
}

const handleTransfer = async (row) => {
  const { value } = await ElMessageBox.prompt('请输入打款流水号', '确认打款')
  await transferWithdraw(row.id, value)
  ElMessage.success('已确认打款')
  loadWithdraws()
}

onMounted(() => {
  loadWithdraws()
})
</script>

<style lang="scss" scoped>
.withdraw-manage {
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
