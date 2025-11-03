// 文件：OperationLogMapper.java
// 说明：操作日志数据访问层（Mapper）接口，定义了操作日志的查询、统计与删除等方法。
// 注意：对于需要动态 SQL 的方法使用了 OperationLogSqlProvider，以避免在注解中嵌入 MyBatis 的 XML 动态标签（如 <if>、<foreach> 等），
//      提高 IDE 兼容性和可维护性。修改动态 SQL 时，请同步更新对应的 provider 方法。

package com.room.studyroommanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.room.studyroommanager.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.SelectProvider;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 操作日志数据访问层
 * 
 * @author StudyRoomManager
 * @since 2024-11-03
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {

    /**
     * 分页查询操作日志
     * 
     * @param page 分页参数
     * @param userId 用户ID（可选）
     * @param action 操作类型（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 分页日志列表
     */
    @SelectProvider(type = OperationLogSqlProvider.class, method = "selectLogPage")
    Page<OperationLog> selectLogPage(Page<OperationLog> page,
                                   @Param("userId") Long userId,
                                   @Param("action") String action,
                                   @Param("startTime") LocalDateTime startTime,
                                   @Param("endTime") LocalDateTime endTime);

    /**
     * 根据用户ID查询操作日志
     * 
     * @param userId 用户ID
     * @return 用户操作日志列表
     */
    @Select("SELECT * FROM operation_log WHERE user_id = #{userId} ORDER BY time DESC")
    List<OperationLog> selectByUserId(@Param("userId") Long userId);

    /**
     * 根据操作类型查询日志
     * 
     * @param action 操作类型
     * @return 操作日志列表
     */
    @Select("SELECT * FROM operation_log WHERE action = #{action} ORDER BY time DESC")
    List<OperationLog> selectByAction(@Param("action") String action);

    /**
     * 查询指定时间范围内的日志
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 日志列表
     */
    @Select("SELECT * FROM operation_log WHERE time >= #{startTime} AND time <= #{endTime} ORDER BY time DESC")
    List<OperationLog> selectByTimeRange(@Param("startTime") LocalDateTime startTime, 
                                       @Param("endTime") LocalDateTime endTime);

    /**
     * 统计各操作类型的数量
     * 
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 操作类型统计结果
     */
    @SelectProvider(type = OperationLogSqlProvider.class, method = "countByAction")
    List<Map<String, Object>> countByAction(@Param("startTime") LocalDateTime startTime,
                                          @Param("endTime") LocalDateTime endTime);

    /**
     * 统计各用户的操作数量
     * 
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 用户操作统计结果
     */
    @SelectProvider(type = OperationLogSqlProvider.class, method = "countByUser")
    List<Map<String, Object>> countByUser(@Param("startTime") LocalDateTime startTime,
                                        @Param("endTime") LocalDateTime endTime);

    /**
     * 统计每日操作数量
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 每日操作统计
     */
    @Select("SELECT DATE_FORMAT(time, '%Y-%m-%d') as date, COUNT(*) as count " +
            "FROM operation_log " +
            "WHERE time >= #{startTime} AND time <= #{endTime} " +
            "GROUP BY DATE_FORMAT(time, '%Y-%m-%d') " +
            "ORDER BY date DESC")
    List<Map<String, Object>> countByDate(@Param("startTime") LocalDateTime startTime,
                                        @Param("endTime") LocalDateTime endTime);

    /**
     * 删除指定时间之前的日志（用于日志清理）
     * 
     * @param beforeTime 时间点
     * @return 删除的记录数
     */
    @Delete("DELETE FROM operation_log WHERE time < #{beforeTime}")
    int deleteBeforeTime(@Param("beforeTime") LocalDateTime beforeTime);

    /**
     * 获取最近的操作日志
     * 
     * @param limit 限制数量
     * @return 最近的日志列表
     */
    @Select("SELECT * FROM operation_log ORDER BY time DESC LIMIT #{limit}")
    List<OperationLog> selectRecent(@Param("limit") int limit);
}

// 文件结尾：OperationLogMapper.java
// 说明：若需要调整动态 SQL，请同时修改 `OperationLogSqlProvider` 中对应的方法；
//      本文件仅定义接口签名与静态注解查询，复杂 SQL 已集中到 provider 中管理。
// 结束。
