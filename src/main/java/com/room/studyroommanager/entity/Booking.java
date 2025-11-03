package com.room.studyroommanager.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 预约实体类
 * 对应数据库表 booking
 *
 * 严格按照数据库字段：id, user_id, room_id, start_time, end_time, status, create_time
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("booking")
@Schema(description = "预约信息")
public class Booking {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "预约ID", example = "1")
    private Long id;

    /**
     * 预约用户ID
     */
    @TableField("user_id")
    @Schema(description = "预约用户ID", example = "1001")
    private Long userId;

    /**
     * 自习室ID
     */
    @TableField("room_id")
    @Schema(description = "自习室ID", example = "101")
    private Long roomId;

    /**
     * 开始时间
     */
    @TableField("start_time")
    @Schema(description = "预约开始时间", example = "2025-11-03T09:00:00")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @TableField("end_time")
    @Schema(description = "预约结束时间", example = "2025-11-03T12:00:00")
    private LocalDateTime endTime;

    /**
     * 状态（varchar），取值：PENDING/ CANCELLED/ FINISHED
     */
    @TableField("status")
    @Schema(description = "预约状态", example = "PENDING")
    private String status;

    /**
     * 创建时间
     */
    @TableField("create_time")
    @Schema(description = "创建时间", example = "2025-11-03T08:30:00")
    private LocalDateTime createTime;

    /**
     * 预约状态枚举（仅供代码使用，不对应数据库字段）
     */
    public enum BookingStatus {
        PENDING("预约中"),
        CANCELLED("已取消"),
        FINISHED("已结束");

        private final String description;

        BookingStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
