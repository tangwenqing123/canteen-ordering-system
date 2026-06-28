package com.canteen.dish.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class AdminDishVO {
    private Long id;
    private String name;
    private Long categoryId;
    private String categoryName;
    private BigDecimal price;
    private String image;
    private String description;
    private Integer status;
    private List<SpecVO> specs;
    private String createdAt;
    private String updatedAt;

    @Data
    public static class SpecVO {
        private Long id;
        private String name;
        private BigDecimal price;
        private Integer stock;
    }
}
