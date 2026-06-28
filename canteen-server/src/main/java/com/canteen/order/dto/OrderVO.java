package com.canteen.order.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderVO {
    private Long id;
    private String orderNo;
    private Long userId;
    private String userName;
    private String employeeNo;
    private String department;
    private LocalDate menuDate;
    private Integer mealType;
    private String mealTypeName;
    private BigDecimal totalAmount;
    private Integer status;
    private String statusName;
    private String cancelReason;
    private String pickupTime;
    private LocalDateTime createdAt;
    private List<OrderItemVO> items;

    @Data
    public static class OrderItemVO {
        private Long dishId;
        private String dishName;
        private Long specId;
        private String specName;
        private BigDecimal price;
        private Integer quantity;
    }
}
