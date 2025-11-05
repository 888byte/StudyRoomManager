package com.room.studyroommanager.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.room.studyroommanager.entity.Room;

import java.util.List;

/**
 * 自习室服务接口
 * @author System
 * @since 2025-11-02
 */
public interface RoomService extends IService<Room> {

    /**
     * 新增自习室
     * @param room 自习室信息
     * @return 是否成功
     */
    boolean addRoom(Room room);

    /**
     * 修改自习室信息
     * @param room 自习室信息
     * @return 是否成功
     */
    boolean updateRoom(Room room);

    /**
     * 删除自习室
     * @param id 自习室ID
     * @return 是否成功
     */
    boolean deleteRoom(Long id);

    /**
     * 根据ID查询自习室
     * @param id 自习室ID
     * @return 自习室信息
     */
    Room getRoomById(Long id);

    /**
     * 查询所有可用自习室
     * @return 可用自习室列表
     */
    List<Room> getAvailableRooms();

    /**
     * 分页查询可用自习室
     * @param current 当前页
     * @param size 每页大小
     * @return 分页结果
     */
    Page<Room> getAvailableRoomsPage(long current, long size);

    /**
     * 分页查询所有自习室（管理员用）
     * @param current 当前页
     * @param size 每页大小
     * @return 分页结果
     */
    Page<Room> getAllRoomsPage(long current, long size);

    /**
     * 按条件筛选房间（默认返回全部）。
     * @param current 当前页
     * @param size 每页大小
     * @param status 状态（可用/维护中/已使用），可为空
     * @param minCapacity 最小容量，可为空
     * @param maxCapacity 最大容量，可为空
     * @param name 名称模糊匹配，可为空
     * @return 分页结果
     */
    Page<Room> getRoomsByFilters(long current, long size,
                                 String status,
                                 Integer minCapacity,
                                 Integer maxCapacity,
                                 String name);

    /**
     * 验证自习室是否可用于预约
     * @param roomId 自习室ID
     * @return 是否可用
     */
    boolean isRoomAvailableForBooking(Long roomId);

    /**
     * 更新自习室状态
     * @param id 自习室ID
     * @param status 新状态
     * @return 是否成功
     */
    boolean updateRoomStatus(Long id, String status);

    /**
     * 根据名称查询自习室
     * @param name 自习室名称
     * @return 自习室信息
     */
    Room getRoomByName(String name);

    /**
     * 检查自习室名称是否已存在
     * @param name 自习室名称
     * @param excludeId 排除的ID（用于修改时检查）
     * @return 是否存在
     */
    boolean isRoomNameExists(String name, Long excludeId);

    /**
     * 根据状态查询自习室列表
     * @param status 状态
     * @return 自习室列表
     */
    List<Room> getRoomsByStatus(String status);

    /**
     * 统计各状态自习室数量
     * @param status 状态
     * @return 数量
     */
    int countRoomsByStatus(String status);

    /**
     * 减少剩余座位数量
     * @param roomId 自习室ID
     * @param delta 减少数量
     * @return 是否成功
     */
    boolean decreaseUnused(Long roomId, int delta);

    /**
     * 增加剩余座位数量
     * @param roomId 自习室ID
     * @param delta 增加数量
     * @return 是否成功
     */
    boolean increaseUnused(Long roomId, int delta);
}
