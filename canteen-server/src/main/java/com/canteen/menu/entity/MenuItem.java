package com.canteen.menu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("menu_item")
public class MenuItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long menuId;
    private Long dishId;
    private Integer sortOrder;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
