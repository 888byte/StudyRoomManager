package com.room.studyroommanager;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 自习室预约管理系统 - Spring Boot 主启动类
 * 
 * 功能说明：
 * 1. 启动 Spring Boot 应用
 * 2. 自动扫描并注册 MyBatis Mapper 接口
 * 3. 启用 Spring Boot 自动配置
 * 
 * @author StudyRoomManager
 * @version 1.0
 */
@SpringBootApplication
@MapperScan("com.room.studyroommanager.mapper")
public class StudyRoomManagerApplication {

    /**
     * 应用程序入口点
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(StudyRoomManagerApplication.class, args);
        System.out.println("=================================");
        System.out.println("自习室预约管理系统启动成功！");
        System.out.println("访问地址: http://localhost:8080/api");
        System.out.println("=================================");
    }

}
