import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { 
  getBookingList, 
  getBookingById, 
  createBooking, 
  cancelBooking, 
  getUserBookings,
  getMyBookings
} from '@/api/booking'

/**
 * 预约状态管理 Store
 * 管理预约列表、用户预约记录等
 */
export const useBookingStore = defineStore('booking', () => {
  // 状态
  const bookingList = ref([])
  const userBookings = ref([])
  const currentBooking = ref(null)
  const loading = ref(false)
  const total = ref(0)

  // 计算属性
  const activeBookings = computed(() => 
    bookingList.value.filter(booking => booking.status === '预约中')
  )
  
  const cancelledBookings = computed(() => 
    bookingList.value.filter(booking => booking.status === '已取消')
  )
  
  const completedBookings = computed(() => 
    bookingList.value.filter(booking => booking.status === '已结束')
  )

  /**
   * 获取预约列表（管理员用）
   * @param {Object} params 查询参数
   */
  const fetchBookingList = async (params = {}) => {
    loading.value = true
    try {
      const response = await getBookingList(params)
      bookingList.value = response.records || response.data || response
      total.value = response.total || bookingList.value.length
      return response
    } catch (error) {
      console.error('获取预约列表失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取用户预约记录
   * @param {number} userId 用户ID
   */
  const fetchUserBookings = async (userId) => {
    loading.value = true
    try {
      const response = await getUserBookings(userId)
      userBookings.value = response.records || response.data || response
      return response
    } catch (error) {
      console.error('获取用户预约记录失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取当前登录用户的预约记录
   * @param {Object} params 查询参数
   */
  const fetchMyBookings = async (params = {}) => {
    loading.value = true
    try {
      const response = await getMyBookings(params)
      userBookings.value = response.records || response.data || response
      return response
    } catch (error) {
      console.error('获取我的预约记录失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 根据ID获取预约详情
   * @param {number} bookingId 预约ID
   */
  const fetchBookingById = async (bookingId) => {
    loading.value = true
    try {
      const response = await getBookingById(bookingId)
      currentBooking.value = response
      return response
    } catch (error) {
      console.error('获取预约详情失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 创建预约
   * @param {Object} bookingData 预约数据
   */
  const addBooking = async (bookingData) => {
    loading.value = true
    try {
      const response = await createBooking(bookingData)
      // 重新获取用户预约列表
      if (bookingData.userId) {
        await fetchUserBookings(bookingData.userId)
      }
      return response
    } catch (error) {
      console.error('创建预约失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 取消预约
   * @param {number} bookingId 预约ID
   */
  const removeBooking = async (bookingId) => {
    loading.value = true
    try {
      const response = await cancelBooking(bookingId)
      
      // 更新本地数据状态
      const updateBookingStatus = (list) => {
        const index = list.findIndex(booking => booking.id === bookingId)
        if (index !== -1) {
          list[index].status = '已取消'
        }
      }
      
      updateBookingStatus(bookingList.value)
      updateBookingStatus(userBookings.value)
      
      // 如果是当前选中的预约，也要更新
      if (currentBooking.value && currentBooking.value.id === bookingId) {
        currentBooking.value.status = '已取消'
      }
      
      return response
    } catch (error) {
      console.error('取消预约失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 设置当前选中的预约
   * @param {Object} booking 预约对象
   */
  const setCurrentBooking = (booking) => {
    currentBooking.value = booking
  }

  /**
   * 清空当前选中的预约
   */
  const clearCurrentBooking = () => {
    currentBooking.value = null
  }

  /**
   * 检查时间段是否冲突
   * @param {string} startTime 开始时间
   * @param {string} endTime 结束时间
   * @param {number} roomId 自习室ID
   * @param {number} excludeBookingId 排除的预约ID（编辑时使用）
   */
  const checkTimeConflict = (startTime, endTime, roomId, excludeBookingId = null) => {
    const conflictBookings = bookingList.value.filter(booking => {
      // 排除已取消和已结束的预约
      if (booking.status === '已取消' || booking.status === '已结束') {
        return false
      }
      
      // 排除指定的预约ID
      if (excludeBookingId && booking.id === excludeBookingId) {
        return false
      }
      
      // 只检查同一个自习室
      if (booking.roomId !== roomId) {
        return false
      }
      
      // 检查时间冲突
      const bookingStart = new Date(booking.startTime)
      const bookingEnd = new Date(booking.endTime)
      const newStart = new Date(startTime)
      const newEnd = new Date(endTime)
      
      return (newStart < bookingEnd && newEnd > bookingStart)
    })
    
    return conflictBookings
  }

  /**
   * 获取今日预约统计
   */
  const getTodayBookingStats = computed(() => {
    const today = new Date().toDateString()
    const todayBookings = bookingList.value.filter(booking => {
      const bookingDate = new Date(booking.startTime).toDateString()
      return bookingDate === today
    })
    
    return {
      total: todayBookings.length,
      active: todayBookings.filter(b => b.status === '预约中').length,
      cancelled: todayBookings.filter(b => b.status === '已取消').length,
      completed: todayBookings.filter(b => b.status === '已结束').length
    }
  })

  return {
    // 状态
    bookingList,
    userBookings,
    currentBooking,
    loading,
    total,
    
    // 计算属性
    activeBookings,
    cancelledBookings,
    completedBookings,
    getTodayBookingStats,
    
    // 方法
    fetchBookingList,
    fetchUserBookings,
    fetchMyBookings,
    fetchBookingById,
    addBooking,
    removeBooking,
    setCurrentBooking,
    clearCurrentBooking,
    checkTimeConflict
  }
})
