import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getRoomList, getRoomById, createRoom, updateRoom, deleteRoom, getAvailableRooms, searchRooms as searchRoomsApi } from '@/api/room'

/**
 * 自习室状态管理 Store
 * 管理自习室列表、当前选中的自习室等
 */
export const useRoomStore = defineStore('room', () => {
  // 状态
  const roomList = ref([])
  const currentRoom = ref(null)
  const loading = ref(false)
  const total = ref(0)

  // 计算属性
  const availableRooms = computed(() => 
    roomList.value.filter(room => room.status === '可用')
  )
  
  const unavailableRooms = computed(() => 
    roomList.value.filter(room => room.status !== '可用')
  )

  /**
   * 获取自习室列表
   * @param {Object} params 查询参数
   */
  const fetchRoomList = async (params = {}) => {
    loading.value = true
    try {
      const response = await getRoomList(params)
      roomList.value = response.records || response.data || response
      total.value = response.total || roomList.value.length
      return response
    } catch (error) {
      console.error('获取自习室列表失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取可用自习室列表（学生端）
   * @param {Object} params 查询参数
   */
  const fetchAvailableRooms = async (params = {}) => {
    loading.value = true
    try {
      const response = await getAvailableRooms(params)
      roomList.value = response.records || response.data || response
      total.value = response.total || roomList.value.length
      return response
    } catch (error) {
      console.error('获取可用自习室列表失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 按条件筛选房间（服务端筛选）
   * @param {Object} params { page, size, status, minCapacity, maxCapacity, name }
   */
  const searchRooms = async (params = {}) => {
    loading.value = true
    try {
      const response = await searchRoomsApi(params)
      const records = response.records || response.data || []
      roomList.value = records
      total.value = response.total || records.length
      return response
    } catch (error) {
      console.error('筛选自习室失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 根据ID获取自习室详情
   * @param {number} roomId 自习室ID
   */
  const fetchRoomById = async (roomId) => {
    loading.value = true
    try {
      const response = await getRoomById(roomId)
      currentRoom.value = response
      return response
    } catch (error) {
      console.error('获取自习室详情失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 创建自习室
   * @param {Object} roomData 自习室数据
   */
  const addRoom = async (roomData) => {
    loading.value = true
    try {
      const response = await createRoom(roomData)
      // 重新获取列表
      await fetchRoomList()
      return response
    } catch (error) {
      console.error('创建自习室失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 更新自习室
   * @param {number} roomId 自习室ID
   * @param {Object} roomData 自习室数据
   */
  const editRoom = async (roomId, roomData) => {
    loading.value = true
    try {
      const response = await updateRoom(roomId, roomData)
      // 更新本地数据
      const index = roomList.value.findIndex(room => room.id === roomId)
      if (index !== -1) {
        roomList.value[index] = { ...roomList.value[index], ...roomData }
      }
      // 如果是当前选中的自习室，也要更新
      if (currentRoom.value && currentRoom.value.id === roomId) {
        currentRoom.value = { ...currentRoom.value, ...roomData }
      }
      return response
    } catch (error) {
      console.error('更新自习室失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 删除自习室
   * @param {number} roomId 自习室ID
   */
  const removeRoom = async (roomId) => {
    loading.value = true
    try {
      const response = await deleteRoom(roomId)
      // 从本地列表中移除
      roomList.value = roomList.value.filter(room => room.id !== roomId)
      total.value = Math.max(0, total.value - 1)
      // 如果删除的是当前选中的自习室，清空当前选中
      if (currentRoom.value && currentRoom.value.id === roomId) {
        currentRoom.value = null
      }
      return response
    } catch (error) {
      console.error('删除自习室失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 设置当前选中的自习室
   * @param {Object} room 自习室对象
   */
  const setCurrentRoom = (room) => {
    currentRoom.value = room
  }

  /**
   * 清空当前选中的自习室
   */
  const clearCurrentRoom = () => {
    currentRoom.value = null
  }

  /**
   * 根据名称在本地列表搜索自习室（本地筛选）
   * @param {string} keyword 搜索关键词
   */
  const searchRoomsLocal = (keyword) => {
    if (!keyword) return roomList.value
    
    return roomList.value.filter(room => 
      room.name.toLowerCase().includes(keyword.toLowerCase()) ||
      room.location.toLowerCase().includes(keyword.toLowerCase())
    )
  }

  return {
    // 状态
    roomList,
    currentRoom,
    loading,
    total,
    
    // 计算属性
    availableRooms,
    unavailableRooms,
    
    // 方法
    fetchRoomList,
    fetchAvailableRooms,
    fetchRoomById,
    addRoom,
    editRoom,
    removeRoom,
    setCurrentRoom,
    clearCurrentRoom,
    searchRooms,
    searchRoomsLocal
  }
})
