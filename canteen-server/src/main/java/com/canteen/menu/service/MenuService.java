package com.canteen.menu.service;

import com.canteen.menu.dto.MenuVO;

import java.util.List;

public interface MenuService {
    MenuVO getMenu(String menuDate, Integer mealType);
    List<MenuVO> getWeeklyMenu(String weekStart);
}
