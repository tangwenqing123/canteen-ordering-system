package com.canteen.menu.controller;

import com.canteen.common.response.Result;
import com.canteen.menu.dto.MenuVO;
import com.canteen.menu.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/menus")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping
    public Result<MenuVO> getMenu(@RequestParam String menuDate, @RequestParam Integer mealType) {
        return Result.success(menuService.getMenu(menuDate, mealType));
    }

    @GetMapping("/weekly")
    public Result<Map<String, List<MenuVO>>> weekly(@RequestParam String weekStart) {
        return Result.success(Map.of("list", menuService.getWeeklyMenu(weekStart)));
    }
}
