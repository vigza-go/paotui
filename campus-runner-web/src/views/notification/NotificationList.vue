<template>
  <div class="notification-list">
    <el-card>
      <template #header>
        <div class="header-actions">
          <span>通知中心</span>
          <el-button type="primary" text @click="handleReadAll" v-if="notifications.length > 0">
            全部已读
          </el-button>
        </div>
      </template>

      <el-empty v-if="notifications.length === 0" description="暂无通知" />

      <div v-else class="notification-items">
        <div
          v-for="item in notifications"
          :key="item.id"
          class="notification-item"
          :class="{ unread: !item.isRead }"
          @click="handleItemClick(item)"
        >
          <div class="notification-icon">
            <el-icon v-if="item.type === 1"><Message /></el-icon>
            <el-icon v-else-if="item.type === 2"><Success /></el-icon>
            <el-icon v-else-if="item.type === 3"><Warning /></el-icon>
            <el-icon v-else><Bell /></el-icon>
          </div>
          <div class="notification-content">
            <div class="notification-title">{{ item.title }}</div>
            <div class="notification-desc">{{ item.content }}</div>
            <div class="notification-time">{{ item.createTime }}</div>
          </div>
          <div class="notification-badge" v-if="!item.isRead"></div>
        </div>
      </div>

      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadNotifications"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getNotifications, markAsRead, markAllAsRead } from '@/api/notification'
import { ElMessage } from 'element-plus'

const router = useRouter()
const notifications = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const loadNotifications = async () => {
  const res = await getNotifications({
    pageNum: pageNum.value,
    pageSize: pageSize.value
  })
  notifications.value = res.data.list || []
  total.value = res.data.total || 0
}

const handleItemClick = async (item) => {
  if (!item.isRead) {
    await markAsRead(item.id)
    item.isRead = true
  }
  if (item.extraData) {
    router.push(`/task/${item.extraData}`)
  }
}

const handleReadAll = async () => {
  await markAllAsRead()
  ElMessage.success('已全部标记为已读')
  loadNotifications()
}

onMounted(() => {
  loadNotifications()
})
</script>

<style lang="scss" scoped>
.notification-list {
  .header-actions {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .notification-items {
    .notification-item {
      display: flex;
      align-items: flex-start;
      padding: 16px;
      border-bottom: 1px solid #eee;
      cursor: pointer;
      transition: background-color 0.3s;

      &:hover {
        background-color: #f5f7fa;
      }

      &.unread {
        background-color: #f0f9ff;
      }

      &:last-child {
        border-bottom: none;
      }
    }

    .notification-icon {
      width: 40px;
      height: 40px;
      border-radius: 50%;
      background: #409eff;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 12px;
      flex-shrink: 0;

      .el-icon {
        font-size: 20px;
        color: #fff;
      }
    }

    .notification-content {
      flex: 1;
      min-width: 0;

      .notification-title {
        font-size: 15px;
        font-weight: 500;
        color: #333;
        margin-bottom: 4px;
      }

      .notification-desc {
        font-size: 13px;
        color: #666;
        line-height: 1.5;
        margin-bottom: 4px;
      }

      .notification-time {
        font-size: 12px;
        color: #999;
      }
    }

    .notification-badge {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: #f56c6c;
      margin-left: 8px;
      flex-shrink: 0;
    }
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
}
</style>
