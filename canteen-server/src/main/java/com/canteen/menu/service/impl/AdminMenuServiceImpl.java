package com.canteen.menu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.common.exception.BusinessException;
import org.springframework.cache.annotation.CacheEvict;
import com.canteen.dish.dto.DishVO;
import com.canteen.dish.entity.Dish;
import com.canteen.dish.entity.DishSpec;
import com.canteen.dish.mapper.DishMapper;
import com.canteen.dish.mapper.DishSpecMapper;
import com.canteen.menu.dto.MenuRequest;
import com.canteen.menu.dto.MenuVO;
import com.canteen.menu.entity.Menu;
import com.canteen.menu.entity.MenuItem;
import com.canteen.menu.mapper.MenuItemMapper;
import com.canteen.menu.mapper.MenuMapper;
import com.canteen.menu.service.AdminMenuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminMenuServiceImpl implements AdminMenuService {

    private final MenuMapper menuMapper;
    private final MenuItemMapper menuItemMapper;
    private final DishMapper dishMapper;
    private final DishSpecMapper specMapper;

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public Page<MenuVO> listMenus(String menuDate, Integer mealType, Integer status, int page, int pageSize) {
        LambdaQueryWrapper<Menu> wrapper = new LambdaQueryWrapper<>();
        if (menuDate != null && !menuDate.isEmpty()) {
            wrapper.eq(Menu::getMenuDate, LocalDate.parse(menuDate));
        }
        if (mealType != null) {
            wrapper.eq(Menu::getMealType, mealType);
        }
        if (status != null) {
            wrapper.eq(Menu::getStatus, status);
        }
        wrapper.orderByDesc(Menu::getMenuDate).orderByAsc(Menu::getMealType);

        Page<Menu> result = menuMapper.selectPage(Page.of(page, pageSize), wrapper);
        Page<MenuVO> voPage = new Page<>(page, pageSize, result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toVO).toList());
        return voPage;
    }

    @Override
    @Transactional
    @CacheEvict(value = {"menu", "menu:weekly"}, allEntries = true)
    public MenuVO createMenu(MenuRequest request) {
        Menu existing = menuMapper.selectOne(new LambdaQueryWrapper<Menu>()
                .eq(Menu::getMenuDate, request.getMenuDate())
                .eq(Menu::getMealType, request.getMealType()));
        if (existing != null) {
            throw new BusinessException("该日期餐段已有菜谱，请使用编辑功能");
        }

        Menu menu = new Menu();
        menu.setMenuDate(request.getMenuDate());
        menu.setMealType(request.getMealType());
        menu.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        menu.setPublishedAt(LocalDateTime.now());
        menuMapper.insert(menu);

        if (request.getDishIds() != null && !request.getDishIds().isEmpty()) {
            saveMenuItems(menu.getId(), request.getDishIds());
        }

        log.info("发布菜谱: {} {}餐段 (ID={})", request.getMenuDate(), request.getMealType() == 1 ? "早" : "午", menu.getId());
        return getMenu(menu.getId());
    }

    @Override
    @Transactional
    public MenuVO updateMenu(Long id, MenuRequest request) {
        Menu menu = menuMapper.selectById(id);
        if (menu == null) throw new BusinessException("菜谱不存在");

        menu.setStatus(request.getStatus() != null ? request.getStatus() : menu.getStatus());
        menuMapper.updateById(menu);

        if (request.getDishIds() != null) {
            menuItemMapper.delete(new LambdaQueryWrapper<MenuItem>().eq(MenuItem::getMenuId, id));
            if (!request.getDishIds().isEmpty()) {
                saveMenuItems(id, request.getDishIds());
            }
        }

        return getMenu(id);
    }

    @Override
    public MenuVO getMenu(Long id) {
        Menu menu = menuMapper.selectById(id);
        if (menu == null) throw new BusinessException("菜谱不存在");
        return toVO(menu);
    }

    private void saveMenuItems(Long menuId, List<Long> dishIds) {
        for (int i = 0; i < dishIds.size(); i++) {
            Long dishId = dishIds.get(i);
            if (dishMapper.selectById(dishId) == null) {
                throw new BusinessException("菜品ID " + dishId + " 不存在");
            }
            MenuItem item = new MenuItem();
            item.setMenuId(menuId);
            item.setDishId(dishId);
            item.setSortOrder(i + 1);
            menuItemMapper.insert(item);
        }
    }

    private MenuVO toVO(Menu menu) {
        MenuVO vo = new MenuVO();
        BeanUtils.copyProperties(menu, vo);
        vo.setMealTypeName(menu.getMealType() == 1 ? "早餐" : "午餐");

        List<MenuItem> items = menuItemMapper.selectList(
                new LambdaQueryWrapper<MenuItem>().eq(MenuItem::getMenuId, menu.getId()).orderByAsc(MenuItem::getSortOrder));
        if (!items.isEmpty()) {
            List<Long> dishIds = items.stream().map(MenuItem::getDishId).toList();
            List<Dish> dishes = dishMapper.selectBatchIds(dishIds);
            Map<Long, Dish> dishMap = dishes.stream().collect(Collectors.toMap(Dish::getId, d -> d));
            Map<Long, List<DishSpec>> specMap = dishIds.isEmpty() ? new HashMap<>() :
                    specMapper.selectList(
                            new LambdaQueryWrapper<DishSpec>().in(DishSpec::getDishId, dishIds)
                    ).stream().collect(Collectors.groupingBy(DishSpec::getDishId));

            vo.setItems(items.stream().map(item -> {
                MenuVO.MenuItemVO itemVO = new MenuVO.MenuItemVO();
                Dish dish = dishMap.get(item.getDishId());
                if (dish != null) {
                    itemVO.setDishId(dish.getId());
                    itemVO.setDishName(dish.getName());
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
        }
        return vo;
    }
}
