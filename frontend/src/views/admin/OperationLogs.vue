<template>
  <div class="operation-logs">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>操作日志</h2>
      <div class="header-actions">
        <el-button @click="exportLogs">
          <el-icon><Download /></el-icon>
          导出日志
        </el-button>
        <el-button @click="clearOldLogs" type="danger">
          <el-icon><Delete /></el-icon>
          清理旧日志
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ stats.todayLogs }}</div>
              <div class="stat-label">今日操作</div>
            </div>
            <el-icon class="stat-icon"><Calendar /></el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ stats.totalLogs }}</div>
              <div class="stat-label">总操作数</div>
            </div>
            <el-icon class="stat-icon total"><Document /></el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ stats.errorLogs }}</div>
              <div class="stat-label">异常操作</div>
            </div>
            <el-icon class="stat-icon error"><Warning /></el-icon>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ stats.activeUsers }}</div>
              <div class="stat-label">活跃用户</div>
            </div>
            <el-icon class="stat-icon active"><User /></el-icon>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 搜索和筛选 -->
    <el-card class="filter-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="用户名">
          <el-input
            v-model="searchForm.username"
            placeholder="请输入用户名"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="searchForm.action" placeholder="请选择操作类型" clearable>
            <el-option label="登录" value="LOGIN" />
            <el-option label="登出" value="LOGOUT" />
            <el-option label="创建预约" value="CREATE_BOOKING" />
            <el-option label="取消预约" value="CANCEL_BOOKING" />
            <el-option label="房间管理" value="ROOM_MANAGEMENT" />
            <el-option label="用户管理" value="USER_MANAGEMENT" />
            <el-option label="系统设置" value="SYSTEM_SETTING" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作结果">
          <el-select v-model="searchForm.result" placeholder="请选择操作结果" clearable>
            <el-option label="成功" value="SUCCESS" />
            <el-option label="失败" value="FAILED" />
            <el-option label="异常" value="ERROR" />
          </el-select>
        </el-form-item>
        <el-form-item label="IP地址">
          <el-input
            v-model="searchForm.ip"
            placeholder="请输入IP地址"
            clearable
          />
        </el-form-item>
        <el-form-item label="操作时间">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetSearch">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 日志表格 -->
    <el-card class="table-card">
      <div class="table-header">
        <div class="table-title">操作日志列表</div>
        <div class="table-actions">
          <el-button @click="refreshLogs">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="logList"
        stripe
        @row-click="viewLogDetail"
        style="cursor: pointer;"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column label="操作类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getActionType(row.action)">
              {{ getActionText(row.action) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="detail" label="操作详情" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作结果" width="100">
          <template #default="{ row }">
            <el-tag :type="getResultType(row.result)">
              {{ getResultText(row.result) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column prop="userAgent" label="用户代理" width="150" show-overflow-tooltip />
        <el-table-column prop="duration" label="耗时(ms)" width="100" />
        <el-table-column prop="time" label="操作时间" width="160" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click.stop="viewLogDetail(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 日志详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="操作日志详情" width="700px">
      <div v-if="selectedLog" class="log-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="日志ID">
            {{ selectedLog.id }}
          </el-descriptions-item>
          <el-descriptions-item label="用户名">
            {{ selectedLog.username }}
          </el-descriptions-item>
          <el-descriptions-item label="操作类型">
            <el-tag :type="getActionType(selectedLog.action)">
              {{ getActionText(selectedLog.action) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="操作结果">
            <el-tag :type="getResultType(selectedLog.result)">
              {{ getResultText(selectedLog.result) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="IP地址">
            {{ selectedLog.ip }}
          </el-descriptions-item>
          <el-descriptions-item label="耗时">
            {{ selectedLog.duration }}ms
          </el-descriptions-item>
          <el-descriptions-item label="操作时间" :span="2">
            {{ selectedLog.time }}
          </el-descriptions-item>
          <el-descriptions-item label="用户代理" :span="2">
            {{ selectedLog.userAgent }}
          </el-descriptions-item>
          <el-descriptions-item label="操作详情" :span="2">
            {{ selectedLog.detail }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 请求参数 -->
        <div v-if="selectedLog.requestParams" class="detail-section">
          <h4>请求参数</h4>
          <el-input
            v-model="selectedLog.requestParams"
            type="textarea"
            :rows="4"
            readonly
          />
        </div>

        <!-- 响应结果 -->
        <div v-if="selectedLog.responseData" class="detail-section">
          <h4>响应结果</h4>
          <el-input
            v-model="selectedLog.responseData"
            type="textarea"
            :rows="4"
            readonly
          />
        </div>

        <!-- 异常信息 -->
        <div v-if="selectedLog.errorMessage" class="detail-section">
          <h4>异常信息</h4>
          <el-alert
            :title="selectedLog.errorMessage"
            type="error"
            :closable="false"
            show-icon
          />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Download,
  Delete,
  Calendar,
  Document,
  Warning,
  User,
  Search,
  Refresh
} from '@element-plus/icons-vue'

// 响应式数据
const loading = ref(false)
const showDetailDialog = ref(false)
const selectedLog = ref(null)

// 统计数据
const stats = reactive({
  todayLogs: 245,
  totalLogs: 15678,
  errorLogs: 12,
  activeUsers: 89
})

// 搜索表单
const searchForm = reactive({
  username: '',
  action: '',
  result: '',
  ip: '',
  dateRange: []
})

// 分页
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 日志列表
const logList = ref([])

// 模拟数据
const mockLogs = [
  {
    id: 1,
    username: 'admin001',
    action: 'LOGIN',
    detail: '管理员登录系统',
    result: 'SUCCESS',
    ip: '192.168.1.100',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    duration: 245,
    time: '2024-01-15 09:00:00',
    requestParams: '{"username":"admin001","password":"******"}',
    responseData: '{"code":200,"message":"登录成功","data":{"token":"eyJ..."}}',
    errorMessage: null
  },
  {
    id: 2,
    username: 'student001',
    action: 'CREATE_BOOKING',
    detail: '创建预约 - 房间A101，时间：2024-01-15 14:00-16:00',
    result: 'SUCCESS',
    ip: '192.168.1.101',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    duration: 156,
    time: '2024-01-15 09:15:00',
    requestParams: '{"roomId":1,"startTime":"2024-01-15 14:00:00","endTime":"2024-01-15 16:00:00"}',
    responseData: '{"code":200,"message":"预约成功","data":{"bookingId":123}}',
    errorMessage: null
  },
  {
    id: 3,
    username: 'student002',
    action: 'CANCEL_BOOKING',
    detail: '取消预约 - 预约ID：456',
    result: 'FAILED',
    ip: '192.168.1.102',
    userAgent: 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36',
    duration: 89,
    time: '2024-01-15 09:30:00',
    requestParams: '{"bookingId":456}',
    responseData: '{"code":400,"message":"预约不存在或已过期"}',
    errorMessage: '预约不存在或已过期，无法取消'
  },
  {
    id: 4,
    username: 'admin001',
    action: 'ROOM_MANAGEMENT',
    detail: '更新房间状态 - 房间B202设置为维护中',
    result: 'SUCCESS',
    ip: '192.168.1.100',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    duration: 123,
    time: '2024-01-15 10:00:00',
    requestParams: '{"roomId":2,"status":"MAINTENANCE"}',
    responseData: '{"code":200,"message":"房间状态更新成功"}',
    errorMessage: null
  },
  {
    id: 5,
    username: 'system',
    action: 'SYSTEM_SETTING',
    detail: '系统自动清理过期预约',
    result: 'SUCCESS',
    ip: '127.0.0.1',
    userAgent: 'System/1.0',
    duration: 2345,
    time: '2024-01-15 02:00:00',
    requestParams: null,
    responseData: '{"code":200,"message":"清理完成","data":{"cleanedCount":15}}',
    errorMessage: null
  }
]

// 方法
const loadLogs = async () => {
  loading.value = true
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 500))
    logList.value = mockLogs
    pagination.total = mockLogs.length
  } catch (error) {
    ElMessage.error('加载日志列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadLogs()
}

const resetSearch = () => {
  Object.assign(searchForm, {
    username: '',
    action: '',
    result: '',
    ip: '',
    dateRange: []
  })
  handleSearch()
}

const handleSizeChange = (size) => {
  pagination.size = size
  loadLogs()
}

const handleCurrentChange = (page) => {
  pagination.page = page
  loadLogs()
}

const refreshLogs = () => {
  loadLogs()
}

const viewLogDetail = (log) => {
  selectedLog.value = log
  showDetailDialog.value = true
}

const exportLogs = () => {
  ElMessage.info('导出功能开发中...')
}

const clearOldLogs = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要清理30天前的操作日志吗？此操作不可恢复！',
      '清理旧日志',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    ElMessage.success('旧日志清理成功')
    loadLogs()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('清理旧日志失败')
    }
  }
}

const getActionType = (action) => {
  const typeMap = {
    'LOGIN': 'success',
    'LOGOUT': 'info',
    'CREATE_BOOKING': 'primary',
    'CANCEL_BOOKING': 'warning',
    'ROOM_MANAGEMENT': 'primary',
    'USER_MANAGEMENT': 'danger',
    'SYSTEM_SETTING': 'info'
  }
  return typeMap[action] || 'info'
}

const getActionText = (action) => {
  const textMap = {
    'LOGIN': '登录',
    'LOGOUT': '登出',
    'CREATE_BOOKING': '创建预约',
    'CANCEL_BOOKING': '取消预约',
    'ROOM_MANAGEMENT': '房间管理',
    'USER_MANAGEMENT': '用户管理',
    'SYSTEM_SETTING': '系统设置'
  }
  return textMap[action] || action
}

const getResultType = (result) => {
  const typeMap = {
    'SUCCESS': 'success',
    'FAILED': 'warning',
    'ERROR': 'danger'
  }
  return typeMap[result] || 'info'
}

const getResultText = (result) => {
  const textMap = {
    'SUCCESS': '成功',
    'FAILED': '失败',
    'ERROR': '异常'
  }
  return textMap[result] || result
}

// 生命周期
onMounted(() => {
  loadLogs()
})
</script>

<style scoped>
.operation-logs {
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

.stats-cards {
  margin-bottom: 20px;
}

.stat-card {
  position: relative;
  overflow: hidden;
}

.stat-card :deep(.el-card__body) {
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-content {
  flex: 1;
}

.stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.stat-icon {
  font-size: 40px;
  color: #409eff;
  opacity: 0.8;
}

.stat-icon.total {
  color: #67c23a;
}

.stat-icon.error {
  color: #f56c6c;
}

.stat-icon.active {
  color: #e6a23c;
}

.filter-card {
  margin-bottom: 20px;
}

.table-card {
  margin-bottom: 20px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.table-title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.table-actions {
  display: flex;
  gap: 10px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.log-detail {
  padding: 10px 0;
}

.detail-section {
  margin-top: 20px;
}

.detail-section h4 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 14px;
}

@media (max-width: 768px) {
  .operation-logs {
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
  
  .stats-cards :deep(.el-col) {
    margin-bottom: 15px;
  }
  
  .table-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .table-actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>