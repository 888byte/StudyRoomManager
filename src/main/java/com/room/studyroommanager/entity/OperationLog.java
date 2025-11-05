package com.room.studyroommanager.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志实体
 * 对应表：operation_log（严格按数据库字段）
 * 字段：id, user_id, action, time, detail
 */
@Data
@TableName("operation_log")
@Schema(description = "操作日志记录")
public class OperationLog {

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 操作者用户ID */
    @TableField("user_id")
    private Long userId;

    /** 操作行为 */
    @TableField("action")
    private String action;

    /** 操作时间 */
    @TableField("time")
    private LocalDateTime time;

    /** 详细内容（文本） */
    @TableField("detail")
    private String detail;
}

