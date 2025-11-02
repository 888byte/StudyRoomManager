package com.room.studyroommanager.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库表：user
 * 
 * @author StudyRoomManager
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("user")
@Schema(description = "用户实体")
public class User {
    
    /**
     * 用户ID，主键自增
     */
    @TableId(type = IdType.AUTO)
    @Schema(description = "用户ID", example = "1")
    private Long id;
    
    /**
     * 用户名，唯一
     */
    @TableField("username")
    @Schema(description = "用户名", example = "student001")
    private String username;
    
    /**
     * 密码，加密存储
     */
    @TableField("password")
    @Schema(description = "密码", example = "encrypted_password")
    private String password;
    
    /**
     * 用户角色
     * STUDENT: 学生
     * ADMIN: 管理员
     */
    @TableField("role")
    @Schema(description = "用户角色", example = "STUDENT", allowableValues = {"STUDENT", "ADMIN"})
    private String role;
    
    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;
    
    /**
     * 逻辑删除标志
     * 0: 未删除
     * 1: 已删除
     */
    @TableLogic
    @TableField("deleted")
    @Schema(description = "删除标志", example = "0")
    private Boolean deleted;
    
    /**
     * 用户角色枚举
     */
    public enum Role {
        STUDENT("STUDENT", "学生"),
        ADMIN("ADMIN", "管理员");
        
        private final String code;
        private final String description;
        
        Role(String code, String description) {
            this.code = code;
            this.description = description;
        }
        
        public String getCode() {
            return code;
        }
        
        public String getDescription() {
            return description;
        }
    }
}