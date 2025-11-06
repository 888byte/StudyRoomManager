package com.room.studyroommanager.service;

import com.room.studyroommanager.entity.Booking;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约服务接口
 * 定义预约相关业务能力：创建、取消、查询。
 */
public interface BookingService {

    /**
     * 创建预约（包含冲突与容量校验）
     * @param userId 用户ID
     * @param roomId 自习室ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 创建成功的预约实体
     */
    Booking createBooking(Long userId, Long roomId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查询用户自己的预约（内部会刷新过期预约）
     * @param userId 用户ID
     * @return 预约列表
     */
    List<Booking> getUserBookings(Long userId);

    /**
     * 取消预约（仅限本人且状态为预约中）
     * @param bookingId 预约ID
     * @param userId 用户ID
     */
    void cancelBooking(Long bookingId, Long userId);

    /**
     * 管理员查询所有预约（内部会刷新过期预约）
     * @return 预约列表
     */
    List<Booking> getAllBookings();
}
