package com.room.studyroommanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.room.studyroommanager.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 操作日志数据访问层
 * 提供基础CRUD与常用查询
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {

    /**
     * 查询全部日志，按时间倒序（管理员查看）
     * @return 日志列表
     */
    @Select("SELECT id, user_id, action, time, detail FROM operation_log ORDER BY time DESC")
    List<OperationLog> findAllOrderByTimeDesc();
}

