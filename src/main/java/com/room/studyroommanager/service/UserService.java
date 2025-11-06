package com.room.studyroommanager.service;

import com.room.studyroommanager.dto.LoginRequest;
import com.room.studyroommanager.dto.LoginResponse;
import com.room.studyroommanager.dto.RegisterRequest;
import com.room.studyroommanager.entity.User;

import java.util.List;

/**
 * 用户服务接口
 * 定义用户注册、登录、查询与权限相关能力。
 */
public interface UserService {

    /**
     * 用户注册
     * @param registerRequest 注册请求
     * @return 注册成功的用户信息
     */
    User register(RegisterRequest registerRequest);

    /**
     * 用户登录
     * @param loginRequest 登录请求
     * @return 登录响应（包含 JWT Token）
     */
    LoginResponse login(LoginRequest loginRequest);

    /**
     * 根据用户名查找用户
     * @param username 用户名
     * @return 用户信息
     */
    User findByUsername(String username);

    /**
     * 根据用户ID查找用户
     * @param userId 用户ID
     * @return 用户信息
     */
    User findById(Long userId);

    /**
     * 检查用户名是否存在
     * @param username 用户名
     * @return 是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 验证用户是否具有指定角色
     * @param userId 用户ID
     * @param requiredRole 需要的角色
     * @return 是否具备
     */
    boolean hasRole(Long userId, String requiredRole);

    /**
     * 是否为管理员
     */
    boolean isAdmin(Long userId);

    /**
     * 是否为学生
     */
    boolean isStudent(Long userId);

    /**
     * 查询全部用户基础信息（管理员用于前端映射用户名）
     * 字段严格来源于 user 表：id、username、role、create_time
     */
    List<User> listAllBasic();

    /**
     * 管理员更新用户角色（STUDENT/ADMIN）
     * @param userId 用户ID
     * @param role 新角色
     */
    void updateRole(Long userId, String role);

    /**
     * 修改密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 管理员删除用户
     * @param userId 用户ID
     */
    void deleteUser(Long userId);
}
