package com.canteen.survey.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("survey")
public class Survey {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String description;
    @TableField("begin_time")
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    @TableLogic
    private Integer deleted;
    @TableField(exist = false)
    private Long createdBy;
    @TableField("create_time")
    private LocalDateTime createdAt;
    @TableField("update_time")
    private LocalDateTime updatedAt;
}
