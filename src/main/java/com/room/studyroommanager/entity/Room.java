package com.room.studyroommanager.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 自习室实体类
 * @author System
 * @since 2024-11-02
 */
@Schema(description = "自习室实体")
@TableName("room")
public class Room {

    /**
     * 主键ID
     */
    @Schema(description = "自习室ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 自习室名称
     */
    @Schema(description = "自习室名称")
    @TableField("name")
    private String name;

    /**
     * 座位容量
     */
    @Schema(description = "座位容量")
    @TableField("capacity")
    private Integer capacity;

    /**
     * 剩余座位数量
     */
    @Schema(description = "剩余座位数量")
    @TableField("unused")
    private Integer unused;

    /**
     * 自习室状态：可用、维护中
     */
    @Schema(description = "自习室状态")
    @TableField("status")
    private String status;

    /**
     * 位置信息
     */
    @Schema(description = "位置信息")
    @TableField("location")
    private String location;

    /**
     * 图片URL（管理员上传）
     */
    @Schema(description = "房间图片URL")
    @TableField("img")
    private String img;



    // 构造方法
    public Room() {}

    public Room(String name, Integer capacity, String status, String location) {
        this.name = name;
        this.capacity = capacity;
        this.status = status;
        this.location = location;
    }

    // Getter和Setter方法
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Integer getUnused() {
        return unused;
    }

    public void setUnused(Integer unused) {
        this.unused = unused;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }



    @Override
    public String toString() {
        return "Room{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", capacity=" + capacity +
                ", unused=" + unused +
                ", status='" + status + '\'' +
                ", location='" + location + '\'' +
                ", img='" + img + '\'' +
                '}';
    }

    /**
     * 自习室状态常量
     */
    public static class Status {
        public static final String AVAILABLE = "可用";
        public static final String MAINTENANCE = "维护中";
        public static final String OCCUPIED = "已占用";
    }
}
