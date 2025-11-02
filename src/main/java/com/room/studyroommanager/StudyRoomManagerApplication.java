package com.room.studyroommanager;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 自习室预约管理系统主启动类
 * 
 * 系统功能：
 * - 用户注册登录
 * - 自习室信息管理
 * - 预约功能
 * - 管理员后台
 * 
 * @author StudyRoomManager
 */
@SpringBootApplication
@MapperScan("com.room.studyroommanager.mapper")
public class StudyRoomManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudyRoomManagerApplication.class, args);
    }

}
