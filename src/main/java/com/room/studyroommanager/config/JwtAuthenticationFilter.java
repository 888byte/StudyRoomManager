package com.room.studyroommanager.config;

import com.room.studyroommanager.common.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

/**
 * JWT 认证过滤器
 * 用于处理每个请求中的 JWT Token 验证
 * 
 * @author StudyRoomManager
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final JwtUtil jwtUtil;
    
    /**
     * JWT Token 前缀
     */
    private static final String TOKEN_PREFIX = "Bearer ";
    
    /**
     * Authorization 请求头名称
     */
    private static final String HEADER_NAME = "Authorization";
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        try {
            // 1. 从请求头中获取 JWT Token
            String jwt = getJwtFromRequest(request);
            
            // 2. 如果 Token 存在则设置认证信息（不再依赖 SecurityContext 为空）
            if (StringUtils.hasText(jwt)) {
                validateTokenAndSetAuthentication(request, jwt);
            } else {
                log.debug("请求未包含 Bearer Token，跳过 JWT 验证");
            }
        } catch (Exception e) {
            log.error("JWT 认证过滤器处理异常: {}", e.getMessage(), e);
            // 认证失败时不抛出异常，让请求继续，由后续的安全配置处理
        }
        
        // 3. 继续执行过滤器链
        filterChain.doFilter(request, response);
    }
    
    /**
     * 从请求中提取 JWT Token
     * 
     * @param request HTTP 请求
     * @return JWT Token 字符串，如果不存在则返回 null
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(HEADER_NAME);
        
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(TOKEN_PREFIX)) {
            return bearerToken.substring(TOKEN_PREFIX.length());
        }
        
        return null;
    }
    
    /**
     * 验证 Token 并设置认证信息
     * 
     * @param request HTTP 请求
     * @param jwt JWT Token
     */
    private void validateTokenAndSetAuthentication(HttpServletRequest request, String jwt) {
        try {
            // 1. 从 Token 中获取用户信息
            String username = jwtUtil.getUsernameFromToken(jwt);
            Long userId = jwtUtil.getUserIdFromToken(jwt);
            String role = jwtUtil.getRoleFromToken(jwt);
            
            // 2. 验证 Token 是否有效
            if (jwtUtil.validateToken(jwt, username)) {
                // 3. 创建认证对象
                SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role);
                UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(username, null, Collections.singletonList(authority));
                
                // 4. 设置认证详情
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                // 5. 将用户ID添加到请求属性中，供控制器使用
                request.setAttribute("userId", userId);
                request.setAttribute("username", username);
                request.setAttribute("role", role);
                
                // 6. 设置到安全上下文中
                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                log.debug("JWT 认证成功，用户: {}, 角色: {}", username, role);
            } else {
                log.warn("JWT Token 验证失败，用户: {}", username);
            }
        } catch (Exception e) {
            log.warn("JWT Token 处理异常: {}", e.getMessage());
        }
    }
    
    /**
     * 判断是否需要过滤该请求
     * 对于某些公开接口（如登录、注册），可以跳过 JWT 验证
     * 
     * @param request HTTP 请求
     * @return true 表示跳过过滤，false 表示需要过滤
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        String method = request.getMethod();
        // 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(method)) {
            return true;
        }
        // 公开认证接口：登录、注册、用户名检查
        if ("/auth/login".equals(path) || "/auth/register".equals(path) || "/auth/check-username".equals(path)) {
            return true;
        }
        // 文档与开放资源
        if (path.startsWith("/swagger-ui") || path.startsWith("/v3/api-docs") || "/doc.html".equals(path)) {
            return true;
        }
        // 静态资源常见放行
        if (path.startsWith("/webjars/") || "/favicon.ico".equals(path) || "/error".equals(path)) {
            return true;
        }
        // 其他路径需要过滤
        return false;
    }
}