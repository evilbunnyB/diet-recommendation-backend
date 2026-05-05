<template>
  <div class="admin-dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-icon">👥</div>
          <div class="stat-number">{{ userCount }}</div>
          <div class="stat-label">总用户数</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-icon">🍽️</div>
          <div class="stat-number">{{ foodCount }}</div>
          <div class="stat-label">总美食数</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-icon">💬</div>
          <div class="stat-number">{{ commentCount }}</div>
          <div class="stat-label">总评价数</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 访问量趋势图 -->
    <el-card class="chart-card">
      <template #header>
        <div class="chart-header">
          <span>访问量趋势</span>
          <div class="chart-buttons">
            <el-button :type="days === 3 ? 'primary' : 'default'" size="small" @click="handleDaysChange(3)">近3日</el-button>
            <el-button :type="days === 7 ? 'primary' : 'default'" size="small" @click="handleDaysChange(7)">近7日</el-button>
          </div>
        </div>
      </template>
      <div ref="chartRef" style="height: 350px; width: 100%;"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import axios from 'axios'
import * as echarts from 'echarts'

const userCount = ref(0)
const foodCount = ref(0)
const commentCount = ref(0)
const days = ref(7)
const chartRef = ref(null)
let chart = null

// 获取统计数据
const fetchStatistics = async () => {
  try {
    const response = await axios.get('/admin/statistics')
    if (response.data.code === 0) {
      userCount.value = response.data.data.userCount
      foodCount.value = response.data.data.foodCount
      commentCount.value = response.data.data.commentCount
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

// 获取访问量数据
const fetchVisits = async () => {
  try {
    const response = await axios.get(`/admin/visits?days=${days.value}`)
    if (response.data.code === 0) {
      renderChart(response.data.data.dates, response.data.data.counts)
    }
  } catch (error) {
    console.error('获取访问量数据失败:', error)
  }
}

// 渲染图表
const renderChart = (dates, counts) => {
  if (!chartRef.value) return
  
  if (!chart) {
    chart = echarts.init(chartRef.value)
  }
  
  chart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: { rotate: 0 }
    },
    yAxis: {
      type: 'value',
      name: '访问量'
    },
    series: [
      {
        name: '访问量',
        type: 'line',
        data: counts,
        smooth: true,
        areaStyle: {
          color: 'rgba(30, 136, 229, 0.2)'
        },
        lineStyle: {
          color: '#1976d2',
          width: 2
        },
        itemStyle: {
          color: '#1976d2'
        }
      }
    ]
  })
}

// 切换天数
const handleDaysChange = (newDays) => {
  days.value = newDays
  fetchVisits()
}

// 窗口大小变化时重新调整图表
const handleResize = () => {
  if (chart) {
    chart.resize()
  }
}

onMounted(() => {
  fetchStatistics()
  fetchVisits()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  if (chart) {
    chart.dispose()
    chart = null
  }
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.admin-dashboard {
  padding: 20px;
}

.stat-card {
  text-align: center;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-icon {
  font-size: 32px;
  margin-bottom: 10px;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  margin: 10px 0;
  color: #1976d2;
}

.stat-label {
  color: #666;
  font-size: 14px;
}

.chart-card {
  margin-top: 20px;
  border-radius: 12px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>