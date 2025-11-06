<template>
  <!-- 管理端房间管理页面 - 管理所有自习室信息 -->
  <div class="room-management-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>房间管理</h2>
      <p>管理系统中的所有自习室信息</p>
    </div>

    <!-- 操作栏 -->
    <el-card class="toolbar-card" shadow="never">
      <el-row :gutter="20" align="middle">
        <el-col :xs="24" :sm="12" :md="8">
          <el-input
            v-model="searchForm.name"
            placeholder="搜索房间名称"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-col>
        
        <el-col :xs="24" :sm="12" :md="8">
          <el-select
            v-model="searchForm.status"
            placeholder="筛选状态"
            clearable
            size="large"
            style="min-width: 220px"
            @change="handleSearch"
          >
            <el-option label="全部" value="" />
            <el-option label="可用" value="可用" />
            <el-option label="维护中" value="维护中" />
            <el-option label="已使用" value="已使用" />
          </el-select>
        </el-col>
        
        <el-col :xs="24" :sm="24" :md="8">
          <div class="toolbar-actions">
            <el-button @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button @click="handleReset">
              <el-icon><Refresh /></el-icon>
              重置
            </el-button>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新增房间
            </el-button>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 房间表格 -->
    <el-card class="table-card">
<el-table
        v-loading="loading"
        :data="roomList"
        stripe
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        
        <el-table-column prop="id" label="ID" width="80" />
        
        <el-table-column prop="name" label="房间名称" min-width="120">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">
              {{ row.name }}
            </el-link>
          </template>
        </el-table-column>
        
        <el-table-column prop="capacity" label="容量" width="100">
          <template #default="{ row }">
            {{ row.capacity }}人
          </template>
        </el-table-column>

        <el-table-column prop="unused" label="剩余座位" width="100">
          <template #default="{ row }">
            {{ row.unused ?? 0 }}人
          </template>
        </el-table-column>
        
        <el-table-column prop="location" label="位置" min-width="150" />
        
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="使用率" width="120">
          <template #default="{ row }">
            <el-progress 
              :percentage="calcUsageRate(row)" 
              :color="getUsageColor(calcUsageRate(row))"
              :stroke-width="8"
            />
          </template>
        </el-table-column>
        
        <!-- 取消“今日预约”模拟列，改为展示剩余座位，避免非表字段 -->
        
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button 
              :type="row.status === '可用' ? 'warning' : 'success'" 
              size="small"
              @click="handleToggleStatus(row)"
            >
              <el-icon><Switch /></el-icon>
              {{ row.status === '可用' ? '维护' : '启用' }}
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 批量操作 -->
      <div v-if="selectedRooms.length > 0" class="batch-actions">
        <el-alert
          :title="`已选择 ${selectedRooms.length} 个房间`"
          type="info"
          show-icon
          :closable="false"
        >
          <template #default>
            <div class="batch-buttons">
              <el-button size="small" @click="handleBatchEnable">
                <el-icon><Check /></el-icon>
                批量启用
              </el-button>
              <el-button size="small" @click="handleBatchMaintenance">
                <el-icon><Tools /></el-icon>
                批量维护
              </el-button>
              <el-button type="danger" size="small" @click="handleBatchDelete">
                <el-icon><Delete /></el-icon>
                批量删除
              </el-button>
            </div>
          </template>
        </el-alert>
      </div>
    </el-card>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 房间表单对话框 -->
    <RoomFormDialog
      v-model="formDialog.visible"
      :room="formDialog.room"
      :mode="formDialog.mode"
      @submit="handleFormSubmit"
      @success="handleFormSuccess"
    />

    <!-- 房间详情对话框 -->
    <RoomDetailDialog
      v-model="detailDialog.visible"
      :room="detailDialog.room"
      @edit="handleEditFromDetail"
    />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Refresh,
  Plus,
  Edit,
  Delete,
  Switch,
  Check,
  Tools
} from '@element-plus/icons-vue'
import { useRoomStore } from '@/store/room'
import { updateRoomStatus } from '@/api/room'
import RoomFormDialog from '@/components/admin/RoomFormDialog.vue'
import RoomDetailDialog from '@/components/admin/RoomDetailDialog.vue'

/**
 * 管理端房间管理页面
 * 功能：管理所有自习室信息，包括增删改查、状态管理等
 */

const roomStore = useRoomStore()

// 响应式数据
const loading = ref(false)
const roomList = ref([])
const selectedRooms = ref([])

// 搜索表单
const searchForm = reactive({
  name: '',
  status: ''
})

// 分页信息
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 表单对话框
const formDialog = reactive({
  visible: false,
  room: null,
  mode: 'add' // add, edit
})

// 详情对话框
const detailDialog = reactive({
  visible: false,
  room: null
})

/**
 * 获取状态类型
 */
const getStatusType = (status) => {
  const statusMap = {
    '可用': 'success',
    '维护中': 'warning',
    '已使用': 'danger'
  }
  return statusMap[status] || 'info'
}

/**
 * 获取使用率颜色
 */
const getUsageColor = (rate) => {
  if (rate >= 80) return '#f56c6c'
  if (rate >= 60) return '#e6a23c'
  if (rate >= 40) return '#409eff'
  return '#67c23a'
}

/**
 * 计算使用率（占用/容量），基于数据库字段 capacity 与 unused
 */
const calcUsageRate = (row) => {
  const capacity = row?.capacity ?? 0
  const unused = row?.unused ?? 0
  if (!capacity || capacity <= 0) return 0
  const used = Math.max(0, capacity - unused)
  const rate = Math.round((used / capacity) * 100)
  return Math.min(100, Math.max(0, rate))
}

/**
 * 处理搜索
 */
const handleSearch = () => {
  pagination.page = 1
  loadRoomList()
}

/**
 * 处理重置
 */
const handleReset = () => {
  Object.assign(searchForm, {
    name: '',
    status: ''
  })
  pagination.page = 1
  loadRoomList()
}

/**
 * 处理新增
 */
const handleAdd = () => {
  formDialog.room = null
  formDialog.mode = 'add'
  formDialog.visible = true
}

/**
 * 处理编辑
 */
const handleEdit = (room) => {
  formDialog.room = { ...room }
  formDialog.mode = 'edit'
  formDialog.visible = true
}

/**
 * 处理查看详情
 */
const handleView = (room) => {
  detailDialog.room = room
  detailDialog.visible = true
}

/**
 * 处理从详情页编辑
 */
const handleEditFromDetail = (room) => {
  detailDialog.visible = false
  handleEdit(room)
}

/**
 * 处理切换状态
 */
const handleToggleStatus = async (room) => {
  const newStatus = room.status === '可用' ? '维护中' : '可用'
  const action = newStatus === '维护中' ? '设为维护' : '启用'
  
  try {
    await ElMessageBox.confirm(
      `确定要${action}房间 ${room.name} 吗？`,
      '确认操作',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    // 调用后端更新状态，仅一次请求
    await updateRoomStatus(room.id, newStatus)
    // 同步本地显示并提示成功
    room.status = newStatus
    ElMessage.success(`${room.name} 已${action}`)
    // 刷新列表以与服务端保持一致
    loadRoomList()
    
  } catch (error) {
    if (error !== 'cancel') {
      console.error('更新房间状态失败:', error)
      ElMessage.error('更新房间状态失败')
    }
  }
}

/**
 * 处理删除
 */
const handleDelete = async (room) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除房间 ${room.name} 吗？此操作不可恢复！`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error'
      }
    )
    
    // 调用API删除房间
    await roomStore.deleteRoom(room.id)
    
    ElMessage.success('房间删除成功')
    loadRoomList()
    
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除房间失败:', error)
      ElMessage.error('删除房间失败')
    }
  }
}

/**
 * 处理选择变化
 */
const handleSelectionChange = (selection) => {
  selectedRooms.value = selection
}

/**
 * 处理批量启用
 */
const handleBatchEnable = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要启用选中的 ${selectedRooms.value.length} 个房间吗？`,
      '批量启用',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const roomIds = selectedRooms.value.map(room => room.id)
    await roomStore.batchUpdateRoomStatus(roomIds, '可用')
    
    ElMessage.success('批量启用成功')
    loadRoomList()
    
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量启用失败:', error)
      ElMessage.error('批量启用失败')
    }
  }
}

/**
 * 处理批量维护
 */
const handleBatchMaintenance = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要将选中的 ${selectedRooms.value.length} 个房间设为维护状态吗？`,
      '批量维护',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const roomIds = selectedRooms.value.map(room => room.id)
    await roomStore.batchUpdateRoomStatus(roomIds, '维护中')
    
    ElMessage.success('批量设置维护成功')
    loadRoomList()
    
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量设置维护失败:', error)
      ElMessage.error('批量设置维护失败')
    }
  }
}

/**
 * 处理批量删除
 */
const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedRooms.value.length} 个房间吗？此操作不可恢复！`,
      '批量删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error'
      }
    )
    
    const roomIds = selectedRooms.value.map(room => room.id)
    
    // 逐个删除房间
    for (const roomId of roomIds) {
      await roomStore.deleteRoom(roomId)
    }
    
    ElMessage.success('批量删除成功')
    loadRoomList()
    
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

/**
 * 处理表单成功
 */
const handleFormSuccess = () => {
  formDialog.visible = false
  loadRoomList()
}

/**
 * 处理表单提交（新增/编辑）
 * 保证包含 img 字段一并提交到后端
 */
const handleFormSubmit = async (submitData) => {
  try {
    if (formDialog.mode === 'edit' && submitData.id) {
      await roomStore.editRoom(submitData.id, submitData)
      ElMessage.success('房间信息已保存')
    } else {
      await roomStore.addRoom(submitData)
      ElMessage.success('房间已新增')
    }
    handleFormSuccess()
  } catch (error) {
    console.error('提交房间信息失败:', error)
    ElMessage.error('提交房间信息失败')
  }
}

/**
 * 处理页码变化
 */
const handlePageChange = (page) => {
  pagination.page = page
  loadRoomList()
}

/**
 * 处理页面大小变化
 */
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  loadRoomList()
}

/**
 * 加载房间列表
 */
const loadRoomList = async () => {
  try {
    loading.value = true
    
    // 构建查询参数
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }
    
    // 调用API
    const resp = await roomStore.fetchRoomList(params)
    // 使用真实数据
    let filteredRooms = roomStore.roomList
    
    if (searchForm.name) {
      filteredRooms = filteredRooms.filter(room => 
        room.name.toLowerCase().includes(searchForm.name.toLowerCase())
      )
    }
    
    if (searchForm.status) {
      filteredRooms = filteredRooms.filter(room => room.status === searchForm.status)
    }
    
    // 分页处理
    const start = (pagination.page - 1) * pagination.size
    const end = start + pagination.size
    
    roomList.value = filteredRooms.slice(start, end)
    // 如果后端返回了总数，优先使用后端总数
    pagination.total = (resp?.total ?? roomStore.total ?? filteredRooms.length)
    
  } catch (error) {
    console.error('加载房间列表失败:', error)
    ElMessage.error('加载房间列表失败')
  } finally {
    loading.value = false
  }
}

/**
 * 组件挂载时初始化
 */
onMounted(() => {
  loadRoomList()
})
</script>

<style scoped>
.room-management-container {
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

/* 工具栏 */
.toolbar-card {
  margin-bottom: 20px;
}

.toolbar-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

/* 表格卡片 */
.table-card {
  margin-bottom: 20px;
}

.booking-count {
  font-weight: 600;
  color: #409eff;
}

/* 批量操作 */
.batch-actions {
  margin-top: 16px;
}

.batch-buttons {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-header h2 {
    font-size: 24px;
  }
  
  .toolbar-actions {
    justify-content: center;
    margin-top: 12px;
  }
  
  .batch-buttons {
    flex-direction: column;
  }
  
  .batch-buttons .el-button {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .room-management-container {
    padding: 0 10px;
  }
  
  .toolbar-actions {
    flex-direction: column;
  }
  
  .toolbar-actions .el-button {
    width: 100%;
  }
}
</style>
