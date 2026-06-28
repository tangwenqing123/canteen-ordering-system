package com.canteen.dish.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class AdminDishRequest {
    @NotBlank(message = "菜品名称不能为空")
    private String name;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    private BigDecimal price;
    private String image;
    private String description;
    private Integer status;
    private List<SpecItem> specs;

    @Data
    public static class SpecItem {
        private String name;
        private BigDecimal price;
        private Integer stock;
    }
}
