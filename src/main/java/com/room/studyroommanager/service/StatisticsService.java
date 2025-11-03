package com.room.studyroommanager.service;

import com.room.studyroommanager.mapper.BookingMapper;
import com.room.studyroommanager.mapper.RoomMapper;
import com.room.studyroommanager.mapper.OperationLogMapper;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 统计服务类
 * 提供各种数据统计功能
 * 
 * @author StudyRoomManager
 * @since 2024-11-03
 */
@Service
public class StatisticsService {

    @Autowired
    private BookingMapper bookingMapper;
    
    @Autowired
    private RoomMapper roomMapper;
    
    @Autowired
    private OperationLogMapper operationLogMapper;

    /**
     * 房间使用率统计结果
     */
    @Data
    public static class RoomUsageStatistics {
        private Long roomId;
        private String roomName;
        private String location;
        private Integer capacity;
        private Integer totalBookings;        // 总预约次数
        private Integer completedBookings;    // 已完成预约次数
        private Integer canceledBookings;     // 已取消预约次数
        private Double usageRate;            // 使用率（已完成/总预约）
        private Double bookingRate;          // 预约率（总预约/可预约时段）
        private Long totalBookingHours;      // 总预约时长（小时）
        private Long actualUsageHours;       // 实际使用时长（小时）
    }

    /**
     * 系统整体统计结果
     */
    @Data
    public static class SystemStatistics {
        private Integer totalRooms;          // 总房间数
        private Integer availableRooms;      // 可用房间数
        private Integer totalBookings;       // 总预约数
        private Integer activeBookings;      // 进行中预约数
        private Integer totalUsers;          // 总用户数
        private Double systemUsageRate;      // 系统整体使用率
        private List<Map<String, Object>> dailyBookings;  // 每日预约统计
        private List<Map<String, Object>> actionStats;    // 操作统计
    }

    /**
     * 获取房间使用率统计
     * 
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 房间使用率统计列表
     */
    public List<RoomUsageStatistics> getRoomUsageStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        List<RoomUsageStatistics> result = new ArrayList<>();
        
        // 获取所有房间
        List<Map<String, Object>> rooms = roomMapper.selectMaps(null);
        
        for (Map<String, Object> room : rooms) {
            Long roomId = (Long) room.get("id");
            String roomName = (String) room.get("name");
            String location = (String) room.get("location");
            Integer capacity = (Integer) room.get("capacity");
            
            RoomUsageStatistics stats = new RoomUsageStatistics();
            stats.setRoomId(roomId);
            stats.setRoomName(roomName);
            stats.setLocation(location);
            stats.setCapacity(capacity);
            
            // 统计该房间的预约情况
            Map<String, Object> bookingStats = getBookingStatsByRoom(roomId, startTime, endTime);
            
            stats.setTotalBookings((Integer) bookingStats.get("totalBookings"));
            stats.setCompletedBookings((Integer) bookingStats.get("completedBookings"));
            stats.setCanceledBookings((Integer) bookingStats.get("canceledBookings"));
            stats.setTotalBookingHours((Long) bookingStats.get("totalBookingHours"));
            stats.setActualUsageHours((Long) bookingStats.get("actualUsageHours"));
            
            // 计算使用率
            if (stats.getTotalBookings() > 0) {
                stats.setUsageRate((double) stats.getCompletedBookings() / stats.getTotalBookings() * 100);
            } else {
                stats.setUsageRate(0.0);
            }
            
            // 计算预约率（简化计算：假设每天可预约12小时，按天数计算）
            if (startTime != null && endTime != null) {
                long days = java.time.Duration.between(startTime, endTime).toDays();
                long availableHours = days * 12; // 假设每天12小时可预约
                if (availableHours > 0) {
                    stats.setBookingRate((double) stats.getTotalBookingHours() / availableHours * 100);
                } else {
                    stats.setBookingRate(0.0);
                }
            } else {
                stats.setBookingRate(0.0);
            }
            
            result.add(stats);
        }
        
        // 按使用率降序排序
        result.sort((a, b) -> Double.compare(b.getUsageRate(), a.getUsageRate()));
        
        return result;
    }

    /**
     * 获取指定房间的预约统计
     * 
     * @param roomId 房间ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 预约统计数据
     */
    private Map<String, Object> getBookingStatsByRoom(Long roomId, LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Object> result = new HashMap<>();
        
        // 构建查询条件
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ");
        sql.append("COUNT(*) as total_bookings, ");
        sql.append("SUM(CASE WHEN status = '已结束' THEN 1 ELSE 0 END) as completed_bookings, ");
        sql.append("SUM(CASE WHEN status = '已取消' THEN 1 ELSE 0 END) as canceled_bookings, ");
        sql.append("SUM(TIMESTAMPDIFF(HOUR, start_time, end_time)) as total_booking_hours, ");
        sql.append("SUM(CASE WHEN status = '已结束' THEN TIMESTAMPDIFF(HOUR, start_time, end_time) ELSE 0 END) as actual_usage_hours ");
        sql.append("FROM booking WHERE room_id = ").append(roomId);
        
        if (startTime != null) {
            sql.append(" AND start_time >= '").append(startTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("'");
        }
        if (endTime != null) {
            sql.append(" AND end_time <= '").append(endTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("'");
        }
        
        List<Map<String, Object>> queryResult = bookingMapper.selectMaps(null);
        
        if (!queryResult.isEmpty()) {
            Map<String, Object> row = queryResult.get(0);
            result.put("totalBookings", row.get("total_bookings") != null ? ((Number) row.get("total_bookings")).intValue() : 0);
            result.put("completedBookings", row.get("completed_bookings") != null ? ((Number) row.get("completed_bookings")).intValue() : 0);
            result.put("canceledBookings", row.get("canceled_bookings") != null ? ((Number) row.get("canceled_bookings")).intValue() : 0);
            result.put("totalBookingHours", row.get("total_booking_hours") != null ? ((Number) row.get("total_booking_hours")).longValue() : 0L);
            result.put("actualUsageHours", row.get("actual_usage_hours") != null ? ((Number) row.get("actual_usage_hours")).longValue() : 0L);
        } else {
            result.put("totalBookings", 0);
            result.put("completedBookings", 0);
            result.put("canceledBookings", 0);
            result.put("totalBookingHours", 0L);
            result.put("actualUsageHours", 0L);
        }
        
        return result;
    }

    /**
     * 获取系统整体统计
     * 
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 系统统计数据
     */
    public SystemStatistics getSystemStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        SystemStatistics stats = new SystemStatistics();
        
        // 房间统计
        stats.setTotalRooms(Math.toIntExact(roomMapper.selectCount(null)));
        stats.setAvailableRooms(roomMapper.selectMaps(null).size()); // 简化统计
        
        // 预约统计
        stats.setTotalBookings(Math.toIntExact(bookingMapper.selectCount(null)));
        stats.setActiveBookings(bookingMapper.selectMaps(null).size()); // 简化统计
        
        // 用户统计（需要UserMapper，这里简化处理）
        stats.setTotalUsers(100); // 占位值
        
        // 系统使用率（简化计算）
        if (stats.getTotalRooms() > 0) {
            stats.setSystemUsageRate((double) stats.getActiveBookings() / stats.getTotalRooms() * 100);
        } else {
            stats.setSystemUsageRate(0.0);
        }
        
        // 每日预约统计
        if (startTime != null && endTime != null) {
            stats.setDailyBookings(getDailyBookingStats(startTime, endTime));
        }
        
        // 操作统计
        stats.setActionStats(operationLogMapper.countByAction(startTime, endTime));
        
        return stats;
    }

    /**
     * 获取每日预约统计
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 每日预约统计
     */
    private List<Map<String, Object>> getDailyBookingStats(LocalDateTime startTime, LocalDateTime endTime) {
        // 这里应该实现具体的每日统计逻辑
        // 简化处理，返回空列表
        return new ArrayList<>();
    }

    /**
     * 获取热门房间排行
     * 
     * @param limit 限制数量
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 热门房间列表
     */
    public List<Map<String, Object>> getPopularRooms(int limit, LocalDateTime startTime, LocalDateTime endTime) {
        List<RoomUsageStatistics> allStats = getRoomUsageStatistics(startTime, endTime);
        
        return allStats.stream()
                .limit(limit)
                .map(stats -> {
                    Map<String, Object> room = new HashMap<>();
                    room.put("roomId", stats.getRoomId());
                    room.put("roomName", stats.getRoomName());
                    room.put("location", stats.getLocation());
                    room.put("totalBookings", stats.getTotalBookings());
                    room.put("usageRate", stats.getUsageRate());
                    return room;
                })
                .collect(ArrayList::new, (list, item) -> list.add(item), ArrayList::addAll);
    }

    /**
     * 获取用户活跃度统计
     * 
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 用户活跃度统计
     */
    public List<Map<String, Object>> getUserActivityStats(LocalDateTime startTime, LocalDateTime endTime) {
        return operationLogMapper.countByUser(startTime, endTime);
    }
}