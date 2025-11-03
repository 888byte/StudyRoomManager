package com.room.studyroommanager.common;

import com.room.studyroommanager.entity.Room;
import org.springframework.stereotype.Component;

/**
 * 自习室状态验证工具类
 * @author System
 * @since 2024-11-02
 */
@Component
public class RoomStatusValidator {

    /**
     * 验证自习室是否可用于预约
     * @param room 自习室信息
     * @return 验证结果
     */
    public ValidationResult validateForBooking(Room room) {
        if (room == null) {
            return ValidationResult.fail("自习室不存在");
        }

        if (!Room.Status.AVAILABLE.equals(room.getStatus())) {
            return ValidationResult.fail("自习室当前不可用，状态：" + room.getStatus());
        }

        if (room.getCapacity() == null || room.getCapacity() <= 0) {
            return ValidationResult.fail("自习室容量配置异常");
        }

        return ValidationResult.success("自习室可用于预约");
    }

    /**
     * 验证自习室状态是否有效
     * @param status 状态值
     * @return 验证结果
     */
    public ValidationResult validateStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return ValidationResult.fail("状态不能为空");
        }

        if (!Room.Status.AVAILABLE.equals(status) && 
            !Room.Status.MAINTENANCE.equals(status) &&
            !Room.Status.OCCUPIED.equals(status)) {
            return ValidationResult.fail("无效的状态值：" + status + "。有效状态：可用、维护中、占用中");
        }

        return ValidationResult.success("状态有效");
    }

    /**
     * 验证自习室基本信息
     * @param room 自习室信息
     * @return 验证结果
     */
    public ValidationResult validateRoomInfo(Room room) {
        if (room == null) {
            return ValidationResult.fail("自习室信息不能为空");
        }

        if (room.getName() == null || room.getName().trim().isEmpty()) {
            return ValidationResult.fail("自习室名称不能为空");
        }

        if (room.getName().length() > 50) {
            return ValidationResult.fail("自习室名称长度不能超过50个字符");
        }

        if (room.getCapacity() == null || room.getCapacity() <= 0) {
            return ValidationResult.fail("自习室容量必须大于0");
        }

        if (room.getCapacity() > 200) {
            return ValidationResult.fail("自习室容量不能超过200");
        }

        if (room.getLocation() != null && room.getLocation().length() > 100) {
            return ValidationResult.fail("位置信息长度不能超过100个字符");
        }

        ValidationResult statusResult = validateStatus(room.getStatus());
        if (!statusResult.isSuccess()) {
            return statusResult;
        }

        return ValidationResult.success("自习室信息验证通过");
    }

    /**
     * 验证自习室是否可以删除
     * @param room 自习室信息
     * @return 验证结果
     */
    public ValidationResult validateForDeletion(Room room) {
        if (room == null) {
            return ValidationResult.fail("自习室不存在");
        }

        if (Room.Status.OCCUPIED.equals(room.getStatus())) {
            return ValidationResult.fail("自习室正在使用中，无法删除");
        }

        return ValidationResult.success("自习室可以删除");
    }

    /**
     * 验证结果类
     */
    public static class ValidationResult {
        private boolean success;
        private String message;

        private ValidationResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public static ValidationResult success(String message) {
            return new ValidationResult(true, message);
        }

        public static ValidationResult fail(String message) {
            return new ValidationResult(false, message);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public boolean isFail() {
            return !success;
        }
    }
}