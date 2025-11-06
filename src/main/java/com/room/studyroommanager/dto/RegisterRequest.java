package com.room.studyroommanager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 用户注册请求 DTO
 * 用于接收前端传递的注册参数
 * 
 * @author StudyRoomManager
 */
@Data
@Schema(description = "用户注册请求")
public class RegisterRequest {
    
    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度必须在3-20个字符之间")
    @Pattern(regexp = "^[\\u4e00-\\u9fa5a-zA-Z0-9_]+$", message = "用户名只能包含汉字、字母、数字和下划线")
    @Schema(description = "用户名", example = "student001", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
    @Schema(description = "密码", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;
    
    /**
     * 确认密码
     */
    @NotBlank(message = "确认密码不能为空")
    @Schema(description = "确认密码", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
    private String confirmPassword;
    
    /**
     * 用户角色，默认为 STUDENT
     */
    @Pattern(regexp = "^(STUDENT|ADMIN)$", message = "角色只能是 STUDENT 或 ADMIN")
    @Schema(description = "用户角色", example = "STUDENT", allowableValues = {"STUDENT", "ADMIN"})
    private String role = "STUDENT";
}
