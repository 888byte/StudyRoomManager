package com.room.studyroommanager.controller;

import com.room.studyroommanager.common.Result;
import com.room.studyroommanager.entity.OperationLog;
import com.room.studyroommanager.service.OperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 日志接口控制器
 * 管理员查看操作日志
 */
@RestController
@RequestMapping("/logs")
@RequiredArgsConstructor
@Tag(name = "日志模块", description = "操作日志浏览")
public class LogController {

    private final OperationLogService operationLogService;

    /**
     * 管理员查看日志（GET /api/logs）
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "管理员查看操作日志", description = "按时间倒序返回日志列表")
    public Result<List<OperationLog>> listLogs() {
        List<OperationLog> logs = operationLogService.listAll();
        return Result.success(logs);
    }
}

