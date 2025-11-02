package com.room.studyroommanager.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger 配置类
 * 配置 API 文档生成和 JWT 认证支持
 * 
 * @author StudyRoomManager
 */
@Configuration
public class SwaggerConfig {
    
    /**
     * JWT 安全方案名称
     */
    private static final String SECURITY_SCHEME_NAME = "bearerAuth";
    
    /**
     * 配置 OpenAPI 文档
     * 
     * @return OpenAPI 配置
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                // 基本信息配置
                .info(new Info()
                        .title("自习室预约系统 API")
                        .description("Study Room Booking System - 提供用户认证、自习室管理、预约管理等功能的 RESTful API")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("StudyRoomManager Team")
                                .email("support@studyroom.com")
                                .url("https://github.com/studyroom/manager"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                
                // JWT 认证配置
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                        .name(SECURITY_SCHEME_NAME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("请输入 JWT Token，格式：Bearer {token}")));
    }
}