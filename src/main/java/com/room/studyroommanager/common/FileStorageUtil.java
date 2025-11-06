package com.room.studyroommanager.common;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.UUID;

/**
 * 文件存储工具类
 * 功能：保存上传的房间图片到本地目录，并返回相对访问路径
 */
public class FileStorageUtil {

    /** 上传基础目录（项目根目录下的 uploads） */
    private static final String BASE_DIR = System.getProperty("user.dir") + File.separator + "uploads";

    /**
     * 保存房间图片
     * @param file 上传文件
     * @return 相对访问路径，如：/uploads/rooms/2025-11-06/uuid.jpg
     * @throws IOException 保存失败时抛出
     */
    public static String saveRoomImage(MultipartFile file) throws IOException {
        // 日期分目录，便于管理
        String dateDir = LocalDate.now().toString();
        String ext = getExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID().toString().replaceAll("-", "") + ext;

        Path dir = Paths.get(BASE_DIR, "rooms", dateDir);
        Files.createDirectories(dir);

        Path target = dir.resolve(filename);
        file.transferTo(target.toFile());

        // 返回相对访问路径（供前端 <img> 使用）
        String relative = "/uploads/rooms/" + dateDir + "/" + filename;
        return relative;
    }

    /**
     * 获取文件扩展名，默认 .jpg
     */
    private static String getExtension(String originalName) {
        if (originalName == null) return ".jpg";
        int idx = originalName.lastIndexOf('.');
        if (idx == -1) return ".jpg";
        String ext = originalName.substring(idx).toLowerCase();
        // 仅允许常见图片后缀
        if (!ext.matches("\\.(jpg|jpeg|png)")) {
            return ".jpg";
        }
        return ext;
    }
}

