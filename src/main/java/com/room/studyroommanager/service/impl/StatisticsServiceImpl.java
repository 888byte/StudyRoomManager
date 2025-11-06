package com.room.studyroommanager.service.impl;

import com.room.studyroommanager.mapper.BookingMapper;
import com.room.studyroommanager.mapper.RoomMapper;
import com.room.studyroommanager.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

/**
 * 统计服务实现类
 * 提供房间使用率统计。
 */
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final BookingMapper bookingMapper;
    private final RoomMapper roomMapper;

    /**
     * 计算房间使用率
     */
    @Override
    public List<Map<String, Object>> calcRoomUsage(LocalDate start, LocalDate end) {
        // 默认区间：最近7天
        if (start == null || end == null) {
            end = LocalDate.now();
            start = end.minusDays(6);
        }

        // 业务营业时间：08:00-22:00
        LocalDateTime startTime = start.atTime(LocalTime.of(8, 0));
        LocalDateTime endTime = end.atTime(LocalTime.of(22, 0));

        long days = (end.toEpochDay() - start.toEpochDay() + 1);
        long totalMinutes = days * 14L * 60L; // 每天14小时

        // 预约分钟聚合
        List<Map<String, Object>> usageMinutes = bookingMapper.selectRoomUsageMinutes(startTime, endTime);
        Map<Long, Long> roomMinutesMap = new HashMap<>();
        for (Map<String, Object> row : usageMinutes) {
            Long roomId = ((Number) row.get("room_id")).longValue();
            Long minutes = row.get("minutes") == null ? 0L : ((Number) row.get("minutes")).longValue();
            roomMinutesMap.put(roomId, minutes);
        }

        // 所有房间ID与名称
        List<Map<String, Object>> rooms = roomMapper.selectAllIdAndName();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> r : rooms) {
            Long id = ((Number) r.get("id")).longValue();
            String name = Objects.toString(r.get("name"), "");
            long minutes = roomMinutesMap.getOrDefault(id, 0L);
            double rate = totalMinutes == 0 ? 0.0 : Math.min(1.0, minutes * 1.0 / totalMinutes);

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("room_id", id);
            item.put("room_name", name);
            item.put("usage_rate", round(rate, 4));
            item.put("reserved_minutes", minutes);
            item.put("total_minutes", totalMinutes);
            item.put("period_start", startTime);
            item.put("period_end", endTime);
            result.add(item);
        }
        // 按使用率倒序
        result.sort((a, b) -> Double.compare((Double) b.get("usage_rate"), (Double) a.get("usage_rate")));
        return result;
    }

    private double round(double val, int scale) {
        double pow = Math.pow(10, scale);
        return Math.round(val * pow) / pow;
    }
}
