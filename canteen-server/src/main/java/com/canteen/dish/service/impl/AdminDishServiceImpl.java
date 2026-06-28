package com.canteen.dish.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.common.exception.BusinessException;
import org.springframework.cache.annotation.CacheEvict;
import com.canteen.dish.dto.*;
import com.canteen.dish.entity.Dish;
import com.canteen.dish.entity.DishCategory;
import com.canteen.dish.entity.DishSpec;
import com.canteen.dish.mapper.DishCategoryMapper;
import com.canteen.dish.mapper.DishMapper;
import com.canteen.dish.mapper.DishSpecMapper;
import com.canteen.dish.service.AdminDishService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminDishServiceImpl implements AdminDishService {

    private final DishMapper dishMapper;
    private final DishCategoryMapper categoryMapper;
    private final DishSpecMapper specMapper;

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ==================== 菜品 CRUD ====================

    @Override
    public Page<AdminDishVO> listDishes(String keyword, Long categoryId, Integer status, int page, int pageSize) {
        LambdaQueryWrapper<Dish> wrapper = new LambdaQueryWrapper<Dish>()
                .ne(Dish::getStatus, 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Dish::getName, keyword);
        }
        if (categoryId != null) {
            wrapper.eq(Dish::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(Dish::getStatus, status);
        }
        wrapper.orderByDesc(Dish::getCreatedAt);

        Page<Dish> result = dishMapper.selectPage(Page.of(page, pageSize), wrapper);
        Map<Long, String> categoryMap = getCategoryMap();
        Map<Long, List<DishSpec>> specMap = getSpecMap(result.getRecords().stream().map(Dish::getId).toList());

        Page<AdminDishVO> voPage = new Page<>(page, pageSize, result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(d -> toVO(d, categoryMap, specMap)).toList());
        return voPage;
    }

    @Override
    @Transactional
    @CacheEvict(value = {"dish:list", "dish:category"}, allEntries = true)
    public AdminDishVO createDish(AdminDishRequest request) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(request, dish);
        if (dish.getStatus() == null) dish.setStatus(1);
        dishMapper.insert(dish);

        if (request.getSpecs() != null && !request.getSpecs().isEmpty()) {
            for (AdminDishRequest.SpecItem s : request.getSpecs()) {
                DishSpec spec = new DishSpec();
                spec.setDishId(dish.getId());
                spec.setName(s.getName());
                spec.setPrice(s.getPrice());
                spec.setStock(s.getStock() != null ? s.getStock() : 0);
                specMapper.insert(spec);
            }
        }
        log.info("新增菜品: {} (ID={})", dish.getName(), dish.getId());
        return getDishVO(dish.getId());
    }

    @Override
    @Transactional
    @CacheEvict(value = {"dish:list", "dish:category"}, allEntries = true)
    public AdminDishVO updateDish(Long id, AdminDishRequest request) {
        Dish dish = dishMapper.selectById(id);
        if (dish == null) throw new BusinessException("菜品不存在");
        BeanUtils.copyProperties(request, dish);
        dish.setId(id);
        dishMapper.updateById(dish);

        if (request.getSpecs() != null) {
            specMapper.delete(new LambdaQueryWrapper<DishSpec>().eq(DishSpec::getDishId, id));
            for (AdminDishRequest.SpecItem s : request.getSpecs()) {
                DishSpec spec = new DishSpec();
                spec.setDishId(id);
                spec.setName(s.getName());
                spec.setPrice(s.getPrice());
                spec.setStock(s.getStock() != null ? s.getStock() : 0);
                specMapper.insert(spec);
            }
        }
        return getDishVO(id);
    }

    @Override
    @CacheEvict(value = {"dish:list", "dish:category"}, allEntries = true)
    public void deleteDish(Long id) {
        Dish dish = dishMapper.selectById(id);
        if (dish == null) throw new BusinessException("菜品不存在");
        dish.setStatus(0);
        dishMapper.updateById(dish);
        log.info("删除菜品: {} (ID={})", dish.getName(), id);
    }

    // ==================== 分类 CRUD ====================

    @Override
    public List<DishCategory> listCategories() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<DishCategory>()
                        .ne(DishCategory::getStatus, 0)
                        .orderByAsc(DishCategory::getSortOrder));
    }

    @Override
    public DishCategory createCategory(CategoryRequest request) {
        DishCategory cat = new DishCategory();
        BeanUtils.copyProperties(request, cat);
        if (cat.getStatus() == null) cat.setStatus(1);
        if (cat.getSortOrder() == null) cat.setSortOrder(0);
        categoryMapper.insert(cat);
        return cat;
    }

    @Override
    public DishCategory updateCategory(Long id, CategoryRequest request) {
        DishCategory cat = categoryMapper.selectById(id);
        if (cat == null) throw new BusinessException("分类不存在");
        BeanUtils.copyProperties(request, cat);
        cat.setId(id);
        categoryMapper.updateById(cat);
        return cat;
    }

    @Override
    @CacheEvict(value = {"dish:list", "dish:category"}, allEntries = true)
    public void deleteCategory(Long id) {
        DishCategory cat = categoryMapper.selectById(id);
        if (cat == null) throw new BusinessException("分类不存在");
        long dishCount = dishMapper.selectCount(new LambdaQueryWrapper<Dish>().eq(Dish::getCategoryId, id).ne(Dish::getStatus, 0));
        if (dishCount > 0) throw new BusinessException("该分类下有菜品，无法删除");
        cat.setStatus(0);
        categoryMapper.updateById(cat);
    }

    // ==================== 规格 CRUD ====================

    @Override
    public List<DishSpec> listSpecs(Long dishId) {
        LambdaQueryWrapper<DishSpec> wrapper = new LambdaQueryWrapper<>();
        if (dishId != null) wrapper.eq(DishSpec::getDishId, dishId);
        return specMapper.selectList(wrapper);
    }

    @Override
    public DishSpec createSpec(SpecRequest request) {
        Dish dish = dishMapper.selectById(request.getDishId());
        if (dish == null) throw new BusinessException("菜品不存在");
        DishSpec spec = new DishSpec();
        BeanUtils.copyProperties(request, spec);
        if (spec.getStock() == null) spec.setStock(0);
        specMapper.insert(spec);
        return spec;
    }

    @Override
    public DishSpec updateSpec(Long id, SpecRequest request) {
        DishSpec spec = specMapper.selectById(id);
        if (spec == null) throw new BusinessException("规格不存在");
        BeanUtils.copyProperties(request, spec);
        spec.setId(id);
        specMapper.updateById(spec);
        return spec;
    }

    @Override
    @CacheEvict(value = {"dish:list", "dish:category"}, allEntries = true)
    public void deleteSpec(Long id) {
        DishSpec spec = specMapper.selectById(id);
        if (spec == null) throw new BusinessException("规格不存在");
        specMapper.deleteById(id);
    }

    // ==================== 辅助方法 ====================

    private AdminDishVO getDishVO(Long dishId) {
        Dish dish = dishMapper.selectById(dishId);
        if (dish == null) return null;
        Map<Long, String> categoryMap = getCategoryMap();
        Map<Long, List<DishSpec>> specMap = getSpecMap(List.of(dishId));
        return toVO(dish, categoryMap, specMap);
    }

    private AdminDishVO toVO(Dish d, Map<Long, String> categoryMap, Map<Long, List<DishSpec>> specMap) {
        AdminDishVO vo = new AdminDishVO();
        BeanUtils.copyProperties(d, vo);
        vo.setCategoryName(categoryMap.getOrDefault(d.getCategoryId(), ""));
        vo.setCreatedAt(d.getCreatedAt() != null ? d.getCreatedAt().format(DTF) : "");
        vo.setUpdatedAt(d.getUpdatedAt() != null ? d.getUpdatedAt().format(DTF) : "");
        List<DishSpec> specs = specMap.getOrDefault(d.getId(), Collections.emptyList());
        vo.setSpecs(specs.stream().map(s -> {
            AdminDishVO.SpecVO sv = new AdminDishVO.SpecVO();
            BeanUtils.copyProperties(s, sv);
            return sv;
        }).toList());
        return vo;
    }

    private Map<Long, String> getCategoryMap() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<DishCategory>().ne(DishCategory::getStatus, 0)
        ).stream().collect(Collectors.toMap(DishCategory::getId, DishCategory::getName));
    }

    private Map<Long, List<DishSpec>> getSpecMap(List<Long> dishIds) {
        if (dishIds.isEmpty()) return Collections.emptyMap();
        return specMapper.selectList(
                new LambdaQueryWrapper<DishSpec>().in(DishSpec::getDishId, dishIds)
        ).stream().collect(Collectors.groupingBy(DishSpec::getDishId));
    }
}
