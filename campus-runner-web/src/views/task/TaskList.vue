<template>
  <div class="task-list">
    <div class="filter-bar">
      <el-input v-model="keyword" placeholder="搜索任务" style="width: 300px" clearable @keyup.enter="loadTasks">
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      
      <el-select v-model="categoryId" placeholder="任务类型" clearable style="width: 150px" @change="loadTasks">
        <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
      </el-select>
      
      <el-select v-model="sortBy" placeholder="排序方式" style="width: 150px" @change="sortByChange">
        <el-option label="最新发布" value="time" />
        <el-option label="赏金最高" value="reward" />
        <el-option label="距离最近" value="distance" />
      </el-select>
    </div>
    
    <div class="task-grid" v-loading="loading">
      <el-empty v-if="tasks.length === 0" description="暂无任务" />
      
      <el-card v-for="task in tasks" :key="task.id" class="task-card" shadow="hover" @click="viewDetail(task.id)">
        <div class="task-header">
          <el-tag :type="getCategoryType(task.categoryName)">{{ task.categoryName }}</el-tag>
          <span class="reward">¥{{ task.reward }}</span>
        </div>

        <h3 class="task-title">{{ task.title }}</h3>

        <div class="task-route">
          <div class="route-item">
            <el-icon><Location /></el-icon>
            <span>{{ task.pickupAddress }}</span>
            <span v-if="task.distance" class="distance">({{ formatDistance(task.distance) }})</span>
          </div>
          <el-icon class="arrow"><ArrowDown /></el-icon>
          <div class="route-item">
            <el-icon><Location /></el-icon>
            <span>{{ task.deliveryAddress }}</span>
          </div>
        </div>

        <div class="task-footer">
          <div class="publisher">
            <el-avatar :size="24" :src="task.publisherAvatar">
              {{ task.publisherNickname?.charAt(0) }}
            </el-avatar>
            <span>{{ task.publisherNickname }}</span>
          </div>
          <span class="time">{{ formatTime(task.createTime) }}</span>
        </div>
      </el-card>
    </div>
    
    <div class="pagination" v-if="total > 0">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadTasks"
        @current-change="loadTasks"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getTaskList } from '@/api/task'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const router = useRouter()
const loading = ref(false)
const tasks = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const categoryId = ref(null)
const sortBy = ref('time')
const userLocation = ref(null)

const categories = ref([
  { id: 1, name: '代取快递' },
  { id: 2, name: '代买商品' },
  { id: 3, name: '代排队' },
  { id: 4, name: '代送物品' },
  { id: 5, name: '代打印' },
  { id: 6, name: '其他跑腿' }
])

const sortByChange = (val) => {
  if (val === 'distance' && !userLocation.value) {
    ElMessage.info('正在获取您的位置...')
    getUserLocation()
  } else {
    loadTasks()
  }
}

const loadTasks = async () => {
  loading.value = true
  try {
    const res = await getTaskList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value,
      categoryId: categoryId.value,
      sortBy: sortBy.value,
      latitude: userLocation.value?.latitude,
      longitude: userLocation.value?.longitude
    })
    tasks.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const getUserLocation = () => {
  if (navigator.geolocation) {
    console.log('[定位] 正在请求用户位置...')
    navigator.geolocation.getCurrentPosition(
      (position) => {
        console.log('[定位] 成功获取位置:', {
          latitude: position.coords.latitude,
          longitude: position.coords.longitude,
          accuracy: position.coords.accuracy,
          altitude: position.coords.altitude,
          altitudeAccuracy: position.coords.altitudeAccuracy,
          heading: position.coords.heading,
          speed: position.coords.speed,
          timestamp: new Date(position.timestamp).toLocaleString()
        })
        userLocation.value = {
          latitude: position.coords.latitude,
          longitude: position.coords.longitude
        }
        loadTasks()
      },
      (err) => {
        console.error('[定位] 获取位置失败:', {
          code: err.code,
          message: err.message,
          PERMISSION_DENIED: err.PERMISSION_DENIED,
          POSITION_UNAVAILABLE: err.POSITION_UNAVAILABLE,
          TIMEOUT: err.TIMEOUT
        })
        let msg = '无法获取您的位置，已切换为按时间排序'
        if (err.code === 2) {
          msg = '定位服务不可用，请在任务详情页通过地图选点来设置您的位置'
        } else if (err.code === 1) {
          msg = '您拒绝了定位请求，已切换为按时间排序。如需按距离排序，请在浏览器设置中开启定位权限'
        } else {
          msg = '获取位置失败（请确保使用 HTTPS 访问），已切换为按时间排序'
        }
        ElMessage.warning(msg)
        sortBy.value = 'time'
        loadTasks()
      },
      { enableHighAccuracy: true, timeout: 5000 }
    )
  } else {
    console.warn('[定位] 浏览器不支持 Geolocation API')
    ElMessage.warning('您的浏览器不支持定位功能，已切换为按时间排序')
    sortBy.value = 'time'
    loadTasks()
  }
}

const viewDetail = (id) => {
  router.push(`/task/${id}`)
}

const getCategoryType = (name) => {
  const typeMap = {
    '代取快递': 'primary',
    '代买商品': 'success',
    '代排队': 'warning',
    '代送物品': 'info',
    '代打印': '',
    '其他跑腿': 'info'
  }
  return typeMap[name] || ''
}

const formatTime = (time) => {
  return dayjs(time).fromNow()
}

const formatDistance = (distance) => {
  if (!distance) return ''
  if (distance < 1000) {
    return Math.round(distance) + '米'
  } else {
    return (distance / 1000).toFixed(1) + '公里'
  }
}

onMounted(() => {
  getUserLocation()
})
</script>

<style lang="scss" scoped>
.task-list {
  .filter-bar {
    display: flex;
    gap: 16px;
    margin-bottom: 20px;
    flex-wrap: wrap;
  }
  
  .task-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 16px;
    min-height: 200px;
  }
  
  .task-card {
    cursor: pointer;
    transition: transform 0.2s;
    
    &:hover {
      transform: translateY(-4px);
    }
    
    .task-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
      
      .reward {
        font-size: 20px;
        font-weight: bold;
        color: #f56c6c;
      }
    }
    
    .task-title {
      margin: 0 0 12px;
      font-size: 16px;
      color: #333;
    }
    
    .task-route {
      padding: 12px;
      background: #f5f7fa;
      border-radius: 4px;
      margin-bottom: 12px;

      .route-item {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 13px;
        color: #666;

        .el-icon {
          color: #409eff;
        }

        .distance {
          color: #909399;
          font-size: 12px;
        }
      }

      .arrow {
        display: block;
        text-align: center;
        margin: 8px 0;
        color: #999;
      }
    }
    
    .task-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .publisher {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 13px;
        color: #666;
      }
      
      .time {
        font-size: 12px;
        color: #999;
      }
    }
  }
  
  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
}
</style>
