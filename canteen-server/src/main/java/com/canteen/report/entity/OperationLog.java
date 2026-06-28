package com.canteen.report.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("operation_log")
public class OperationLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("admin_id")
    private Long operatorId;
    @TableField(exist = false)
    private Integer operatorType;
    private String module;
    private String action;
    private Long targetId;
    private String detail;
    private String ip;
    @TableField("create_time")
    private LocalDateTime createdAt;
}
