package com.room.studyroommanager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * 用户登录响应 DTO
 * 用于返回登录成功后的用户信息和 Token
 * 
 * @author StudyRoomManager
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户登录响应")
public class LoginResponse {
    
    /**
     * JWT Token
     */
    @Schema(description = "JWT访问令牌", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String token;
    
    /**
     * Token 类型
     */
    @Schema(description = "令牌类型", example = "Bearer")
    private String tokenType = "Bearer";
    
    /**
     * 用户ID
     */
    @Schema(description = "用户ID", example = "1")
    private Long userId;
    
    /**
     * 用户名
     */
    @Schema(description = "用户名", example = "student001")
    private String username;
    
    /**
     * 用户角色
     */
    @Schema(description = "用户角色", example = "STUDENT")
    private String role;
    
    /**
     * Token 过期时间（毫秒时间戳）
     */
    @Schema(description = "令牌过期时间", example = "1704067200000")
    private Long expiresAt;
    
    /**
     * 构造函数（不包含 tokenType，使用默认值）
     */
    public LoginResponse(String token, Long userId, String username, String role, Long expiresAt) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.expiresAt = expiresAt;
    }
}