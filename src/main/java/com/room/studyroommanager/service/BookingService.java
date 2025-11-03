package com.room.studyroommanager.service;

import com.room.studyroommanager.entity.Booking;
import com.room.studyroommanager.mapper.BookingMapper;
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

        // 冲突检测：同一房间，时间段重叠禁止预约
        int conflicts = bookingMapper.countConflicts(roomId, startTime, endTime);
        if (conflicts > 0) {
            throw new RuntimeException("预约失败：该时间段已被占用");
        }

        // 构建预约实体（status 直接存储为字符串，与数据库一致）
        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setRoomId(roomId);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setStatus(Booking.BookingStatus.PENDING.name());
        booking.setCreateTime(LocalDateTime.now());

        // 插入数据库
        bookingMapper.insert(booking);
        return booking;
    }

    /**
     * 查询用户自己的预约
     */
    public List<Booking> getUserBookings(Long userId) {
        return bookingMapper.findByUserId(userId);
    }

    /**
     * 根据ID查询预约
     */
    public Booking getBookingById(Long bookingId) {
        return bookingMapper.findById(bookingId);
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
        if (!Booking.BookingStatus.PENDING.name().equals(booking.getStatus())) {
            throw new RuntimeException("仅能取消预约中记录");
        }

        bookingMapper.updateStatus(bookingId, Booking.BookingStatus.CANCELLED.name());
    }

    /**
     * 管理员查询所有预约
     */
    public List<Booking> getAllBookings() {
        return bookingMapper.findAll();
    }
}

