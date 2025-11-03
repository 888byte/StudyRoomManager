package com.room.studyroommanager.controller;

import com.room.studyroommanager.common.Result;
import com.room.studyroommanager.entity.Booking;
import com.room.studyroommanager.entity.Room;
import com.room.studyroommanager.service.BookingService;
import com.room.studyroommanager.service.RoomService;
import com.room.studyroommanager.service.OperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 预约管理控制器
 * 处理预约相关的HTTP请求
 * 
 * @author StudyRoomManager
 * @since 2024-11-03
 */
@Slf4j
@RestController
@RequestMapping("/api/booking")
@RequiredArgsConstructor
@Validated
@Tag(name = "预约管理", description = "自习室预约相关接口")
public class BookingController {

    private final BookingService bookingService;
    
    @Autowired
    private OperationLogService operationLogService;
    
    @Autowired
    private RoomService roomService;

    /**
     * 学生预约房间
     * 
     * @param bookingRequest 预约请求参数
     * @param userId 用户ID（从JWT Token中解析）
     * @return 预约结果
     */
    @PostMapping
    @Operation(summary = "创建预约", description = "学生预约自习室，系统会自动检测时间冲突")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "预约成功"),
            @ApiResponse(responseCode = "400", description = "请求参数错误或时间冲突"),
            @ApiResponse(responseCode = "401", description = "未授权或Token无效"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<Map<String, Object>> createBooking(
            @Parameter(description = "预约信息", required = true)
            @Valid @RequestBody BookingRequest bookingRequest,
            @Parameter(description = "用户ID", hidden = true)
            @RequestAttribute("userId") Long userId) {

        log.info("收到预约请求，用户ID: {}, 房间ID: {}, 开始时间: {}, 结束时间: {}",
                userId, bookingRequest.getRoomId(), bookingRequest.getStartTime(), bookingRequest.getEndTime());

        try {
            Booking booking = bookingService.createBooking(
                    userId,
                    bookingRequest.getRoomId(),
                    bookingRequest.getStartTime(),
                    bookingRequest.getEndTime()
            );

            // 获取房间信息用于日志记录
            Room room = roomService.getRoomById(bookingRequest.getRoomId());
            String roomName = room != null ? room.getName() : "未知房间";

            // 记录预约创建日志
            operationLogService.recordBookingCreateLog(userId, roomName, 
                    bookingRequest.getStartTime(), bookingRequest.getEndTime());

            Map<String, Object> data = convertBookingToMap(booking);
            log.info("预约创建成功，预约ID: {}", booking.getId());
            return Result.success("预约成功", data);

        } catch (RuntimeException e) {
            // 记录预约创建失败日志
            operationLogService.recordLog(userId, "BOOKING_CREATE_FAILED", 
                String.format("用户预约失败，房间ID: %d, 错误: %s", 
                    bookingRequest.getRoomId(), e.getMessage()));
            
            log.error("预约创建失败，用户ID: {}, 错误信息: {}", userId, e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 学生查看我的预约
     * 
     * @param userId 用户ID（从JWT Token中解析）
     * @return 用户的预约列表
     */
    @GetMapping("/my")
    @Operation(summary = "查看我的预约", description = "学生查看自己的所有预约记录")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "401", description = "未授权或Token无效")
    })
    public Result<List<Map<String, Object>>> getMyBookings(
            @Parameter(description = "用户ID", hidden = true)
            @RequestAttribute("userId") Long userId) {

        log.info("查询用户预约列表，用户ID: {}", userId);

        try {
            List<Booking> bookings = bookingService.getUserBookings(userId);
            List<Map<String, Object>> data = bookings.stream()
                    .map(this::convertBookingToMap)
                    .toList();

            log.info("查询用户预约列表成功，用户ID: {}, 预约数量: {}", userId, data.size());
            return Result.success("查询成功", data);

        } catch (Exception e) {
            log.error("查询用户预约列表失败，用户ID: {}, 错误信息: {}", userId, e.getMessage());
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 取消预约
     * 
     * @param bookingId 预约ID
     * @param userId 用户ID（从JWT Token中解析）
     * @return 取消结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "取消预约", description = "学生取消自己的预约")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "取消成功"),
            @ApiResponse(responseCode = "400", description = "请求参数错误或预约状态不允许取消"),
            @ApiResponse(responseCode = "401", description = "未授权或Token无效"),
            @ApiResponse(responseCode = "403", description = "无权限取消此预约"),
            @ApiResponse(responseCode = "404", description = "预约不存在")
    })
    public Result<String> cancelBooking(
            @Parameter(description = "预约ID", required = true)
            @PathVariable("id") Long bookingId,
            @Parameter(description = "用户ID", hidden = true)
            @RequestAttribute("userId") Long userId) {

        log.info("收到取消预约请求，预约ID: {}, 用户ID: {}", bookingId, userId);

        try {
            // 获取预约信息用于日志记录
            Booking booking = bookingService.getBookingById(bookingId);
            Room room = null;
            String roomName = "未知房间";
            if (booking != null) {
                room = roomService.getRoomById(booking.getRoomId());
                roomName = room != null ? room.getName() : "未知房间";
            }

            bookingService.cancelBooking(bookingId, userId);
            
            // 记录预约取消日志
            if (booking != null) {
                operationLogService.recordBookingCancelLog(userId, roomName, 
                        booking.getStartTime(), booking.getEndTime());
            } else {
                operationLogService.recordLog(userId, "BOOKING_CANCEL", 
                    String.format("用户取消预约，预约ID: %d", bookingId));
            }
            
            log.info("预约取消成功，预约ID: {}", bookingId);
            return Result.success("预约已取消");
        } catch (RuntimeException e) {
            // 记录预约取消失败日志
            operationLogService.recordLog(userId, "BOOKING_CANCEL_FAILED", 
                String.format("用户取消预约失败，预约ID: %d, 错误: %s", bookingId, e.getMessage()));
            
            log.error("预约取消失败，预约ID: {}, 错误信息: {}", bookingId, e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员查看所有预约
     * 
     * @return 所有预约列表
     */
    @GetMapping("/list")
    @Operation(summary = "查看所有预约", description = "管理员查看系统中的所有预约记录")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "401", description = "未授权或Token无效"),
            @ApiResponse(responseCode = "403", description = "权限不足，需要管理员权限")
    })
    public Result<List<Map<String, Object>>> getAllBookings() {

        log.info("查询所有预约列表（管理员操作）");

        try {
            List<Booking> bookings = bookingService.getAllBookings();
            List<Map<String, Object>> data = bookings.stream()
                    .map(this::convertBookingToMap)
                    .toList();

            log.info("查询所有预约列表成功，预约数量: {}", data.size());
            return Result.success("查询成功", data);

        } catch (Exception e) {
            log.error("查询所有预约列表失败，错误信息: {}", e.getMessage());
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    // 按用户、取消、管理员列表四个接口已实现；按房间查询接口不在本阶段要求范围，移除。

    /**
     * 将Booking实体转换为Map格式
     * 
     * @param booking 预约实体
     * @return Map格式的预约信息
     */
    private Map<String, Object> convertBookingToMap(Booking booking) {
        Map<String, Object> map = new HashMap<>();
        // 严格按数据库字段输出
        map.put("id", booking.getId());
        map.put("user_id", booking.getUserId());
        map.put("room_id", booking.getRoomId());
        map.put("start_time", booking.getStartTime());
        map.put("end_time", booking.getEndTime());
        map.put("status", booking.getStatus());
        map.put("create_time", booking.getCreateTime());
        return map;
    }

    /**
     * 预约请求DTO
     */
    public static class BookingRequest {

        @NotNull(message = "房间ID不能为空")
        private Long roomId;

        @NotNull(message = "开始时间不能为空")
        @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime startTime;

        @NotNull(message = "结束时间不能为空")
        @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime endTime;

        // Getters and Setters
        public Long getRoomId() {
            return roomId;
        }

        public void setRoomId(Long roomId) {
            this.roomId = roomId;
        }

        public LocalDateTime getStartTime() {
            return startTime;
        }

        public void setStartTime(LocalDateTime startTime) {
            this.startTime = startTime;
        }

        public LocalDateTime getEndTime() {
            return endTime;
        }

        public void setEndTime(LocalDateTime endTime) {
            this.endTime = endTime;
        }
    }
}
