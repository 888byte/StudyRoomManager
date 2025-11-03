package com.room.studyroommanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.room.studyroommanager.entity.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 自习室数据访问层
 * @author System
 * @since 2024-11-02
 */
@Mapper
public interface RoomMapper extends BaseMapper<Room> {

    /**
     * 查询所有可用的自习室
     * @return 可用自习室列表
     */
    @Select("SELECT id, name, capacity, status, location " +
            "FROM room WHERE status = '可用' ORDER BY name")
    List<Room> selectAvailableRooms();

    /**
     * 分页查询可用自习室
     * @param page 分页参数
     * @return 分页结果
     */
    @Select("SELECT id, name, capacity, status, location " +
            "FROM room WHERE status = '可用' ORDER BY name")
    Page<Room> selectAvailableRoomsPage(Page<Room> page);

    /**
     * 根据名称查询自习室
     * @param name 自习室名称
     * @return 自习室信息
     */
    @Select("SELECT id, name, capacity, status, location " +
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
    @Select("SELECT id, name, capacity, status, location " +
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
     * 分页查询所有自习室（管理员用）
     * @param page 分页参数
     * @return 分页结果
     */
    @Select("SELECT id, name, capacity, status, location " +
            "FROM room ORDER BY id DESC")
    Page<Room> selectAllRoomsPage(Page<Room> page);
}