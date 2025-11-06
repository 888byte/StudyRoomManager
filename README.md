# Study Room Booking System（自习室预约系统）

## 1. 项目简介
自习室预约系统，支持用户注册登录、房间管理（新增/编辑/维护状态）、预约与取消、图片上传与展示、操作日志记录。系统采用前后端分离架构，后端提供 RESTful API，前端基于 Element Plus 实现管理与使用界面。
- 角色：`STUDENT`、`ADMIN`
- 统一返回：`Result`（成功/失败统一格式）
- 接口前缀：`/api`（由 `server.servlet.context-path` 控制）
- 图片上传：单文件最大 2MB，超过限制后端返回 400，前端有预校验

## 2. 技术栈
- 后端
  - `Spring Boot 3.1.5`（Web、Validation、Actuator）
  - `Spring Security`（JWT 鉴权）
  - `MyBatis-Plus 3.5.7`（数据访问与分页）
  - `springdoc-openapi 2.2.0`（Swagger 文档）
  - `jjwt 0.11.5`（JWT 令牌）
  - `MySQL Connector/J`（MySQL 驱动）
  - `Lombok`（简化实体与日志）
- 前端
  - `Vue 3.3.4`
  - `Vite 4.4.5`
  - `Element Plus 2.3.8`
  - `Pinia 2.1.6`
  - `Vue Router 4.2.4`
  - `Axios 1.4.0`
  - `ECharts 6.0.0`

## 3. 数据库配置说明
在 `src/main/resources/application.yml` 配置 MySQL 连接（示例）：
```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/study_room_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: 1234
server:
  port: 8080
  servlet:
    context-path: /api
```
- 建议提前创建数据库：`study_room_db`
- MyBatis-Plus 已开启下划线转驼峰（`map-underscore-to-camel-case: true`）
- 主键策略为自增（`id-type: auto`）

## 4. 初始化 SQL
在 MySQL 中执行以下脚本初始化表结构（严格按字段设计，不增加额外字段）：
```sql
-- 1) 用户表 user
CREATE TABLE `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `username` VARCHAR(50),
  `password` VARCHAR(255),
  `role` VARCHAR(20),
  `create_time` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2) 自习室表 room
CREATE TABLE `room` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(50),
  `capacity` INT,
  `unused` INT,
  `status` VARCHAR(20),
  `location` VARCHAR(100),
  `img` VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3) 预约表 booking
CREATE TABLE `booking` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT,
  `room_id` BIGINT,
  `start_time` DATETIME,
  `end_time` DATETIME,
  `status` VARCHAR(20),
  `create_time` DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4) 操作日志表 operation_log
CREATE TABLE `operation_log` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT,
  `action` VARCHAR(100),
  `time` DATETIME,
  `detail` TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 5. 后端运行步骤
环境要求：`JDK 17`、`Maven 3.8+`（或使用项目自带 `mvnw.cmd`）
```bash
# 1) 打包（推荐）
./mvnw.cmd clean package -DskipTests

# 2) 启动（若 8080 被占用可改端口）
java -jar target/StudyRoomManager-0.0.1-SNAPSHOT.jar
# 或指定端口
java -jar target/StudyRoomManager-0.0.1-SNAPSHOT.jar --server.port=8081
```
说明：
- 访问地址前缀为 `http://localhost:8080/api`（或你指定端口）
- 已配置上传大小：单文件与请求均为 `2MB`

## 6. 前端运行步骤
环境要求：`Node.js 18+`
```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 启动开发服务（vite）
npm run dev
```
默认端口见 `frontend/vite.config.js`（当前配置为 `3001`），后端代理指向 `http://localhost:8080`：
```js
server: {
  port: 3001,
  proxy: { '/api': { target: 'http://localhost:8080', changeOrigin: true } }
}
```
如后端端口变更，请同步修改 `target`。

## 7. 常见问题
- 端口占用（8080）：使用 `--server.port=8081` 启动或修改 `application.yml` 的 `server.port`
- Java 版本错误（class file version 61/57）：请确认使用 `JDK 17`
- 数据库无法连接：确认库 `study_room_db` 已创建、账号密码正确、端口开放
- 图片上传超过 2MB：
  - 前端会拦截并提示，后端返回 400 与中文提示“图片大小不能超过 2MB”
  - 请压缩图片或降低分辨率后重试
- 跨域/接口无法访问：确保使用前端内置代理访问 `/api`，后端 `context-path` 为 `/api`
- 容量调整后剩余座位计算：
  - 后端已在服务层按“已占用=旧容量-旧剩余”重算 `unused`，保证占用不丢失

## 8. 版本依赖表
| 组件/库 | 版本 |
| --- | --- |
| Spring Boot | 3.1.5 |
| Spring Security | 与 Spring Boot 3.1.5 对应 |
| MyBatis-Plus | 3.5.7 |
| springdoc-openapi（WebMVC UI） | 2.2.0 |
| JJWT | 0.11.5 |
| MySQL Connector/J | 随 Spring Boot 管理（8.x） |
| Lombok | 由 Spring Boot 管理 |
| Java | 17 |
| Vue | 3.3.4 |
| Vite | 4.4.5 |
| Element Plus | 2.3.8 |
| Pinia | 2.1.6 |
| Vue Router | 4.2.4 |
| Axios | 1.4.0 |
| ECharts | 6.0.0 |

---
- 后端根路径：`/api`
- 上传大小限制：`2MB`
