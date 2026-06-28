package com.canteen.dish.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.dish.dto.*;
import com.canteen.dish.entity.DishCategory;
import com.canteen.dish.entity.DishSpec;
import java.util.List;

public interface AdminDishService {
    Page<AdminDishVO> listDishes(String keyword, Long categoryId, Integer status, int page, int pageSize);
    AdminDishVO createDish(AdminDishRequest request);
    AdminDishVO updateDish(Long id, AdminDishRequest request);
    void deleteDish(Long id);

    List<DishCategory> listCategories();
    DishCategory createCategory(CategoryRequest request);
    DishCategory updateCategory(Long id, CategoryRequest request);
    void deleteCategory(Long id);

    List<DishSpec> listSpecs(Long dishId);
    DishSpec createSpec(SpecRequest request);
    DishSpec updateSpec(Long id, SpecRequest request);
    void deleteSpec(Long id);
}
