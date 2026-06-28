package com.canteen.notification.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("notification")
public class Notification {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    @TableField("notify_type")
    private String type;
    private String content;
    @TableField(exist = false)
    private String image;
    @TableField(exist = false)
    private Integer isPush;
    @TableField(exist = false)
    private Long publishedBy;
    @TableField("publish_time")
    private LocalDateTime publishedAt;
    private Integer status;
    @TableField("create_time")
    private LocalDateTime createdAt;
    @TableField("update_time")
    private LocalDateTime updatedAt;
}
