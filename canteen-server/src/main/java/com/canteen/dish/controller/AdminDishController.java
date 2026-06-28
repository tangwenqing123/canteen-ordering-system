package com.canteen.dish.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.common.response.Result;
import com.canteen.dish.dto.*;
import com.canteen.dish.entity.DishCategory;
import com.canteen.dish.entity.DishSpec;
import com.canteen.dish.service.AdminDishService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/dishes")
@RequiredArgsConstructor
public class AdminDishController {

    private final AdminDishService adminDishService;

    @GetMapping
    public Result<Page<AdminDishVO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(adminDishService.listDishes(keyword, categoryId, status, page, pageSize));
    }

    @PostMapping
    public Result<AdminDishVO> create(@Valid @RequestBody AdminDishRequest request) {
        return Result.success(adminDishService.createDish(request));
    }

    @PutMapping("/{id}")
    public Result<AdminDishVO> update(@PathVariable Long id, @Valid @RequestBody AdminDishRequest request) {
        return Result.success(adminDishService.updateDish(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        adminDishService.deleteDish(id);
        return Result.success();
    }

    @GetMapping("/categories")
    public Result<List<DishCategory>> listCategories() {
        return Result.success(adminDishService.listCategories());
    }

    @PostMapping("/categories")
    public Result<DishCategory> createCategory(@Valid @RequestBody CategoryRequest request) {
        return Result.success(adminDishService.createCategory(request));
    }

    @PutMapping("/categories/{id}")
    public Result<DishCategory> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return Result.success(adminDishService.updateCategory(id, request));
    }

    @DeleteMapping("/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        adminDishService.deleteCategory(id);
        return Result.success();
    }

    @GetMapping("/specs")
    public Result<List<DishSpec>> listSpecs(@RequestParam(required = false) Long dishId) {
        return Result.success(adminDishService.listSpecs(dishId));
    }

    @PostMapping("/specs")
    public Result<DishSpec> createSpec(@Valid @RequestBody SpecRequest request) {
        return Result.success(adminDishService.createSpec(request));
    }

    @PutMapping("/specs/{id}")
    public Result<DishSpec> updateSpec(@PathVariable Long id, @Valid @RequestBody SpecRequest request) {
        return Result.success(adminDishService.updateSpec(id, request));
    }

    @DeleteMapping("/specs/{id}")
    public Result<Void> deleteSpec(@PathVariable Long id) {
        adminDishService.deleteSpec(id);
        return Result.success();
    }
}
