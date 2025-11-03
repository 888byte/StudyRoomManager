package com.room.studyroommanager.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.room.studyroommanager.entity.OperationLog;
import com.room.studyroommanager.mapper.OperationLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 操作日志服务类
 * 提供日志记录、查询和管理功能
 * 
 * @author StudyRoomManager
 * @since 2024-11-03
 */
@Slf4j
@Service
public class OperationLogService extends ServiceImpl<OperationLogMapper, OperationLog> implements IService<OperationLog> {

    @Autowired
    private OperationLogMapper operationLogMapper;

    /**
     * 异步记录操作日志
     * 
     * @param userId 操作用户ID
     * @param action 操作类型
     * @param detail 操作详情
     */
    @Async
    @Transactional
    public void recordLog(Long userId, String action, String detail) {
        try {
            OperationLog operationLog = new OperationLog(userId, action, detail);
            operationLogMapper.insert(operationLog);
            log.info("记录操作日志: 用户ID={}, 操作={}, 详情={}", userId, action, detail);
        } catch (Exception e) {
            log.error("记录操作日志失败: 用户ID={}, 操作={}, 详情={}", userId, action, detail, e);
        }
    }

    /**
     * 同步记录操作日志（用于重要操作）
     * 
     * @param userId 操作用户ID
     * @param action 操作类型
     * @param detail 操作详情
     * @return 是否记录成功
     */
    @Transactional
    public boolean recordLogSync(Long userId, String action, String detail) {
        try {
            OperationLog operationLog = new OperationLog(userId, action, detail);
            int result = operationLogMapper.insert(operationLog);
            log.info("同步记录操作日志: 用户ID={}, 操作={}, 详情={}", userId, action, detail);
            return result > 0;
        } catch (Exception e) {
            log.error("同步记录操作日志失败: 用户ID={}, 操作={}, 详情={}", userId, action, detail, e);
            return false;
        }
    }

    /**
     * 分页查询操作日志
     * 
     * @param current 当前页
     * @param size 每页大小
     * @param userId 用户ID（可选）
     * @param action 操作类型（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 分页日志数据
     */
    public Page<OperationLog> getLogPage(long current, long size, Long userId, String action, 
                                       LocalDateTime startTime, LocalDateTime endTime) {
        Page<OperationLog> page = new Page<>(current, size);
        return operationLogMapper.selectLogPage(page, userId, action, startTime, endTime);
    }

    /**
     * 根据用户ID查询操作日志
     * 
     * @param userId 用户ID
     * @return 用户操作日志列表
     */
    public List<OperationLog> getLogsByUserId(Long userId) {
        return operationLogMapper.selectByUserId(userId);
    }

    /**
     * 根据操作类型查询日志
     * 
     * @param action 操作类型
     * @return 操作日志列表
     */
    public List<OperationLog> getLogsByAction(String action) {
        return operationLogMapper.selectByAction(action);
    }

    /**
     * 查询指定时间范围内的日志
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 日志列表
     */
    public List<OperationLog> getLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return operationLogMapper.selectByTimeRange(startTime, endTime);
    }

    /**
     * 统计各操作类型的数量
     * 
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 操作类型统计结果
     */
    public List<Map<String, Object>> getActionStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        return operationLogMapper.countByAction(startTime, endTime);
    }

    /**
     * 统计各用户的操作数量
     * 
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 用户操作统计结果
     */
    public List<Map<String, Object>> getUserStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        return operationLogMapper.countByUser(startTime, endTime);
    }

    /**
     * 统计每日操作数量
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 每日操作统计
     */
    public List<Map<String, Object>> getDailyStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        return operationLogMapper.countByDate(startTime, endTime);
    }

    /**
     * 获取最近的操作日志
     * 
     * @param limit 限制数量
     * @return 最近的日志列表
     */
    public List<OperationLog> getRecentLogs(int limit) {
        return operationLogMapper.selectRecent(limit);
    }

    /**
     * 清理过期日志
     * 
     * @param beforeTime 清理此时间之前的日志
     * @return 清理的记录数
     */
    @Transactional
    public int cleanExpiredLogs(LocalDateTime beforeTime) {
        try {
            int deletedCount = operationLogMapper.deleteBeforeTime(beforeTime);
            log.info("清理过期日志完成，删除记录数: {}", deletedCount);
            
            // 记录清理操作
            recordLog(null, OperationLog.ActionType.ADMIN_VIEW_LOGS, 
                     String.format("清理了%s之前的%d条过期日志", beforeTime, deletedCount));
            
            return deletedCount;
        } catch (Exception e) {
            log.error("清理过期日志失败", e);
            return 0;
        }
    }

    /**
     * 记录用户登录日志
     * 
     * @param userId 用户ID
     * @param username 用户名
     * @param ip IP地址
     */
    public void recordLoginLog(Long userId, String username, String ip) {
        String detail = String.format("用户 %s 从 IP %s 登录系统", username, ip);
        recordLog(userId, OperationLog.ActionType.USER_LOGIN, detail);
    }

    /**
     * 记录用户登出日志
     * 
     * @param userId 用户ID
     * @param username 用户名
     */
    public void recordLogoutLog(Long userId, String username) {
        String detail = String.format("用户 %s 登出系统", username);
        recordLog(userId, OperationLog.ActionType.USER_LOGOUT, detail);
    }

    /**
     * 记录预约创建日志
     * 
     * @param userId 用户ID
     * @param roomName 房间名称
     * @param startTime 开始时间
     * @param endTime 结束时间
     */
    public void recordBookingCreateLog(Long userId, String roomName, LocalDateTime startTime, LocalDateTime endTime) {
        String detail = String.format("用户预约了自习室 %s，时间：%s 至 %s", 
                                     roomName, startTime, endTime);
        recordLog(userId, OperationLog.ActionType.CREATE_BOOKING, detail);
    }

    /**
     * 记录预约取消日志
     * 
     * @param userId 用户ID
     * @param roomName 房间名称
     * @param startTime 开始时间
     * @param endTime 结束时间
     */
    public void recordBookingCancelLog(Long userId, String roomName, LocalDateTime startTime, LocalDateTime endTime) {
        String detail = String.format("用户取消了自习室 %s 的预约，原定时间：%s 至 %s", 
                                     roomName, startTime, endTime);
        recordLog(userId, OperationLog.ActionType.CANCEL_BOOKING, detail);
    }

    /**
     * 记录房间管理日志
     * 
     * @param userId 管理员用户ID
     * @param action 操作类型
     * @param roomName 房间名称
     * @param detail 操作详情
     */
    public void recordRoomManageLog(Long userId, String action, String roomName, String detail) {
        String logDetail = String.format("管理员对自习室 %s 执行了 %s 操作：%s", roomName, action, detail);
        recordLog(userId, action, logDetail);
    }

    /**
     * 批量记录日志
     * 
     * @param logs 日志列表
     * @return 成功记录的数量
     */
    @Transactional
    public int batchRecordLogs(List<OperationLog> logs) {
        try {
            int successCount = 0;
            for (OperationLog log : logs) {
                if (log.getTime() == null) {
                    log.setTime(LocalDateTime.now());
                }
                int result = operationLogMapper.insert(log);
                if (result > 0) {
                    successCount++;
                }
            }
            log.info("批量记录日志完成，成功记录 {} 条", successCount);
            return successCount;
        } catch (Exception e) {
            log.error("批量记录日志失败", e);
            return 0;
        }
    }
}