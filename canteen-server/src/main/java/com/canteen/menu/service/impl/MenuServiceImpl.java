package com.canteen.menu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.canteen.dish.dto.DishVO;
import com.canteen.dish.entity.Dish;
import com.canteen.dish.entity.DishCategory;
import com.canteen.dish.entity.DishSpec;
import com.canteen.dish.mapper.DishCategoryMapper;
import com.canteen.dish.mapper.DishMapper;
import com.canteen.dish.mapper.DishSpecMapper;
import com.canteen.menu.dto.MenuVO;
import com.canteen.menu.entity.Menu;
import com.canteen.menu.entity.MenuItem;
import com.canteen.menu.mapper.MenuItemMapper;
import com.canteen.menu.mapper.MenuMapper;
import com.canteen.menu.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import org.springframework.cache.annotation.Cacheable;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {

    private final MenuMapper menuMapper;
    private final MenuItemMapper menuItemMapper;
    private final DishMapper dishMapper;
    private final DishCategoryMapper categoryMapper;
    private final DishSpecMapper specMapper;

    private static final Map<Integer, String> MEAL_TYPE_NAMES = Map.of(
            1, "早餐", 2, "午餐");

    @Override
    @Cacheable(value = "menu", key = "#menuDate + ':' + #mealType")
    public MenuVO getMenu(String menuDate, Integer mealType) {
        LocalDate date = LocalDate.parse(menuDate);
        Menu menu = menuMapper.selectOne(new LambdaQueryWrapper<Menu>()
                .eq(Menu::getMenuDate, date)
                .eq(Menu::getMealType, mealType)
                .eq(Menu::getStatus, 1));
        if (menu == null) return null;
        return toVO(menu);
    }

    @Override
    @Cacheable(value = "menu:weekly", key = "#weekStart")
    public List<MenuVO> getWeeklyMenu(String weekStart) {
        LocalDate start = LocalDate.parse(weekStart);
        LocalDate end = start.plusDays(6);
        List<Menu> menus = menuMapper.selectWeekly(start, end);
        return menus.stream().map(this::toVO).toList();
    }

    private MenuVO toVO(Menu menu) {
        MenuVO vo = new MenuVO();
        vo.setId(menu.getId());
        vo.setMenuDate(menu.getMenuDate());
        vo.setMealType(menu.getMealType());
        vo.setMealTypeName(MEAL_TYPE_NAMES.getOrDefault(menu.getMealType(), ""));

        List<MenuItem> items = menuItemMapper.selectList(
                new LambdaQueryWrapper<MenuItem>()
                        .eq(MenuItem::getMenuId, menu.getId())
                        .orderByAsc(MenuItem::getSortOrder));

        if (items.isEmpty()) {
            vo.setItems(Collections.emptyList());
            return vo;
        }

        List<Long> dishIds = items.stream().map(MenuItem::getDishId).toList();
        Map<Long, Dish> dishMap = dishMapper.selectBatchIds(dishIds).stream()
                .collect(Collectors.toMap(Dish::getId, d -> d));

        Map<Long, String> categoryMap = categoryMapper.selectList(
                new LambdaQueryWrapper<DishCategory>().eq(DishCategory::getStatus, 1)
        ).stream().collect(Collectors.toMap(DishCategory::getId, DishCategory::getName));

        Map<Long, List<DishSpec>> specMap = specMapper.selectList(
                new LambdaQueryWrapper<DishSpec>().in(DishSpec::getDishId, dishIds)
        ).stream().collect(Collectors.groupingBy(DishSpec::getDishId));

        vo.setItems(items.stream().map(mi -> {
            MenuVO.MenuItemVO itemVO = new MenuVO.MenuItemVO();
            itemVO.setDishId(mi.getDishId());
            Dish dish = dishMap.get(mi.getDishId());
            if (dish != null) {
                itemVO.setDishName(dish.getName());
                itemVO.setCategoryId(dish.getCategoryId());
                itemVO.setCategoryName(categoryMap.getOrDefault(dish.getCategoryId(), ""));
                itemVO.setPrice(dish.getPrice());
                itemVO.setImage(dish.getImage());
                List<DishSpec> specs = specMap.getOrDefault(dish.getId(), Collections.emptyList());
                itemVO.setSpecs(specs.stream().map(s -> {
                    DishVO.SpecVO sv = new DishVO.SpecVO();
                    BeanUtils.copyProperties(s, sv);
                    return sv;
                }).toList());
            }
            return itemVO;
        }).toList());

        return vo;
    }
}
