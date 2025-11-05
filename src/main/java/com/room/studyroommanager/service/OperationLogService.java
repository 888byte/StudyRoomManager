package com.room.studyroommanager.service;

import com.room.studyroommanager.entity.OperationLog;
import com.room.studyroommanager.mapper.OperationLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 操作日志服务
 * 提供日志写入与查询能力
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogService {

    private final OperationLogMapper operationLogMapper;

    /**
     * 写入操作日志
     * @param userId 操作者ID
     * @param action 操作行为（如：创建预约/取消预约/删除预约）
     * @param detail 详细内容（JSON或文本）
     */
    public void log(Long userId, String action, String detail) {
        OperationLog logRecord = new OperationLog();
        logRecord.setUserId(userId);
        logRecord.setAction(action);
        logRecord.setTime(LocalDateTime.now());
        logRecord.setDetail(detail);
        operationLogMapper.insert(logRecord);
        log.info("操作日志已写入: userId={}, action={}", userId, action);
    }

    /**
     * 记录管理员新增自习室
     * 文案示例：
     * action: "新增自习室"
     * detail: "管理员创建了自习室 A101"
     */
    public void logRoomCreated(Long adminUserId, String roomName) {
        String detail = String.format("管理员创建了自习室 %s", roomName);
        log(adminUserId, "新增自习室", detail);
    }

    /**
     * 记录学生创建预约
     * 文案示例：
     * action: "预约"
     * detail: "学生 张三 预约了 A101 2025-11-02 09:00-11:00"
     */
    public void logBookingCreated(Long userId, String username, String roomName,
                                  LocalDateTime startTime, LocalDateTime endTime) {
        String detail = String.format("学生 %s 预约了 %s %s",
                username, roomName, formatDateTimeRange(startTime, endTime));
        log(userId, "预约", detail);
    }

    /**
     * 记录学生取消预约
     * 文案示例：
     * action: "取消预约"
     * detail: "学生 张三 取消了预约 A101"
     */
    public void logBookingCanceled(Long userId, String username, String roomName) {
        String detail = String.format("学生 %s 取消了预约 %s", username, roomName);
        log(userId, "取消预约", detail);
    }

    // 将时间范围格式化为：yyyy-MM-dd HH:mm-HH:mm
    private String formatDateTimeRange(LocalDateTime start, LocalDateTime end) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        return String.format("%s %s-%s",
                start.format(dateFormatter), start.format(timeFormatter), end.format(timeFormatter));
    }

    /**
     * 查询全部日志（管理员）
     * @return 日志列表
     */
    public List<OperationLog> listAll() {
        return operationLogMapper.findAllOrderByTimeDesc();
    }
}
