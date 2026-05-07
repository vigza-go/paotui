<template>
  <div class="notice-manage">
    <el-card>
      <template #header>
        <div class="header">
          <span>公告管理</span>
          <el-button type="primary" @click="openCreateDialog">发布公告</el-button>
        </div>
      </template>

      <div class="filter-bar">
        <el-input v-model="keyword" placeholder="搜索公告标题" style="width: 300px" clearable @keyup.enter="loadNotices" />
        <el-select v-model="status" placeholder="状态" clearable style="width: 120px" @change="loadNotices">
          <el-option label="已发布" :value="1" />
          <el-option label="已下架" :value="0" />
        </el-select>
        <el-button type="primary" @click="loadNotices">搜索</el-button>
      </div>

      <el-table :data="notices" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag>{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isTop" label="置顶" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isTop === 1 ? 'warning' : 'info'">{{ row.isTop === 1 ? '是' : '否' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '已发布' : '已下架' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" text @click="openEditDialog(row)">编辑</el-button>
            <el-button type="warning" text @click="toggleTop(row)">{{ row.isTop === 1 ? '取消置顶' : '置顶' }}</el-button>
            <el-button :type="row.status === 1 ? 'info' : 'success'" text @click="toggleStatus(row)">
              {{ row.status === 1 ? '下架' : '发布' }}
            </el-button>
            <el-button type="danger" text @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadNotices"
        />
      </div>
    </el-card>

    <!-- 创建/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '发布公告'" width="600px">
      <el-form :model="noticeForm" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="noticeForm.title" placeholder="请输入公告标题" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="类型" required>
          <el-select v-model="noticeForm.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="系统公告" :value="1" />
            <el-option label="活动通知" :value="2" />
            <el-option label="维护通知" :value="3" />
            <el-option label="其他" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="noticeForm.content" type="textarea" :rows="6" placeholder="请输入公告内容" maxlength="2000" show-word-limit />
        </el-form-item>
        <el-form-item label="置顶">
          <el-switch v-model="noticeForm.isTop" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="noticeForm.status" :active-value="1" :inactive-value="0" active-text="发布" inactive-text="下架" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getNoticeList, createNotice, updateNotice, deleteNotice, toggleNoticeStatus, toggleNoticeTop } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const notices = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const status = ref(null)

const dialogVisible = ref(false)
const isEdit = ref(false)
const noticeForm = ref({
  id: null,
  title: '',
  content: '',
  type: 1,
  status: 1,
  isTop: 0
})

const loadNotices = async () => {
  loading.value = true
  try {
    const res = await getNoticeList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      title: keyword.value || undefined,
      status: status.value || undefined
    })
    notices.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const getTypeText = (type) => {
  const texts = { 1: '系统公告', 2: '活动通知', 3: '维护通知', 4: '其他' }
  return texts[type] || '其他'
}

const openCreateDialog = () => {
  isEdit.value = false
  noticeForm.value = {
    id: null,
    title: '',
    content: '',
    type: 1,
    status: 1,
    isTop: 0
  }
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  isEdit.value = true
  noticeForm.value = {
    id: row.id,
    title: row.title,
    content: row.content,
    type: row.type,
    status: row.status,
    isTop: row.isTop
  }
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!noticeForm.value.title || !noticeForm.value.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  try {
    if (isEdit.value) {
      await updateNotice(noticeForm.value)
      ElMessage.success('更新成功')
    } else {
      await createNotice(noticeForm.value)
      ElMessage.success('发布成功')
    }
    dialogVisible.value = false
    loadNotices()
  } catch (e) {
    // error handled by api interceptor
  }
}

const toggleStatus = async (row) => {
  await ElMessageBox.confirm(`确定${row.status === 1 ? '下架' : '发布'}该公告吗？`, '提示')
  await toggleNoticeStatus(row.id)
  ElMessage.success('操作成功')
  loadNotices()
}

const toggleTop = async (row) => {
  await ElMessageBox.confirm(`确定${row.isTop === 1 ? '取消置顶' : '置顶'}该公告吗？`, '提示')
  await toggleNoticeTop(row.id)
  ElMessage.success('操作成功')
  loadNotices()
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定删除该公告吗？此操作不可恢复！', '警告', { type: 'warning' })
  await deleteNotice(row.id)
  ElMessage.success('删除成功')
  loadNotices()
}

onMounted(() => {
  loadNotices()
})
</script>

<style lang="scss" scoped>
.notice-manage {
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
