package com.canteen.menu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("menu")
public class Menu {
    @TableId(type = IdType.AUTO)
    private Long id;
    private LocalDate menuDate;
    private Integer mealType;
    private Integer status;
    @TableField(exist = false)
    private LocalDateTime publishedAt;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
