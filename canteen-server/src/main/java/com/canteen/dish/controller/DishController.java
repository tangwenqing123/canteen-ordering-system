package com.canteen.dish.controller;

import com.canteen.common.response.Result;
import com.canteen.dish.dto.CategoryVO;
import com.canteen.dish.dto.DishVO;
import com.canteen.dish.service.DishService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/dishes")
@RequiredArgsConstructor
public class DishController {

    private final DishService dishService;

    @GetMapping
    public Result<Map<String, List<DishVO>>> list(
            @RequestParam(required = false) String menuDate,
            @RequestParam(required = false) Integer mealType,
            @RequestParam(required = false) Long categoryId) {
        List<DishVO> list;
        if (menuDate != null && mealType != null) {
            list = dishService.listByMenu(menuDate, mealType);
        } else {
            list = dishService.listByCategory(categoryId);
        }
        return Result.success(Map.of("list", list));
    }

    @GetMapping("/categories")
    public Result<Map<String, List<CategoryVO>>> categories() {
        return Result.success(Map.of("list", dishService.listCategories()));
    }
}
