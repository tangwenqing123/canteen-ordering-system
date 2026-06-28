package com.canteen.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("canteen_order")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long menuId;
    private LocalDate menuDate;
    private Integer mealType;
    private BigDecimal totalAmount;
    private Integer status;
    private String cancelReason;
    @TableField("cancel_time")
    private LocalDateTime cancelTime;
    private String pickupTime;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
