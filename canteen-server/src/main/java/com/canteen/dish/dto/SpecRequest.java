package com.canteen.dish.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class SpecRequest {
    @NotNull(message = "菜品不能为空")
    private Long dishId;

    @NotBlank(message = "规格名称不能为空")
    private String name;

    private BigDecimal price;
    private Integer stock;
}
