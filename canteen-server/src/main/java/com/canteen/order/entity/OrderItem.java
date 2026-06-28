package com.canteen.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("order_item")
public class OrderItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long dishId;
    private Long specId;
    private String dishName;
    private String specName;
    private BigDecimal price;
    private Integer quantity;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
