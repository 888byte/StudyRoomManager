package com.room.studyroommanager.controller;

import com.room.studyroommanager.common.FileStorageUtil;
import com.room.studyroommanager.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.Map;

/**
 * 文件上传控制器
 * 功能：管理员上传房间图片，返回可访问的图片URL
 */
@RestController
@RequestMapping("/upload")
@Tag(name = "文件上传", description = "图片上传相关接口")
public class UploadController {

    /**
     * 上传房间图片（管理员）
     * 前端使用 Element Plus 的 el-upload，字段名默认为 file
     */
    @PostMapping("/image")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "上传房间图片", description = "管理员上传房间图片，返回图片URL")
    public Result<Map<String, String>> uploadRoomImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return Result.error("上传文件不能为空");
            }
            // 文件大小限制：不超过2MB
            if (file.getSize() > 2 * 1024 * 1024) {
                return Result.error("图片大小不能超过2MB");
            }

            String relativePath = FileStorageUtil.saveRoomImage(file);
            // 应用上下文路径在 application.yml 中配置为 /api
            String url = "/api" + relativePath;
            return Result.success("上传成功", Collections.singletonMap("url", url));
        } catch (Exception e) {
            return Result.error("图片上传失败，请稍后重试");
        }
    }
}

