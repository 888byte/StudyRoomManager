package com.room.studyroommanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.room.studyroommanager.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Param;

/**
 * 用户数据访问层接口
 * 继承 MyBatis Plus 的 BaseMapper，提供基础的 CRUD 操作
 * 
 * @author StudyRoomManager
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 根据用户名查询用户
     * 用于登录验证和用户名唯一性检查
     * 
     * @param username 用户名
     * @return 用户实体，如果不存在则返回 null
     */
    @Select("SELECT id, username, password, role, create_time " +
            "FROM user " +
            "WHERE username = #{username}")
    User findByUsername(String username);
    
    /**
     * 检查用户名是否已存在
     * 用于注册时的用户名唯一性验证
     * 
     * @param username 用户名
     * @return 存在返回 true，不存在返回 false
     */
    @Select("SELECT COUNT(*) > 0 FROM user WHERE username = #{username}")
    boolean existsByUsername(String username);

    /**
     * 查询全部用户的基础信息（不包含密码）
     * 字段：id, username, role, create_time
     */
    @Select("SELECT id, username, role, create_time FROM user ORDER BY id DESC")
    java.util.List<User> selectAllBasic();

    /**
     * 更新用户角色
     * @param id 用户ID
     * @param role 新角色（STUDENT/ADMIN）
     * @return 影响行数
     */
    @Update("UPDATE user SET role = #{role} WHERE id = #{id}")
    int updateRoleById(@Param("id") Long id, @Param("role") String role);

    /**
     * 更新用户密码
     * 严格按照 user 表字段，更新 password 字段
     * @param id 用户ID
     * @param password 加密后的新密码
     * @return 影响行数
     */
    @Update("UPDATE user SET password = #{password} WHERE id = #{id}")
    int updatePasswordById(@Param("id") Long id, @Param("password") String password);
}
