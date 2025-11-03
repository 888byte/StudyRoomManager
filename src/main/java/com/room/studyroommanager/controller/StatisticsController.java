package com.room.studyroommanager.controller;

import com.room.studyroommanager.common.Result;
import com.room.studyroommanager.service.StatisticsService;
import com.room.studyroommanager.service.OperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 统计分析控制器
 * 提供各种数据统计和分析接口
 * 
 * @author StudyRoomManager
 * @since 2024-11-03
 */
@Slf4j
@RestController
@RequestMapping("/api/statistics")
@Tag(name = "统计分析", description = "数据统计和分析相关接口")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;
    
    @Autowired
    private OperationLogService operationLogService;

    /**
     * 获取房间使用率统计
     */
    @GetMapping("/room-usage")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "房间使用率统计", description = "获取所有房间的使用率统计数据")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "统计成功"),
            @ApiResponse(responseCode = "403", description = "权限不足"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<List<StatisticsService.RoomUsageStatistics>> getRoomUsageStatistics(
            @Parameter(description = "开始时间", example = "2024-11-01 00:00:00")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            
            @Parameter(description = "结束时间", example = "2024-11-30 23:59:59")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        try {
            List<StatisticsService.RoomUsageStatistics> statistics = 
                statisticsService.getRoomUsageStatistics(startTime, endTime);
            
            // 记录管理员查看统计的日志
            operationLogService.recordLog(null, "ADMIN_VIEW_STATISTICS", 
                                        "管理员查看房间使用率统计");
            
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("获取房间使用率统计失败", e);
            return Result.error("获取统计数据失败");
        }
    }

    /**
     * 获取系统整体统计
     */
    @GetMapping("/system")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "系统整体统计", description = "获取系统整体运营数据统计")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "统计成功"),
            @ApiResponse(responseCode = "403", description = "权限不足"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<StatisticsService.SystemStatistics> getSystemStatistics(
            @Parameter(description = "开始时间")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            
            @Parameter(description = "结束时间")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        try {
            StatisticsService.SystemStatistics statistics = 
                statisticsService.getSystemStatistics(startTime, endTime);
            
            // 记录管理员查看统计的日志
            operationLogService.recordLog(null, "ADMIN_VIEW_STATISTICS", 
                                        "管理员查看系统整体统计");
            
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("获取系统统计失败", e);
            return Result.error("获取系统统计数据失败");
        }
    }

    /**
     * 获取热门房间排行
     */
    @GetMapping("/popular-rooms")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "热门房间排行", description = "获取最受欢迎的房间排行榜")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "403", description = "权限不足"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<List<Map<String, Object>>> getPopularRooms(
            @Parameter(description = "返回数量", example = "10")
            @RequestParam(defaultValue = "10") int limit,
            
            @Parameter(description = "开始时间")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            
            @Parameter(description = "结束时间")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        try {
            List<Map<String, Object>> popularRooms = 
                statisticsService.getPopularRooms(limit, startTime, endTime);
            
            return Result.success(popularRooms);
        } catch (Exception e) {
            log.error("获取热门房间排行失败", e);
            return Result.error("获取热门房间数据失败");
        }
    }

    /**
     * 获取用户活跃度统计
     */
    @GetMapping("/user-activity")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "用户活跃度统计", description = "获取用户活跃度统计数据")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "统计成功"),
            @ApiResponse(responseCode = "403", description = "权限不足"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<List<Map<String, Object>>> getUserActivityStatistics(
            @Parameter(description = "开始时间")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            
            @Parameter(description = "结束时间")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        try {
            List<Map<String, Object>> userActivity = 
                statisticsService.getUserActivityStats(startTime, endTime);
            
            return Result.success(userActivity);
        } catch (Exception e) {
            log.error("获取用户活跃度统计失败", e);
            return Result.error("获取用户活跃度数据失败");
        }
    }

    /**
     * 获取操作类型统计
     */
    @GetMapping("/action-stats")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "操作类型统计", description = "获取各种操作类型的统计数据")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "统计成功"),
            @ApiResponse(responseCode = "403", description = "权限不足"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<List<Map<String, Object>>> getActionStatistics(
            @Parameter(description = "开始时间")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            
            @Parameter(description = "结束时间")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        try {
            List<Map<String, Object>> actionStats = 
                operationLogService.getActionStatistics(startTime, endTime);
            
            return Result.success(actionStats);
        } catch (Exception e) {
            log.error("获取操作统计失败", e);
            return Result.error("获取操作统计数据失败");
        }
    }

    /**
     * 获取每日操作统计
     */
    @GetMapping("/daily-stats")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "每日操作统计", description = "获取每日操作数量统计")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "统计成功"),
            @ApiResponse(responseCode = "403", description = "权限不足"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<List<Map<String, Object>>> getDailyStatistics(
            @Parameter(description = "开始时间", required = true)
            @RequestParam 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            
            @Parameter(description = "结束时间", required = true)
            @RequestParam 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        try {
            List<Map<String, Object>> dailyStats = 
                operationLogService.getDailyStatistics(startTime, endTime);
            
            return Result.success(dailyStats);
        } catch (Exception e) {
            log.error("获取每日统计失败", e);
            return Result.error("获取每日统计数据失败");
        }
    }

    /**
     * 获取实时统计概览
     */
    @GetMapping("/overview")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "实时统计概览", description = "获取系统实时统计概览数据")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "403", description = "权限不足"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<Map<String, Object>> getStatisticsOverview() {
        try {
            // 获取今日统计
            LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
            LocalDateTime todayEnd = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
            
            StatisticsService.SystemStatistics todayStats = 
                statisticsService.getSystemStatistics(todayStart, todayEnd);
            
            // 获取最近操作日志
            List<com.room.studyroommanager.entity.OperationLog> recentLogs = 
                operationLogService.getRecentLogs(10);
            
            Map<String, Object> overview = Map.of(
                "todayStats", todayStats,
                "recentLogs", recentLogs,
                "timestamp", LocalDateTime.now()
            );
            
            return Result.success(overview);
        } catch (Exception e) {
            log.error("获取统计概览失败", e);
            return Result.error("获取统计概览失败");
        }
    }
}