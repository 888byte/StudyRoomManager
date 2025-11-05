package com.room.studyroommanager.controller;

import com.room.studyroommanager.common.Result;
import com.room.studyroommanager.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 统计接口控制器
 * 提供房间使用率统计接口
 */
@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
@Tag(name = "统计模块", description = "房间使用率统计")
public class StatisticsController {

    private final StatisticsService statisticsService;

    /**
     * 获取房间使用率（GET /api/statistics/room-usage）
     * 可选查询参数：start, end（yyyy-MM-dd），默认最近7天
     */
    @GetMapping("/room-usage")
    @Operation(summary = "房间使用率统计", description = "返回指定时间段内各房间的使用率")
    public Result<List<Map<String, Object>>> roomUsage(
            @Parameter(description = "开始日期，格式yyyy-MM-dd")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate start,
            @Parameter(description = "结束日期，格式yyyy-MM-dd")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        List<Map<String, Object>> data = statisticsService.calcRoomUsage(start, end);
        return Result.success(data);
    }
}

