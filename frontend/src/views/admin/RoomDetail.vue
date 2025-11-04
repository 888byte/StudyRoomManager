<template>
  <div class="room-detail-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-button @click="goBack" :icon="ArrowLeft">返回</el-button>
        <div class="header-title">
          <h2>{{ room.name }} - 房间详情</h2>
          <el-tag :type="getStatusType(room.status)" size="large">
            {{ getStatusText(room.status) }}
          </el-tag>
        </div>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="editRoom" :icon="Edit">编辑房间</el-button>
        <el-button 
          :type="room.status === 'AVAILABLE' ? 'warning' : 'success'"
          @click="toggleRoomStatus"
        >
          {{ room.status === 'AVAILABLE' ? '设为维护' : '设为可用' }}
        </el-button>
      </div>
    </div>

    <el-row :gutter="24">
      <!-- 左侧：房间信息 -->
      <el-col :span="16">
        <el-card class="room-info-card">
          <template #header>
            <div class="card-header">
              <span>房间信息</span>
            </div>
          </template>
          
          <div class="room-image">
            <img :src="room.image || getDefaultImage(room.name)" :alt="room.name" />
          </div>
          
          <el-descriptions :column="2" border>
            <el-descriptions-item label="房间名称">{{ room.name }}</el-descriptions-item>
            <el-descriptions-item label="座位容量">{{ room.capacity }}人</el-descriptions-item>
            <el-descriptions-item label="位置">{{ room.location }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusType(room.status)">
                {{ getStatusText(room.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="使用率">{{ room.usageRate }}%</el-descriptions-item>
            <el-descriptions-item label="今日预约">{{ room.todayBookings }}次</el-descriptions-item>
            <el-descriptions-item label="创建时间" :span="2">{{ formatDate(room.createTime) }}</el-descriptions-item>
          </el-descriptions>

          <div class="facilities-section">
            <h4>房间设施</h4>
            <div class="facilities-list">
              <el-tag 
                v-for="facility in room.facilities" 
                :key="facility" 
                class="facility-tag"
              >
                {{ facility }}
              </el-tag>
            </div>
          </div>
        </el-card>

        <!-- 预约记录 -->
        <el-card class="booking-history-card">
          <template #header>
            <div class="card-header">
              <span>预约记录</span>
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                size="small"
                @change="loadBookingHistory"
              />
            </div>
          </template>
          
          <el-table :data="bookingHistory" v-loading="historyLoading">
            <el-table-column prop="id" label="预约ID" width="80" />
            <el-table-column prop="username" label="用户" width="120" />
            <el-table-column label="预约时间" width="300">
              <template #default="{ row }">
                {{ formatDateTime(row.startTime) }} - {{ formatDateTime(row.endTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="duration" label="时长" width="80">
              <template #default="{ row }">
                {{ row.duration }}小时
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getBookingStatusType(row.status)">
                  {{ getBookingStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button 
                  type="primary" 
                  size="small" 
                  @click="viewBookingDetail(row)"
                  link
                >
                  查看详情
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="total"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadBookingHistory"
              @current-change="loadBookingHistory"
            />
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：统计信息 -->
      <el-col :span="8">
        <!-- 使用统计 -->
        <el-card class="stats-card">
          <template #header>
            <span>使用统计</span>
          </template>
          <div class="stats-grid">
            <div class="stat-item">
              <div class="stat-value">{{ room.totalBookings }}</div>
              <div class="stat-label">总预约次数</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ room.activeBookings }}</div>
              <div class="stat-label">进行中预约</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ room.todayBookings }}</div>
              <div class="stat-label">今日预约</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ room.usageRate }}%</div>
              <div class="stat-label">使用率</div>
            </div>
          </div>
        </el-card>

        <!-- 使用趋势图 -->
        <el-card class="chart-card">
          <template #header>
            <span>7天使用趋势</span>
          </template>
          <div ref="chartContainer" class="chart-container"></div>
        </el-card>

        <!-- 热门时段 -->
        <el-card class="popular-times-card">
          <template #header>
            <span>热门时段</span>
          </template>
          <div class="popular-times-list">
            <div 
              v-for="time in popularTimes" 
              :key="time.period"
              class="time-item"
            >
              <div class="time-period">{{ time.period }}</div>
              <div class="time-usage">
                <el-progress 
                  :percentage="time.usage" 
                  :stroke-width="8"
                  :show-text="false"
                />
                <span class="usage-text">{{ time.usage }}%</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 编辑房间对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑房间"
      width="600px"
      :before-close="handleEditClose"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="100px"
      >
        <el-form-item label="房间名称" prop="name">
          <el-input v-model="editForm.name" placeholder="请输入房间名称" />
        </el-form-item>
        <el-form-item label="座位容量" prop="capacity">
          <el-input-number 
            v-model="editForm.capacity" 
            :min="1" 
            :max="100"
            placeholder="请输入座位容量"
          />
        </el-form-item>
        <el-form-item label="位置" prop="location">
          <el-input v-model="editForm.location" placeholder="请输入位置信息" />
        </el-form-item>
        <el-form-item label="房间设施" prop="facilities">
          <el-select
            v-model="editForm.facilities"
            multiple
            placeholder="请选择房间设施"
            style="width: 100%"
          >
            <el-option label="空调" value="空调" />
            <el-option label="投影仪" value="投影仪" />
            <el-option label="白板" value="白板" />
            <el-option label="WiFi" value="WiFi" />
            <el-option label="插座" value="插座" />
            <el-option label="饮水机" value="饮水机" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRoom" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Edit } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const route = useRoute()
const router = useRouter()

// 响应式数据
const room = ref({})
const bookingHistory = ref([])
const historyLoading = ref(false)
const dateRange = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const editDialogVisible = ref(false)
const saving = ref(false)
const chartContainer = ref(null)

// 编辑表单
const editFormRef = ref(null)
const editForm = reactive({
  name: '',
  capacity: 0,
  location: '',
  facilities: []
})

const editRules = {
  name: [
    { required: true, message: '请输入房间名称', trigger: 'blur' }
  ],
  capacity: [
    { required: true, message: '请输入座位容量', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请输入位置信息', trigger: 'blur' }
  ]
}

// 热门时段数据
const popularTimes = ref([
  { period: '08:00-10:00', usage: 85 },
  { period: '10:00-12:00', usage: 92 },
  { period: '14:00-16:00', usage: 78 },
  { period: '16:00-18:00', usage: 88 },
  { period: '19:00-21:00', usage: 95 }
])

// 获取房间详情
const loadRoomDetail = async () => {
  try {
    // 模拟API调用
    const roomId = route.params.id
    
    // 模拟数据
    room.value = {
      id: roomId,
      name: 'A101',
      capacity: 30,
      location: '图书馆1楼',
      status: 'AVAILABLE',
      usageRate: 85,
      todayBookings: 12,
      totalBookings: 156,
      activeBookings: 3,
      facilities: ['空调', '投影仪', '白板', 'WiFi', '插座'],
      createTime: '2024-01-15 10:30:00',
      image: null
    }
    
    // 初始化编辑表单
    Object.assign(editForm, {
      name: room.value.name,
      capacity: room.value.capacity,
      location: room.value.location,
      facilities: [...room.value.facilities]
    })
    
  } catch (error) {
    ElMessage.error('加载房间详情失败')
  }
}

// 加载预约历史
const loadBookingHistory = async () => {
  historyLoading.value = true
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 500))
    
    // 模拟数据
    bookingHistory.value = [
      {
        id: 1,
        username: '张三',
        startTime: '2024-01-20 09:00:00',
        endTime: '2024-01-20 11:00:00',
        duration: 2,
        status: 'COMPLETED',
        createTime: '2024-01-19 15:30:00'
      },
      {
        id: 2,
        username: '李四',
        startTime: '2024-01-20 14:00:00',
        endTime: '2024-01-20 16:00:00',
        duration: 2,
        status: 'ACTIVE',
        createTime: '2024-01-20 08:30:00'
      }
    ]
    
    total.value = 25
  } catch (error) {
    ElMessage.error('加载预约记录失败')
  } finally {
    historyLoading.value = false
  }
}

// 初始化图表
const initChart = () => {
  nextTick(() => {
    if (chartContainer.value) {
      const chart = echarts.init(chartContainer.value)
      
      const option = {
        tooltip: {
          trigger: 'axis'
        },
        xAxis: {
          type: 'category',
          data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
        },
        yAxis: {
          type: 'value',
          name: '预约次数'
        },
        series: [{
          data: [12, 15, 8, 18, 22, 16, 10],
          type: 'line',
          smooth: true,
          itemStyle: {
            color: '#409EFF'
          }
        }]
      }
      
      chart.setOption(option)
      
      // 响应式调整
      window.addEventListener('resize', () => {
        chart.resize()
      })
    }
  })
}

// 返回上一页
const goBack = () => {
  router.go(-1)
}

// 编辑房间
const editRoom = () => {
  editDialogVisible.value = true
}

// 切换房间状态
const toggleRoomStatus = async () => {
  const action = room.value.status === 'AVAILABLE' ? '设为维护中' : '设为可用'
  
  try {
    await ElMessageBox.confirm(
      `确定要${action}吗？`,
      '确认操作',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 模拟API调用
    room.value.status = room.value.status === 'AVAILABLE' ? 'MAINTENANCE' : 'AVAILABLE'
    ElMessage.success(`${action}成功`)
    
  } catch (error) {
    // 用户取消操作
  }
}

// 保存房间
const saveRoom = async () => {
  if (!editFormRef.value) return
  
  try {
    await editFormRef.value.validate()
    saving.value = true
    
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // 更新房间信息
    Object.assign(room.value, editForm)
    
    ElMessage.success('保存成功')
    editDialogVisible.value = false
    
  } catch (error) {
    if (error !== false) {
      ElMessage.error('保存失败')
    }
  } finally {
    saving.value = false
  }
}

// 处理编辑对话框关闭
const handleEditClose = (done) => {
  if (saving.value) {
    ElMessage.warning('正在保存中，请稍候...')
    return
  }
  done()
}

// 查看预约详情
const viewBookingDetail = (booking) => {
  // 这里可以打开预约详情对话框或跳转到详情页
  ElMessage.info('查看预约详情功能待实现')
}

// 工具函数
const getStatusType = (status) => {
  const types = {
    'AVAILABLE': 'success',
    'MAINTENANCE': 'warning',
    'OCCUPIED': 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    'AVAILABLE': '可用',
    'MAINTENANCE': '维护中',
    'OCCUPIED': '使用中'
  }
  return texts[status] || '未知'
}

const getBookingStatusType = (status) => {
  const types = {
    'ACTIVE': 'success',
    'COMPLETED': 'info',
    'CANCELLED': 'danger'
  }
  return types[status] || 'info'
}

const getBookingStatusText = (status) => {
  const texts = {
    'ACTIVE': '进行中',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return texts[status] || '未知'
}

const formatDate = (dateStr) => {
  return new Date(dateStr).toLocaleDateString()
}

const formatDateTime = (dateStr) => {
  return new Date(dateStr).toLocaleString()
}

const getDefaultImage = (name) => {
  return `https://via.placeholder.com/400x200/409EFF/FFFFFF?text=${encodeURIComponent(name)}`
}

// 生命周期
onMounted(() => {
  loadRoomDetail()
  loadBookingHistory()
  initChart()
})
</script>

<style scoped>
.room-detail-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-title h2 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.room-info-card {
  margin-bottom: 20px;
}

.room-image {
  margin-bottom: 20px;
  text-align: center;
}

.room-image img {
  width: 100%;
  max-width: 400px;
  height: 200px;
  object-fit: cover;
  border-radius: 8px;
}

.facilities-section {
  margin-top: 20px;
}

.facilities-section h4 {
  margin-bottom: 12px;
  color: #303133;
}

.facilities-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.facility-tag {
  margin: 0;
}

.booking-history-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  text-align: center;
}

.stats-card {
  margin-bottom: 20px;
}

.stats-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.stat-item {
  text-align: center;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #606266;
}

.chart-card {
  margin-bottom: 20px;
}

.chart-container {
  height: 200px;
}

.popular-times-card {
  margin-bottom: 20px;
}

.popular-times-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.time-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.time-period {
  font-weight: 500;
  color: #303133;
  min-width: 120px;
}

.time-usage {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.usage-text {
  font-size: 12px;
  color: #606266;
  min-width: 30px;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .header-left {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .header-title {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>