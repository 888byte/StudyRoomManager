package com.room.studyroommanager.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.room.studyroommanager.common.RoomStatusValidator;
import com.room.studyroommanager.entity.Room;
import com.room.studyroommanager.mapper.RoomMapper;
import com.room.studyroommanager.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;


import java.util.List;

/**
 * 自习室服务实现类
 * @author System
 * @since 2024-11-02
 */
@Service
public class RoomServiceImpl extends ServiceImpl<RoomMapper, Room> implements RoomService {

    @Autowired
    private RoomMapper roomMapper;
    
    @Autowired
    private RoomStatusValidator roomStatusValidator;

    @Override
    public boolean addRoom(Room room) {
        // 使用验证器进行参数校验
        RoomStatusValidator.ValidationResult validationResult = roomStatusValidator.validateRoomInfo(room);
        if (validationResult.isFail()) {
            throw new IllegalArgumentException(validationResult.getMessage());
        }
        
        // 检查名称是否已存在
        if (roomMapper.countByName(room.getName()) > 0) {
            throw new IllegalArgumentException("自习室名称已存在");
        }
        
        // 设置默认值
        if (!StringUtils.hasText(room.getStatus())) {
            room.setStatus(Room.Status.AVAILABLE);
        }
        // 设置剩余座位默认值与边界
        if (room.getUnused() == null) {
            room.setUnused(room.getCapacity());
        }
        if (room.getUnused() < 0) {
            room.setUnused(0);
        }
        if (room.getCapacity() != null && room.getUnused() != null && room.getUnused() > room.getCapacity()) {
            room.setUnused(room.getCapacity());
        }

        
        return roomMapper.insert(room) > 0;
    }

    @Override
    public boolean updateRoom(Room room) {
        // 参数校验
        if (room == null || room.getId() == null) {
            throw new IllegalArgumentException("自习室ID不能为空");
        }
        
        // 使用验证器进行参数校验
        RoomStatusValidator.ValidationResult validationResult = roomStatusValidator.validateRoomInfo(room);
        if (validationResult.isFail()) {
            throw new IllegalArgumentException(validationResult.getMessage());
        }
        
        // 检查自习室是否存在
        Room existingRoom = roomMapper.selectById(room.getId());
        if (existingRoom == null) {
            throw new IllegalArgumentException("自习室不存在");
        }
        
        // 检查名称是否与其他自习室重复
        if (roomMapper.countByNameExcludeId(room.getName(), room.getId()) > 0) {
            throw new IllegalArgumentException("自习室名称已存在");
        }
        // 当容量变更时：根据“已占用座位数”重算剩余座位unused
        // 已占用 = 旧容量(existingCapacity) - 旧剩余(existingUnused)，确保不为负数
        // 新剩余 = 新容量(newCapacity) - 已占用，范围 [0, newCapacity]
        Integer newCapacity = room.getCapacity();
        Integer oldCapacity = existingRoom.getCapacity();
        Integer oldUnused = existingRoom.getUnused();
        if (newCapacity != null && oldCapacity != null && !newCapacity.equals(oldCapacity)) {
            int used = Math.max(0, (oldCapacity == null ? 0 : oldCapacity) - (oldUnused == null ? 0 : oldUnused));
            int recalculatedUnused = Math.max(0, newCapacity - used);
            if (recalculatedUnused > newCapacity) {
                recalculatedUnused = newCapacity;
            }
            // 覆盖客户端传入的 unused，满足“容量改变后重新计算剩余座位容量”的要求
            room.setUnused(recalculatedUnused);
        } else {
            // 容量未变更：仍进行边界保护，避免不合法的 unused 值
            if (room.getUnused() != null) {
                if (room.getUnused() < 0) {
                    room.setUnused(0);
                }
                if (room.getCapacity() != null && room.getUnused() > room.getCapacity()) {
                    room.setUnused(room.getCapacity());
                }
            }
        }

        return roomMapper.updateById(room) > 0;
    }

    @Override
    public boolean deleteRoom(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("自习室ID不能为空");
        }
        
        // 检查自习室是否存在
        Room room = roomMapper.selectById(id);
        if (room == null) {
            throw new IllegalArgumentException("自习室不存在");
        }
        
        // 使用验证器检查是否可以删除
        RoomStatusValidator.ValidationResult validationResult = roomStatusValidator.validateForDeletion(room);
        if (validationResult.isFail()) {
            throw new IllegalArgumentException(validationResult.getMessage());
        }
        
        // 逻辑删除
        return roomMapper.deleteById(id) > 0;
    }

    @Override
    public Room getRoomById(Long id) {
        if (id == null) {
            return null;
        }
        return roomMapper.selectById(id);
    }

    @Override
    public List<Room> getAvailableRooms() {
        return roomMapper.selectAvailableRooms();
    }

    @Override
    public Page<Room> getAvailableRoomsPage(long current, long size) {
        Page<Room> page = new Page<>(current, size);
        return roomMapper.selectAvailableRoomsPage(page);
    }

    @Override
    public Page<Room> getAllRoomsPage(long current, long size) {
        Page<Room> page = new Page<>(current, size);
        return roomMapper.selectAllRoomsPage(page);
    }

    @Override
    public Page<Room> getRoomsByFilters(long current, long size,
                                        String status,
                                        Integer minCapacity,
                                        Integer maxCapacity,
                                        String name) {
        Page<Room> page = new Page<>(current, size);
        // 透传参数，未提供则默认不加筛选，返回全部
        return roomMapper.selectRoomsByFilters(page, status, minCapacity, maxCapacity, name);
    }

    @Override
    public boolean isRoomAvailableForBooking(Long roomId) {
        if (roomId == null) {
            return false;
        }
        
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            return false;
        }
        
        // 检查自习室状态是否为"可用"且存在剩余座位
        Integer unused = room.getUnused();
        return Room.Status.AVAILABLE.equals(room.getStatus()) && unused != null && unused > 0;
    }

    @Override
    public boolean updateRoomStatus(Long id, String status) {
        if (id == null || !StringUtils.hasText(status)) {
            throw new IllegalArgumentException("参数不能为空");
        }
        
        // 验证状态值
        if (!Room.Status.AVAILABLE.equals(status) && 
            !Room.Status.MAINTENANCE.equals(status) && 
            !Room.Status.OCCUPIED.equals(status)) {
            throw new IllegalArgumentException("无效的状态值");
        }
        
        return roomMapper.updateStatus(id, status) > 0;
    }

    @Override
    public Room getRoomByName(String name) {
        if (!StringUtils.hasText(name)) {
            return null;
        }
        return roomMapper.selectByName(name);
    }

    @Override
    public boolean isRoomNameExists(String name, Long excludeId) {
        if (!StringUtils.hasText(name)) {
            return false;
        }
        
        if (excludeId == null) {
            return roomMapper.countByName(name) > 0;
        } else {
            return roomMapper.countByNameExcludeId(name, excludeId) > 0;
        }
    }

    @Override
    public List<Room> getRoomsByStatus(String status) {
        if (!StringUtils.hasText(status)) {
            return null;
        }
        return roomMapper.selectByStatus(status);
    }

    @Override
    public int countRoomsByStatus(String status) {
        if (!StringUtils.hasText(status)) {
            return 0;
        }
        return roomMapper.countByStatus(status);
    }

    /**
     * 减少剩余座位数量
     * @param roomId 自习室ID
     * @param delta 减少数量
     * @return 是否成功
     */
    @Override
    public boolean decreaseUnused(Long roomId, int delta) {
        if (roomId == null || delta <= 0) {
            throw new IllegalArgumentException("参数不合法");
        }
        return roomMapper.decreaseUnused(roomId, delta) > 0;
    }

    /**
     * 增加剩余座位数量
     * @param roomId 自习室ID
     * @param delta 增加数量
     * @return 是否成功
     */
    @Override
    public boolean increaseUnused(Long roomId, int delta) {
        if (roomId == null || delta <= 0) {
            throw new IllegalArgumentException("参数不合法");
        }
        return roomMapper.increaseUnused(roomId, delta) > 0;
    }
}
