package com.room.studyroommanager.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.room.studyroommanager.common.Result;
import com.room.studyroommanager.entity.Room;
import com.room.studyroommanager.service.RoomService;
import com.room.studyroommanager.service.OperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 自习室管理控制器
 * @author System
 * @since 2024-11-02
 */
@RestController
@RequestMapping("/api/room")
@Tag(name = "自习室管理", description = "自习室相关接口")
public class RoomController {

    @Autowired
    private RoomService roomService;
    
    @Autowired
    private OperationLogService operationLogService;

    /**
     * 新增自习室（管理员）
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "添加自习室", description = "管理员添加新的自习室")
    public Result<String> addRoom(
            @RequestBody Room room,
            @Parameter(description = "用户ID", hidden = true)
            @RequestAttribute("userId") Long userId) {
        try {
            boolean success = roomService.addRoom(room);
            if (success) {
                // 记录房间添加日志
                operationLogService.recordRoomManageLog(userId, "ROOM_CREATE", room.getName(),
                    String.format("容量: %d, 位置: %s", room.getCapacity(), room.getLocation()));
                
                return Result.success("自习室添加成功");
            } else {
                return Result.error("自习室添加失败");
            }
        } catch (IllegalArgumentException e) {
            // 记录房间添加失败日志
            operationLogService.recordRoomManageLog(userId, "ROOM_CREATE_FAILED", room.getName(),
                String.format("错误: %s", e.getMessage()));
            
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("系统异常，请稍后重试");
        }
    }

    /**
     * 修改自习室信息（管理员）
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "修改自习室信息", description = "管理员修改自习室信息")
    public Result<String> updateRoom(
            @Parameter(description = "自习室ID") @PathVariable Long id,
            @RequestBody Room room,
            @Parameter(description = "用户ID", hidden = true)
            @RequestAttribute("userId") Long userId) {
        try {
            room.setId(id);
            boolean success = roomService.updateRoom(room);
            if (success) {
                // 记录房间修改日志
                operationLogService.recordRoomManageLog(userId, "ROOM_UPDATE", room.getName(),
                    String.format("房间ID: %d", id));
                
                return Result.success("自习室信息修改成功");
            } else {
                return Result.error("自习室信息修改失败");
            }
        } catch (IllegalArgumentException e) {
            // 记录房间修改失败日志
            operationLogService.recordRoomManageLog(userId, "ROOM_UPDATE_FAILED", room.getName(),
                String.format("房间ID: %d, 错误: %s", id, e.getMessage()));
            
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("系统异常，请稍后重试");
        }
    }

    /**
     * 删除自习室（管理员）
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "删除自习室", description = "管理员删除自习室")
    public Result<String> deleteRoom(
            @Parameter(description = "自习室ID") @PathVariable Long id,
            @Parameter(description = "用户ID", hidden = true)
            @RequestAttribute("userId") Long userId) {
        try {
            // 获取房间信息用于日志记录
            Room room = roomService.getRoomById(id);
            String roomName = room != null ? room.getName() : "未知房间";
            
            boolean success = roomService.deleteRoom(id);
            if (success) {
                // 记录房间删除日志
                operationLogService.recordRoomManageLog(userId, "ROOM_DELETE", roomName,
                    String.format("房间ID: %d", id));
                
                return Result.success("自习室删除成功");
            } else {
                return Result.error("自习室删除失败");
            }
        } catch (IllegalArgumentException e) {
            // 记录房间删除失败日志
            operationLogService.recordRoomManageLog(userId, "ROOM_DELETE_FAILED", "未知房间",
                String.format("房间ID: %d, 错误: %s", id, e.getMessage()));
            
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("系统异常，请稍后重试");
        }
    }

    /**
     * 查看可用自习室列表（学生）
     */
    @GetMapping("/list")
    @Operation(summary = "查看可用自习室", description = "学生查看可用自习室列表")
    public Result<List<Room>> getAvailableRooms() {
        try {
            List<Room> rooms = roomService.getAvailableRooms();
            return Result.success(rooms);
        } catch (Exception e) {
            return Result.error("获取自习室列表失败");
        }
    }

    /**
     * 分页查看可用自习室（学生）
     */
    @GetMapping("/list/page")
    @Operation(summary = "分页查看可用自习室", description = "学生分页查看可用自习室")
    public Result<Page<Room>> getAvailableRoomsPage(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") long size) {
        try {
            Page<Room> page = roomService.getAvailableRoomsPage(current, size);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("获取自习室列表失败");
        }
    }

    /**
     * 分页查看所有自习室（管理员）
     */
    @GetMapping("/admin/list")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "管理员查看所有自习室", description = "管理员分页查看所有自习室")
    public Result<Page<Room>> getAllRoomsPage(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") long size) {
        try {
            Page<Room> page = roomService.getAllRoomsPage(current, size);
            return Result.success(page);
        } catch (Exception e) {
            return Result.error("获取自习室列表失败");
        }
    }

    /**
     * 根据ID查询自习室详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询自习室详情", description = "根据ID查询自习室详情")
    public Result<Room> getRoomById(
            @Parameter(description = "自习室ID") @PathVariable Long id) {
        try {
            Room room = roomService.getRoomById(id);
            if (room != null) {
                return Result.success(room);
            } else {
                return Result.error("自习室不存在");
            }
        } catch (Exception e) {
            return Result.error("查询自习室失败");
        }
    }

    /**
     * 更新自习室状态（管理员）
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新自习室状态", description = "管理员更新自习室状态")
    public Result<String> updateRoomStatus(
            @Parameter(description = "自习室ID") @PathVariable Long id,
            @Parameter(description = "新状态") @RequestParam String status) {
        try {
            boolean success = roomService.updateRoomStatus(id, status);
            if (success) {
                return Result.success("自习室状态更新成功");
            } else {
                return Result.error("自习室状态更新失败");
            }
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("系统异常，请稍后重试");
        }
    }

    /**
     * 验证自习室是否可预约
     */
    @GetMapping("/{id}/available")
    @Operation(summary = "验证自习室可预约性", description = "验证指定自习室是否可用于预约")
    public Result<Boolean> checkRoomAvailable(
            @Parameter(description = "自习室ID") @PathVariable Long id) {
        try {
            boolean available = roomService.isRoomAvailableForBooking(id);
            return Result.success(available);
        } catch (Exception e) {
            return Result.error("验证失败");
        }
    }

    /**
     * 根据状态查询自习室（管理员）
     */
    @GetMapping("/admin/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "按状态查询自习室", description = "管理员按状态查询自习室")
    public Result<List<Room>> getRoomsByStatus(
            @Parameter(description = "状态") @PathVariable String status) {
        try {
            List<Room> rooms = roomService.getRoomsByStatus(status);
            return Result.success(rooms);
        } catch (Exception e) {
            return Result.error("查询失败");
        }
    }

    /**
     * 统计各状态自习室数量（管理员）
     */
    @GetMapping("/admin/count/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "统计自习室数量", description = "管理员统计指定状态的自习室数量")
    public Result<Integer> countRoomsByStatus(
            @Parameter(description = "状态") @PathVariable String status) {
        try {
            int count = roomService.countRoomsByStatus(status);
            return Result.success(count);
        } catch (Exception e) {
            return Result.error("统计失败");
        }
    }
}