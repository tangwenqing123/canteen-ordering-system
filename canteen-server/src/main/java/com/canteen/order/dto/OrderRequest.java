package com.canteen.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class OrderRequest {
    @NotNull private String menuDate;
    @NotNull private Integer mealType;
    private String pickupTime;
    @NotEmpty @Valid private List<OrderItemRequest> items;

    @Data
    public static class OrderItemRequest {
        @NotNull private Long dishId;
        @NotNull private Long specId;
        @NotNull private Integer quantity;
    }
}
