// 文件：OperationLogSqlProvider.java
// 说明：OperationLog 动态 SQL Provider
// 目的：把原本需要在注解中写的动态 SQL（含 <if>/<foreach> 等动态结构）移到 Java Provider 中，
//      避免在注解中嵌入 MyBatis XML 标签导致的 IDE 报错或解析问题。
// 注意：Provider 返回的 SQL 字符串应使用 #{param} 占位符以保证预编译与防止 SQL 注入；
//      不要使用 ${} 进行字符串拼接未转义的用户输入。

package com.room.studyroommanager.mapper;

import java.util.Map;

/**
 * OperationLog 的 SQL Provider。
 *
 * 说明（中文详解）：
 * - 该类中每个 public 方法都可能会被 MyBatis 通过反射调用（由 @SelectProvider 指定）。
 * - MyBatis 在调用 provider 方法时，通常会把 Mapper 方法的参数封装成一个 Map 传入，
 *   Map 的 key 名称由 Mapper 方法中 @Param 注解指定，或按顺序为 param1、param2、...。
 * - 因此 provider 中通过 params.get("userId")、params.get("action") 等来读取参数。
 * - 返回值必须是最终可被 JDBC 执行的 SQL 文本（含 #{param} 占位符）。
 *
 * 参数约定（在本项目中常见）：
 * - 当 Mapper 方法签名为 (Page page, @Param("userId") Long userId, ...)，
 *   传入的 Map 通常包含键："page"、"userId"、"action"、"startTime"、"endTime" 等。
 * - 如果你在 Mapper 上未使用 @Param，则 key 可能为 "param1","param2" 等，调试时请注意打印 Map keys。
 *
 * 安全提示：
 * - 在拼接 SQL 时使用 #{param} 做参数占位，避免使用字符串拼接插入用户输入。
 * - 可以在返回 SQL 前将最终 SQL 记录到日志（仅供调试，注意不要在生产日志中打印敏感信息）。
 */
@SuppressWarnings("unused") // provider 方法通过反射使用，IDE 可能误判为未使用，添加注释以消除警告
public class OperationLogSqlProvider {

    /**
     * 生成用于分页查询的动态 SQL。
     *
     * 参数（从 params Map 中读取）：
     * - "page" : MyBatis-Plus 的 Page 对象（一般作为第一个参数传入），provider 里可忽略直接用于拼接 SQL
     * - "userId" : Long，按用户查询的条件（可选）
     * - "action" : String，按操作类型查询的条件（可选，空字符串视为无条件）
     * - "startTime" : LocalDateTime，时间范围的开始（可选）
     * - "endTime" : LocalDateTime，时间范围的结束（可选）
     *
     * 返回值：符合 JDBC 执行规范的 SQL 字符串，内部使用 #{...} 占位以便 MyBatis 进行预编译绑定。
     */
    public String selectLogPage(Map<String, Object> params) {
        StringBuilder sql = new StringBuilder();
        // 基础查询语句
        sql.append("SELECT * FROM operation_log WHERE 1=1");

        // 按 userId 过滤
        if (params.get("userId") != null) {
            // 使用 #{userId} 占位符，避免 SQL 注入
            sql.append(" AND user_id = #{userId}");
        }

        // 按 action 过滤，忽略空字符串
        Object action = params.get("action");
        if (action != null && !"".equals(action)) {
            sql.append(" AND action = #{action}");
        }

        // 按开始时间过滤
        if (params.get("startTime") != null) {
            // 假设数据库字段名为 time，且传入的是可比较的时间/日期类型
            sql.append(" AND time >= #{startTime}");
        }

        // 按结束时间过滤
        if (params.get("endTime") != null) {
            sql.append(" AND time <= #{endTime}");
        }

        // 默认按时间倒序
        sql.append(" ORDER BY time DESC");
        return sql.toString();
    }

    /**
     * 统计各操作类型的数量（按 action 分组并降序排列）。
     *
     * 参数（从 params Map 中读取）：
     * - "startTime"（可选）
     * - "endTime"（可选）
     *
     * 返回值：用于统计的 SQL 字符串，返回列为 action 和 count（别名为 count）。
     */
    public String countByAction(Map<String, Object> params) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT action, COUNT(*) as count FROM operation_log WHERE 1=1");

        if (params.get("startTime") != null) {
            sql.append(" AND time >= #{startTime}");
        }
        if (params.get("endTime") != null) {
            sql.append(" AND time <= #{endTime}");
        }

        sql.append(" GROUP BY action ORDER BY count DESC");
        return sql.toString();
    }

    /**
     * 统计各用户的操作数量（按 user_id 分组并降序排列）。
     *
     * 参数（从 params Map 中读取）：
     * - "startTime"（可选）
     * - "endTime"（可选）
     *
     * 返回值：用于统计的 SQL 字符串，返回列为 user_id 和 count（别名为 count）。
     */
    public String countByUser(Map<String, Object> params) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT user_id, COUNT(*) as count FROM operation_log WHERE 1=1");

        if (params.get("startTime") != null) {
            sql.append(" AND time >= #{startTime}");
        }
        if (params.get("endTime") != null) {
            sql.append(" AND time <= #{endTime}");
        }

        sql.append(" GROUP BY user_id ORDER BY count DESC");
        return sql.toString();
    }
}

// 文件结尾：OperationLogSqlProvider.java
// 说明：如果需要更复杂的 SQL 片段复用（例如多处使用相同的 WHERE 片段），可考虑抽取私有方法或使用 org.apache.ibatis.jdbc.SQL 构建器。
// 安全提示：不要在 provider 中直接拼接用户输入到 SQL 文本（避免使用 String.format 或 + 合并用户数据），始终使用 #{param}。
