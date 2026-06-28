package com.canteen.dish.dto;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class DishVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private Long categoryId;
    private String categoryName;
    private BigDecimal price;
    private String image;
    private String description;
    private List<SpecVO> specs;

    @Data
    public static class SpecVO implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long id;
        private String name;
        private BigDecimal price;
        private Integer stock;
    }
}
