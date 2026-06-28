package com.canteen.dish.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.canteen.dish.dto.CategoryVO;
import com.canteen.dish.dto.DishVO;
import com.canteen.dish.entity.Dish;
import com.canteen.dish.entity.DishCategory;
import com.canteen.dish.entity.DishSpec;
import com.canteen.dish.mapper.DishCategoryMapper;
import com.canteen.dish.mapper.DishMapper;
import com.canteen.dish.mapper.DishSpecMapper;
import com.canteen.dish.service.DishService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import org.springframework.cache.annotation.Cacheable;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DishServiceImpl implements DishService {

    private final DishMapper dishMapper;
    private final DishCategoryMapper categoryMapper;
    private final DishSpecMapper specMapper;

    @Override
    public List<DishVO> listByMenu(String menuDate, Integer mealType) {
        List<Dish> dishes = dishMapper.selectByMenu(menuDate, mealType);
        return toVOList(dishes);
    }

    @Override
    @Cacheable(value = "dish:list", key = "#categoryId != null ? #categoryId : 'all'")
    public List<DishVO> listByCategory(Long categoryId) {
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<Dish>()
                .eq(Dish::getStatus, 1);
        if (categoryId != null) {
            wrapper.eq(Dish::getCategoryId, categoryId);
        }
        List<Dish> dishes = dishMapper.selectList(wrapper);
        return toVOList(dishes);
    }

    @Override
    @Cacheable(value = "dish:category")
    public List<CategoryVO> listCategories() {
        List<DishCategory> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<DishCategory>()
                        .eq(DishCategory::getStatus, 1)
                        .orderByAsc(DishCategory::getSortOrder));
        return categories.stream().map(c -> {
            CategoryVO vo = new CategoryVO();
            BeanUtils.copyProperties(c, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    private List<DishVO> toVOList(List<Dish> dishes) {
        if (dishes.isEmpty()) return Collections.emptyList();

        Map<Long, String> categoryMap = categoryMapper.selectList(
                new LambdaQueryWrapper<DishCategory>().eq(DishCategory::getStatus, 1)
        ).stream().collect(Collectors.toMap(DishCategory::getId, DishCategory::getName));

        List<Long> dishIds = dishes.stream().map(Dish::getId).toList();
        Map<Long, List<DishSpec>> specMap = specMapper.selectList(
                new LambdaQueryWrapper<DishSpec>().in(DishSpec::getDishId, dishIds)
        ).stream().collect(Collectors.groupingBy(DishSpec::getDishId));

        return dishes.stream().map(d -> {
            DishVO vo = new DishVO();
            BeanUtils.copyProperties(d, vo);
            vo.setCategoryName(categoryMap.getOrDefault(d.getCategoryId(), ""));
            List<DishSpec> specs = specMap.getOrDefault(d.getId(), Collections.emptyList());
            vo.setSpecs(specs.stream().map(s -> {
                DishVO.SpecVO sv = new DishVO.SpecVO();
                BeanUtils.copyProperties(s, sv);
                return sv;
            }).toList());
            return vo;
        }).toList();
    }
}
