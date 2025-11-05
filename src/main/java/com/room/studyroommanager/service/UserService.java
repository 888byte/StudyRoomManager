package com.room.studyroommanager.service;

import com.room.studyroommanager.common.BusinessException;
import com.room.studyroommanager.common.JwtUtil;
import com.room.studyroommanager.dto.LoginRequest;
import com.room.studyroommanager.dto.LoginResponse;
import com.room.studyroommanager.dto.RegisterRequest;
import com.room.studyroommanager.entity.User;
import com.room.studyroommanager.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * 用户服务类
 * 处理用户注册、登录等业务逻辑
 * 
 * @author StudyRoomManager
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    /**
     * 用户注册
     * 
     * @param registerRequest 注册请求
     * @return 注册成功的用户信息
     */
    @Transactional(rollbackFor = Exception.class)
    public User register(RegisterRequest registerRequest) {
        log.info("用户注册开始，用户名: {}", registerRequest.getUsername());
        
        // 1. 验证用户名是否已存在
        if (userMapper.existsByUsername(registerRequest.getUsername())) {
            log.warn("用户名已存在: {}", registerRequest.getUsername());
            throw new BusinessException(400, "用户名已存在");
        }
        
        // 2. 验证密码确认
        if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
            log.warn("密码确认不匹配，用户名: {}", registerRequest.getUsername());
            throw new BusinessException(400, "密码确认不匹配");
        }
        
        // 3. 创建用户对象
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword())); // 加密密码
        user.setRole(registerRequest.getRole());
        user.setCreateTime(LocalDateTime.now());
        
        // 4. 保存用户
        int result = userMapper.insert(user);
        if (result <= 0) {
            log.error("用户注册失败，数据库插入失败，用户名: {}", registerRequest.getUsername());
            throw new BusinessException(500, "用户注册失败");
        }
        
        log.info("用户注册成功，用户ID: {}, 用户名: {}", user.getId(), user.getUsername());
        return user;
    }
    
    /**
     * 用户登录
     * 
     * @param loginRequest 登录请求
     * @return 登录响应（包含 JWT Token）
     */
    public LoginResponse login(LoginRequest loginRequest) {
        log.info("用户登录开始，用户名: {}", loginRequest.getUsername());
        
        // 1. 查找用户
        User user = userMapper.findByUsername(loginRequest.getUsername());
        if (user == null) {
            log.warn("用户不存在: {}", loginRequest.getUsername());
            throw new BusinessException(401, "用户名或密码错误");
        }
        
        // 2. 验证密码
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            log.warn("密码错误，用户名: {}", loginRequest.getUsername());
            throw new BusinessException(401, "用户名或密码错误");
        }
        
        // 3. 生成 JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        // 4. 计算过期时间
        Date expiresAt = jwtUtil.getExpirationDateFromToken(token);
        
        // 5. 构建登录响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setTokenType("Bearer");
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setRole(user.getRole());
        response.setExpiresAt(expiresAt.getTime());
        
        log.info("用户登录成功，用户ID: {}, 用户名: {}", user.getId(), user.getUsername());
        return response;
    }
    
    /**
     * 根据用户名查找用户
     * 
     * @param username 用户名
     * @return 用户信息
     */
    public User findByUsername(String username) {
        log.debug("查找用户，用户名: {}", username);
        return userMapper.findByUsername(username);
    }
    
    /**
     * 根据用户ID查找用户
     * 
     * @param userId 用户ID
     * @return 用户信息
     */
    public User findById(Long userId) {
        log.debug("查找用户，用户ID: {}", userId);
        User user = userMapper.selectById(userId);
        if (user == null) {
            log.warn("用户不存在，用户ID: {}", userId);
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }
    
    /**
     * 检查用户名是否存在
     * 
     * @param username 用户名
     * @return true 表示存在，false 表示不存在
     */
    public boolean existsByUsername(String username) {
        log.debug("检查用户名是否存在: {}", username);
        return userMapper.existsByUsername(username);
    }
    
    /**
     * 验证用户权限
     * 
     * @param userId 用户ID
     * @param requiredRole 需要的角色
     * @return true 表示有权限，false 表示无权限
     */
    public boolean hasRole(Long userId, String requiredRole) {
        log.debug("验证用户权限，用户ID: {}, 需要角色: {}", userId, requiredRole);
        User user = findById(userId);
        return requiredRole.equals(user.getRole());
    }
    
    /**
     * 验证用户是否为管理员
     * 
     * @param userId 用户ID
     * @return true 表示是管理员，false 表示不是管理员
     */
    public boolean isAdmin(Long userId) {
        return hasRole(userId, "ADMIN");
    }
    
    /**
     * 验证用户是否为学生
     * 
     * @param userId 用户ID
     * @return true 表示是学生，false 表示不是学生
     */
    public boolean isStudent(Long userId) {
        return hasRole(userId, "STUDENT");
    }

    /**
     * 查询全部用户基础信息（管理员用于前端映射用户名）
     * 字段严格来源于 user 表：id、username、role、create_time
     */
    public java.util.List<User> listAllBasic() {
        log.info("管理员查询全部用户基础信息用于映射");
        return userMapper.selectAllBasic();
    }
}
