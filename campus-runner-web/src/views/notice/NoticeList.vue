<template>
  <div class="notice-list-page">
    <div class="page-header">
      <h2>平台公告</h2>
    </div>

    <el-card v-loading="loading">
      <el-empty v-if="notices.length === 0" description="暂无公告" />

      <div v-else class="notice-items">
        <div
          v-for="notice in notices"
          :key="notice.id"
          class="notice-item"
          @click="openDetail(notice)"
        >
          <div class="notice-main">
            <el-tag v-if="notice.isTop === 1" type="warning" size="small">置顶</el-tag>
            <el-tag size="small">{{ getTypeText(notice.type) }}</el-tag>
            <span class="notice-title">{{ notice.title }}</span>
          </div>
          <div class="notice-meta">
            <span class="notice-time">{{ formatTime(notice.publishTime) }}</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadNotices"
          @current-change="loadNotices"
        />
      </div>
    </el-card>

    <!-- 公告详情弹窗 -->
    <el-dialog v-model="detailVisible" :title="currentNotice?.title" width="600px">
      <div class="notice-detail">
        <div class="detail-meta">
          <el-tag size="small">{{ getTypeText(currentNotice?.type) }}</el-tag>
          <span class="detail-time">{{ currentNotice?.publishTime }}</span>
        </div>
        <el-divider />
        <div class="detail-content">{{ currentNotice?.content }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getNoticeList, getNoticeDetail } from '@/api/notice'
import { ArrowRight } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const loading = ref(false)
const notices = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const detailVisible = ref(false)
const currentNotice = ref(null)

const getTypeText = (type) => {
  const texts = { 1: '系统公告', 2: '活动通知', 3: '维护通知', 4: '其他' }
  return texts[type] || '其他'
}

const formatTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const loadNotices = async () => {
  loading.value = true
  try {
    const res = await getNoticeList({ pageNum: pageNum.value, pageSize: pageSize.value })
    notices.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const openDetail = async (notice) => {
  const res = await getNoticeDetail(notice.id)
  currentNotice.value = res.data
  detailVisible.value = true
}

onMounted(() => {
  loadNotices()
})
</script>

<style lang="scss" scoped>
.notice-list-page {
  .page-header {
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 20px;
    }
  }

  .notice-items {
    .notice-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16px 0;
      border-bottom: 1px solid #f0f0f0;
      cursor: pointer;
      transition: background 0.2s;

      &:hover {
        background: #f9f9f9;
      }

      &:last-child {
        border-bottom: none;
      }

      .notice-main {
        display: flex;
        align-items: center;
        gap: 8px;
        flex: 1;
        min-width: 0;

        .notice-title {
          font-size: 15px;
          color: #333;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
      }

      .notice-meta {
        display: flex;
        align-items: center;
        gap: 8px;
        flex-shrink: 0;

        .notice-time {
          color: #999;
          font-size: 13px;
        }

        .arrow {
          color: #ccc;
        }
      }
    }
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
}

.notice-detail {
  .detail-meta {
    display: flex;
    align-items: center;
    gap: 12px;
    color: #999;
    font-size: 13px;
  }

  .detail-content {
    font-size: 15px;
    line-height: 1.8;
    color: #333;
    white-space: pre-wrap;
  }
}
</style>
