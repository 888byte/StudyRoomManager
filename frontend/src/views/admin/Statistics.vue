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

    <!-- 核心指标卡片（仅保留四个概览） -->
    <el-row :gutter="20" class="metrics-section">
      <el-col :xs="12" :sm="6">
        <el-card class="metric-card total-bookings">
          <div class="metric-content">
            <div class="metric-icon">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-number">{{ metrics.currentBookings }}</div>
              <div class="metric-label">当前预约数</div>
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
              <div class="metric-number">{{ metrics.totalUsers }}</div>
              <div class="metric-label">总用户数</div>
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
              <div class="metric-number">{{ metrics.availableRooms }}</div>
              <div class="metric-label">可用房间数</div>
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
              <div class="metric-number">{{ metrics.availableSeats }}</div>
              <div class="metric-label">可用座位数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-section">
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
      
      <!-- 热门时段图（改为整行以避免左右列高度不一致导致的错位） -->
      <el-col :xs="24" :lg="24">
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
            <el-table-column prop="roomName" label="房间" width="100" />
            <el-table-column prop="utilizationRate" label="使用率" width="140">
              <template #default="{ row }">
                <el-progress 
                  :percentage="row.utilizationRate" 
                  :stroke-width="8"
                  :show-text="false"
                />
                <span class="rate-text">{{ row.utilizationRate }}%</span>
              </template>
            </el-table-column>
            <el-table-column prop="reservedMinutes" label="预约分钟数" width="140" />
            <el-table-column prop="totalMinutes" label="统计分钟数" width="140" />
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

    <!-- 已移除实时数据模块 -->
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
  Refresh,
  Download
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getRoomUsageStats } from '@/api/statistics'
import { getBookingList } from '@/api/booking'
import { getUserSimpleList } from '@/api/user'
import { countRoomsByStatus, getRoomList, getRoomsByStatus } from '@/api/room'

/**
 * 管理端统计页面
 * 功能：展示系统各项统计数据和图表
 */

// 响应式数据
const timeRange = ref('month')
const customDateRange = ref([])

// 核心指标
const metrics = reactive({
  // 四个概览对应的真实数据
  currentBookings: 0,   // 当前时间正在进行的预约数
  totalUsers: 0,        // 用户总数
  availableRooms: 0,    // 可用房间数
  availableSeats: 0     // 可用座位总数（sum(room.unused) where status=可用）
})

// 房间统计数据
const roomStats = ref([])

// 用户统计数据（从数据库计算）
const userStats = ref([])

// 已移除实时数据

// 图表引用
const roomUsageChart = ref(null)
const userActivityChart = ref(null)
const popularTimeChart = ref(null)

// 图表实例
let roomUsageChartInstance = null
let userActivityChartInstance = null
let popularTimeChartInstance = null

// 实时数据更新定时器
// 无实时数据定时器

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
const refreshData = async () => {
  await Promise.all([
    loadCoreMetrics(),
    loadRoomUsageFromApi(),
    loadUserStatsAndCharts()
  ])
  ElMessage.success('数据已刷新')
  updateCharts()
}

// 辅助：日期格式化为 YYYY-MM-DD
const formatDate = (d) => {
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

// 根据筛选值计算统计区间
const buildDateRange = () => {
  if (timeRange.value === 'custom' && customDateRange.value?.length === 2) {
    return { start: customDateRange.value[0], end: customDateRange.value[1] }
  }
  const now = new Date()
  let start, end
  switch (timeRange.value) {
    case 'today': {
      const d = formatDate(now)
      start = d; end = d
      break
    }
    case 'week': {
      const day = now.getDay() || 7 // 将周日视为7
      const monday = new Date(now)
      monday.setDate(now.getDate() - day + 1)
      const sunday = new Date(monday)
      sunday.setDate(monday.getDate() + 6)
      start = formatDate(monday); end = formatDate(sunday)
      break
    }
    case 'month': {
      const first = new Date(now.getFullYear(), now.getMonth(), 1)
      const last = new Date(now.getFullYear(), now.getMonth() + 1, 0)
      start = formatDate(first); end = formatDate(last)
      break
    }
    case 'quarter': {
      const q = Math.floor(now.getMonth() / 3) // 0..3
      const firstMonth = q * 3
      const first = new Date(now.getFullYear(), firstMonth, 1)
      const last = new Date(now.getFullYear(), firstMonth + 3, 0)
      start = formatDate(first); end = formatDate(last)
      break
    }
    case 'year': {
      const first = new Date(now.getFullYear(), 0, 1)
      const last = new Date(now.getFullYear(), 11, 31)
      start = formatDate(first); end = formatDate(last)
      break
    }
    default: {
      // 默认最近7天
      const last7 = new Date(now)
      last7.setDate(now.getDate() - 6)
      start = formatDate(last7); end = formatDate(now)
    }
  }
  return { start, end }
}

// 载入房间使用率真实数据
const loadRoomUsageFromApi = async () => {
  try {
    const { start, end } = buildDateRange()
    const res = await getRoomUsageStats({ start, end })
    const list = Array.isArray(res) ? res : []
    roomStats.value = list.map(item => ({
      roomName: item.room_name,
      utilizationRate: Math.round((Number(item.usage_rate) || 0) * 100),
      reservedMinutes: item.reserved_minutes,
      totalMinutes: item.total_minutes
    }))
    // 更新图表数据
    if (roomUsageChartInstance) {
      roomUsageChartInstance.setOption({
        series: [
          {
            name: '房间使用率',
            type: 'pie',
            radius: '50%',
            data: roomStats.value.map(r => ({ value: r.utilizationRate, name: r.roomName }))
          }
        ]
      })
    }
  } catch (e) {
    console.error('加载房间使用率失败', e)
  }
}

// 载入核心指标真实数据（四个概览）
const loadCoreMetrics = async () => {
  try {
    // 总用户数
    const users = await getUserSimpleList()
    metrics.totalUsers = Array.isArray(users) ? users.length : 0

    // 预约列表（用于计算当前进行中的预约数）
    const bookingRes = await getBookingList({ page: 1, size: 2000 })
    const records = Array.isArray(bookingRes) ? bookingRes : (bookingRes?.records ?? [])
    const now = Date.now()
    const getTime = (val) => {
      if (!val) return 0
      // 兼容下划线与驼峰
      const s = typeof val === 'string' ? val.replace(' ', 'T') : val
      return new Date(s).getTime()
    }
    metrics.currentBookings = records.filter(b => {
      const start = getTime(b.start_time ?? b.startTime)
      const end = getTime(b.end_time ?? b.endTime)
      const status = b.status
      return status === '预约中' && start <= now && now <= end
    }).length

    // 可用房间数量（优先专用端点）
    try {
      const available = await countRoomsByStatus('可用')
      const val = Number(available ?? 0)
      metrics.availableRooms = Number.isFinite(val) ? val : 0
    } catch (err) {
      // 回退：分页列表总数
      const listRes = await getRoomList({ page: 1, size: 1 })
      const total = listRes?.total ?? 0
      metrics.availableRooms = Number(total) || 0
    }

    // 可用座位总数：拉取可用房间列表并累加 unused
    try {
      const resp = await getRoomsByStatus('可用')
      const rooms = Array.isArray(resp) ? resp : []
      const sum = rooms.reduce((acc, r) => acc + Number(r.unused ?? 0), 0)
      metrics.availableSeats = sum
    } catch (err) {
      // 回退方案：使用筛选接口取第一页，尽力计算
      const page = await getRoomList({ page: 1, size: 50 })
      const items = page?.records ?? []
      const sum = items.filter(r => r.status === '可用').reduce((acc, r) => acc + Number(r.unused ?? 0), 0)
      metrics.availableSeats = sum
    }
  } catch (e) {
    console.error('加载核心指标失败', e)
  }
}

/**
 * 导出报告
 */
// CSV下载工具（含BOM，兼容Excel中文）
const downloadCSV = (filename, rows) => {
  const bom = '\uFEFF'
  const content = rows.map(r => r.map(v => {
    const s = v == null ? '' : String(v)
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

const exportReport = () => {
  try {
    const rows = []
    rows.push(['统计报告'])
    rows.push(['时间范围', timeRange.value === 'custom' ? `${customDateRange.value?.[0] || ''} 至 ${customDateRange.value?.[1] || ''}` : timeRange.value])
    rows.push([])
    rows.push(['核心指标'])
    rows.push(['指标', '数值'])
    rows.push(['当前预约数', metrics.currentBookings])
    rows.push(['总用户数', metrics.totalUsers])
    rows.push(['可用房间数', metrics.availableRooms])
    rows.push(['可用座位数', metrics.availableSeats])
    rows.push([])
    rows.push(['房间统计'])
    rows.push(['房间', '使用率(%)', '预约分钟数', '统计分钟数'])
    (roomStats.value || []).forEach(r => {
      rows.push([r.roomName, r.utilizationRate, r.reservedMinutes, r.totalMinutes])
    })
    rows.push([])
    rows.push(['用户统计'])
    rows.push(['用户', '预约次数', '总时长(h)', '取消率(%)'])
    (userStats.value || []).forEach(u => {
      rows.push([u.username, u.bookingCount, u.totalHours, u.cancelRate])
    })
    downloadCSV('statistics_report.csv', rows)
    ElMessage.success('统计报告已导出')
  } catch (e) {
    console.error('导出失败', e)
    ElMessage.error('导出失败')
  }
}

/**
 * 导出房间统计
 */
const exportRoomStats = () => {
  try {
    const rows = []
    rows.push(['房间统计'])
    rows.push(['房间', '使用率(%)', '预约分钟数', '统计分钟数'])
    (roomStats.value || []).forEach(r => {
      rows.push([r.roomName, r.utilizationRate, r.reservedMinutes, r.totalMinutes])
    })
    downloadCSV('room_stats.csv', rows)
    ElMessage.success('房间统计已导出')
  } catch (e) {
    console.error('导出失败', e)
    ElMessage.error('导出失败')
  }
}

/**
 * 导出用户统计
 */
const exportUserStats = () => {
  try {
    const rows = []
    rows.push(['用户统计'])
    rows.push(['用户', '预约次数', '总时长(h)', '取消率(%)'])
    (userStats.value || []).forEach(u => {
      rows.push([u.username, u.bookingCount, u.totalHours, u.cancelRate])
    })
    downloadCSV('user_stats.csv', rows)
    ElMessage.success('用户统计已导出')
  } catch (e) {
    console.error('导出失败', e)
    ElMessage.error('导出失败')
  }
}

// 已移除预约趋势图相关逻辑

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
        data: [],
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
        data: [0, 0, 0, 0, 0, 0, 0], // 初始化，后续用真实数据覆盖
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
        data: [], // 初始化，后续用真实数据覆盖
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
// 无实时数据更新

/**
 * 停止实时数据更新
 */
// 无实时数据更新

// 从预约记录与用户表构建用户统计与图表数据
const loadUserStatsAndCharts = async () => {
  try {
    const { start, end } = buildDateRange()
    // 获取用户映射
    const users = await getUserSimpleList()
    const userMap = new Map((users || []).map(u => [u.id, u.username]))
    // 获取预约记录（按时间范围）
    const bookingRes = await getBookingList({ page: 1, size: 5000, startDate: start, endDate: end })
    const bookings = Array.isArray(bookingRes) ? bookingRes : (bookingRes?.records ?? [])

    // 用户统计：按用户聚合
    const agg = new Map()
    const toTime = (v) => new Date((v || '').replace(' ', 'T')).getTime()
    bookings.forEach(b => {
      const uid = b.user_id ?? b.userId
      const startT = toTime(b.start_time ?? b.startTime)
      const endT = toTime(b.end_time ?? b.endTime)
      const status = b.status
      const durationHours = Math.max(0, (endT - startT) / (1000 * 60 * 60))
      const rec = agg.get(uid) || { booking: 0, cancel: 0, hours: 0 }
      rec.booking += 1
      if (status === '已取消') rec.cancel += 1
      rec.hours += durationHours
      agg.set(uid, rec)
    })
    userStats.value = Array.from(agg.entries()).map(([uid, v]) => ({
      username: userMap.get(uid) || `用户${uid}`,
      bookingCount: v.booking,
      totalHours: Math.round(v.hours),
      cancelRate: v.booking ? Math.round((v.cancel / v.booking) * 100) : 0
    })).sort((a, b) => b.bookingCount - a.bookingCount).slice(0, 50)

    // 用户活跃度：统计每周七天的去重活跃用户数
    const dayUsers = Array(7).fill(0).map(() => new Set())
    bookings.forEach(b => {
      const startT = toTime(b.start_time ?? b.startTime)
      const dayIdx = new Date(startT).getDay() // 0..6, 周日=0
      const idx = dayIdx === 0 ? 6 : dayIdx - 1
      dayUsers[idx].add(b.user_id ?? b.userId)
    })
    const activityData = dayUsers.map(set => set.size)
    if (userActivityChartInstance) {
      userActivityChartInstance.setOption({ series: [{ data: activityData }] })
    }

    // 热门时段：统计 08:00-21:00 每小时的预约数量
    const hours = []
    for (let h = 8; h <= 21; h++) hours.push(`${String(h).padStart(2, '0')}:00`)
    const hourCounts = Array(hours.length).fill(0)
    bookings.forEach(b => {
      const start = new Date((b.start_time ?? b.startTime).replace(' ', 'T'))
      const h = start.getHours()
      if (h >= 8 && h <= 21) hourCounts[h - 8] += 1
    })
    if (popularTimeChartInstance) {
      popularTimeChartInstance.setOption({
        xAxis: { data: hours },
        series: [{ data: hourCounts }]
      })
    }
  } catch (e) {
    console.error('加载用户统计与图表失败', e)
  }
}

/**
 * 组件挂载时初始化
 */
onMounted(() => {
  nextTick(() => {
    initRoomUsageChart()
    initUserActivityChart()
    initPopularTimeChart()
    
    // 监听窗口大小变化
    window.addEventListener('resize', updateCharts)
    
    // 加载真实数据
    loadCoreMetrics()
    loadRoomUsageFromApi()
    loadUserStatsAndCharts()
  })
})

/**
 * 组件卸载时清理
 */
onUnmounted(() => {
  // 销毁图表实例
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
  // 无实时数据更新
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
