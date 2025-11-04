package com.room.studyroommanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.room.studyroommanager.entity.Booking;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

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
}
