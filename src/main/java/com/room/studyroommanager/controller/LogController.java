package com.room.studyroommanager.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.room.studyroommanager.common.Result;
import com.room.studyroommanager.entity.OperationLog;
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
 * 日志管理控制器
 * 提供操作日志的查询和管理功能
 * 
 * @author StudyRoomManager
 * @since 2024-11-03
 */
@Slf4j
@RestController
@RequestMapping("/api/logs")
@Tag(name = "日志管理", description = "操作日志查询和管理相关接口")
public class LogController {

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 分页查询操作日志
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "分页查询日志", description = "管理员查看系统操作日志记录")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "403", description = "权限不足"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<IPage<OperationLog>> getLogs(
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") int page,
            
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") int size,
            
            @Parameter(description = "用户ID")
            @RequestParam(required = false) Long userId,
            
            @Parameter(description = "操作类型")
            @RequestParam(required = false) String action,
            
            @Parameter(description = "开始时间", example = "2024-11-01 00:00:00")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            
            @Parameter(description = "结束时间", example = "2024-11-30 23:59:59")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        try {
            Page<OperationLog> logs = operationLogService.getLogPage(page, size, userId, action, startTime, endTime);
            
            // 记录管理员查看日志的操作
            operationLogService.recordLog(null, "ADMIN_VIEW_LOGS", 
                                        "管理员查看操作日志");
            
            return Result.success(logs);
        } catch (Exception e) {
            log.error("查询操作日志失败", e);
            return Result.error("查询日志失败");
        }
    }

    /**
     * 根据用户ID查询日志
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "查询用户日志", description = "查询指定用户的操作日志")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "403", description = "权限不足"),
            @ApiResponse(responseCode = "404", description = "用户不存在"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<IPage<OperationLog>> getUserLogs(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId,
            
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") int page,
            
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") int size,
            
            @Parameter(description = "开始时间")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            
            @Parameter(description = "结束时间")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        try {
            List<OperationLog> logs = operationLogService.getLogsByUserId(userId);
            
            // 手动分页处理
            int start = (int) ((page - 1) * size);
            int end = Math.min(start + (int) size, logs.size());
            List<OperationLog> pagedLogs = logs.subList(start, end);
            
            // 构建分页结果
            Page<OperationLog> result = new Page<>(page, size);
            result.setRecords(pagedLogs);
            result.setTotal(logs.size());
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询用户日志失败，用户ID: {}", userId, e);
            return Result.error("查询用户日志失败");
        }
    }

    /**
     * 根据操作类型查询日志
     */
    @GetMapping("/action/{action}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "查询操作类型日志", description = "查询指定操作类型的日志记录")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "403", description = "权限不足"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<IPage<OperationLog>> getActionLogs(
            @Parameter(description = "操作类型", required = true)
            @PathVariable String action,
            
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") int page,
            
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") int size,
            
            @Parameter(description = "开始时间")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            
            @Parameter(description = "结束时间")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        try {
            List<OperationLog> logs = operationLogService.getLogsByAction(action);
            
            // 手动分页处理
            int start = (int) ((page - 1) * size);
            int end = Math.min(start + (int) size, logs.size());
            List<OperationLog> pagedLogs = logs.subList(start, end);
            
            // 构建分页结果
            Page<OperationLog> result = new Page<>(page, size);
            result.setRecords(pagedLogs);
            result.setTotal(logs.size());
            
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询操作类型日志失败，操作类型: {}", action, e);
            return Result.error("查询操作日志失败");
        }
    }

    /**
     * 获取最近的操作日志
     */
    @GetMapping("/recent")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "最近日志", description = "获取最近的操作日志记录")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "403", description = "权限不足"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<List<OperationLog>> getRecentLogs(
            @Parameter(description = "返回数量", example = "20")
            @RequestParam(defaultValue = "20") int limit) {
        
        try {
            List<OperationLog> recentLogs = operationLogService.getRecentLogs(limit);
            return Result.success(recentLogs);
        } catch (Exception e) {
            log.error("获取最近日志失败", e);
            return Result.error("获取最近日志失败");
        }
    }

    /**
     * 获取日志统计信息
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "日志统计", description = "获取日志统计信息")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "统计成功"),
            @ApiResponse(responseCode = "403", description = "权限不足"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<Map<String, Object>> getLogStatistics(
            @Parameter(description = "开始时间")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            
            @Parameter(description = "结束时间")
            @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        
        try {
            // 获取操作类型统计
            List<Map<String, Object>> actionStats = 
                operationLogService.getActionStatistics(startTime, endTime);
            
            // 获取用户操作统计
            List<Map<String, Object>> userStats = 
                operationLogService.getUserStatistics(startTime, endTime);
            
            // 获取每日统计
            List<Map<String, Object>> dailyStats = 
                operationLogService.getDailyStatistics(startTime, endTime);
            
            Map<String, Object> statistics = Map.of(
                "actionStatistics", actionStats,
                "userStatistics", userStats,
                "dailyStatistics", dailyStats,
                "timestamp", LocalDateTime.now()
            );
            
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("获取日志统计失败", e);
            return Result.error("获取日志统计失败");
        }
    }

    /**
     * 清理过期日志
     */
    @DeleteMapping("/cleanup")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "清理过期日志", description = "清理指定时间之前的日志记录")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "清理成功"),
            @ApiResponse(responseCode = "403", description = "权限不足"),
            @ApiResponse(responseCode = "400", description = "参数错误"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<String> cleanupExpiredLogs(
            @Parameter(description = "清理时间点", required = true, example = "2024-10-01 00:00:00")
            @RequestParam 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime beforeTime) {
        
        try {
            if (beforeTime.isAfter(LocalDateTime.now().minusDays(7))) {
                return Result.error("不能清理7天内的日志");
            }
            
            int deletedCount = operationLogService.cleanExpiredLogs(beforeTime);
            
            // 记录清理日志的操作
            operationLogService.recordLog(null, "ADMIN_CLEANUP_LOGS", 
                                        String.format("管理员清理过期日志，清理数量: %d", deletedCount));
            
            return Result.success(String.format("成功清理 %d 条过期日志", deletedCount));
        } catch (Exception e) {
            log.error("清理过期日志失败", e);
            return Result.error("清理过期日志失败");
        }
    }

    /**
     * 导出日志数据
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "导出日志", description = "导出指定条件的日志数据")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "导出成功"),
            @ApiResponse(responseCode = "403", description = "权限不足"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<List<OperationLog>> exportLogs(
            @Parameter(description = "用户ID")
            @RequestParam(required = false) Long userId,
            
            @Parameter(description = "操作类型")
            @RequestParam(required = false) String action,
            
            @Parameter(description = "开始时间", required = true)
            @RequestParam 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            
            @Parameter(description = "结束时间", required = true)
            @RequestParam 
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            
            @Parameter(description = "最大导出数量", example = "1000")
            @RequestParam(defaultValue = "1000") int maxCount) {
        
        try {
            // 限制导出数量，防止数据过大
            if (maxCount > 5000) {
                maxCount = 5000;
            }
            
            Page<OperationLog> pageParam = new Page<>(1, maxCount);
            Page<OperationLog> logs = operationLogService.getLogPage(1, maxCount, userId, action, startTime, endTime);
            
            // 记录导出日志的操作
            operationLogService.recordLog(null, "ADMIN_EXPORT_LOGS", 
                                        String.format("管理员导出日志，导出数量: %d", logs.getRecords().size()));
            
            return Result.success(logs.getRecords());
        } catch (Exception e) {
            log.error("导出日志失败", e);
            return Result.error("导出日志失败");
        }
    }

    /**
     * 获取日志详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "日志详情", description = "获取指定日志的详细信息")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "403", description = "权限不足"),
            @ApiResponse(responseCode = "404", description = "日志不存在"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<OperationLog> getLogDetail(
            @Parameter(description = "日志ID", required = true)
            @PathVariable Long id) {
        
        try {
            OperationLog log = operationLogService.getById(id);
            if (log == null) {
                return Result.error("日志记录不存在");
            }
            
            return Result.success(log);
        } catch (Exception e) {
            log.error("获取日志详情失败，日志ID: {}", id, e);
            return Result.error("获取日志详情失败");
        }
    }
}