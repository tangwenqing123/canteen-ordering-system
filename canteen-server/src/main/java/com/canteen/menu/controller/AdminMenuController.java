package com.canteen.menu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.common.response.Result;
import com.canteen.menu.dto.MenuRequest;
import com.canteen.menu.dto.MenuVO;
import com.canteen.menu.service.AdminMenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/menus")
@RequiredArgsConstructor
public class AdminMenuController {

    private final AdminMenuService adminMenuService;

    @GetMapping
    public Result<Page<MenuVO>> list(
            @RequestParam(required = false) String menuDate,
            @RequestParam(required = false) Integer mealType,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(adminMenuService.listMenus(menuDate, mealType, status, page, pageSize));
    }

    @GetMapping("/{id}")
    public Result<MenuVO> get(@PathVariable Long id) {
        return Result.success(adminMenuService.getMenu(id));
    }

    @PostMapping
    public Result<MenuVO> create(@Valid @RequestBody MenuRequest request) {
        return Result.success(adminMenuService.createMenu(request));
    }

    @PutMapping("/{id}")
    public Result<MenuVO> update(@PathVariable Long id, @Valid @RequestBody MenuRequest request) {
        return Result.success(adminMenuService.updateMenu(id, request));
    }
}
