package com.room.studyroommanager.service;

import com.room.studyroommanager.entity.Booking;
import com.room.studyroommanager.service.OperationLogService;
import com.room.studyroommanager.entity.Room; 
import com.room.studyroommanager.mapper.BookingMapper;
import com.room.studyroommanager.service.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约服务层
 * - 创建预约（含冲突检测）
 * - 取消预约
 * - 查询个人预约
 * - 管理员查询全部预约
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingMapper bookingMapper;
    private final RoomService roomService;
    private final UserService userService;
    private final OperationLogService operationLogService;

    /**
     * 创建预约（包含冲突检测）
     * 逻辑：
     * 1) 校验开始/结束时间；
     * 2) 通过SQL检测同一房间时间重叠的 PENDING 记录；
     * 3) 无冲突则写入，并设置状态为 PENDING；
     */
    @Transactional
    public Booking createBooking(Long userId, Long roomId, LocalDateTime startTime, LocalDateTime endTime) {
        // 参数校验：结束时间必须晚于开始时间
        if (startTime == null || endTime == null || !endTime.isAfter(startTime)) {
            throw new RuntimeException("预约时间不合法：结束时间必须晚于开始时间");
        }

        // 冲突检测：同一房间，时间段重叠的预约数量
        // 修改为容量控制：允许重叠，只要未超过房间容量
        int overlaps = bookingMapper.countConflicts(roomId, startTime, endTime);
        Room room = roomService.getRoomById(roomId);
        if (room == null) {
            throw new RuntimeException("预约失败：自习室不存在");
        }
        if (overlaps >= room.getCapacity()) {
            throw new RuntimeException("预约失败：该时间段座位已满");
        }

        // 校验房间可用状态
        if (!roomService.isRoomAvailableForBooking(roomId)) {
            throw new RuntimeException("预约失败：自习室不可用");
        }

        // 尝试占用一个座位（减少剩余座位）
        boolean seatTaken = roomService.decreaseUnused(roomId, 1);
        if (!seatTaken) {
            throw new RuntimeException("预约失败：无剩余座位");
        }

        // 构建预约实体（status 按数据库中文枚举存储：预约中/已取消/已结束）
        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setRoomId(roomId);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        // 统一使用中文状态写库以匹配数据库设计
        booking.setStatus("预约中");
        booking.setCreateTime(LocalDateTime.now());

        // 插入数据库
        bookingMapper.insert(booking);
        // 写入操作日志（按指定中文文案）
        String username = userService.findById(userId).getUsername();
        operationLogService.logBookingCreated(userId, username, room.getName(), startTime, endTime);
        return booking;
    }

    /**
     * 查询用户自己的预约
     */
    public List<Booking> getUserBookings(Long userId) {
        return bookingMapper.findByUserId(userId);
    }

    /**
     * 取消预约（仅限本人且状态为 PENDING）
     */
    @Transactional
    public void cancelBooking(Long bookingId, Long userId) {
        Booking booking = bookingMapper.findById(bookingId);
        if (booking == null) {
            throw new RuntimeException("预约不存在");
        }
        if (!booking.getUserId().equals(userId)) {
            throw new RuntimeException("无权限取消该预约");
        }
        // 仅当状态为 预约中 时可取消
        if (!"预约中".equals(booking.getStatus())) {
            throw new RuntimeException("仅能取消预约中记录");
        }

        // 先更新预约状态
        bookingMapper.updateStatus(bookingId, "已取消");
        // 释放一个座位（增加剩余座位）
        roomService.increaseUnused(booking.getRoomId(), 1);

        // 写入取消日志（按指定中文文案）
        String username = userService.findById(userId).getUsername();
        Room room = roomService.getRoomById(booking.getRoomId());
        String roomName = room != null ? room.getName() : String.valueOf(booking.getRoomId());
        operationLogService.logBookingCanceled(userId, username, roomName);
    }

    /**
     * 管理员查询所有预约
     */
    public List<Booking> getAllBookings() {
        return bookingMapper.findAll();
    }
}
