<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stat-row">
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

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="chart-header">
              <span>订单趋势</span>
              <el-radio-group v-model="orderDays" size="small" @change="loadTrend">
                <el-radio-button label="7">近7天</el-radio-button>
                <el-radio-button label="30">近30天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="orderChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="chart-header">
              <span>用户增长</span>
              <el-radio-group v-model="userDays" size="small" @change="loadTrend">
                <el-radio-button label="7">近7天</el-radio-button>
                <el-radio-button label="30">近30天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="userChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="chart-header">
              <span>收入趋势</span>
              <el-radio-group v-model="revenueDays" size="small" @change="loadTrend">
                <el-radio-button label="7">近7天</el-radio-button>
                <el-radio-button label="30">近30天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="revenueChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span>任务分类占比</span>
          </template>
          <div ref="categoryChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { getOverview, getTrend } from '@/api/admin'
import { User, Document, Clock, CircleCheck } from '@element-plus/icons-vue'

const stats = ref({})
const orderDays = ref('7')
const userDays = ref('7')
const revenueDays = ref('7')

const orderChartRef = ref(null)
const userChartRef = ref(null)
const revenueChartRef = ref(null)
const categoryChartRef = ref(null)

let orderChart = null
let userChart = null
let revenueChart = null
let categoryChart = null

const loadStats = async () => {
  const res = await getOverview()
  stats.value = res.data || {}
}

const loadTrend = async () => {
  const res = await getTrend(parseInt(orderDays.value))
  const data = res.data || {}

  const dateLabels = data.dateLabels || []
  const orderTrends = data.orderTrends || []
  const userTrends = data.userTrends || []
  const revenueTrends = data.revenueTrends || []
  const categoryStats = data.categoryStats || []

  // 更新订单趋势图
  if (orderChart) {
    orderChart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: dateLabels, boundaryGap: false },
      yAxis: { type: 'value' },
      series: [{
        name: '订单数量',
        type: 'line',
        smooth: true,
        data: orderTrends,
        areaStyle: { opacity: 0.3 },
        lineStyle: { color: '#409eff', width: 2 },
        itemStyle: { color: '#409eff' }
      }]
    })
  }

  // 更新用户增长图
  if (userChart) {
    userChart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: dateLabels, boundaryGap: false },
      yAxis: { type: 'value' },
      series: [{
        name: '新增用户',
        type: 'line',
        smooth: true,
        data: userTrends,
        areaStyle: { opacity: 0.3 },
        lineStyle: { color: '#67c23a', width: 2 },
        itemStyle: { color: '#67c23a' }
      }]
    })
  }

  // 更新收入趋势图
  if (revenueChart) {
    revenueChart.setOption({
      tooltip: { trigger: 'axis', formatter: '{b}<br/>收入: ¥{c}' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: dateLabels, boundaryGap: false },
      yAxis: { type: 'value', name: '收入(元)' },
      series: [{
        name: '平台收入',
        type: 'line',
        smooth: true,
        data: revenueTrends,
        areaStyle: { opacity: 0.3 },
        lineStyle: { color: '#e6a23c', width: 2 },
        itemStyle: { color: '#e6a23c' }
      }]
    })
  }

  // 更新任务分类饼图
  if (categoryChart && categoryStats.length > 0) {
    const colors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399', '#c71585', '#00ced1', '#ffa500']
    categoryChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { orient: 'vertical', right: '5%', top: 'center' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
        data: categoryStats.map((item, index) => ({
          ...item,
          itemStyle: { color: colors[index % colors.length] }
        }))
      }]
    })
  }
}

const initCharts = () => {
  if (orderChartRef.value) {
    orderChart = echarts.init(orderChartRef.value)
  }
  if (userChartRef.value) {
    userChart = echarts.init(userChartRef.value)
  }
  if (revenueChartRef.value) {
    revenueChart = echarts.init(revenueChartRef.value)
  }
  if (categoryChartRef.value) {
    categoryChart = echarts.init(categoryChartRef.value)
  }
}

const handleResize = () => {
  orderChart?.resize()
  userChart?.resize()
  revenueChart?.resize()
  categoryChart?.resize()
}

onMounted(async () => {
  initCharts()
  await loadStats()
  await loadTrend()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  orderChart?.dispose()
  userChart?.dispose()
  revenueChart?.dispose()
  categoryChart?.dispose()
})
</script>

<style lang="scss" scoped>
.dashboard {
  .stat-row {
    margin-bottom: 20px;
  }

  .chart-row {
    margin-bottom: 20px;
  }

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

  .chart-card {
    .chart-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .chart-container {
      width: 100%;
      height: 300px;
    }
  }
}
</style>
