package com.room.studyroommanager.controller;

import com.room.studyroommanager.common.Result;
import com.room.studyroommanager.dto.LoginRequest;
import com.room.studyroommanager.dto.LoginResponse;
import com.room.studyroommanager.dto.RegisterRequest;
import com.room.studyroommanager.dto.ChangePasswordRequest;
import com.room.studyroommanager.entity.User;
import com.room.studyroommanager.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 * 处理用户注册、登录等认证相关请求
 * 
 * @author StudyRoomManager
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Validated
@Tag(name = "认证管理", description = "用户注册、登录等认证相关接口")
public class AuthController {
    
    private final UserService userService;
    
    /**
     * 用户注册
     * 
     * @param registerRequest 注册请求参数
     * @return 注册结果
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "新用户注册接口，支持学生和管理员角色")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "注册成功"),
            @ApiResponse(responseCode = "400", description = "请求参数错误或用户名已存在"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<Map<String, Object>> register(
            @Parameter(description = "用户注册信息", required = true)
            @Valid @RequestBody RegisterRequest registerRequest) {
        
        log.info("收到用户注册请求，用户名: {}, 角色: {}", 
                registerRequest.getUsername(), registerRequest.getRole());
        
        // 调用服务层进行注册
        User user = userService.register(registerRequest);
        
        // 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("role", user.getRole());

        
        log.info("用户注册成功，用户ID: {}, 用户名: {}", user.getId(), user.getUsername());
        return Result.success("注册成功", data);
    }
    
    /**
     * 用户登录
     * 
     * @param loginRequest 登录请求参数
     * @return 登录结果（包含 JWT Token）
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录接口，返回 JWT Token 用于后续认证")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "登录成功"),
            @ApiResponse(responseCode = "401", description = "用户名或密码错误"),
            @ApiResponse(responseCode = "400", description = "请求参数错误"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<LoginResponse> login(
            @Parameter(description = "用户登录信息", required = true)
            @Valid @RequestBody LoginRequest loginRequest) {
        
        log.info("收到用户登录请求，用户名: {}", loginRequest.getUsername());
        
        // 调用服务层进行登录
        LoginResponse loginResponse = userService.login(loginRequest);
        
        log.info("用户登录成功，用户名: {}, Token 类型: {}", 
                loginResponse.getUsername(), loginResponse.getTokenType());
        
        return Result.success("登录成功", loginResponse);
    }
    
    /**
     * 检查用户名是否可用
     * 
     * @param username 用户名
     * @return 检查结果
     */
    @GetMapping("/check-username")
    @Operation(summary = "检查用户名", description = "检查用户名是否已被使用")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "检查成功"),
            @ApiResponse(responseCode = "400", description = "请求参数错误")
    })
    public Result<Map<String, Object>> checkUsername(
            @Parameter(description = "要检查的用户名", required = true)
            @RequestParam String username) {
        
        log.info("检查用户名是否可用: {}", username);
        
        // 检查用户名是否存在
        boolean exists = userService.existsByUsername(username);
        
        // 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("username", username);
        data.put("available", !exists);
        data.put("message", exists ? "用户名已被使用" : "用户名可用");
        
        log.info("用户名检查结果: {}, 是否可用: {}", username, !exists);
        return Result.success("检查完成", data);
    }
    
    /**
     * 获取当前用户信息
     * 需要在请求头中携带有效的 JWT Token
     * 
     * @param userId 用户ID（从 JWT Token 中解析）
     * @return 用户信息
     */
    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息", description = "根据 JWT Token 获取当前登录用户的信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "获取成功"),
            @ApiResponse(responseCode = "401", description = "未授权或 Token 无效"),
            @ApiResponse(responseCode = "404", description = "用户不存在")
    })
    public Result<Map<String, Object>> getCurrentUser(
            @Parameter(description = "用户ID", hidden = true)
            @RequestAttribute("userId") Long userId) {
        
        log.info("获取当前用户信息，用户ID: {}", userId);
        
        // 根据用户ID查找用户
        User user = userService.findById(userId);
        
        // 构建返回数据（不包含密码等敏感信息）
        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("role", user.getRole());
        data.put("createTime", user.getCreateTime());
        
        
        log.info("获取用户信息成功，用户名: {}, 角色: {}", user.getUsername(), user.getRole());
        return Result.success("获取成功", data);
    }
    
    /**
     * 用户登出
     * 注意：JWT Token 是无状态的，实际的登出逻辑需要在前端处理（删除本地存储的 Token）
     * 这里主要用于记录日志和可能的后续扩展（如 Token 黑名单）
     * 
     * @param userId 用户ID（从 JWT Token 中解析）
     * @return 登出结果
     */
    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户登出接口，清除认证状态")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "登出成功"),
            @ApiResponse(responseCode = "401", description = "未授权或 Token 无效")
    })
    public Result<Void> logout(
            @Parameter(description = "用户ID", hidden = true)
            @RequestAttribute("userId") Long userId) {
        
        log.info("用户登出，用户ID: {}", userId);
        
        // 这里可以添加登出逻辑，如记录登出时间、清除缓存等
        // 由于 JWT 是无状态的，主要的登出逻辑在前端处理
        
        log.info("用户登出成功，用户ID: {}", userId);
        return Result.success("登出成功", null);
    }

    /**
     * 修改密码
     * 需要在请求头中携带有效的 JWT Token，由过滤器解析出 userId
     *
     * @param userId 用户ID（从请求属性中获取）
     * @param request 修改密码请求体（包含旧密码与新密码）
     * @return 修改结果
     */
    @PostMapping("/change-password")
    @Operation(summary = "修改密码", description = "校验旧密码并更新为新密码")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "修改成功"),
            @ApiResponse(responseCode = "400", description = "旧密码不正确或参数错误"),
            @ApiResponse(responseCode = "401", description = "未授权或 Token 无效"),
            @ApiResponse(responseCode = "404", description = "用户不存在"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public Result<Void> changePassword(
            @Parameter(description = "用户ID", hidden = true)
            @RequestAttribute("userId") Long userId,
            @Parameter(description = "修改密码请求", required = true)
            @Valid @RequestBody ChangePasswordRequest request) {

        log.info("收到修改密码请求，用户ID: {}", userId);
        userService.changePassword(userId, request.getOldPassword(), request.getNewPassword());
        return Result.success("密码修改成功", null);
    }
}
