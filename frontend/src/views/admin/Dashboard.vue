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
                <div class="metric-number">{{ metrics.totalUsers }}</div>
                <div class="metric-label">总用户数</div>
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
                <div class="metric-number">{{ metrics.availableRooms }}</div>
                <div class="metric-label">可用房间</div>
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
                <div class="metric-number">{{ metrics.currentBookings }}</div>
                <div class="metric-label">进行中预约</div>
                <div class="metric-change positive">
                  <el-icon><ArrowUp /></el-icon>
                  +15.7%
                </div>
              </div>
              <el-icon class="metric-icon revenue"><Timer /></el-icon>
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
  Timer,
  DataAnalysis,
  Document,
  Setting,
  Warning,
  Bell,
  InfoFilled
} from '@element-plus/icons-vue'

// 引入后端 API 封装
import { getBookingList } from '@/api/booking'
import { countRoomsByStatus, getRoomsByStatus, getRoomList } from '@/api/room'
import { getUserSimpleList } from '@/api/user'
import { getRoomUsageStats } from '@/api/statistics'
import operationLogApi from '@/api/operationLog'

// 响应式数据
const trendPeriod = ref('7d')
const trendChartRef = ref()
const roomStatusChartRef = ref()
let trendChart = null
let roomStatusChart = null
// 房间状态分布计数（用于导出）
const roomStatusCounts = reactive({ available: 0, used: 0, maintaining: 0 })

// 核心指标（真实数据）
const metrics = reactive({
  totalBookings: 0,           // 总预约数
  totalUsers: 0,              // 总用户数
  availableRooms: 0,          // 可用房间数
  currentBookings: 0          // 进行中预约数
})

// 今日预约（真实数据）
const todayBookings = ref([])

// 用户与房间映射，用于显示用户名/房间名
const userMap = ref({})
const roomMap = ref({})

// 系统通知（来源于操作日志）
const notifications = ref([])

// 方法
const refreshData = async () => {
  try {
    await Promise.all([
      loadCoreMetrics(),
      loadTrendData(),
      loadRoomStatusDistribution(),
      loadTodayBookings(),
      loadNotifications()
    ])
    ElMessage.success('数据刷新成功')
  } catch (error) {
    ElMessage.error('数据刷新失败')
  }
}

// 简单CSV下载工具（含BOM，兼容Excel中文）
const downloadCSV = (filename, rows) => {
  const bom = '\uFEFF'
  const content = rows.map(r => r.map(v => {
    const s = v == null ? '' : String(v)
    // 若包含逗号或换行，用双引号包裹并转义
    if (/[",\n]/.test(s)) return '"' + s.replace(/"/g, '""') + '"'
    return s
  }).join(',')).join('\n')
  const blob = new Blob([bom + content], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)
}

// 导出仪表盘报告
const exportReport = () => {
  try {
    const rows = []
    rows.push(['仪表盘报告'])
    rows.push([])
    rows.push(['指标', '数值'])
    rows.push(['总预约数', metrics.totalBookings])
    rows.push(['总用户数', metrics.totalUsers])
    rows.push(['可用房间', metrics.availableRooms])
    rows.push(['进行中预约', metrics.currentBookings])
    rows.push([])
    rows.push(['房间状态分布'])
    rows.push(['状态', '数量'])
    rows.push(['可用', roomStatusCounts.available])
    rows.push(['已使用', roomStatusCounts.used])
    rows.push(['维护中', roomStatusCounts.maintaining])
    rows.push([])
    rows.push(['今日预约'])
    rows.push(['房间', '用户', '开始时间', '结束时间', '状态'])
    todayBookings.value.forEach(b => {
      rows.push([b.roomName, b.username, b.startTime, b.endTime, b.status])
    })
    downloadCSV('dashboard_report.csv', rows)
    ElMessage.success('仪表盘报告已导出')
  } catch (e) {
    console.error('导出失败', e)
    ElMessage.error('导出失败')
  }
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)
}

// 载入预约趋势（按 create_time 聚合，严格使用表字段）
const loadTrendData = async () => {
  try {
    const list = await getBookingList({ page: 1, size: 2000 })
    const bookings = Array.isArray(list) ? list : (list?.records ?? [])
    // 生成时间轴
    const now = new Date()
    const period = trendPeriod.value === '30d' ? 30 : (trendPeriod.value === '3m' ? 90 : 7)
    const days = []
    for (let i = period - 1; i >= 0; i--) {
      const d = new Date(now)
      d.setDate(now.getDate() - i)
      days.push(`${d.getMonth() + 1}-${String(d.getDate()).padStart(2, '0')}`)
    }
    // 聚合：以 create_time 的日期为维度
    const toDateStr = (t) => {
      if (!t) return ''
      const s = typeof t === 'string' ? t.replace(' ', 'T') : t
      const d = new Date(s)
      return `${d.getMonth() + 1}-${String(d.getDate()).padStart(2, '0')}`
    }
    const createdCount = Object.fromEntries(days.map(d => [d, 0]))
    const cancelledCount = Object.fromEntries(days.map(d => [d, 0]))
    bookings.forEach(b => {
      const d = toDateStr(b.create_time ?? b.createTime)
      if (d && d in createdCount) {
        createdCount[d] += 1
        if (b.status === '已取消') cancelledCount[d] += 1
      }
    })
    const option = {
      tooltip: { trigger: 'axis' },
      legend: { data: ['预约数', '取消数'] },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', boundaryGap: false, data: days },
      yAxis: { type: 'value' },
      series: [
        { name: '预约数', type: 'line', smooth: true, itemStyle: { color: '#409eff' }, data: days.map(d => createdCount[d]) },
        { name: '取消数', type: 'line', smooth: true, itemStyle: { color: '#f56c6c' }, data: days.map(d => cancelledCount[d]) }
      ]
    }
    trendChart?.setOption(option)
  } catch (e) {
    console.error('加载预约趋势失败', e)
  }
}

const initRoomStatusChart = () => {
  if (!roomStatusChartRef.value) return
  roomStatusChart = echarts.init(roomStatusChartRef.value)
}

// 加载房间状态分布（调用后端统计）
const loadRoomStatusDistribution = async () => {
  try {
    const available = Number(await countRoomsByStatus('可用') ?? 0)
    const used = Number(await countRoomsByStatus('已使用') ?? 0)
    const maintaining = Number(await countRoomsByStatus('维护中') ?? 0)
    roomStatusCounts.available = Number.isFinite(available) ? available : 0
    roomStatusCounts.used = Number.isFinite(used) ? used : 0
    roomStatusCounts.maintaining = Number.isFinite(maintaining) ? maintaining : 0
    const option = {
      tooltip: { trigger: 'item' },
      legend: { orient: 'vertical', left: 'left' },
      series: [
        {
          name: '房间状态',
          type: 'pie',
          radius: '50%',
          data: [
            { value: available, name: '可用', itemStyle: { color: '#67c23a' } },
            { value: used, name: '已使用', itemStyle: { color: '#409eff' } },
            { value: maintaining, name: '维护中', itemStyle: { color: '#e6a23c' } }
          ],
          emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.5)' } }
        }
      ]
    }
    roomStatusChart?.setOption(option)
  } catch (e) {
    console.error('加载房间状态分布失败', e)
  }
}

const updateTrendChart = async () => {
  await loadTrendData()
}

const getBookingStatusType = (status) => {
  const statusMap = {
    '预约中': 'success',
    '已取消': 'danger',
    '已结束': 'info'
  }
  return statusMap[status] || 'info'
}

const getBookingStatusText = (status) => {
  const statusMap = {
    '预约中': '进行中',
    '已取消': '已取消',
    '已结束': '已结束'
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
  notifications.value.forEach(notification => { notification.read = true })
  ElMessage.success('所有通知已标记为已读')
}

const showSystemSettings = () => {
  ElMessage.info('系统设置功能开发中...')
}

// 加载核心指标（总预约/总用户/可用房间/进行中预约）
const loadCoreMetrics = async () => {
  try {
    // 总预约数
    const bookingRes = await getBookingList({ page: 1, size: 2000 })
    const records = Array.isArray(bookingRes) ? bookingRes : (bookingRes?.records ?? [])
    metrics.totalBookings = records.length

    // 总用户数
    const users = await getUserSimpleList()
    metrics.totalUsers = Array.isArray(users) ? users.length : 0

    // 可用房间数量
    try {
      const available = await countRoomsByStatus('可用')
      const val = Number(available ?? 0)
      metrics.availableRooms = Number.isFinite(val) ? val : 0
    } catch (err) {
      const listRes = await getRoomList({ page: 1, size: 1 })
      const total = listRes?.total ?? 0
      metrics.availableRooms = Number(total) || 0
    }

    // 进行中预约：过滤状态与当前时间区间
    const now = Date.now()
    const toTime = (val) => {
      if (!val) return 0
      const s = typeof val === 'string' ? val.replace(' ', 'T') : val
      return new Date(s).getTime()
    }
    metrics.currentBookings = records.filter(b => {
      const start = toTime(b.start_time ?? b.startTime)
      const end = toTime(b.end_time ?? b.endTime)
      return b.status === '预约中' && start <= now && now <= end
    }).length
  } catch (e) {
    console.error('加载核心指标失败', e)
  }
}

// 加载映射（用户名与房间名）
const loadMaps = async () => {
  try {
    const users = await getUserSimpleList()
    const um = {}
    ;(users || []).forEach(u => { um[u.id] = u.username })
    userMap.value = um
  } catch (e) { console.warn('加载用户映射失败', e) }
  try {
    const page = await getRoomList({ page: 1, size: 1000 })
    const rooms = page?.records ?? []
    const rm = {}
    rooms.forEach(r => { rm[r.id] = r.name })
    roomMap.value = rm
  } catch (e) { console.warn('加载房间映射失败', e) }
}

// 加载今日预约列表（按时间区间与状态）
const loadTodayBookings = async () => {
  try {
    const bookingRes = await getBookingList({ page: 1, size: 2000 })
    const records = Array.isArray(bookingRes) ? bookingRes : (bookingRes?.records ?? [])
    const startOfDay = new Date()
    startOfDay.setHours(0,0,0,0)
    const endOfDay = new Date()
    endOfDay.setHours(23,59,59,999)
    const toTime = (val) => {
      if (!val) return 0
      const s = typeof val === 'string' ? val.replace(' ', 'T') : val
      return new Date(s).getTime()
    }
    const list = records.filter(b => {
      const st = toTime(b.start_time ?? b.startTime)
      const et = toTime(b.end_time ?? b.endTime)
      // 与当日区间有交集
      return et >= startOfDay.getTime() && st <= endOfDay.getTime()
    }).map(b => ({
      id: b.id,
      roomName: roomMap.value[b.room_id ?? b.roomId] || (b.room_id ?? b.roomId),
      username: userMap.value[b.user_id ?? b.userId] || (b.user_id ?? b.userId),
      startTime: new Date(b.start_time ?? b.startTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
      endTime: new Date(b.end_time ?? b.endTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
      status: b.status
    }))
    todayBookings.value = list
  } catch (e) {
    console.error('加载今日预约失败', e)
    todayBookings.value = []
  }
}

// 加载系统通知（映射操作日志）
const loadNotifications = async () => {
  try {
    const logs = await operationLogApi.listLogs()
    const list = (logs || []).map(l => {
      const type = /维护|故障|失败/i.test(l.action || '') ? 'warning' : 'info'
      return {
        id: l.id,
        type,
        title: String(l.action || '系统通知'),
        description: String(l.detail || ''),
        time: l.time,
        read: false
      }
    })
    notifications.value = list
  } catch (e) {
    console.error('加载系统通知失败', e)
    notifications.value = []
  }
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
  // 加载数据
  ;(async () => {
    await loadMaps()
    await Promise.all([
      loadCoreMetrics(),
      loadTrendData(),
      loadRoomStatusDistribution(),
      loadTodayBookings(),
      loadNotifications()
    ])
  })()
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
