package com.room.studyroommanager.service;

import com.room.studyroommanager.entity.OperationLog;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志服务接口
 * 定义日志写入与查询能力。
 */
public interface OperationLogService {

    /**
     * 写入操作日志
     * @param userId 操作者ID
     * @param action 操作行为
     * @param detail 详细内容
     */
    void log(Long userId, String action, String detail);

    /**
     * 记录管理员新增自习室
     * @param adminUserId 管理员ID
     * @param roomName 自习室名称
     */
    void logRoomCreated(Long adminUserId, String roomName);

    /**
     * 记录学生创建预约
     */
    void logBookingCreated(Long userId, String username, String roomName,
                           LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 记录学生取消预约
     */
    void logBookingCanceled(Long userId, String username, String roomName);

    /**
     * 查询全部日志（管理员）
     * @return 日志列表
     */
    List<OperationLog> listAll();
}
