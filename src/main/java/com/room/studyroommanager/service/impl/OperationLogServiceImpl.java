package com.room.studyroommanager.service.impl;

import com.room.studyroommanager.entity.OperationLog;
import com.room.studyroommanager.mapper.OperationLogMapper;
import com.room.studyroommanager.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 操作日志服务实现类
 * 实现日志写入与查询。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogMapper operationLogMapper;

    /**
     * 写入操作日志
     */
    @Override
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
     */
    @Override
    public void logRoomCreated(Long adminUserId, String roomName) {
        String detail = String.format("管理员创建了自习室 %s", roomName);
        log(adminUserId, "新增自习室", detail);
    }

    /**
     * 记录学生创建预约
     */
    @Override
    public void logBookingCreated(Long userId, String username, String roomName,
                                  LocalDateTime startTime, LocalDateTime endTime) {
        String detail = String.format("学生 %s 预约了 %s %s",
                username, roomName, formatDateTimeRange(startTime, endTime));
        log(userId, "预约", detail);
    }

    /**
     * 记录学生取消预约
     */
    @Override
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
     */
    @Override
    public List<OperationLog> listAll() {
        return operationLogMapper.findAllOrderByTimeDesc();
    }
}
