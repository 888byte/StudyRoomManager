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
    private final OperationLogService operationLogService;
    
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

    /**
     * 管理员更新用户角色
     * 仅允许在 STUDENT 与 ADMIN 之间切换
     *
     * @param userId 用户ID
     * @param role 新角色（STUDENT/ADMIN）
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(Long userId, String role) {
        log.info("更新用户角色，用户ID: {}, 新角色: {}", userId, role);
        if (!"STUDENT".equals(role) && !"ADMIN".equals(role)) {
            throw new BusinessException(400, "角色不合法");
        }
        User exist = userMapper.selectById(userId);
        if (exist == null) {
            throw new BusinessException(404, "用户不存在");
        }
        int rows = userMapper.updateRoleById(userId, role);
        if (rows <= 0) {
            throw new BusinessException(500, "更新角色失败");
        }
    }

    /**
     * 修改密码
     * 功能：校验旧密码是否正确，更新为新密码，并记录操作日志
     * 字段严格来自 user 表：读取 password，更新 password
     *
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        log.info("用户请求修改密码，用户ID: {}", userId);

        // 查询用户，确保存在
        User user = userMapper.selectById(userId);
        if (user == null) {
            log.warn("修改密码失败，用户不存在，用户ID: {}", userId);
            throw new BusinessException(404, "用户不存在");
        }

        // 验证旧密码是否匹配（密码为加密存储）
        boolean match = passwordEncoder.matches(oldPassword, user.getPassword());
        if (!match) {
            log.warn("旧密码校验失败，用户ID: {}", userId);
            throw new BusinessException(400, "旧密码不正确");
        }

        // 加密新密码并更新
        String encoded = passwordEncoder.encode(newPassword);
        int rows = userMapper.updatePasswordById(userId, encoded);
        if (rows <= 0) {
            log.error("更新密码失败，受影响行数为0，用户ID: {}", userId);
            throw new BusinessException(500, "修改密码失败");
        }

        // 记录操作日志（非关键链路，异常不影响主流程）
        try {
            operationLogService.log(userId, "修改密码", "用户 " + user.getUsername() + " 修改了密码");
        } catch (Exception e) {
            log.warn("写入操作日志失败: {}", e.getMessage());
        }

        log.info("用户密码修改成功，用户ID: {}", userId);
    }

    /**
     * 管理员删除用户
     *
     * @param userId 用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long userId) {
        log.info("删除用户，用户ID: {}", userId);
        User exist = userMapper.selectById(userId);
        if (exist == null) {
            throw new BusinessException(404, "用户不存在");
        }
        int rows = userMapper.deleteById(userId);
        if (rows <= 0) {
            throw new BusinessException(500, "删除用户失败");
        }
    }
}
