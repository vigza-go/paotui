<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #409eff">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="value">{{ stats.totalUsers || 0 }}</div>
            <div class="label">注册用户</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #67c23a">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="value">{{ stats.totalOrders || 0 }}</div>
            <div class="label">总订单数</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #e6a23c">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="stat-info">
            <div class="value">{{ stats.pendingOrders || 0 }}</div>
            <div class="label">待接订单</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: #f56c6c">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="stat-info">
            <div class="value">{{ stats.completedOrders || 0 }}</div>
            <div class="label">已完成订单</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getOverview } from '@/api/admin'
import { User, Document, Clock, CircleCheck } from '@element-plus/icons-vue'

const stats = ref({})

const loadStats = async () => {
  const res = await getOverview()
  stats.value = res.data || {}
}

onMounted(() => {
  loadStats()
})
</script>

<style lang="scss" scoped>
.dashboard {
  .stat-card {
    display: flex;
    align-items: center;
    padding: 20px;
    
    .stat-icon {
      width: 60px;
      height: 60px;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 20px;
      
      .el-icon {
        font-size: 30px;
        color: #fff;
      }
    }
    
    .stat-info {
      flex: 1;
      
      .value {
        font-size: 28px;
        font-weight: bold;
        color: #333;
      }
      
      .label {
        font-size: 14px;
        color: #999;
        margin-top: 5px;
      }
    }
  }
}
</style>
