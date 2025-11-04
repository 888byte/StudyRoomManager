<template>
  <div class="operation-log-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>操作日志管理</span>
          <div class="header-actions">
            <el-button type="primary" @click="refreshLogs">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
            <el-button type="warning" @click="showCleanDialog">
              <el-icon><Delete /></el-icon>
              清理日志
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索筛选区域 -->
      <div class="filter-section">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-select v-model="filters.action" placeholder="选择操作类型" clearable>
              <el-option label="全部" value="" />
              <el-option label="登录" value="LOGIN" />
              <el-option label="登出" value="LOGOUT" />
              <el-option label="预约" value="BOOK" />
              <el-option label="取消预约" value="CANCEL" />
              <el-option label="签到" value="CHECKIN" />
              <el-option label="签退" value="CHECKOUT" />
              <el-option label="创建" value="CREATE" />
              <el-option label="更新" value="UPDATE" />
              <el-option label="删除" value="DELETE" />
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-input v-model="filters.userId" placeholder="用户ID" clearable />
          </el-col>
          <el-col :span="8">
            <el-date-picker
              v-model="filters.timeRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              format="YYYY-MM-DD HH:mm:ss"
              value-format="YYYY-MM-DD HH:mm:ss"
            />
          </el-col>
          <el-col :span="4">
            <el-button type="primary" @click="searchLogs">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
          </el-col>
        </el-row>
      </div>

      <!-- 统计信息 -->
      <div class="statistics-section">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-statistic title="今日操作" :value="statistics.todayCount" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="本周操作" :value="statistics.weekCount" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="本月操作" :value="statistics.monthCount" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="总操作数" :value="statistics.totalCount" />
          </el-col>
        </el-row>
      </div>

      <!-- 日志表格 -->
      <el-table 
        v-loading="loading" 
        :data="logs" 
        stripe 
        style="width: 100%"
        @sort-change="handleSortChange"
      >
        <el-table-column prop="id" label="ID" width="80" sortable="custom" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="action" label="操作类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getActionTagType(row.action)">{{ getActionText(row.action) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="操作描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="ipAddress" label="IP地址" width="140" />
        <el-table-column prop="userAgent" label="用户代理" width="200" show-overflow-tooltip />
        <el-table-column prop="operationTime" label="操作时间" width="180" sortable="custom">
          <template #default="{ row }">
            {{ formatDateTime(row.operationTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="viewDetails(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialog.visible" title="操作日志详情" width="60%">
      <div v-if="detailDialog.data" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="日志ID">{{ detailDialog.data.id }}</el-descriptions-item>
          <el-descriptions-item label="用户ID">{{ detailDialog.data.userId }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ detailDialog.data.username }}</el-descriptions-item>
          <el-descriptions-item label="操作类型">
            <el-tag :type="getActionTagType(detailDialog.data.action)">
              {{ getActionText(detailDialog.data.action) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="操作描述" :span="2">
            {{ detailDialog.data.description }}
          </el-descriptions-item>
          <el-descriptions-item label="IP地址">{{ detailDialog.data.ipAddress }}</el-descriptions-item>
          <el-descriptions-item label="操作时间">
            {{ formatDateTime(detailDialog.data.operationTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="用户代理" :span="2">
            {{ detailDialog.data.userAgent }}
          </el-descriptions-item>
          <el-descriptions-item v-if="detailDialog.data.details" label="详细信息" :span="2">
            <pre class="details-content">{{ detailDialog.data.details }}</pre>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <!-- 清理日志对话框 -->
    <el-dialog v-model="cleanDialog.visible" title="清理历史日志" width="400px">
      <el-form :model="cleanDialog.form" label-width="100px">
        <el-form-item label="保留天数">
          <el-input-number 
            v-model="cleanDialog.form.daysToKeep" 
            :min="7" 
            :max="365" 
            controls-position="right"
          />
        </el-form-item>
        <el-form-item>
          <el-alert
            title="注意：此操作将永久删除指定天数之前的所有操作日志，请谨慎操作！"
            type="warning"
            show-icon
            :closable="false"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="cleanDialog.visible = false">取消</el-button>
          <el-button type="danger" @click="confirmCleanLogs">确认清理</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Delete, Search } from '@element-plus/icons-vue'
import { operationLogApi } from '@/api/operationLog'
import { formatDateTime } from '@/utils/date'

// 响应式数据
const loading = ref(false)
const logs = ref([])

// 分页信息
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 筛选条件
const filters = reactive({
  action: '',
  userId: '',
  timeRange: []
})

// 统计信息
const statistics = reactive({
  todayCount: 0,
  weekCount: 0,
  monthCount: 0,
  totalCount: 0
})

// 详情对话框
const detailDialog = reactive({
  visible: false,
  data: null
})

// 清理对话框
const cleanDialog = reactive({
  visible: false,
  form: {
    daysToKeep: 30
  }
})

// 排序信息
const sortInfo = reactive({
  prop: 'operationTime',
  order: 'descending'
})

// 获取操作类型标签类型
const getActionTagType = (action) => {
  const typeMap = {
    'LOGIN': 'success',
    'LOGOUT': 'info',
    'BOOK': 'primary',
    'CANCEL': 'warning',
    'CHECKIN': 'success',
    'CHECKOUT': 'info',
    'CREATE': 'success',
    'UPDATE': 'primary',
    'DELETE': 'danger'
  }
  return typeMap[action] || 'info'
}

// 获取操作类型文本
const getActionText = (action) => {
  const textMap = {
    'LOGIN': '登录',
    'LOGOUT': '登出',
    'BOOK': '预约',
    'CANCEL': '取消预约',
    'CHECKIN': '签到',
    'CHECKOUT': '签退',
    'CREATE': '创建',
    'UPDATE': '更新',
    'DELETE': '删除'
  }
  return textMap[action] || action
}

// 加载日志列表
const loadLogs = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    
    // 添加筛选条件
    if (filters.action) {
      params.action = filters.action
    }
    if (filters.userId) {
      params.userId = filters.userId
    }
    if (filters.timeRange && filters.timeRange.length === 2) {
      params.startTime = filters.timeRange[0]
      params.endTime = filters.timeRange[1]
    }
    
    // 添加排序条件
    if (sortInfo.prop) {
      params.sortBy = sortInfo.prop
      params.sortOrder = sortInfo.order === 'ascending' ? 'asc' : 'desc'
    }
    
    const response = await operationLogApi.getLogsByPage(params)
    logs.value = response.data.records
    pagination.total = response.data.total
  } catch (error) {
    console.error('加载日志失败:', error)
    ElMessage.error('加载日志失败')
  } finally {
    loading.value = false
  }
}

// 加载统计信息
const loadStatistics = async () => {
  try {
    // 这里可以调用统计接口获取数据
    // 暂时使用模拟数据
    statistics.todayCount = 156
    statistics.weekCount = 1024
    statistics.monthCount = 4567
    statistics.totalCount = 23456
  } catch (error) {
    console.error('加载统计信息失败:', error)
  }
}

// 搜索日志
const searchLogs = () => {
  pagination.page = 1
  loadLogs()
}

// 刷新日志
const refreshLogs = () => {
  loadLogs()
  loadStatistics()
}

// 查看详情
const viewDetails = (row) => {
  detailDialog.data = row
  detailDialog.visible = true
}

// 显示清理对话框
const showCleanDialog = () => {
  cleanDialog.visible = true
}

// 确认清理日志
const confirmCleanLogs = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要清理 ${cleanDialog.form.daysToKeep} 天前的历史日志吗？此操作不可恢复！`,
      '确认清理',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await operationLogApi.cleanOldLogs(cleanDialog.form.daysToKeep)
    ElMessage.success('清理完成')
    cleanDialog.visible = false
    refreshLogs()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('清理日志失败:', error)
      ElMessage.error('清理失败')
    }
  }
}

// 处理排序变化
const handleSortChange = ({ prop, order }) => {
  sortInfo.prop = prop
  sortInfo.order = order
  loadLogs()
}

// 处理页面大小变化
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  loadLogs()
}

// 处理当前页变化
const handleCurrentChange = (page) => {
  pagination.page = page
  loadLogs()
}

// 组件挂载时加载数据
onMounted(() => {
  loadLogs()
  loadStatistics()
})
</script>

<style scoped>
.operation-log-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.filter-section {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.statistics-section {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f0f9ff;
  border-radius: 4px;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

.detail-content {
  max-height: 60vh;
  overflow-y: auto;
}

.details-content {
  background-color: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 200px;
  overflow-y: auto;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

:deep(.el-table) {
  font-size: 14px;
}

:deep(.el-table th) {
  background-color: #fafafa;
}

:deep(.el-statistic__number) {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
}

:deep(.el-descriptions__label) {
  font-weight: bold;
}
</style>