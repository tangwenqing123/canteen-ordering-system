package com.canteen.feedback.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("feedback")
public class Feedback {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String feedbackType;
    private String content;
    private String images;
    private Integer isAnonymous;
    private String replyContent;
    @TableField(exist = false)
    private Long replyBy;
    @TableField("reply_time")
    private LocalDateTime replyAt;
    private Integer status;
    @TableField("create_time")
    private LocalDateTime createdAt;
    @TableField("update_time")
    private LocalDateTime updatedAt;
}
