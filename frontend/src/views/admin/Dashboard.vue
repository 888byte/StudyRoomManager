<template>
  <div class="dashboard">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>仪表盘</h2>
      <div class="header-actions">
        <el-button @click="refreshData">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
        <el-button type="primary" @click="exportReport">
          <el-icon><Download /></el-icon>
          导出报告
        </el-button>
      </div>
    </div>

    <!-- 核心指标卡片 -->
    <div class="metrics-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="metric-card">
            <div class="metric-content">
              <div class="metric-info">
                <div class="metric-number">{{ metrics.totalBookings }}</div>
                <div class="metric-label">总预约数</div>
                <div class="metric-change positive">
                  <el-icon><ArrowUp /></el-icon>
                  +12.5%
                </div>
              </div>
              <el-icon class="metric-icon booking"><Calendar /></el-icon>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="metric-card">
            <div class="metric-content">
              <div class="metric-info">
                <div class="metric-number">{{ metrics.activeUsers }}</div>
                <div class="metric-label">活跃用户</div>
                <div class="metric-change positive">
                  <el-icon><ArrowUp /></el-icon>
                  +8.3%
                </div>
              </div>
              <el-icon class="metric-icon user"><User /></el-icon>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="metric-card">
            <div class="metric-content">
              <div class="metric-info">
                <div class="metric-number">{{ metrics.roomUtilization }}%</div>
                <div class="metric-label">房间利用率</div>
                <div class="metric-change negative">
                  <el-icon><ArrowDown /></el-icon>
                  -2.1%
                </div>
              </div>
              <el-icon class="metric-icon room"><House /></el-icon>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="metric-card">
            <div class="metric-content">
              <div class="metric-info">
                <div class="metric-number">{{ metrics.todayRevenue }}</div>
                <div class="metric-label">今日收入</div>
                <div class="metric-change positive">
                  <el-icon><ArrowUp /></el-icon>
                  +15.7%
                </div>
              </div>
              <el-icon class="metric-icon revenue"><Money /></el-icon>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-row :gutter="20">
      <!-- 预约趋势图表 -->
      <el-col :span="16">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>预约趋势</span>
              <el-select v-model="trendPeriod" @change="updateTrendChart">
                <el-option label="最近7天" value="7d" />
                <el-option label="最近30天" value="30d" />
                <el-option label="最近3个月" value="3m" />
              </el-select>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <!-- 房间状态分布 -->
      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <span>房间状态分布</span>
          </template>
          <div ref="roomStatusChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <!-- 今日预约列表 -->
      <el-col :span="12">
        <el-card class="list-card">
          <template #header>
            <div class="card-header">
              <span>今日预约</span>
              <el-button type="text" @click="$router.push('/admin/bookings')">
                查看全部
              </el-button>
            </div>
          </template>
          <div class="booking-list">
            <div
              v-for="booking in todayBookings"
              :key="booking.id"
              class="booking-item"
            >
              <div class="booking-info">
                <div class="booking-room">{{ booking.roomName }}</div>
                <div class="booking-user">{{ booking.username }}</div>
                <div class="booking-time">
                  {{ booking.startTime }} - {{ booking.endTime }}
                </div>
              </div>
              <el-tag :type="getBookingStatusType(booking.status)">
                {{ getBookingStatusText(booking.status) }}
              </el-tag>
            </div>
            <div v-if="todayBookings.length === 0" class="empty-state">
              <el-empty description="今日暂无预约" />
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 系统通知 -->
      <el-col :span="12">
        <el-card class="list-card">
          <template #header>
            <div class="card-header">
              <span>系统通知</span>
              <el-button type="text" @click="markAllRead">
                全部已读
              </el-button>
            </div>
          </template>
          <div class="notification-list">
            <div
              v-for="notification in notifications"
              :key="notification.id"
              class="notification-item"
              :class="{ unread: !notification.read }"
            >
              <div class="notification-icon">
                <el-icon :color="getNotificationColor(notification.type)">
                  <component :is="getNotificationIcon(notification.type)" />
                </el-icon>
              </div>
              <div class="notification-content">
                <div class="notification-title">{{ notification.title }}</div>
                <div class="notification-desc">{{ notification.description }}</div>
                <div class="notification-time">{{ notification.time }}</div>
              </div>
            </div>
            <div v-if="notifications.length === 0" class="empty-state">
              <el-empty description="暂无通知" />
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快速操作 -->
    <el-card class="quick-actions-card">
      <template #header>
        <span>快速操作</span>
      </template>
      <div class="quick-actions">
        <div class="action-item" @click="$router.push('/admin/rooms')">
          <el-icon><House /></el-icon>
          <span>房间管理</span>
        </div>
        <div class="action-item" @click="$router.push('/admin/bookings')">
          <el-icon><Calendar /></el-icon>
          <span>预约管理</span>
        </div>
        <div class="action-item" @click="$router.push('/admin/users')">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </div>
        <div class="action-item" @click="$router.push('/admin/statistics')">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据统计</span>
        </div>
        <div class="action-item" @click="$router.push('/admin/logs')">
          <el-icon><Document /></el-icon>
          <span>操作日志</span>
        </div>
        <div class="action-item" @click="showSystemSettings">
          <el-icon><Setting /></el-icon>
          <span>系统设置</span>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import {
  Refresh,
  Download,
  ArrowUp,
  ArrowDown,
  Calendar,
  User,
  House,
  Money,
  DataAnalysis,
  Document,
  Setting,
  Warning,
  Bell,
  InfoFilled
} from '@element-plus/icons-vue'

// 响应式数据
const trendPeriod = ref('7d')
const trendChartRef = ref()
const roomStatusChartRef = ref()
let trendChart = null
let roomStatusChart = null

// 核心指标
const metrics = reactive({
  totalBookings: 1256,
  activeUsers: 89,
  roomUtilization: 78,
  todayRevenue: '¥2,580'
})

// 今日预约
const todayBookings = ref([
  {
    id: 1,
    roomName: 'A101',
    username: '张三',
    startTime: '09:00',
    endTime: '12:00',
    status: 'ACTIVE'
  },
  {
    id: 2,
    roomName: 'B202',
    username: '李四',
    startTime: '14:00',
    endTime: '17:00',
    status: 'ACTIVE'
  },
  {
    id: 3,
    roomName: 'C303',
    username: '王五',
    startTime: '19:00',
    endTime: '22:00',
    status: 'PENDING'
  }
])

// 系统通知
const notifications = ref([
  {
    id: 1,
    type: 'warning',
    title: '房间维护提醒',
    description: '房间B202需要进行定期维护',
    time: '2024-01-15 14:30',
    read: false
  },
  {
    id: 2,
    type: 'info',
    title: '系统更新',
    description: '系统将于今晚23:00进行更新维护',
    time: '2024-01-15 10:00',
    read: false
  },
  {
    id: 3,
    type: 'success',
    title: '数据备份完成',
    description: '今日数据备份已成功完成',
    time: '2024-01-15 02:00',
    read: true
  }
])

// 方法
const refreshData = async () => {
  try {
    ElMessage.success('数据刷新成功')
    // 这里可以重新加载所有数据
  } catch (error) {
    ElMessage.error('数据刷新失败')
  }
}

const exportReport = () => {
  ElMessage.info('报告导出功能开发中...')
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  
  trendChart = echarts.init(trendChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['预约数', '取消数']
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
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '预约数',
        type: 'line',
        stack: 'Total',
        data: [120, 132, 101, 134, 90, 230, 210],
        smooth: true,
        itemStyle: {
          color: '#409eff'
        }
      },
      {
        name: '取消数',
        type: 'line',
        stack: 'Total',
        data: [20, 18, 15, 23, 12, 35, 28],
        smooth: true,
        itemStyle: {
          color: '#f56c6c'
        }
      }
    ]
  }
  
  trendChart.setOption(option)
}

const initRoomStatusChart = () => {
  if (!roomStatusChartRef.value) return
  
  roomStatusChart = echarts.init(roomStatusChartRef.value)
  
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
        name: '房间状态',
        type: 'pie',
        radius: '50%',
        data: [
          { value: 35, name: '可用', itemStyle: { color: '#67c23a' } },
          { value: 15, name: '使用中', itemStyle: { color: '#409eff' } },
          { value: 5, name: '维护中', itemStyle: { color: '#e6a23c' } },
          { value: 2, name: '故障', itemStyle: { color: '#f56c6c' } }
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
  
  roomStatusChart.setOption(option)
}

const updateTrendChart = () => {
  // 根据选择的时间段更新图表数据
  ElMessage.info(`切换到${trendPeriod.value}数据`)
}

const getBookingStatusType = (status) => {
  const statusMap = {
    'ACTIVE': 'success',
    'PENDING': 'warning',
    'COMPLETED': 'info',
    'CANCELLED': 'danger'
  }
  return statusMap[status] || 'info'
}

const getBookingStatusText = (status) => {
  const statusMap = {
    'ACTIVE': '进行中',
    'PENDING': '待开始',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

const getNotificationIcon = (type) => {
  const iconMap = {
    'warning': Warning,
    'info': InfoFilled,
    'success': Bell,
    'error': Warning
  }
  return iconMap[type] || Bell
}

const getNotificationColor = (type) => {
  const colorMap = {
    'warning': '#e6a23c',
    'info': '#409eff',
    'success': '#67c23a',
    'error': '#f56c6c'
  }
  return colorMap[type] || '#909399'
}

const markAllRead = () => {
  notifications.value.forEach(notification => {
    notification.read = true
  })
  ElMessage.success('所有通知已标记为已读')
}

const showSystemSettings = () => {
  ElMessage.info('系统设置功能开发中...')
}

// 生命周期
onMounted(() => {
  nextTick(() => {
    initTrendChart()
    initRoomStatusChart()
    
    // 监听窗口大小变化
    window.addEventListener('resize', () => {
      trendChart?.resize()
      roomStatusChart?.resize()
    })
  })
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.metrics-cards {
  margin-bottom: 20px;
}

.metric-card {
  height: 120px;
}

.metric-card :deep(.el-card__body) {
  padding: 20px;
  height: 100%;
}

.metric-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.metric-info {
  flex: 1;
}

.metric-number {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.metric-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.metric-change {
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 2px;
}

.metric-change.positive {
  color: #67c23a;
}

.metric-change.negative {
  color: #f56c6c;
}

.metric-icon {
  font-size: 48px;
  opacity: 0.8;
}

.metric-icon.booking {
  color: #409eff;
}

.metric-icon.user {
  color: #67c23a;
}

.metric-icon.room {
  color: #e6a23c;
}

.metric-icon.revenue {
  color: #f56c6c;
}

.chart-card {
  margin-bottom: 20px;
}

.chart-container {
  height: 300px;
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.list-card {
  margin-bottom: 20px;
}

.booking-list,
.notification-list {
  max-height: 400px;
  overflow-y: auto;
}

.booking-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.booking-item:last-child {
  border-bottom: none;
}

.booking-info {
  flex: 1;
}

.booking-room {
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.booking-user {
  color: #606266;
  font-size: 14px;
  margin-bottom: 3px;
}

.booking-time {
  color: #909399;
  font-size: 12px;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
  gap: 12px;
}

.notification-item:last-child {
  border-bottom: none;
}

.notification-item.unread {
  background-color: #f0f9ff;
  margin: 0 -20px;
  padding: 15px 20px;
}

.notification-icon {
  flex-shrink: 0;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.notification-content {
  flex: 1;
}

.notification-title {
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.notification-desc {
  color: #606266;
  font-size: 14px;
  margin-bottom: 5px;
}

.notification-time {
  color: #909399;
  font-size: 12px;
}

.quick-actions-card {
  margin-bottom: 20px;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 20px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.action-item:hover {
  border-color: #409eff;
  background-color: #f0f9ff;
}

.action-item .el-icon {
  font-size: 32px;
  color: #409eff;
  margin-bottom: 10px;
}

.action-item span {
  color: #303133;
  font-size: 14px;
}

.empty-state {
  padding: 20px;
  text-align: center;
}

@media (max-width: 768px) {
  .dashboard {
    padding: 10px;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .header-actions {
    width: 100%;
    justify-content: flex-end;
  }
  
  .metrics-cards :deep(.el-col) {
    margin-bottom: 15px;
  }
  
  .chart-container {
    height: 250px;
  }
  
  .quick-actions {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>