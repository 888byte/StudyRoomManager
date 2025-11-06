package com.room.studyroommanager.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 统计服务接口
 * 计算房间使用率（按预约时间段聚合）。
 */
public interface StatisticsService {

    /**
     * 计算房间使用率
     * 使用口径：区间内预约时长（分钟） / 区间内营业分钟数（每天 08:00-22:00）
     * @param start 起始日期（若为空，默认最近7天）
     * @param end 结束日期（若为空，默认最近7天）
     * @return 每个房间的使用率结果集合
     */
    List<Map<String, Object>> calcRoomUsage(LocalDate start, LocalDate end);
}
