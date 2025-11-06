package com.room.studyroommanager.service.impl;

import com.room.studyroommanager.entity.Booking;
import com.room.studyroommanager.entity.Room;
import com.room.studyroommanager.mapper.BookingMapper;
import com.room.studyroommanager.service.BookingService;
import com.room.studyroommanager.service.OperationLogService;
import com.room.studyroommanager.service.RoomService;
import com.room.studyroommanager.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约服务实现类
 * 实现预约创建、取消及查询等业务逻辑。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingMapper bookingMapper;
    private final RoomService roomService;
    private final UserService userService;
    private final OperationLogService operationLogService;

    /**
     * 创建预约（包含冲突与容量校验）
     */
    @Override
    @Transactional
    public Booking createBooking(Long userId, Long roomId, LocalDateTime startTime, LocalDateTime endTime) {
        // 参数校验：结束时间必须晚于开始时间
        if (startTime == null || endTime == null || !endTime.isAfter(startTime)) {
            throw new RuntimeException("预约时间不合法：结束时间必须晚于开始时间");
        }

        // 容量口径：允许时间重叠，只要未超过房间容量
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

        // 构建预约实体（status 使用中文：预约中/已取消/已结束）
        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setRoomId(roomId);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setStatus("预约中");
        booking.setCreateTime(LocalDateTime.now());

        // 插入数据库
        bookingMapper.insert(booking);
        // 写入操作日志
        String username = userService.findById(userId).getUsername();
        operationLogService.logBookingCreated(userId, username, room.getName(), startTime, endTime);
        return booking;
    }

    /**
     * 刷新已过期预约状态并释放座位（内部方法）
     */
    @Transactional
    protected void refreshExpiredBookings() {
        LocalDateTime now = LocalDateTime.now();
        List<Booking> expired = bookingMapper.findExpiredPending(now);
        if (expired == null || expired.isEmpty()) {
            return;
        }
        for (Booking b : expired) {
            try {
                bookingMapper.updateStatus(b.getId(), "已结束");
                roomService.increaseUnused(b.getRoomId(), 1);
            } catch (Exception ex) {
                // 容错：单条失败不影响整体刷新
                log.warn("刷新过期预约失败，bookingId={}, roomId={}, err={}", b.getId(), b.getRoomId(), ex.getMessage());
            }
        }
    }

    /**
     * 查询用户自己的预约
     */
    @Override
    public List<Booking> getUserBookings(Long userId) {
        // 查询前刷新过期预约状态
        refreshExpiredBookings();
        return bookingMapper.findByUserId(userId);
    }

    /**
     * 取消预约（仅限本人且状态为预约中）
     */
    @Override
    @Transactional
    public void cancelBooking(Long bookingId, Long userId) {
        Booking booking = bookingMapper.findById(bookingId);
        if (booking == null) {
            throw new RuntimeException("预约不存在");
        }
        if (!booking.getUserId().equals(userId)) {
            throw new RuntimeException("无权限取消该预约");
        }
        if (!"预约中".equals(booking.getStatus())) {
            throw new RuntimeException("仅能取消预约中记录");
        }

        // 更新状态并释放座位
        bookingMapper.updateStatus(bookingId, "已取消");
        roomService.increaseUnused(booking.getRoomId(), 1);

        // 日志
        String username = userService.findById(userId).getUsername();
        Room room = roomService.getRoomById(booking.getRoomId());
        String roomName = room != null ? room.getName() : String.valueOf(booking.getRoomId());
        operationLogService.logBookingCanceled(userId, username, roomName);
    }

    /**
     * 管理员查询所有预约
     */
    @Override
    public List<Booking> getAllBookings() {
        refreshExpiredBookings();
        return bookingMapper.findAll();
    }
}
