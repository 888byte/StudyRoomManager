package com.room.studyroommanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.room.studyroommanager.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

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
    @Select("SELECT id, username, password, role, create_time, deleted " +
            "FROM user " +
            "WHERE username = #{username} AND deleted = 0")
    User findByUsername(String username);
    
    /**
     * 检查用户名是否已存在
     * 用于注册时的用户名唯一性验证
     * 
     * @param username 用户名
     * @return 存在返回 true，不存在返回 false
     */
    @Select("SELECT COUNT(*) > 0 FROM user WHERE username = #{username} AND deleted = 0")
    boolean existsByUsername(String username);
}