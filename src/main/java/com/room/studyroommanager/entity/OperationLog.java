package com.room.studyroommanager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 操作日志实体类
 * 对应数据库表 operation_log
 * 
 * @author StudyRoomManager
 * @since 2024-11-03
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("operation_log")
@Schema(description = "操作日志实体")
public class OperationLog {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "日志ID", example = "1")
    private Long id;

    /**
     * 操作用户ID
     */
    @TableField("user_id")
    @Schema(description = "操作用户ID", example = "1001")
    private Long userId;

    /**
     * 操作行为
     */
    @TableField("action")
    @Schema(description = "操作行为", example = "CREATE_BOOKING")
    private String action;

    /**
     * 操作时间
     */
    @TableField("time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "操作时间", example = "2024-11-03 14:30:00")
    private LocalDateTime time;

    /**
     * 详细内容
     */
    @TableField("detail")
    @Schema(description = "操作详细内容", example = "用户预约了自习室A101，时间：2024-11-03 15:00-17:00")
    private String detail;

    /**
     * 操作类型枚举
     * 定义系统中的各种操作类型
     */
    public static class ActionType {
        // 预约相关操作
        public static final String CREATE_BOOKING = "CREATE_BOOKING";
        public static final String CANCEL_BOOKING = "CANCEL_BOOKING";
        public static final String UPDATE_BOOKING = "UPDATE_BOOKING";
        
        // 自习室相关操作
        public static final String CREATE_ROOM = "CREATE_ROOM";
        public static final String UPDATE_ROOM = "UPDATE_ROOM";
        public static final String DELETE_ROOM = "DELETE_ROOM";
        public static final String UPDATE_ROOM_STATUS = "UPDATE_ROOM_STATUS";
        
        // 用户相关操作
        public static final String USER_LOGIN = "USER_LOGIN";
        public static final String USER_LOGOUT = "USER_LOGOUT";
        public static final String USER_REGISTER = "USER_REGISTER";
        
        // 系统管理操作
        public static final String ADMIN_VIEW_LOGS = "ADMIN_VIEW_LOGS";
        public static final String ADMIN_VIEW_STATISTICS = "ADMIN_VIEW_STATISTICS";
    }

    /**
     * 构造方法 - 用于快速创建日志记录
     * 
     * @param userId 操作用户ID
     * @param action 操作行为
     * @param detail 详细内容
     */
    public OperationLog(Long userId, String action, String detail) {
        this.userId = userId;
        this.action = action;
        this.detail = detail;
        this.time = LocalDateTime.now();
    }
}