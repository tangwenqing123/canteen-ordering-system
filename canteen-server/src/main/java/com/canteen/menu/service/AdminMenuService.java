package com.canteen.menu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.menu.dto.MenuRequest;
import com.canteen.menu.dto.MenuVO;

public interface AdminMenuService {
    Page<MenuVO> listMenus(String menuDate, Integer mealType, Integer status, int page, int pageSize);
    MenuVO createMenu(MenuRequest request);
    MenuVO updateMenu(Long id, MenuRequest request);
    MenuVO getMenu(Long id);
}
