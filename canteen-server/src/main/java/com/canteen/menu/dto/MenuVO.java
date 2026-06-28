package com.canteen.menu.dto;

import com.canteen.dish.dto.DishVO;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Data
public class MenuVO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private LocalDate menuDate;
    private Integer mealType;
    private String mealTypeName;
    private List<MenuItemVO> items;

    @Data
    public static class MenuItemVO implements Serializable {
        private static final long serialVersionUID = 1L;
        private Long dishId;
        private String dishName;
        private Long categoryId;
        private String categoryName;
        private java.math.BigDecimal price;
        private String image;
        private List<DishVO.SpecVO> specs;
    }
}
