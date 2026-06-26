<template>
  <div class="report-manage">
    <el-card>
      <template #header>
        <div class="header">
          <span>举报申诉管理</span>
        </div>
      </template>

      <div class="filter-bar">
        <el-select v-model="type" placeholder="类型" clearable style="width: 120px" @change="loadReports">
          <el-option label="举报" :value="1" />
          <el-option label="申诉" :value="2" />
        </el-select>
        <el-select v-model="status" placeholder="状态" clearable style="width: 120px" @change="loadReports">
          <el-option label="待处理" :value="0" />
          <el-option label="处理中" :value="1" />
          <el-option label="已处理" :value="2" />
          <el-option label="已驳回" :value="3" />
        </el-select>
        <el-button type="primary" @click="loadReports">搜索</el-button>
      </div>

      <el-table :data="reports" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="reportNo" label="举报编号" width="180" />
        <el-table-column prop="type" label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.type === 1 ? 'danger' : 'warning'">
              {{ row.type === 1 ? '举报' : '申诉' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="orderId" label="关联订单" width="100">
          <template #default="{ row }">
            <span v-if="row.orderId">{{ row.orderId }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="reporterId" label="举报人ID" width="100" />
        <el-table-column prop="reportedId" label="被举报人ID" width="100" />
        <el-table-column prop="reason" label="举报原因" min-width="120" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" text @click="viewDetail(row)">详情</el-button>
            <template v-if="row.status === 0">
              <el-button type="success" text @click="handleReport(row)">通过</el-button>
              <el-button type="danger" text @click="rejectReport(row)">驳回</el-button>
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
          @current-change="loadReports"
        />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="举报申诉详情" width="600px">
      <el-descriptions v-if="currentReport" :column="2" border>
        <el-descriptions-item label="举报编号">{{ currentReport.reportNo }}</el-descriptions-item>
        <el-descriptions-item label="类型">
          <el-tag :type="currentReport.type === 1 ? 'danger' : 'warning'">
            {{ currentReport.type === 1 ? '举报' : '申诉' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="关联订单">{{ currentReport.orderId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="举报人ID">{{ currentReport.reporterId }}</el-descriptions-item>
        <el-descriptions-item label="被举报人ID">{{ currentReport.reportedId }}</el-descriptions-item>
        <el-descriptions-item label="举报原因" :span="2">{{ currentReport.reason }}</el-descriptions-item>
        <el-descriptions-item label="详细描述" :span="2">{{ currentReport.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentReport.status)">{{ getStatusText(currentReport.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentReport.createTime }}</el-descriptions-item>
        <el-descriptions-item v-if="currentReport.images" label="凭证图片" :span="2">
          <el-image
            v-for="(img, idx) in currentReport.images.split(',')"
            :key="idx"
            :src="img"
            style="width: 80px; height: 80px; margin-right: 8px"
            :preview-src-list="currentReport.images.split(',')"
            fit="cover"
          />
        </el-descriptions-item>
        <el-descriptions-item v-if="currentReport.handleResult" label="处理结果" :span="2">
          <span style="color: #67c23a">{{ currentReport.handleResult }}</span>
        </el-descriptions-item>
        <el-descriptions-item v-if="currentReport.handleTime" label="处理时间" :span="2">
          {{ currentReport.handleTime }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getReportList, handleReport as handleReportApi, rejectReport as rejectReportApi } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const reports = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const type = ref(null)
const status = ref(null)

const detailVisible = ref(false)
const currentReport = ref(null)

const loadReports = async () => {
  loading.value = true
  try {
    const res = await getReportList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      type: type.value || undefined,
      status: status.value || undefined
    })
    reports.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'warning', 2: 'success', 3: 'danger' }
  return types[status] ?? ''
}

const getStatusText = (status) => {
  const texts = { 0: '待处理', 1: '处理中', 2: '已处理', 3: '已驳回' }
  return texts[status] ?? ''
}

const viewDetail = (row) => {
  currentReport.value = row
  detailVisible.value = true
}

const handleReport = async (row) => {
  const { value } = await ElMessageBox.prompt('请输入处理结果', '通过举报')
  await handleReportApi(row.id, value)
  ElMessage.success('处理成功')
  loadReports()
}

const rejectReport = async (row) => {
  const { value } = await ElMessageBox.prompt('请输入驳回原因', '驳回举报')
  await rejectReportApi(row.id, value)
  ElMessage.success('已驳回')
  loadReports()
}

onMounted(() => {
  loadReports()
})
</script>

<style lang="scss" scoped>
.report-manage {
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
