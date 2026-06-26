<template>
  <div class="auth-manage">
    <el-card>
      <template #header>
        <div class="header">
          <span>认证管理</span>
          <el-badge :value="pendingCount" :hidden="pendingCount === 0" type="primary">
            <el-button type="primary" size="small" @click="status = 1; loadAuths()">待审核</el-button>
          </el-badge>
        </div>
      </template>

      <div class="filter-bar">
        <el-select v-model="status" placeholder="认证状态" clearable style="width: 120px" @change="loadAuths">
          <el-option label="全部" :value="null" />
          <el-option label="认证中" :value="1" />
          <el-option label="已认证" :value="2" />
          <el-option label="认证失败" :value="3" />
        </el-select>
        <el-button type="primary" @click="loadAuths">搜索</el-button>
      </div>

      <el-table :data="auths" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="userNo" label="学号" width="120" />
        <el-table-column prop="college" label="学院" min-width="150" />
        <el-table-column prop="major" label="专业" min-width="150" />
        <el-table-column prop="eduEmail" label="edu邮箱" min-width="180" />
        <el-table-column prop="authStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.authStatus)">{{ getStatusText(row.authStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <template v-if="row.authStatus === 1">
              <el-button type="success" text @click="handleApprove(row)">通过</el-button>
              <el-button type="danger" text @click="handleReject(row)">拒绝</el-button>
            </template>
            <template v-else>
              <el-button type="primary" text @click="viewDetail(row)">详情</el-button>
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
          @current-change="loadAuths"
        />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="showDetail" title="认证详情" width="600px">
      <el-descriptions :column="2" border v-if="currentAuth">
        <el-descriptions-item label="用户ID">{{ currentAuth.userId }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ currentAuth.realName }}</el-descriptions-item>
        <el-descriptions-item label="学号">{{ currentAuth.userNo }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ currentAuth.idCard }}</el-descriptions-item>
        <el-descriptions-item label="学院">{{ currentAuth.college }}</el-descriptions-item>
        <el-descriptions-item label="专业">{{ currentAuth.major }}</el-descriptions-item>
        <el-descriptions-item label="年级">{{ currentAuth.grade }}</el-descriptions-item>
        <el-descriptions-item label="班级">{{ currentAuth.className }}</el-descriptions-item>
        <el-descriptions-item label="edu邮箱">{{ currentAuth.eduEmail }}</el-descriptions-item>
        <el-descriptions-item label="认证状态">
          <el-tag :type="getStatusType(currentAuth.authStatus)">{{ getStatusText(currentAuth.authStatus) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间" :span="2">{{ currentAuth.createTime }}</el-descriptions-item>
        <el-descriptions-item v-if="currentAuth.rejectReason" label="拒绝原因" :span="2">
          <span style="color: #f56c6c">{{ currentAuth.rejectReason }}</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAuthList, auditAuth, getPendingAuthCount } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const auths = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const status = ref(1) // 默认显示待审核
const pendingCount = ref(0)

const showDetail = ref(false)
const currentAuth = ref(null)

const loadAuths = async () => {
  loading.value = true
  try {
    const res = await getAuthList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: status.value
    })
    auths.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const loadPendingCount = async () => {
  try {
    const res = await getPendingAuthCount()
    pendingCount.value = res.data || 0
  } catch (e) {
    // ignore
  }
}

const getStatusType = (status) => {
  const types = { 1: 'warning', 2: 'success', 3: 'danger' }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = { 1: '认证中', 2: '已认证', 3: '认证失败' }
  return texts[status] || ''
}

const handleApprove = async (row) => {
  await ElMessageBox.confirm('确定通过该用户的认证申请？', '提示')
  await auditAuth(row.id, true)
  ElMessage.success('已通过')
  loadAuths()
  loadPendingCount()
}

const handleReject = async (row) => {
  const { value } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝认证')
  await auditAuth(row.id, false, value)
  ElMessage.success('已拒绝')
  loadAuths()
  loadPendingCount()
}

const viewDetail = (row) => {
  currentAuth.value = row
  showDetail.value = true
}

onMounted(() => {
  loadAuths()
  loadPendingCount()
})
</script>

<style lang="scss" scoped>
.auth-manage {
  .header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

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
