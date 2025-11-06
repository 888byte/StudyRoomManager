package com.room.studyroommanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.room.studyroommanager.entity.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;

/**
 * 自习室数据访问层
 * 说明：该接口负责自习室的数据库访问。已将注解内的 XML 动态 SQL 替换为 SQL 提供器，避免将 <script> / <where> / <if> 标签当作原始 SQL 发送到数据库导致解析错误。
 */
@Mapper
public interface RoomMapper extends BaseMapper<Room> {

    /**
     * 查询所有可用的自习室
     * @return 可用自习室列表
     */
    @Select("SELECT id, name, capacity, unused, status, location, img " +
            "FROM room WHERE status = '可用' ORDER BY name")
    List<Room> selectAvailableRooms();

    /**
     * 分页查询可用自习室
     * @param page 分页参数
     * @return 分页结果
     */
    @Select("SELECT id, name, capacity, unused, status, location, img " +
            "FROM room WHERE status = '可用' ORDER BY name")
    Page<Room> selectAvailableRoomsPage(Page<Room> page);

    /**
     * 根据名称查询自习室
     * @param name 自习室名称
     * @return 自习室信息
     */
    @Select("SELECT id, name, capacity, unused, status, location, img " +
            "FROM room WHERE name = #{name}")
    Room selectByName(@Param("name") String name);

    /**
     * 检查自习室名称是否存在（排除指定ID）
     * @param name 自习室名称
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) FROM room WHERE name = #{name} AND id != #{excludeId}")
    int countByNameExcludeId(@Param("name") String name, @Param("excludeId") Long excludeId);

    /**
     * 检查自习室名称是否存在
     * @param name 自习室名称
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) FROM room WHERE name = #{name}")
    int countByName(@Param("name") String name);

    /**
     * 更新自习室状态
     * @param id 自习室ID
     * @param status 新状态
     * @return 更新行数
     */
    @Update("UPDATE room SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 根据状态查询自习室列表
     * @param status 状态
     * @return 自习室列表
     */
    @Select("SELECT id, name, capacity, unused, status, location, img " +
            "FROM room WHERE status = #{status} ORDER BY name")
    List<Room> selectByStatus(@Param("status") String status);

    /**
     * 查询自习室总数（按状态）
     * @param status 状态
     * @return 总数
     */
    @Select("SELECT COUNT(*) FROM room WHERE status = #{status}")
    int countByStatus(@Param("status") String status);

    /**
     * 查询所有房间的ID与名称（用于统计）
     * @return [{id, name}...]
     */
    @Select("SELECT id, name FROM room")
    List<Map<String, Object>> selectAllIdAndName();

    /**
     * 分页查询所有自习室（管理员用）
     * @param page 分页参数
     * @return 分页结果
     */
    @Select("SELECT id, name, capacity, unused, status, location, img " +
            "FROM room ORDER BY id DESC")
    Page<Room> selectAllRoomsPage(Page<Room> page);

    /**
     * 分页按可选条件筛选自习室（默认返回全部）
     * 可筛选字段：状态、容量范围、名称模糊
     * 使用 SelectProvider 构建动态 SQL，避免注解内 XML 标签被直接传至数据库。
     */
    @SelectProvider(type = RoomSqlProvider.class, method = "selectRoomsByFilters")
    Page<Room> selectRoomsByFilters(Page<Room> page,
                                    @Param("status") String status,
                                    @Param("minCapacity") Integer minCapacity,
                                    @Param("maxCapacity") Integer maxCapacity,
                                    @Param("name") String name);

    /**
     * 减少剩余座位数量（并发安全，保证不小于0）
     * @param id 自习室ID
     * @param delta 减少数量
     * @return 受影响行数
     */
    @Update("UPDATE room SET unused = unused - #{delta} WHERE id = #{id} AND unused >= #{delta}")
    int decreaseUnused(@Param("id") Long id, @Param("delta") int delta);

    /**
     * 增加剩余座位数量（不超过容量）
     * @param id 自习室ID
     * @param delta 增加数量
     * @return 受影响行数
     */
    @Update("UPDATE room SET unused = CASE WHEN unused + #{delta} <= capacity THEN unused + #{delta} ELSE capacity END WHERE id = #{id}")
    int increaseUnused(@Param("id") Long id, @Param("delta") int delta);

    /**
     * SQL 提供器：根据传入参数构建动态 SQL
     */
    class RoomSqlProvider {
        @SuppressWarnings("unused")
        public static String selectRoomsByFilters(Map<String, Object> params) {
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT id, name, capacity, unused, status, location, img FROM room");

            List<String> conditions = new ArrayList<>();
            Object status = params.get("status");
            Object minCapacity = params.get("minCapacity");
            Object maxCapacity = params.get("maxCapacity");
            Object name = params.get("name");

            if (status != null && !"".equals(status)) {
                conditions.add("status = #{status}");
            }
            if (minCapacity != null) {
                conditions.add("capacity >= #{minCapacity}");
            }
            if (maxCapacity != null) {
                conditions.add("capacity <= #{maxCapacity}");
            }
            if (name != null && !"".equals(name)) {
                conditions.add("name LIKE CONCAT('%', #{name}, '%')");
            }

            if (!conditions.isEmpty()) {
                sql.append(" WHERE ").append(String.join(" AND ", conditions));
            }

            sql.append(" ORDER BY id DESC");
            return sql.toString();
        }
    }

}
