package com.room.studyroommanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.room.studyroommanager.entity.Booking;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 预约表 Mapper
 * 提供基础CRUD与冲突检测SQL
 */
public interface BookingMapper extends BaseMapper<Booking> {

    /**
     * 统计同一房间在给定时间范围内的冲突预约数量（仅计算 PENDING 状态）
     * 时间重叠条件：new.start < existing.end AND new.end > existing.start
     */
    // 仅统计 PENDING 状态的记录以判断时间冲突
    @Select("SELECT COUNT(1) FROM booking " +
            "WHERE room_id = #{roomId} AND status = '预约中' " +
            "AND start_time < #{endTime} AND end_time > #{startTime}")
    int countConflicts(@Param("roomId") Long roomId,
                       @Param("startTime") LocalDateTime startTime,
                       @Param("endTime") LocalDateTime endTime);

    /**
     * 查询用户的预约记录
     */
    @Select("SELECT id, user_id, room_id, start_time, end_time, status, create_time " +
            "FROM booking WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Booking> findByUserId(@Param("userId") Long userId);

    /**
     * 查询所有预约记录（管理员）
     */
    @Select("SELECT id, user_id, room_id, start_time, end_time, status, create_time " +
            "FROM booking ORDER BY create_time DESC")
    List<Booking> findAll();

    /**
     * 根据ID查询预约
     */
    @Select("SELECT id, user_id, room_id, start_time, end_time, status, create_time " +
            "FROM booking WHERE id = #{id}")
    Booking findById(@Param("id") Long id);

    /**
     * 更新预约状态
     */
    @Update("UPDATE booking SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 查询所有已过期且仍为“预约中”的预约记录
     * 用于在列表查询前进行状态刷新与座位释放
     * @param now 当前时间
     * @return 过期的预约中记录列表
     */
    @Select("SELECT id, user_id, room_id, start_time, end_time, status, create_time " +
            "FROM booking WHERE status = '预约中' AND end_time < #{now}")
    List<Booking> findExpiredPending(@Param("now") LocalDateTime now);

    /**
     * 批量将已过期的“预约中”记录更新为“已结束”
     * 仅用于无座位释放需求的场景，此项目主要通过逐条处理释放座位
     * @param now 当前时间
     * @return 受影响行数
     */
    @Update("UPDATE booking SET status = '已结束' WHERE status = '预约中' AND end_time < #{now}")
    int markExpiredFinished(@Param("now") LocalDateTime now);

    /**
     * 统计各房间在时间范围内的预约分钟数（排除已取消）
     * @param start 开始时间
     * @param end 结束时间
     * @return List<Map>，键：room_id, minutes
     */
    @Select("SELECT room_id AS room_id, SUM(TIMESTAMPDIFF(MINUTE, start_time, end_time)) AS minutes " +
            "FROM booking WHERE status <> '已取消' AND start_time >= #{start} AND end_time <= #{end} " +
            "GROUP BY room_id")
    List<Map<String, Object>> selectRoomUsageMinutes(@Param("start") LocalDateTime start,
                                                     @Param("end") LocalDateTime end);
}
