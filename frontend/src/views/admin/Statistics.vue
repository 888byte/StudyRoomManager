<template>
  <!-- 管理端统计页面 - 显示系统各项统计数据 -->
  <div class="statistics-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>数据统计</h2>
      <p>系统运营数据总览</p>
    </div>

    <!-- 时间筛选 -->
    <el-card class="filter-card" shadow="never">
      <el-form inline>
        <el-form-item label="统计时间">
          <el-radio-group v-model="timeRange" @change="handleTimeRangeChange">
            <el-radio-button label="today">今日</el-radio-button>
            <el-radio-button label="week">本周</el-radio-button>
            <el-radio-button label="month">本月</el-radio-button>
            <el-radio-button label="quarter">本季度</el-radio-button>
            <el-radio-button label="year">本年</el-radio-button>
            <el-radio-button label="custom">自定义</el-radio-button>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item v-if="timeRange === 'custom'">
          <el-date-picker
            v-model="customDateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            @change="handleCustomDateChange"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="refreshData">
            <el-icon><Refresh /></el-icon>
            刷新数据
          </el-button>
          <el-button @click="exportReport">
            <el-icon><Download /></el-icon>
            导出报告
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 核心指标卡片 -->
    <el-row :gutter="20" class="metrics-section">
      <el-col :xs="12" :sm="6">
        <el-card class="metric-card total-bookings">
          <div class="metric-content">
            <div class="metric-icon">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-number">{{ metrics.totalBookings }}</div>
              <div class="metric-label">总预约数</div>
              <div class="metric-change" :class="{ positive: metrics.bookingGrowth > 0 }">
                <el-icon v-if="metrics.bookingGrowth > 0"><ArrowUp /></el-icon>
                <el-icon v-else><ArrowDown /></el-icon>
                {{ Math.abs(metrics.bookingGrowth) }}%
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="12" :sm="6">
        <el-card class="metric-card active-users">
          <div class="metric-content">
            <div class="metric-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-number">{{ metrics.activeUsers }}</div>
              <div class="metric-label">活跃用户</div>
              <div class="metric-change" :class="{ positive: metrics.userGrowth > 0 }">
                <el-icon v-if="metrics.userGrowth > 0"><ArrowUp /></el-icon>
                <el-icon v-else><ArrowDown /></el-icon>
                {{ Math.abs(metrics.userGrowth) }}%
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="12" :sm="6">
        <el-card class="metric-card room-utilization">
          <div class="metric-content">
            <div class="metric-icon">
              <el-icon><OfficeBuilding /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-number">{{ metrics.roomUtilization }}%</div>
              <div class="metric-label">房间利用率</div>
              <div class="metric-change" :class="{ positive: metrics.utilizationGrowth > 0 }">
                <el-icon v-if="metrics.utilizationGrowth > 0"><ArrowUp /></el-icon>
                <el-icon v-else><ArrowDown /></el-icon>
                {{ Math.abs(metrics.utilizationGrowth) }}%
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="12" :sm="6">
        <el-card class="metric-card revenue">
          <div class="metric-content">
            <div class="metric-icon">
              <el-icon><Money /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-number">¥{{ metrics.revenue }}</div>
              <div class="metric-label">营收</div>
              <div class="metric-change" :class="{ positive: metrics.revenueGrowth > 0 }">
                <el-icon v-if="metrics.revenueGrowth > 0"><ArrowUp /></el-icon>
                <el-icon v-else><ArrowDown /></el-icon>
                {{ Math.abs(metrics.revenueGrowth) }}%
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-section">
      <!-- 预约趋势图 -->
      <el-col :xs="24" :lg="12">
        <el-card class="chart-card">
          <template #header>
            <div class="chart-header">
              <span>预约趋势</span>
              <el-button-group size="small">
                <el-button 
                  :type="bookingTrendType === 'daily' ? 'primary' : ''"
                  @click="bookingTrendType = 'daily'"
                >
                  日
                </el-button>
                <el-button 
                  :type="bookingTrendType === 'weekly' ? 'primary' : ''"
                  @click="bookingTrendType = 'weekly'"
                >
                  周
                </el-button>
                <el-button 
                  :type="bookingTrendType === 'monthly' ? 'primary' : ''"
                  @click="bookingTrendType = 'monthly'"
                >
                  月
                </el-button>
              </el-button-group>
            </div>
          </template>
          <div ref="bookingTrendChart" class="chart-container"></div>
        </el-card>
      </el-col>
      
      <!-- 房间使用率图 -->
      <el-col :xs="24" :lg="12">
        <el-card class="chart-card">
          <template #header>
            <span>房间使用率</span>
          </template>
          <div ref="roomUsageChart" class="chart-container"></div>
        </el-card>
      </el-col>
      
      <!-- 用户活跃度图 -->
      <el-col :xs="24" :lg="12">
        <el-card class="chart-card">
          <template #header>
            <span>用户活跃度</span>
          </template>
          <div ref="userActivityChart" class="chart-container"></div>
        </el-card>
      </el-col>
      
      <!-- 热门时段图 -->
      <el-col :xs="24" :lg="12">
        <el-card class="chart-card">
          <template #header>
            <span>热门时段</span>
          </template>
          <div ref="popularTimeChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详细统计表格 -->
    <el-row :gutter="20" class="tables-section">
      <!-- 房间统计 -->
      <el-col :xs="24" :lg="12">
        <el-card class="table-card">
          <template #header>
            <div class="table-header">
              <span>房间统计</span>
              <el-button size="small" @click="exportRoomStats">
                <el-icon><Download /></el-icon>
                导出
              </el-button>
            </div>
          </template>
          
          <el-table :data="roomStats" stripe style="width: 100%">
            <el-table-column prop="roomName" label="房间" width="80" />
            <el-table-column prop="bookingCount" label="预约次数" width="80" />
            <el-table-column prop="utilizationRate" label="利用率" width="80">
              <template #default="{ row }">
                <el-progress 
                  :percentage="row.utilizationRate" 
                  :stroke-width="8"
                  :show-text="false"
                />
                <span class="rate-text">{{ row.utilizationRate }}%</span>
              </template>
            </el-table-column>
            <el-table-column prop="revenue" label="营收" width="80">
              <template #default="{ row }">
                ¥{{ row.revenue }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <!-- 用户统计 -->
      <el-col :xs="24" :lg="12">
        <el-card class="table-card">
          <template #header>
            <div class="table-header">
              <span>用户统计</span>
              <el-button size="small" @click="exportUserStats">
                <el-icon><Download /></el-icon>
                导出
              </el-button>
            </div>
          </template>
          
          <el-table :data="userStats" stripe style="width: 100%">
            <el-table-column prop="username" label="用户" width="100" />
            <el-table-column prop="bookingCount" label="预约次数" width="80" />
            <el-table-column prop="totalHours" label="总时长" width="80">
              <template #default="{ row }">
                {{ row.totalHours }}h
              </template>
            </el-table-column>
            <el-table-column prop="cancelRate" label="取消率" width="80">
              <template #default="{ row }">
                <el-tag 
                  :type="row.cancelRate > 20 ? 'danger' : row.cancelRate > 10 ? 'warning' : 'success'"
                  size="small"
                >
                  {{ row.cancelRate }}%
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 实时数据 -->
    <el-card class="realtime-card">
      <template #header>
        <div class="realtime-header">
          <span>实时数据</span>
          <el-tag type="success" size="small">
            <el-icon><CircleCheck /></el-icon>
            实时更新
          </el-tag>
        </div>
      </template>
      
      <el-row :gutter="20">
        <el-col :xs="12" :sm="6">
          <div class="realtime-item">
            <div class="realtime-label">当前在线用户</div>
            <div class="realtime-value">{{ realtimeData.onlineUsers }}</div>
          </div>
        </el-col>
        
        <el-col :xs="12" :sm="6">
          <div class="realtime-item">
            <div class="realtime-label">正在使用的房间</div>
            <div class="realtime-value">{{ realtimeData.occupiedRooms }}</div>
          </div>
        </el-col>
        
        <el-col :xs="12" :sm="6">
          <div class="realtime-item">
            <div class="realtime-label">今日新增预约</div>
            <div class="realtime-value">{{ realtimeData.todayNewBookings }}</div>
          </div>
        </el-col>
        
        <el-col :xs="12" :sm="6">
          <div class="realtime-item">
            <div class="realtime-label">系统负载</div>
            <div class="realtime-value">{{ realtimeData.systemLoad }}%</div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Calendar,
  User,
  OfficeBuilding,
  Money,
  ArrowUp,
  ArrowDown,
  Refresh,
  Download,
  CircleCheck
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'

/**
 * 管理端统计页面
 * 功能：展示系统各项统计数据和图表
 */

// 响应式数据
const timeRange = ref('month')
const customDateRange = ref([])
const bookingTrendType = ref('daily')

// 核心指标
const metrics = reactive({
  totalBookings: 1248,
  bookingGrowth: 12.5,
  activeUsers: 356,
  userGrowth: 8.3,
  roomUtilization: 78,
  utilizationGrowth: -2.1,
  revenue: 25680,
  revenueGrowth: 15.7
})

// 房间统计数据
const roomStats = ref([
  { roomName: 'A101', bookingCount: 156, utilizationRate: 85, revenue: 3120 },
  { roomName: 'A102', bookingCount: 142, utilizationRate: 78, revenue: 2840 },
  { roomName: 'B201', bookingCount: 138, utilizationRate: 76, revenue: 2760 },
  { roomName: 'B202', bookingCount: 125, utilizationRate: 69, revenue: 2500 },
  { roomName: 'C301', bookingCount: 118, utilizationRate: 65, revenue: 2360 },
  { roomName: 'C302', bookingCount: 112, utilizationRate: 62, revenue: 2240 },
  { roomName: 'D401', bookingCount: 98, utilizationRate: 54, revenue: 1960 },
  { roomName: 'D402', bookingCount: 89, utilizationRate: 49, revenue: 1780 }
])

// 用户统计数据
const userStats = ref([
  { username: '张三', bookingCount: 28, totalHours: 84, cancelRate: 5 },
  { username: '李四', bookingCount: 25, totalHours: 75, cancelRate: 8 },
  { username: '王五', bookingCount: 22, totalHours: 66, cancelRate: 12 },
  { username: '赵六', bookingCount: 20, totalHours: 60, cancelRate: 15 },
  { username: '钱七', bookingCount: 18, totalHours: 54, cancelRate: 22 },
  { username: '孙八', bookingCount: 16, totalHours: 48, cancelRate: 18 },
  { username: '周九', bookingCount: 14, totalHours: 42, cancelRate: 25 },
  { username: '吴十', bookingCount: 12, totalHours: 36, cancelRate: 30 }
])

// 实时数据
const realtimeData = reactive({
  onlineUsers: 45,
  occupiedRooms: 12,
  todayNewBookings: 23,
  systemLoad: 68
})

// 图表引用
const bookingTrendChart = ref(null)
const roomUsageChart = ref(null)
const userActivityChart = ref(null)
const popularTimeChart = ref(null)

// 图表实例
let bookingTrendChartInstance = null
let roomUsageChartInstance = null
let userActivityChartInstance = null
let popularTimeChartInstance = null

// 实时数据更新定时器
let realtimeTimer = null

/**
 * 处理时间范围变化
 */
const handleTimeRangeChange = (value) => {
  if (value !== 'custom') {
    customDateRange.value = []
  }
  refreshData()
}

/**
 * 处理自定义日期变化
 */
const handleCustomDateChange = () => {
  refreshData()
}

/**
 * 刷新数据
 */
const refreshData = () => {
  ElMessage.success('数据已刷新')
  // 这里可以调用API重新获取数据
  updateCharts()
}

/**
 * 导出报告
 */
const exportReport = () => {
  ElMessage.info('报告导出功能开发中...')
}

/**
 * 导出房间统计
 */
const exportRoomStats = () => {
  ElMessage.info('房间统计导出功能开发中...')
}

/**
 * 导出用户统计
 */
const exportUserStats = () => {
  ElMessage.info('用户统计导出功能开发中...')
}

/**
 * 初始化预约趋势图
 */
const initBookingTrendChart = () => {
  if (!bookingTrendChart.value) return
  
  bookingTrendChartInstance = echarts.init(bookingTrendChart.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['预约数', '完成数', '取消数']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '预约数',
        type: 'line',
        stack: 'Total',
        smooth: true,
        data: [120, 132, 101, 134, 90, 230, 210, 182, 191, 234, 290, 330]
      },
      {
        name: '完成数',
        type: 'line',
        stack: 'Total',
        smooth: true,
        data: [110, 125, 95, 128, 85, 220, 200, 175, 185, 225, 280, 315]
      },
      {
        name: '取消数',
        type: 'line',
        stack: 'Total',
        smooth: true,
        data: [10, 7, 6, 6, 5, 10, 10, 7, 6, 9, 10, 15]
      }
    ]
  }
  
  bookingTrendChartInstance.setOption(option)
}

/**
 * 初始化房间使用率图
 */
const initRoomUsageChart = () => {
  if (!roomUsageChart.value) return
  
  roomUsageChartInstance = echarts.init(roomUsageChart.value)
  
  const option = {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '房间使用率',
        type: 'pie',
        radius: '50%',
        data: [
          { value: 85, name: 'A101' },
          { value: 78, name: 'A102' },
          { value: 76, name: 'B201' },
          { value: 69, name: 'B202' },
          { value: 65, name: 'C301' },
          { value: 62, name: 'C302' },
          { value: 54, name: 'D401' },
          { value: 49, name: 'D402' }
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }
  
  roomUsageChartInstance.setOption(option)
}

/**
 * 初始化用户活跃度图
 */
const initUserActivityChart = () => {
  if (!userActivityChart.value) return
  
  userActivityChartInstance = echarts.init(userActivityChart.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '活跃用户数',
        type: 'bar',
        data: [45, 52, 48, 61, 55, 38, 42],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        }
      }
    ]
  }
  
  userActivityChartInstance.setOption(option)
}

/**
 * 初始化热门时段图
 */
const initPopularTimeChart = () => {
  if (!popularTimeChart.value) return
  
  popularTimeChartInstance = echarts.init(popularTimeChart.value)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['8:00', '9:00', '10:00', '11:00', '12:00', '13:00', '14:00', '15:00', '16:00', '17:00', '18:00', '19:00', '20:00', '21:00']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '预约数量',
        type: 'bar',
        data: [12, 25, 35, 42, 28, 15, 38, 45, 52, 48, 35, 28, 22, 18],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#ffecd2' },
            { offset: 0.5, color: '#fcb69f' },
            { offset: 1, color: '#fcb69f' }
          ])
        }
      }
    ]
  }
  
  popularTimeChartInstance.setOption(option)
}

/**
 * 更新所有图表
 */
const updateCharts = () => {
  nextTick(() => {
    if (bookingTrendChartInstance) {
      bookingTrendChartInstance.resize()
    }
    if (roomUsageChartInstance) {
      roomUsageChartInstance.resize()
    }
    if (userActivityChartInstance) {
      userActivityChartInstance.resize()
    }
    if (popularTimeChartInstance) {
      popularTimeChartInstance.resize()
    }
  })
}

/**
 * 启动实时数据更新
 */
const startRealtimeUpdate = () => {
  realtimeTimer = setInterval(() => {
    // 模拟实时数据变化
    realtimeData.onlineUsers = Math.floor(Math.random() * 20) + 35
    realtimeData.occupiedRooms = Math.floor(Math.random() * 8) + 8
    realtimeData.todayNewBookings = Math.floor(Math.random() * 10) + 20
    realtimeData.systemLoad = Math.floor(Math.random() * 30) + 50
  }, 5000) // 每5秒更新一次
}

/**
 * 停止实时数据更新
 */
const stopRealtimeUpdate = () => {
  if (realtimeTimer) {
    clearInterval(realtimeTimer)
    realtimeTimer = null
  }
}

/**
 * 组件挂载时初始化
 */
onMounted(() => {
  nextTick(() => {
    initBookingTrendChart()
    initRoomUsageChart()
    initUserActivityChart()
    initPopularTimeChart()
    
    // 监听窗口大小变化
    window.addEventListener('resize', updateCharts)
    
    // 启动实时数据更新
    startRealtimeUpdate()
  })
})

/**
 * 组件卸载时清理
 */
onUnmounted(() => {
  // 销毁图表实例
  if (bookingTrendChartInstance) {
    bookingTrendChartInstance.dispose()
  }
  if (roomUsageChartInstance) {
    roomUsageChartInstance.dispose()
  }
  if (userActivityChartInstance) {
    userActivityChartInstance.dispose()
  }
  if (popularTimeChartInstance) {
    popularTimeChartInstance.dispose()
  }
  
  // 移除事件监听
  window.removeEventListener('resize', updateCharts)
  
  // 停止实时数据更新
  stopRealtimeUpdate()
})
</script>

<style scoped>
.statistics-container {
  max-width: 1400px;
  margin: 0 auto;
}

/* 页面标题 */
.page-header {
  margin-bottom: 20px;
  text-align: center;
}

.page-header h2 {
  margin: 0 0 8px 0;
  color: #303133;
  font-size: 28px;
  font-weight: 600;
}

.page-header p {
  margin: 0;
  color: #909399;
  font-size: 16px;
}

/* 筛选卡片 */
.filter-card {
  margin-bottom: 20px;
}

/* 指标卡片 */
.metrics-section {
  margin-bottom: 20px;
}

.metric-card {
  cursor: pointer;
  transition: all 0.3s;
}

.metric-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.metric-content {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.metric-icon {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 20px;
  color: white;
}

.metric-card.total-bookings .metric-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.metric-card.active-users .metric-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.metric-card.room-utilization .metric-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.metric-card.revenue .metric-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.metric-info {
  flex: 1;
}

.metric-number {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  line-height: 1;
  margin-bottom: 4px;
}

.metric-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 4px;
}

.metric-change {
  font-size: 12px;
  color: #f56c6c;
  display: flex;
  align-items: center;
  gap: 2px;
}

.metric-change.positive {
  color: #67c23a;
}

/* 图表区域 */
.charts-section {
  margin-bottom: 20px;
}

.chart-card {
  margin-bottom: 20px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  height: 300px;
  width: 100%;
}

/* 表格区域 */
.tables-section {
  margin-bottom: 20px;
}

.table-card {
  margin-bottom: 20px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.rate-text {
  margin-left: 8px;
  font-size: 12px;
  color: #909399;
}

/* 实时数据 */
.realtime-card {
  margin-bottom: 20px;
}

.realtime-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.realtime-item {
  text-align: center;
  padding: 16px 0;
}

.realtime-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.realtime-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-header h2 {
    font-size: 24px;
  }
  
  .metrics-section .el-col {
    margin-bottom: 12px;
  }
  
  .charts-section .el-col {
    margin-bottom: 20px;
  }
  
  .tables-section .el-col {
    margin-bottom: 20px;
  }
  
  .chart-container {
    height: 250px;
  }
  
  .metric-content {
    flex-direction: column;
    text-align: center;
  }
  
  .metric-icon {
    margin-right: 0;
    margin-bottom: 12px;
  }
}

@media (max-width: 480px) {
  .statistics-container {
    padding: 0 10px;
  }
  
  .chart-container {
    height: 200px;
  }
  
  .realtime-item {
    padding: 12px 0;
  }
  
  .realtime-value {
    font-size: 20px;
  }
}
</style>