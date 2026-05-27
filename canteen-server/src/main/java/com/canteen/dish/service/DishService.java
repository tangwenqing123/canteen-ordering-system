package com.canteen.dish.service;

import com.canteen.dish.dto.CategoryVO;
import com.canteen.dish.dto.DishVO;
import java.util.List;

public interface DishService {
    List<DishVO> listByMenu(String menuDate, Integer mealType);
    List<DishVO> listByCategory(Long categoryId);
    List<CategoryVO> listCategories();
}
