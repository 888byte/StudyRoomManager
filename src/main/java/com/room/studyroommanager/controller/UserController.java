package com.room.studyroommanager.controller;

import com.room.studyroommanager.common.Result;
import com.room.studyroommanager.entity.User;
import com.room.studyroommanager.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户控制器
 * 提供管理员查看用户简易列表的接口
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 管理员获取用户简易列表（用于前端映射显示用户名）
     * 仅返回 user 表字段：id、username、role、create_time
     */
    @GetMapping("/admin/simple-list")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "管理员获取用户简易列表")
    public Result<List<Map<String, Object>>> listSimple() {
        List<User> users = userService.listAllBasic();
        // 按字段严格映射，不增加额外属性
        List<Map<String, Object>> list = users.stream().map(u -> {
            Map<String, Object> m = new java.util.HashMap<>();
            m.put("id", u.getId());
            m.put("username", u.getUsername());
            m.put("role", u.getRole());
            m.put("create_time", u.getCreateTime());
            return m;
        }).collect(Collectors.toList());
        return Result.success(list);
    }

    /**
     * 管理员更新用户角色
     * 仅更新 user 表的 role 字段
     */
    @PutMapping("/admin/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "管理员更新用户角色")
    public Result<String> updateRole(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String role = body == null ? null : body.get("role");
        userService.updateRole(id, role);
        return Result.success("角色更新成功");
    }

    /**
     * 管理员删除用户
     * 直接根据 ID 删除 user 表记录
     */
    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "管理员删除用户")
    public Result<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("用户删除成功");
    }
}
