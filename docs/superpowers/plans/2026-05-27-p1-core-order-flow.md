# P1 核心订餐流程 — 实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现 UC-01（员工登录）、UC-02（在线订餐）、UC-03（取消订单）完整流程，覆盖后端 dish/menu/order 模块和微信小程序 7 个页面 + 3 个组件。

**Architecture:** 后端按横切分层：Controller → Service → Mapper → Entity，每个模块自包含 DTO/Entity/Mapper/Service/Controller。小程序按页面独立实现，公共逻辑下沉到组件和 utils。前后端通过 RESTful API 通信，JWT 鉴权。

**Tech Stack:** Spring Boot 3 + MyBatis-Plus + MySQL + Redis + JWT + 微信小程序原生

---

## Task 1: 菜品模块 (dish/)

**Files:**
- Create: `canteen-server/src/main/java/com/canteen/dish/entity/Dish.java`
- Create: `canteen-server/src/main/java/com/canteen/dish/entity/DishCategory.java`
- Create: `canteen-server/src/main/java/com/canteen/dish/entity/DishSpec.java`
- Create: `canteen-server/src/main/java/com/canteen/dish/dto/DishVO.java`
- Create: `canteen-server/src/main/java/com/canteen/dish/dto/CategoryVO.java`
- Create: `canteen-server/src/main/java/com/canteen/dish/mapper/DishMapper.java`
- Create: `canteen-server/src/main/java/com/canteen/dish/mapper/DishCategoryMapper.java`
- Create: `canteen-server/src/main/java/com/canteen/dish/mapper/DishSpecMapper.java`
- Create: `canteen-server/src/main/java/com/canteen/dish/service/DishService.java`
- Create: `canteen-server/src/main/java/com/canteen/dish/service/impl/DishServiceImpl.java`
- Create: `canteen-server/src/main/java/com/canteen/dish/controller/DishController.java`
- Create: `canteen-server/src/test/java/com/canteen/dish/service/DishServiceTest.java`

- [ ] **Step 1: 创建 Entity 类**

```java
// dish/entity/DishCategory.java
package com.canteen.dish.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("dish_category")
public class DishCategory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Integer sortOrder;
    private String icon;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

```java
// dish/entity/Dish.java
package com.canteen.dish.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("dish")
public class Dish {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Long categoryId;
    private BigDecimal price;
    private String image;
    private String description;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

```java
// dish/entity/DishSpec.java
package com.canteen.dish.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("dish_spec")
public class DishSpec {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long dishId;
    private String name;
    private BigDecimal price;
    private Integer stock;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

- [ ] **Step 2: 创建 DTO**

```java
// dish/dto/DishVO.java
package com.canteen.dish.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class DishVO {
    private Long id;
    private String name;
    private Long categoryId;
    private String categoryName;
    private BigDecimal price;
    private String image;
    private String description;
    private List<SpecVO> specs;

    @Data
    public static class SpecVO {
        private Long id;
        private String name;
        private BigDecimal price;
        private Integer stock;
    }
}
```

```java
// dish/dto/CategoryVO.java
package com.canteen.dish.dto;

import lombok.Data;

@Data
public class CategoryVO {
    private Long id;
    private String name;
    private String icon;
    private Integer sortOrder;
}
```

- [ ] **Step 3: 创建 Mapper**

```java
// dish/mapper/DishMapper.java
package com.canteen.dish.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.dish.entity.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface DishMapper extends BaseMapper<Dish> {

    @Select("SELECT DISTINCT d.* FROM dish d " +
            "INNER JOIN menu_item mi ON d.id = mi.dish_id " +
            "INNER JOIN menu m ON mi.menu_id = m.id " +
            "WHERE d.status = 1 AND m.status = 1 " +
            "AND m.menu_date = #{menuDate} AND m.meal_type = #{mealType} " +
            "ORDER BY mi.sort_order ASC")
    List<Dish> selectByMenu(@Param("menuDate") String menuDate, @Param("mealType") Integer mealType);
}
```

```java
// dish/mapper/DishCategoryMapper.java
package com.canteen.dish.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.dish.entity.DishCategory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DishCategoryMapper extends BaseMapper<DishCategory> {
}
```

```java
// dish/mapper/DishSpecMapper.java
package com.canteen.dish.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.dish.entity.DishSpec;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DishSpecMapper extends BaseMapper<DishSpec> {
}
```

- [ ] **Step 4: 创建 Service**

```java
// dish/service/DishService.java
package com.canteen.dish.service;

import com.canteen.dish.dto.CategoryVO;
import com.canteen.dish.dto.DishVO;
import java.util.List;

public interface DishService {
    List<DishVO> listByMenu(String menuDate, Integer mealType);
    List<DishVO> listByCategory(Long categoryId);
    List<CategoryVO> listCategories();
}
```

```java
// dish/service/impl/DishServiceImpl.java
package com.canteen.dish.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.canteen.dish.dto.CategoryVO;
import com.canteen.dish.dto.DishVO;
import com.canteen.dish.dto.DishVO.SpecVO;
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
    public List<CategoryVO> listCategories() {
        List<DishCategory> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<DishCategory>().eq(DishCategory::getStatus, 1).orderByAsc(DishCategory::getSortOrder));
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

        List<Long> dishIds = dishes.stream().map(Dish::getId).collect(Collectors.toList());
        Map<Long, List<DishSpec>> specMap = specMapper.selectList(
                new LambdaQueryWrapper<DishSpec>().in(DishSpec::getDishId, dishIds)
        ).stream().collect(Collectors.groupingBy(DishSpec::getDishId));

        return dishes.stream().map(d -> {
            DishVO vo = new DishVO();
            BeanUtils.copyProperties(d, vo);
            vo.setCategoryName(categoryMap.getOrDefault(d.getCategoryId(), ""));
            List<DishSpec> specs = specMap.getOrDefault(d.getId(), Collections.emptyList());
            vo.setSpecs(specs.stream().map(s -> {
                SpecVO sv = new SpecVO();
                BeanUtils.copyProperties(s, sv);
                return sv;
            }).collect(Collectors.toList()));
            return vo;
        }).collect(Collectors.toList());
    }
}
```

- [ ] **Step 5: 创建 Controller**

```java
// dish/controller/DishController.java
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
    public Result<Map<String, Object>> list(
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
```

- [ ] **Step 6: 验证编译**

Run: `cd "C:/Users/25714/Desktop/项目/食堂订餐小程序/canteen-server" && "C:/tools/apache-maven-3.9.16/bin/mvn.cmd" compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 7: Commit**

```bash
git add canteen-server/src/main/java/com/canteen/dish/
git commit -m "feat(server): 菜品模块 — 分类+菜品+规格 API"
```

---

## Task 2: 菜谱模块 (menu/)

**Files:**
- Create: `canteen-server/src/main/java/com/canteen/menu/entity/Menu.java`
- Create: `canteen-server/src/main/java/com/canteen/menu/entity/MenuItem.java`
- Create: `canteen-server/src/main/java/com/canteen/menu/dto/MenuVO.java`
- Create: `canteen-server/src/main/java/com/canteen/menu/mapper/MenuMapper.java`
- Create: `canteen-server/src/main/java/com/canteen/menu/mapper/MenuItemMapper.java`
- Create: `canteen-server/src/main/java/com/canteen/menu/service/MenuService.java`
- Create: `canteen-server/src/main/java/com/canteen/menu/service/impl/MenuServiceImpl.java`
- Create: `canteen-server/src/main/java/com/canteen/menu/controller/MenuController.java`

- [ ] **Step 1: 创建 Entity**

```java
// menu/entity/Menu.java
package com.canteen.menu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("menu")
public class Menu {
    @TableId(type = IdType.AUTO)
    private Long id;
    private LocalDate menuDate;
    private Integer mealType;
    private Integer status;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

```java
// menu/entity/MenuItem.java
package com.canteen.menu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("menu_item")
public class MenuItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long menuId;
    private Long dishId;
    private Integer sortOrder;
    private LocalDateTime createdAt;
}
```

- [ ] **Step 2: 创建 DTO**

```java
// menu/dto/MenuVO.java
package com.canteen.menu.dto;

import com.canteen.dish.dto.DishVO;
import lombok.Data;
import java.util.List;

@Data
public class MenuVO {
    private Long id;
    private String menuDate;
    private Integer mealType;
    private String mealTypeName;
    private List<DishVO> items;
}
```

- [ ] **Step 3: 创建 Mapper**

```java
// menu/mapper/MenuMapper.java
package com.canteen.menu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.menu.entity.Menu;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MenuMapper extends BaseMapper<Menu> {
}
```

```java
// menu/mapper/MenuItemMapper.java
package com.canteen.menu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.menu.entity.MenuItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MenuItemMapper extends BaseMapper<MenuItem> {
}
```

- [ ] **Step 4: 创建 Service**

```java
// menu/service/MenuService.java
package com.canteen.menu.service;

import com.canteen.menu.dto.MenuVO;
import java.time.LocalDate;
import java.util.List;

public interface MenuService {
    MenuVO getByDate(LocalDate menuDate, Integer mealType);
    List<MenuVO> getWeekly(LocalDate weekStart);
}
```

```java
// menu/service/impl/MenuServiceImpl.java
package com.canteen.menu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.canteen.dish.dto.DishVO;
import com.canteen.dish.service.DishService;
import com.canteen.menu.dto.MenuVO;
import com.canteen.menu.entity.Menu;
import com.canteen.menu.mapper.MenuMapper;
import com.canteen.menu.service.MenuService;
import com.canteen.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {

    private final MenuMapper menuMapper;
    private final DishService dishService;

    @Override
    public MenuVO getByDate(LocalDate menuDate, Integer mealType) {
        Menu menu = menuMapper.selectOne(new LambdaQueryWrapper<Menu>()
                .eq(Menu::getMenuDate, menuDate)
                .eq(Menu::getMealType, mealType)
                .eq(Menu::getStatus, 1));
        if (menu == null) {
            throw new BusinessException(404, "当前日期暂无菜谱");
        }
        return toVO(menu);
    }

    @Override
    public List<MenuVO> getWeekly(LocalDate weekStart) {
        List<MenuVO> result = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = weekStart.plusDays(i);
            for (int mealType : new int[]{1, 2}) {
                Menu menu = menuMapper.selectOne(new LambdaQueryWrapper<Menu>()
                        .eq(Menu::getMenuDate, date)
                        .eq(Menu::getMealType, mealType)
                        .eq(Menu::getStatus, 1));
                if (menu != null) {
                    result.add(toVO(menu));
                }
            }
        }
        return result;
    }

    private MenuVO toVO(Menu menu) {
        MenuVO vo = new MenuVO();
        vo.setId(menu.getId());
        vo.setMenuDate(menu.getMenuDate().toString());
        vo.setMealType(menu.getMealType());
        vo.setMealTypeName(menu.getMealType() == 1 ? "早餐" : "午餐");
        List<DishVO> dishes = dishService.listByMenu(menu.getMenuDate().toString(), menu.getMealType());
        vo.setItems(dishes);
        return vo;
    }
}
```

- [ ] **Step 5: 创建 Controller**

```java
// menu/controller/MenuController.java
package com.canteen.menu.controller;

import com.canteen.common.response.Result;
import com.canteen.menu.dto.MenuVO;
import com.canteen.menu.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/menus")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping
    public Result<MenuVO> getByDate(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate menuDate,
            @RequestParam Integer mealType) {
        return Result.success(menuService.getByDate(menuDate, mealType));
    }

    @GetMapping("/weekly")
    public Result<Map<String, List<MenuVO>>> getWeekly(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate weekStart) {
        return Result.success(Map.of("list", menuService.getWeekly(weekStart)));
    }
}
```

- [ ] **Step 6: 验证编译**

Run: `cd "C:/Users/25714/Desktop/项目/食堂订餐小程序/canteen-server" && "C:/tools/apache-maven-3.9.16/bin/mvn.cmd" compile -q`
Expected: BUILD SUCCESS

- [ ] **Step 7: Commit**

```bash
git add canteen-server/src/main/java/com/canteen/menu/
git commit -m "feat(server): 菜谱模块 — 按日期/周查询 API"
```

---

## Task 3: 订单模块 (order/)

**Files:**
- Create: `canteen-server/src/main/java/com/canteen/order/entity/Order.java`
- Create: `canteen-server/src/main/java/com/canteen/order/entity/OrderItem.java`
- Create: `canteen-server/src/main/java/com/canteen/order/dto/CreateOrderRequest.java`
- Create: `canteen-server/src/main/java/com/canteen/order/dto/OrderVO.java`
- Create: `canteen-server/src/main/java/com/canteen/order/dto/OrderDetailVO.java`
- Create: `canteen-server/src/main/java/com/canteen/order/mapper/OrderMapper.java`
- Create: `canteen-server/src/main/java/com/canteen/order/mapper/OrderItemMapper.java`
- Create: `canteen-server/src/main/java/com/canteen/order/service/OrderService.java`
- Create: `canteen-server/src/main/java/com/canteen/order/service/impl/OrderServiceImpl.java`
- Create: `canteen-server/src/main/java/com/canteen/order/controller/OrderController.java`
- Create: `canteen-server/src/test/java/com/canteen/order/service/OrderServiceTest.java`

- [ ] **Step 1: 创建 Entity**

```java
// order/entity/Order.java
package com.canteen.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("`order`")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long menuId;
    private LocalDate menuDate;
    private Integer mealType;
    private BigDecimal totalAmount;
    private Integer status;
    private String cancelReason;
    private String pickupTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

```java
// order/entity/OrderItem.java
package com.canteen.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("order_item")
public class OrderItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long dishId;
    private Long specId;
    private String dishName;
    private String specName;
    private BigDecimal price;
    private Integer quantity;
    private LocalDateTime createdAt;
}
```

- [ ] **Step 2: 创建 DTO**

```java
// order/dto/CreateOrderRequest.java
package com.canteen.order.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class CreateOrderRequest {
    @NotNull private String menuDate;
    @NotNull private Integer mealType;
    private String pickupTime;
    @NotEmpty private List<OrderItemDTO> items;

    @Data
    public static class OrderItemDTO {
        @NotNull private Long dishId;
        @NotNull private Long specId;
        @NotNull private Integer quantity = 1;
    }
}
```

```java
// order/dto/OrderVO.java
package com.canteen.order.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderVO {
    private Long id;
    private String orderNo;
    private Long menuId;
    private String menuDate;
    private Integer mealType;
    private String mealTypeName;
    private BigDecimal totalAmount;
    private Integer status;
    private String statusName;
    private String pickupTime;
    private int itemCount;
    private String createdAt;
}
```

```java
// order/dto/OrderDetailVO.java
package com.canteen.order.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderDetailVO {
    private Long id;
    private String orderNo;
    private Long menuId;
    private String menuDate;
    private Integer mealType;
    private String mealTypeName;
    private BigDecimal totalAmount;
    private Integer status;
    private String statusName;
    private String pickupTime;
    private String cancelReason;
    private String createdAt;
    private List<OrderItemVO> items;

    @Data
    public static class OrderItemVO {
        private Long id;
        private Long dishId;
        private Long specId;
        private String dishName;
        private String specName;
        private BigDecimal price;
        private Integer quantity;
    }
}
```

- [ ] **Step 3: 创建 Mapper**

```java
// order/mapper/OrderMapper.java
package com.canteen.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.order.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
```

```java
// order/mapper/OrderItemMapper.java
package com.canteen.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.canteen.order.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}
```

- [ ] **Step 4: 创建 OrderService**

```java
// order/service/OrderService.java
package com.canteen.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.order.dto.CreateOrderRequest;
import com.canteen.order.dto.OrderDetailVO;
import com.canteen.order.dto.OrderVO;

public interface OrderService {
    OrderDetailVO create(Long userId, CreateOrderRequest request);
    Page<OrderVO> listMyOrders(Long userId, Integer status, int page, int pageSize);
    OrderDetailVO detail(Long orderId);
    void cancel(Long userId, Long orderId);
}
```

```java
// order/service/impl/OrderServiceImpl.java
package com.canteen.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.common.exception.BusinessException;
import com.canteen.common.response.ResultCode;
import com.canteen.dish.entity.Dish;
import com.canteen.dish.entity.DishSpec;
import com.canteen.dish.mapper.DishMapper;
import com.canteen.dish.mapper.DishSpecMapper;
import com.canteen.menu.entity.Menu;
import com.canteen.menu.mapper.MenuMapper;
import com.canteen.order.dto.CreateOrderRequest;
import com.canteen.order.dto.OrderDetailVO;
import com.canteen.order.dto.OrderVO;
import com.canteen.order.entity.Order;
import com.canteen.order.entity.OrderItem;
import com.canteen.order.mapper.OrderItemMapper;
import com.canteen.order.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final MenuMapper menuMapper;
    private final DishMapper dishMapper;
    private final DishSpecMapper dishSpecMapper;

    @Override
    @Transactional
    public OrderDetailVO create(Long userId, CreateOrderRequest request) {
        LocalDate menuDate = LocalDate.parse(request.getMenuDate());

        // 校验：同一用户同一日期同一餐段仅可下单一次
        Long exists = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getMenuDate, menuDate)
                .eq(Order::getMealType, request.getMealType())
                .in(Order::getStatus, 1, 2)); // 已预约或已取餐
        if (exists > 0) {
            throw new BusinessException(ResultCode.CONFLICT.getCode(), "今日该餐段已订餐，每人每天仅可预定一次");
        }

        // 查找菜谱
        Menu menu = menuMapper.selectOne(new LambdaQueryWrapper<Menu>()
                .eq(Menu::getMenuDate, menuDate)
                .eq(Menu::getMealType, request.getMealType())
                .eq(Menu::getStatus, 1));
        if (menu == null) {
            throw new BusinessException(404, "当日该餐段暂无可用菜谱");
        }

        // 校验菜品和规格、扣减库存
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (CreateOrderRequest.OrderItemDTO item : request.getItems()) {
            Dish dish = dishMapper.selectById(item.getDishId());
            if (dish == null || dish.getStatus() != 1) {
                throw new BusinessException("菜品「" + (dish != null ? dish.getName() : item.getDishId()) + "」已下架");
            }
            DishSpec spec = dishSpecMapper.selectById(item.getSpecId());
            if (spec == null || !spec.getDishId().equals(item.getDishId())) {
                throw new BusinessException("规格不存在");
            }
            if (spec.getStock() < item.getQuantity()) {
                throw new BusinessException("菜品「" + dish.getName() + "(" + spec.getName() + ")」库存不足，剩余" + spec.getStock());
            }
            // 扣减库存
            int updated = dishSpecMapper.update(null, new LambdaQueryWrapper<DishSpec>()
                    .eq(DishSpec::getId, spec.getId())
                    .ge(DishSpec::getStock, item.getQuantity())
                    .setSql("stock = stock - " + item.getQuantity()));
            if (updated == 0) {
                throw new BusinessException("菜品「" + dish.getName() + "(" + spec.getName() + ")」库存不足");
            }

            OrderItem oi = new OrderItem();
            oi.setDishId(dish.getId());
            oi.setSpecId(spec.getId());
            oi.setDishName(dish.getName());
            oi.setSpecName(spec.getName());
            oi.setPrice(spec.getPrice());
            oi.setQuantity(item.getQuantity());
            orderItems.add(oi);
            totalAmount = totalAmount.add(spec.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        // 生成订单编号
        String orderNo = "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));

        // 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setMenuId(menu.getId());
        order.setMenuDate(menuDate);
        order.setMealType(request.getMealType());
        order.setTotalAmount(totalAmount);
        order.setStatus(1); // 已预约
        order.setPickupTime(request.getPickupTime());
        orderMapper.insert(order);

        // 创建订单明细
        for (OrderItem oi : orderItems) {
            oi.setOrderId(order.getId());
            orderItemMapper.insert(oi);
        }

        return buildDetail(order, orderItems);
    }

    @Override
    public Page<OrderVO> listMyOrders(Long userId, Integer status, int page, int pageSize) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .ne(Order::getStatus, 4) // 不展示已过期
                .orderByDesc(Order::getCreatedAt);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        Page<Order> pageResult = orderMapper.selectPage(Page.of(page, pageSize), wrapper);

        Page<OrderVO> voPage = new Page<>(page, pageSize, pageResult.getTotal());
        voPage.setRecords(pageResult.getRecords().stream().map(o -> {
            OrderVO vo = new OrderVO();
            vo.setId(o.getId());
            vo.setOrderNo(o.getOrderNo());
            vo.setMenuId(o.getMenuId());
            vo.setMenuDate(o.getMenuDate().toString());
            vo.setMealType(o.getMealType());
            vo.setMealTypeName(o.getMealType() == 1 ? "早餐" : "午餐");
            vo.setTotalAmount(o.getTotalAmount());
            vo.setStatus(o.getStatus());
            vo.setStatusName(getStatusName(o.getStatus()));
            vo.setPickupTime(o.getPickupTime());
            vo.setCreatedAt(o.getCreatedAt() != null ? o.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
            return vo;
        }).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public OrderDetailVO detail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        return buildDetail(order, items);
    }

    @Override
    @Transactional
    public void cancel(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "无权操作此订单");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("当前状态不可取消，仅「已预约」状态可取消");
        }

        order.setStatus(3); // 已取消
        orderMapper.updateById(order);

        // 释放库存
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            dishSpecMapper.update(null, new LambdaQueryWrapper<DishSpec>()
                    .eq(DishSpec::getId, item.getSpecId())
                    .setSql("stock = stock + " + item.getQuantity()));
        }
    }

    private String getStatusName(int status) {
        switch (status) {
            case 1: return "已预约";
            case 2: return "已取餐";
            case 3: return "已取消";
            case 4: return "已过期";
            default: return "未知";
        }
    }

    private OrderDetailVO buildDetail(Order order, List<OrderItem> items) {
        OrderDetailVO vo = new OrderDetailVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setMenuId(order.getMenuId());
        vo.setMenuDate(order.getMenuDate().toString());
        vo.setMealType(order.getMealType());
        vo.setMealTypeName(order.getMealType() == 1 ? "早餐" : "午餐");
        vo.setTotalAmount(order.getTotalAmount());
        vo.setStatus(order.getStatus());
        vo.setStatusName(getStatusName(order.getStatus()));
        vo.setPickupTime(order.getPickupTime());
        vo.setCancelReason(order.getCancelReason());
        vo.setCreatedAt(order.getCreatedAt() != null ? order.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
        vo.setItems(items.stream().map(i -> {
            OrderDetailVO.OrderItemVO iv = new OrderDetailVO.OrderItemVO();
            iv.setId(i.getId());
            iv.setDishId(i.getDishId());
            iv.setSpecId(i.getSpecId());
            iv.setDishName(i.getDishName());
            iv.setSpecName(i.getSpecName());
            iv.setPrice(i.getPrice());
            iv.setQuantity(i.getQuantity());
            return iv;
        }).collect(Collectors.toList()));
        return vo;
    }
}
```

- [ ] **Step 5: 创建 Controller**

```java
// order/controller/OrderController.java
package com.canteen.order.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.common.annotation.RequireAuth;
import com.canteen.common.resolver.AuthUser;
import com.canteen.common.response.Result;
import com.canteen.order.dto.CreateOrderRequest;
import com.canteen.order.dto.OrderDetailVO;
import com.canteen.order.dto.OrderVO;
import com.canteen.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Result<Map<String, Object>> create(@RequireAuth AuthUser authUser,
                                               @Valid @RequestBody CreateOrderRequest request) {
        OrderDetailVO order = orderService.create(authUser.getId(), request);
        return Result.success(Map.of(
                "orderId", order.getId(),
                "orderNo", order.getOrderNo(),
                "status", order.getStatus(),
                "statusName", order.getStatusName(),
                "totalAmount", order.getTotalAmount()
        ));
    }

    @GetMapping
    public Result<Page<OrderVO>> list(@RequireAuth AuthUser authUser,
                                       @RequestParam(required = false) Integer status,
                                       @RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(orderService.listMyOrders(authUser.getId(), status, page, pageSize));
    }

    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(@RequireAuth AuthUser authUser, @PathVariable Long id) {
        return Result.success(orderService.detail(id));
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@RequireAuth AuthUser authUser, @PathVariable Long id) {
        orderService.cancel(authUser.getId(), id);
        return Result.success();
    }
}
```

- [ ] **Step 6: 编写 OrderServiceTest**

```java
// test/java/com/canteen/order/service/OrderServiceTest.java
package com.canteen.order.service;

import com.canteen.dish.entity.Dish;
import com.canteen.dish.entity.DishSpec;
import com.canteen.dish.mapper.DishMapper;
import com.canteen.dish.mapper.DishSpecMapper;
import com.canteen.menu.entity.Menu;
import com.canteen.menu.mapper.MenuMapper;
import com.canteen.order.dto.CreateOrderRequest;
import com.canteen.order.dto.OrderDetailVO;
import com.canteen.order.entity.Order;
import com.canteen.order.mapper.OrderMapper;
import com.canteen.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class OrderServiceTest {

    @Autowired private OrderService orderService;
    @Autowired private MenuMapper menuMapper;
    @Autowired private DishMapper dishMapper;
    @Autowired private DishSpecMapper dishSpecMapper;
    @Autowired private OrderMapper orderMapper;

    private static final Long TEST_USER_ID = 2L; // 张三

    @Test
    void shouldCreateOrderSuccessfully() {
        // Given: 有已发布的菜谱和菜品
        Menu menu = new Menu();
        menu.setMenuDate(LocalDate.now());
        menu.setMealType(2);
        menu.setStatus(1);
        menuMapper.insert(menu);

        Dish dish = new Dish();
        dish.setName("测试菜品");
        dish.setCategoryId(1L);
        dish.setPrice(new BigDecimal("15.00"));
        dish.setStatus(1);
        dishMapper.insert(dish);

        DishSpec spec = new DishSpec();
        spec.setDishId(dish.getId());
        spec.setName("大份");
        spec.setPrice(new BigDecimal("15.00"));
        spec.setStock(10);
        dishSpecMapper.insert(spec);

        CreateOrderRequest req = new CreateOrderRequest();
        req.setMenuDate(LocalDate.now().toString());
        req.setMealType(2);
        CreateOrderRequest.OrderItemDTO item = new CreateOrderRequest.OrderItemDTO();
        item.setDishId(dish.getId());
        item.setSpecId(spec.getId());
        item.setQuantity(1);
        req.setItems(List.of(item));

        // When
        OrderDetailVO result = orderService.create(TEST_USER_ID, req);

        // Then
        assertThat(result.getOrderNo()).isNotNull();
        assertThat(result.getStatus()).isEqualTo(1);
        assertThat(result.getStatusName()).isEqualTo("已预约");

        // 库存已扣减
        DishSpec after = dishSpecMapper.selectById(spec.getId());
        assertThat(after.getStock()).isEqualTo(9);
    }

    @Test
    void shouldPreventDuplicateOrder() {
        // Given: 已有一个订单
        Menu menu = new Menu();
        menu.setMenuDate(LocalDate.now());
        menu.setMealType(2);
        menu.setStatus(1);
        menuMapper.insert(menu);

        Dish dish = new Dish();
        dish.setName("测试菜品2");
        dish.setCategoryId(1L);
        dish.setPrice(new BigDecimal("15.00"));
        dish.setStatus(1);
        dishMapper.insert(dish);

        DishSpec spec = new DishSpec();
        spec.setDishId(dish.getId());
        spec.setName("大份");
        spec.setPrice(new BigDecimal("15.00"));
        spec.setStock(10);
        dishSpecMapper.insert(spec);

        CreateOrderRequest req = new CreateOrderRequest();
        req.setMenuDate(LocalDate.now().toString());
        req.setMealType(2);
        CreateOrderRequest.OrderItemDTO item = new CreateOrderRequest.OrderItemDTO();
        item.setDishId(dish.getId());
        item.setSpecId(spec.getId());
        item.setQuantity(1);
        req.setItems(List.of(item));

        orderService.create(TEST_USER_ID, req);

        // When & Then: 重复下单应失败
        assertThatThrownBy(() -> orderService.create(TEST_USER_ID, req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已订餐");
    }

    @Test
    void shouldCancelOrderAndReleaseStock() {
        // Given
        Menu menu = new Menu();
        menu.setMenuDate(LocalDate.now());
        menu.setMealType(2);
        menu.setStatus(1);
        menuMapper.insert(menu);

        Dish dish = new Dish();
        dish.setName("测试菜品3");
        dish.setCategoryId(1L);
        dish.setPrice(new BigDecimal("15.00"));
        dish.setStatus(1);
        dishMapper.insert(dish);

        DishSpec spec = new DishSpec();
        spec.setDishId(dish.getId());
        spec.setName("大份");
        spec.setPrice(new BigDecimal("15.00"));
        spec.setStock(10);
        dishSpecMapper.insert(spec);

        CreateOrderRequest req = new CreateOrderRequest();
        req.setMenuDate(LocalDate.now().toString());
        req.setMealType(2);
        CreateOrderRequest.OrderItemDTO item = new CreateOrderRequest.OrderItemDTO();
        item.setDishId(dish.getId());
        item.setSpecId(spec.getId());
        item.setQuantity(2);
        req.setItems(List.of(item));

        OrderDetailVO order = orderService.create(TEST_USER_ID, req);

        // When
        orderService.cancel(TEST_USER_ID, order.getId());

        // Then
        Order cancelled = orderMapper.selectById(order.getId());
        assertThat(cancelled.getStatus()).isEqualTo(3);
        DishSpec after = dishSpecMapper.selectById(spec.getId());
        assertThat(after.getStock()).isEqualTo(10); // 库存已恢复
    }
}
```

- [ ] **Step 7: 验证编译和测试**

```bash
cd "C:/Users/25714/Desktop/项目/食堂订餐小程序/canteen-server"
"C:/tools/apache-maven-3.9.16/bin/mvn.cmd" compile -q
```
Expected: BUILD SUCCESS

Run tests:
```bash
cd "C:/Users/25714/Desktop/项目/食堂订餐小程序/canteen-server"
"C:/tools/apache-maven-3.9.16/bin/mvn.cmd" test -pl . -Dtest=OrderServiceTest -q
```

- [ ] **Step 8: Commit**

```bash
git add canteen-server/src/main/java/com/canteen/order/ canteen-server/src/test/java/com/canteen/order/
git commit -m "feat(server): 订单模块 — 创建+查询+取消+库存管理"
```

---

## Task 4: 小程序公共组件实现

**Files:**
- Modify: `canteen-miniapp/components/dish-card/index.wxml`
- Modify: `canteen-miniapp/components/dish-card/index.wxss`
- Modify: `canteen-miniapp/components/dish-card/index.js`
- Modify: `canteen-miniapp/components/spec-popup/index.wxml`
- Modify: `canteen-miniapp/components/spec-popup/index.wxss`
- Modify: `canteen-miniapp/components/spec-popup/index.js`
- Modify: `canteen-miniapp/components/cart-bar/index.wxml`
- Modify: `canteen-miniapp/components/cart-bar/index.wxss`
- Modify: `canteen-miniapp/components/cart-bar/index.js`

- [ ] **Step 1: 实现 dish-card 组件**

`components/dish-card/index.wxml`:
```xml
<view class="dish-card" bindtap="onTap">
  <image class="dish-img" src="{{dish.image || '/assets/default-dish.png'}}" mode="aspectFill" />
  <view class="dish-info">
    <text class="dish-name">{{dish.name}}</text>
    <text class="dish-price">¥{{dish.price}}</text>
  </view>
</view>
```

`components/dish-card/index.wxss`:
```css
.dish-card {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
}
.dish-img {
  width: 160rpx;
  height: 160rpx;
  border-radius: 10rpx;
  flex-shrink: 0;
}
.dish-info {
  flex: 1;
  margin-left: 20rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  height: 160rpx;
}
.dish-name {
  font-size: 30rpx;
  font-weight: 500;
  color: #333;
}
.dish-price {
  font-size: 28rpx;
  color: #f5222d;
  font-weight: bold;
}
```

`components/dish-card/index.js` - 保持不变（已完成）

- [ ] **Step 2: 实现 spec-popup 组件**

`components/spec-popup/index.wxml`:
```xml
<view class="spec-mask" wx:if="{{visible}}" bindtap="onClose">
  <view class="spec-popup" catchtap="">
    <view class="spec-header">
      <text class="spec-title">选择规格 - {{dishName}}</text>
      <text class="spec-close" bindtap="onClose">×</text>
    </view>
    <view class="spec-body">
      <view class="spec-item {{selectedSpecId === item.id ? 'active' : ''}}"
            wx:for="{{specs}}" wx:key="id"
            data-spec="{{item}}"
            bindtap="onSelectSpec">
        <view class="spec-left">
          <text class="spec-name">{{item.name}}</text>
          <text class="spec-price">¥{{item.price}}</text>
        </view>
        <text class="spec-stock" wx:if="{{item.stock <= 10}}">仅剩{{item.stock}}份</text>
        <view class="spec-check" wx:if="{{selectedSpecId === item.id}}">✓</view>
      </view>
    </view>
    <view class="spec-footer">
      <button class="spec-btn" bindtap="onConfirm">确认</button>
    </view>
  </view>
</view>
```

`components/spec-popup/index.wxss`:
```css
.spec-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5); z-index: 1000;
}
.spec-popup {
  position: absolute; bottom: 0; left: 0; right: 0;
  background: #fff; border-radius: 24rpx 24rpx 0 0;
  padding-bottom: env(safe-area-inset-bottom);
}
.spec-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 32rpx; border-bottom: 1rpx solid #f0f0f0;
}
.spec-title { font-size: 32rpx; font-weight: 600; }
.spec-close { font-size: 40rpx; color: #999; }
.spec-body { padding: 24rpx; max-height: 500rpx; overflow-y: auto; }
.spec-item {
  display: flex; align-items: center; padding: 24rpx;
  border: 2rpx solid #e8e8e8; border-radius: 12rpx; margin-bottom: 16rpx;
}
.spec-item.active { border-color: #1890FF; background: #e6f7ff; }
.spec-left { flex: 1; }
.spec-name { font-size: 28rpx; display: block; }
.spec-price { font-size: 26rpx; color: #f5222d; }
.spec-stock { font-size: 24rpx; color: #faad14; margin-right: 16rpx; }
.spec-check { color: #1890FF; font-size: 32rpx; font-weight: bold; }
.spec-footer { padding: 24rpx 32rpx; }
.spec-btn {
  width: 100%; height: 88rpx; line-height: 88rpx; text-align: center;
  background: #1890FF; color: #fff; border-radius: 44rpx; font-size: 32rpx;
}
```

`components/spec-popup/index.js`:
```javascript
Component({
  properties: {
    visible: { type: Boolean, value: false },
    dishName: { type: String, value: '' },
    specs: { type: Array, value: [] }
  },
  data: { selectedSpecId: null, selectedSpec: null },
  observers: {
    'visible'(val) {
      if (!val) {
        this.setData({ selectedSpecId: null, selectedSpec: null })
      }
    }
  },
  methods: {
    onSelectSpec(e) {
      const spec = e.currentTarget.dataset.spec
      this.setData({ selectedSpecId: spec.id, selectedSpec: spec })
    },
    onConfirm() {
      if (!this.data.selectedSpec) {
        wx.showToast({ title: '请选择规格', icon: 'none' })
        return
      }
      this.triggerEvent('confirm', { spec: this.data.selectedSpec })
      this.setData({ selectedSpecId: null, selectedSpec: null })
    },
    onClose() {
      this.triggerEvent('close')
    }
  }
})
```

- [ ] **Step 3: 实现 cart-bar 组件**

`components/cart-bar/index.wxml`:
```xml
<view class="cart-bar" wx:if="{{count > 0}}">
  <view class="cart-info">
    <view class="cart-icon-wrap">
      <text class="cart-icon">🛒</text>
      <text class="cart-badge">{{count}}</text>
    </view>
    <text class="cart-price">¥{{totalPrice}}</text>
  </view>
  <button class="cart-btn" bindtap="onCheckout">去确认</button>
</view>
```

`components/cart-bar/index.wxss`:
```css
.cart-bar {
  position: fixed; bottom: 0; left: 0; right: 0;
  display: flex; align-items: center; justify-content: space-between;
  height: 100rpx; background: #fff; padding: 0 32rpx;
  box-shadow: 0 -2rpx 12rpx rgba(0,0,0,0.06); z-index: 100;
  padding-bottom: env(safe-area-inset-bottom);
}
.cart-info { display: flex; align-items: center; gap: 20rpx; }
.cart-icon-wrap { position: relative; }
.cart-icon { font-size: 48rpx; }
.cart-badge {
  position: absolute; top: -8rpx; right: -12rpx;
  min-width: 32rpx; height: 32rpx; line-height: 32rpx;
  text-align: center; background: #f5222d; color: #fff;
  border-radius: 16rpx; font-size: 20rpx; padding: 0 6rpx;
}
.cart-price { font-size: 36rpx; font-weight: bold; color: #f5222d; }
.cart-btn {
  width: 180rpx; height: 72rpx; line-height: 72rpx;
  text-align: center; background: #1890FF; color: #fff;
  border-radius: 36rpx; font-size: 28rpx; border: none;
}
```

`components/cart-bar/index.js` - 保持不变（已完成）

- [ ] **Step 4: Commit**

```bash
git add canteen-miniapp/components/
git commit -m "feat(miniapp): 实现 dish-card/spec-popup/cart-bar 组件"
```

---

## Task 5: 小程序订餐页 (pages/order/index)

**Files:**
- Modify: `canteen-miniapp/pages/order/index.wxml`
- Modify: `canteen-miniapp/pages/order/index.wxss`
- Modify: `canteen-miniapp/pages/order/index.js`
- Modify: `canteen-miniapp/pages/order/index.json`

- [ ] **Step 1: 更新 order/index.json**

```json
{
  "usingComponents": {
    "dish-card": "/components/dish-card/index",
    "spec-popup": "/components/spec-popup/index",
    "cart-bar": "/components/cart-bar/index",
    "empty-state": "/components/empty-state/index",
    "loading": "/components/loading/index"
  },
  "navigationBarTitleText": "订餐",
  "enablePullDownRefresh": true
}
```

- [ ] **Step 2: 重写 order/index.wxml**

```xml
<loading wx:if="{{loading}}" text="加载菜谱中..." />
<empty-state wx:elif="{{!hasMenu}}" text="暂无可用菜谱" />

<view class="order-page" wx:else>
  <!-- 日期选择 -->
  <scroll-view class="date-bar" scroll-x>
    <view class="date-item {{activeDate === item.date ? 'active' : ''}}"
          wx:for="{{weekDates}}" wx:key="date"
          data-date="{{item.date}}" bindtap="selectDate">
      <text class="date-week">{{item.dayOfWeek}}</text>
      <text class="date-day">{{item.date.substring(5)}}</text>
    </view>
  </scroll-view>

  <!-- 餐段切换 -->
  <view class="meal-tabs">
    <view class="meal-tab {{mealType === 1 ? 'active' : ''}}" data-type="1" bindtap="selectMeal">早餐</view>
    <view class="meal-tab {{mealType === 2 ? 'active' : ''}}" data-type="2" bindtap="selectMeal">午餐</view>
  </view>

  <!-- 菜品列表 -->
  <scroll-view class="dish-scroll" scroll-y>
    <view class="category-section" wx:for="{{groupedDishes}}" wx:key="categoryName">
      <view class="category-title">{{item.categoryName}}</view>
      <dish-card wx:for="{{item.dishes}}" wx:key="id" dish="{{item}}" bind:click="openSpecPopup" />
    </view>
    <view class="scroll-bottom-pad" />
  </scroll-view>

  <!-- 规格弹窗 -->
  <spec-popup visible="{{showSpecPopup}}" dishName="{{selectedDish.name}}"
              specs="{{selectedDish.specs}}" bind:confirm="onSpecConfirm" bind:close="onSpecClose" />

  <!-- 购物车栏 -->
  <cart-bar count="{{cartCount}}" totalPrice="{{cartTotalPrice}}" bind:checkout="goToConfirm" />
</view>
```

- [ ] **Step 3: 重写 order/index.js**

```javascript
const request = require('../../utils/request')
const util = require('../../utils/util')
const app = getApp()

Page({
  data: {
    weekDates: [],
    activeDate: '',
    mealType: 2,
    menuData: null,
    groupedDishes: [],
    hasMenu: true,
    loading: true,
    showSpecPopup: false,
    selectedDish: {},
    cartCount: 0,
    cartTotalPrice: 0
  },

  onLoad() {
    const dates = util.getWeekDates()
    const today = dates.find(d => d.isToday) || dates[0]
    this.setData({
      weekDates: dates,
      activeDate: today.date
    })
    this.loadMenu()
  },

  onShow() {
    this.syncCart()
  },

  onPullDownRefresh() {
    this.loadMenu().then(() => wx.stopPullDownRefresh())
  },

  selectDate(e) {
    const date = e.currentTarget.dataset.date
    this.setData({ activeDate: date })
    this.loadMenu()
  },

  selectMeal(e) {
    const type = parseInt(e.currentTarget.dataset.type)
    this.setData({ mealType: type })
    this.loadMenu()
  },

  async loadMenu() {
    const { activeDate, mealType } = this.data
    if (!activeDate) return
    this.setData({ loading: true })
    try {
      const data = await request.get('/menus', { menuDate: activeDate, mealType })
      this.setData({
        menuData: data,
        hasMenu: true,
        groupedDishes: this.groupByCategory(data.items || [])
      })
    } catch {
      this.setData({ hasMenu: false, groupedDishes: [] })
    } finally {
      this.setData({ loading: false })
    }
  },

  groupByCategory(items) {
    const map = {}
    items.forEach(item => {
      const catName = item.categoryName || '其他'
      if (!map[catName]) map[catName] = []
      map[catName].push(item)
    })
    return Object.keys(map).map(name => ({
      categoryName: name,
      dishes: map[name]
    }))
  },

  openSpecPopup(e) {
    const dish = e.detail.dish
    if (!dish.specs || dish.specs.length === 0) {
      wx.showToast({ title: '该菜品无可用规格', icon: 'none' })
      return
    }
    this.setData({ showSpecPopup: true, selectedDish: dish })
  },

  onSpecConfirm(e) {
    const spec = e.detail.spec
    const dish = this.data.selectedDish
    this.setData({ showSpecPopup: false })

    // 添加到全局购物车
    const cart = app.globalData.cart
    if (cart.menuDate !== this.data.activeDate || cart.mealType !== this.data.mealType) {
      cart.menuDate = this.data.activeDate
      cart.mealType = this.data.mealType
      cart.items = []
    }
    const existing = cart.items.find(
      i => i.dishId === dish.id && i.specId === spec.id
    )
    if (existing) {
      existing.quantity += 1
    } else {
      cart.items.push({
        dishId: dish.id,
        dishName: dish.name,
        image: dish.image,
        specId: spec.id,
        specName: spec.name,
        price: spec.price,
        quantity: 1
      })
    }
    this.syncCart()
    wx.showToast({ title: `已添加${spec.name}`, icon: 'success', duration: 800 })
  },

  onSpecClose() {
    this.setData({ showSpecPopup: false })
  },

  syncCart() {
    const cart = app.globalData.cart
    const isCurrent = cart.menuDate === this.data.activeDate && cart.mealType === this.data.mealType
    const items = isCurrent ? cart.items : []
    let count = 0, totalPrice = 0
    items.forEach(i => {
      count += i.quantity
      totalPrice += i.price * i.quantity
    })
    this.setData({
      cartCount: count,
      cartTotalPrice: totalPrice.toFixed(2)
    })
  },

  goToConfirm() {
    if (!app.checkLogin()) return
    const cart = app.globalData.cart
    if (!cart.items.length) {
      wx.showToast({ title: '请先选择菜品', icon: 'none' })
      return
    }
    if (cart.menuDate !== this.data.activeDate || cart.mealType !== this.data.mealType) {
      wx.showToast({ title: '购物车内容已过期，请重新选择', icon: 'none' })
      cart.items = []
      this.syncCart()
      return
    }
    wx.navigateTo({ url: '/pages/order/confirm' })
  }
})
```

- [ ] **Step 5: 重写 order/index.wxss**

```css
.order-page { display: flex; flex-direction: column; height: 100vh; background: #f5f5f5; }
.date-bar { white-space: nowrap; padding: 16rpx 20rpx; background: #fff; }
.date-item {
  display: inline-flex; flex-direction: column; align-items: center;
  width: 100rpx; padding: 12rpx 0; margin-right: 8rpx;
  border-radius: 12rpx; background: #f5f5f5;
}
.date-item.active { background: #1890FF; }
.date-week { font-size: 22rpx; color: #999; }
.date-day { font-size: 26rpx; color: #333; margin-top: 4rpx; }
.date-item.active .date-week, .date-item.active .date-day { color: #fff; }

.meal-tabs { display: flex; padding: 20rpx; gap: 16rpx; }
.meal-tab {
  flex: 1; text-align: center; padding: 16rpx 0;
  background: #fff; border-radius: 8rpx; font-size: 28rpx; color: #666;
}
.meal-tab.active { background: #1890FF; color: #fff; }

.dish-scroll { flex: 1; padding: 0 20rpx; }
.scroll-bottom-pad { height: 140rpx; }

.category-section { margin-bottom: 16rpx; }
.category-title { font-size: 28rpx; color: #666; padding: 16rpx 0 8rpx; }
```

- [ ] **Step 5: Commit**

```bash
git add canteen-miniapp/pages/order/
git commit -m "feat(miniapp): 订餐页 — 日期餐段切换 + 菜品列表 + 购物车"
```

---

## Task 6: 小程序确认订单页 (pages/order/confirm)

**Files:**
- Modify: `canteen-miniapp/pages/order/confirm.wxml`
- Modify: `canteen-miniapp/pages/order/confirm.wxss`
- Modify: `canteen-miniapp/pages/order/confirm.js`
- Modify: `canteen-miniapp/pages/order/confirm.json`

- [ ] **Step 1: 重写 confirm.wxml**

```xml
<view class="confirm-page">
  <view class="section">
    <view class="section-title">取餐信息</view>
    <view class="info-row">
      <text class="label">日期</text>
      <text class="value">{{cart.menuDate}}</text>
    </view>
    <view class="info-row">
      <text class="label">餐段</text>
      <text class="value">{{mealTypeName}}</text>
    </view>
  </view>

  <view class="section">
    <view class="section-title">已选菜品</view>
    <view class="dish-item" wx:for="{{cart.items}}" wx:key="specId">
      <view class="dish-left">
        <text class="dish-name">{{item.dishName}}</text>
        <text class="dish-spec">{{item.specName}}</text>
      </view>
      <view class="dish-right">
        <text class="dish-price">¥{{item.price}}</text>
        <text class="dish-qty">×{{item.quantity}}</text>
      </view>
    </view>
    <view class="total-row">
      <text class="total-label">合计</text>
      <text class="total-price">¥{{totalPrice}}</text>
    </view>
  </view>

  <view class="bottom-bar">
    <view class="total-summary">
      <text class="sum-label">合计</text>
      <text class="sum-price">¥{{totalPrice}}</text>
    </view>
    <button class="submit-btn" bindtap="submitOrder" loading="{{submitting}}">提交订单</button>
  </view>
</view>
```

- [ ] **Step 2: 重写 confirm.js**

```javascript
const request = require('../../utils/request')
const app = getApp()

Page({
  data: {
    cart: { items: [] },
    mealTypeName: '',
    totalPrice: '0.00',
    submitting: false
  },

  onLoad() {
    const cart = app.globalData.cart
    if (!cart.items.length) {
      wx.showToast({ title: '购物车为空', icon: 'none' })
      setTimeout(() => wx.navigateBack(), 1000)
      return
    }
    let totalPrice = 0
    cart.items.forEach(i => { totalPrice += i.price * i.quantity })
    this.setData({
      cart,
      mealTypeName: cart.mealType === 1 ? '早餐' : '午餐',
      totalPrice: totalPrice.toFixed(2)
    })
  },

  async submitOrder() {
    if (this.data.submitting) return
    this.setData({ submitting: true })
    try {
      const cart = this.data.cart
      await request.post('/orders', {
        menuDate: cart.menuDate,
        mealType: cart.mealType,
        pickupTime: '',
        items: cart.items.map(i => ({
          dishId: i.dishId,
          specId: i.specId,
          quantity: i.quantity
        }))
      })
      // 清空购物车
      app.globalData.cart = { menuDate: '', mealType: 0, items: [] }
      wx.redirectTo({ url: '/pages/order/success' })
    } catch {
      this.setData({ submitting: false })
    }
  }
})
```

- [ ] **Step 3: 重写 confirm.wxss**

```css
.confirm-page { min-height: 100vh; background: #f5f5f5; padding-bottom: 140rpx; }
.section { background: #fff; margin: 16rpx 0; padding: 24rpx; }
.section-title { font-size: 30rpx; font-weight: 600; margin-bottom: 16rpx; }
.info-row { display: flex; justify-content: space-between; padding: 12rpx 0; }
.label { color: #999; }
.value { color: #333; }

.dish-item { display: flex; justify-content: space-between; align-items: center; padding: 16rpx 0; border-bottom: 1rpx solid #f0f0f0; }
.dish-name { font-size: 28rpx; display: block; }
.dish-spec { font-size: 24rpx; color: #999; }
.dish-right { display: flex; align-items: center; gap: 16rpx; }
.dish-price { color: #f5222d; }
.dish-qty { color: #999; }
.total-row { display: flex; justify-content: flex-end; padding-top: 20rpx; font-size: 30rpx; }
.total-label { margin-right: 16rpx; }
.total-price { color: #f5222d; font-weight: bold; }

.bottom-bar { position: fixed; bottom: 0; left: 0; right: 0; display: flex; align-items: center; justify-content: space-between; height: 100rpx; background: #fff; padding: 0 32rpx; box-shadow: 0 -2rpx 12rpx rgba(0,0,0,0.06); padding-bottom: env(safe-area-inset-bottom); }
.sum-label { font-size: 28rpx; color: #666; margin-right: 8rpx; }
.sum-price { font-size: 36rpx; font-weight: bold; color: #f5222d; }
.submit-btn { width: 200rpx; height: 76rpx; line-height: 76rpx; text-align: center; background: #1890FF; color: #fff; border-radius: 38rpx; font-size: 30rpx; border: none; }
```

- [ ] **Step 4: Commit**

```bash
git add canteen-miniapp/pages/order/confirm/
git commit -m "feat(miniapp): 确认订单页 — 菜品确认 + 提交下单"
```

---

## Task 7: 小程序订单成功页 (pages/order/success)

**Files:**
- Modify: `canteen-miniapp/pages/order/success.wxml`
- Modify: `canteen-miniapp/pages/order/success.wxss`
- Modify: `canteen-miniapp/pages/order/success.js`

- [ ] **Step 1: 重写 success.wxml**

```xml
<view class="success-page">
  <text class="success-icon">✅</text>
  <text class="success-title">提交成功</text>
  <text class="success-desc">您的订餐订单已提交成功</text>
  <view class="btn-group">
    <button class="btn-outline" bindtap="goHome">返回首页</button>
    <button class="btn-primary" bindtap="goReservation">查看预定</button>
  </view>
</view>
```

- [ ] **Step 2: 重写 success.js**

```javascript
Page({
  goHome() {
    wx.switchTab({ url: '/pages/home/index' })
  },
  goReservation() {
    wx.switchTab({ url: '/pages/reservation/index' })
  }
})
```

- [ ] **Step 3: 重写 success.wxss**

```css
.success-page { display: flex; flex-direction: column; align-items: center; justify-content: center; min-height: 100vh; padding: 0 60rpx; }
.success-icon { font-size: 120rpx; margin-bottom: 32rpx; }
.success-title { font-size: 40rpx; font-weight: bold; margin-bottom: 16rpx; }
.success-desc { font-size: 28rpx; color: #999; margin-bottom: 80rpx; }
.btn-group { width: 100%; display: flex; gap: 24rpx; }
.btn-outline { flex: 1; height: 88rpx; line-height: 88rpx; text-align: center; border: 2rpx solid #1890FF; color: #1890FF; border-radius: 44rpx; font-size: 30rpx; background: #fff; }
.btn-primary { flex: 1; height: 88rpx; line-height: 88rpx; text-align: center; background: #1890FF; color: #fff; border-radius: 44rpx; font-size: 30rpx; border: none; }
```

- [ ] **Step 4: Commit**

```bash
git add canteen-miniapp/pages/order/success/
git commit -m "feat(miniapp): 订单提交成功页"
```

---

## Task 8: 小程序预定记录页 (pages/reservation/index)

**Files:**
- Modify: `canteen-miniapp/pages/reservation/index.wxml`
- Modify: `canteen-miniapp/pages/reservation/index.wxss`
- Modify: `canteen-miniapp/pages/reservation/index.js`
- Modify: `canteen-miniapp/pages/reservation/index.json`

- [ ] **Step 1: 重写 reservation/index.json**

```json
{
  "usingComponents": {
    "empty-state": "/components/empty-state/index",
    "loading": "/components/loading/index"
  },
  "navigationBarTitleText": "预定记录",
  "enablePullDownRefresh": true
}
```

- [ ] **Step 2: 重写 reservation/index.wxml**

```xml
<loading wx:if="{{loading}}" text="加载中..." />
<empty-state wx:elif="{{orders.length === 0 && !loading}}" text="暂无预定记录" />

<view class="reservation-page" wx:else>
  <scroll-view class="order-list" scroll-y refresher-enabled bindrefresherrefresh="onRefresh" refresher-triggered="{{refreshing}}">
    <view class="date-section" wx:for="{{groupedOrders}}" wx:key="date">
      <view class="section-header">
        <text class="section-date">{{item.date}} {{item.dayOfWeek}}</text>
      </view>
      <view class="order-card {{order.status === 3 ? 'cancelled' : ''}}" wx:for="{{item.orders}}" wx:key="id" wx:for-item="order" bindtap="viewDetail" data-id="{{order.id}}">
        <view class="order-header">
          <view class="order-badge status-{{order.status}}">{{order.statusName}}</view>
          <text class="order-no">{{order.orderNo}}</text>
        </view>
        <view class="order-body">
          <text class="order-meal">{{order.mealTypeName}}</text>
          <text class="order-amount">¥{{order.totalAmount}}</text>
        </view>
        <view class="order-footer">
          <text class="order-time">{{order.createdAt}}</text>
          <view class="order-actions">
            <view class="action-link" wx:if="{{order.status === 1}}" catchtap="cancelOrder" data-id="{{order.id}}">取消订单</view>
            <view class="action-link">查看详情</view>
          </view>
        </view>
      </view>
    </view>
  </scroll-view>
</view>
```

- [ ] **Step 3: 重写 reservation/index.js**

```javascript
const request = require('../../utils/request')
const util = require('../../utils/util')
const app = getApp()

Page({
  data: {
    orders: [],
    groupedOrders: [],
    loading: true,
    refreshing: false
  },

  onShow() {
    this.loadOrders()
  },

  onPullDownRefresh() {
    this.loadOrders().then(() => wx.stopPullDownRefresh())
  },

  onRefresh() {
    this.setData({ refreshing: true })
    this.loadOrders().then(() => this.setData({ refreshing: false }))
  },

  async loadOrders() {
    this.setData({ loading: true })
    try {
      const data = await request.get('/orders', { page: 1, pageSize: 100 })
      const list = data.records || data.list || []
      this.setData({ orders: list, groupedOrders: this.groupByDate(list) })
    } catch {
      // empty
    } finally {
      this.setData({ loading: false })
    }
  },

  groupByDate(orders) {
    const map = {}
    orders.forEach(o => {
      const d = o.menuDate
      if (!map[d]) map[d] = []
      map[d].push(o)
    })
    const dayNames = ['日', '一', '二', '三', '四', '五', '六']
    return Object.keys(map).sort((a, b) => b.localeCompare(a)).map(date => {
      const dw = new Date(date).getDay()
      return { date, dayOfWeek: '周' + dayNames[dw], orders: map[date] }
    })
  },

  viewDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/reservation/detail?id=' + id })
  },

  cancelOrder(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '取消确认',
      content: '确定要取消该订单吗？取消后无法恢复。',
      success: async (res) => {
        if (!res.confirm) return
        try {
          await request.put('/orders/' + id + '/cancel')
          wx.showToast({ title: '已取消', icon: 'success' })
          this.loadOrders()
        } catch {
          // error handled
        }
      }
    })
  }
})
```

- [ ] **Step 4: 重写 reservation/index.wxss**

```css
.reservation-page { min-height: 100vh; background: #f5f5f5; }
.order-list { padding: 16rpx; }
.date-section { margin-bottom: 24rpx; }
.section-header { padding: 16rpx 0; }
.section-date { font-size: 30rpx; font-weight: 600; }

.order-card { background: #fff; border-radius: 12rpx; padding: 24rpx; margin-bottom: 16rpx; box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06); }
.order-card.cancelled { opacity: 0.6; }
.order-header { display: flex; align-items: center; gap: 16rpx; margin-bottom: 16rpx; }
.order-badge { padding: 4rpx 16rpx; border-radius: 8rpx; font-size: 22rpx; }
.status-1 { background: #e6f7ff; color: #1890FF; }
.status-2 { background: #f6ffed; color: #52c41a; }
.status-3 { background: #fff1f0; color: #f5222d; }
.order-no { font-size: 24rpx; color: #999; }
.order-body { display: flex; justify-content: space-between; margin-bottom: 16rpx; }
.order-meal { font-size: 28rpx; }
.order-amount { font-size: 30rpx; font-weight: bold; color: #f5222d; }
.order-footer { display: flex; justify-content: space-between; align-items: center; }
.order-time { font-size: 24rpx; color: #999; }
.order-actions { display: flex; gap: 24rpx; }
.action-link { font-size: 26rpx; color: #1890FF; }
```

- [ ] **Step 5: Commit**

```bash
git add canteen-miniapp/pages/reservation/
git commit -m "feat(miniapp): 预定记录页 — 日期分组 + 取消订单"
```

---

## Task 9: 小程序预定详情页 + 首页增强 + 登录页微调

**Files:**
- Modify: `canteen-miniapp/pages/reservation/detail.wxml`
- Modify: `canteen-miniapp/pages/reservation/detail.wxss`
- Modify: `canteen-miniapp/pages/reservation/detail.js`
- Modify: `canteen-miniapp/pages/home/index.wxml`
- Modify: `canteen-miniapp/pages/home/index.wxss`

- [ ] **Step 1: 重写 reservation/detail.wxml**

```xml
<loading wx:if="{{loading}}" text="加载中..." />
<view class="detail-page" wx:else>
  <view class="status-bar status-{{order.status}}">
    <text class="status-text">{{order.statusName}}</text>
  </view>
  <view class="section">
    <view class="info-row"><text class="label">订单编号</text><text class="value">{{order.orderNo}}</text></view>
    <view class="info-row"><text class="label">日期</text><text class="value">{{order.menuDate}}</text></view>
    <view class="info-row"><text class="label">餐段</text><text class="value">{{order.mealTypeName}}</text></view>
    <view class="info-row"><text class="label">创建时间</text><text class="value">{{order.createdAt}}</text></view>
  </view>
  <view class="section">
    <view class="section-title">菜品明细</view>
    <view class="item-row" wx:for="{{order.items}}" wx:key="id">
      <text class="item-name">{{item.dishName}} × {{item.specName}}</text>
      <text class="item-price">¥{{item.price}} × {{item.quantity}}</text>
    </view>
    <view class="total-row"><text class="total-label">合计</text><text class="total-price">¥{{order.totalAmount}}</text></view>
  </view>
</view>
```

- [ ] **Step 2: 重写 reservation/detail.js**

```javascript
const request = require('../../utils/request')

Page({
  data: { order: {}, loading: true },
  onLoad(options) {
    if (options.id) {
      request.get('/orders/' + options.id).then(order => {
        this.setData({ order, loading: false })
      }).catch(() => {
        this.setData({ loading: false })
      })
    }
  }
})
```

- [ ] **Step 3: 重写 reservation/detail.wxss**

```css
.detail-page { min-height: 100vh; background: #f5f5f5; }
.status-bar { padding: 32rpx; text-align: center; }
.status-text { font-size: 36rpx; font-weight: bold; }
.status-1 .status-text { color: #1890FF; }
.status-2 .status-text { color: #52c41a; }
.status-3 .status-text { color: #f5222d; }

.section { background: #fff; margin: 16rpx 0; padding: 24rpx; }
.section-title { font-size: 30rpx; font-weight: 600; margin-bottom: 16rpx; }
.info-row { display: flex; justify-content: space-between; padding: 12rpx 0; }
.label { color: #999; }
.value { color: #333; }

.item-row { display: flex; justify-content: space-between; padding: 16rpx 0; border-bottom: 1rpx solid #f0f0f0; }
.item-price { color: #f5222d; }
.total-row { display: flex; justify-content: flex-end; padding-top: 20rpx; font-size: 30rpx; }
.total-label { margin-right: 16rpx; }
.total-price { color: #f5222d; font-weight: bold; }
```

- [ ] **Step 4: 增强首页 — 更新 home/index.wxml**

```xml
<view class="home-page">
  <view class="user-bar">
    <view class="user-info">
      <image class="avatar" src="/assets/default-avatar.png" mode="aspectFill" />
      <view class="user-text">
        <text class="greeting">{{greeting}}，{{userInfo.name || '请先登录'}}</text>
        <text class="dept">{{userInfo.department || ''}}</text>
      </view>
    </view>
    <view class="bell" bindtap="goToNotifications">
      <text class="bell-icon">🔔</text>
    </view>
  </view>

  <!-- 快捷入口 -->
  <view class="nav-grid">
    <view class="nav-item" bindtap="goToOrder">
      <view class="nav-icon-wrap icon-blue"><text class="nav-emoji">🍽️</text></view>
      <text class="nav-label">订餐</text>
    </view>
    <view class="nav-item" bindtap="goToReservation">
      <view class="nav-icon-wrap icon-green"><text class="nav-emoji">📋</text></view>
      <text class="nav-label">预定记录</text>
    </view>
    <view class="nav-item" bindtap="goToMenu">
      <view class="nav-icon-wrap icon-orange"><text class="nav-emoji">📖</text></view>
      <text class="nav-label">更多菜谱</text>
    </view>
    <view class="nav-item" bindtap="goToSurvey">
      <view class="nav-icon-wrap icon-purple"><text class="nav-emoji">📝</text></view>
      <text class="nav-label">调查问卷</text>
    </view>
    <view class="nav-item" bindtap="goToFeedback">
      <view class="nav-icon-wrap icon-red"><text class="nav-emoji">💬</text></view>
      <text class="nav-label">意见反馈</text>
    </view>
  </view>

  <!-- 公告轮播 -->
  <view class="banner" wx:if="{{notices.length > 0}}">
    <swiper autoplay circular interval="3000">
      <swiper-item wx:for="{{notices}}" wx:key="id">
        <view class="banner-item">{{item.title}}</view>
      </swiper-item>
    </swiper>
  </view>
</view>
```

- [ ] **Step 5: 增强首页 — 更新 home/index.js**

```javascript
const app = getApp()
const request = require('../../utils/request')

Page({
  data: {
    userInfo: {},
    greeting: '',
    notices: []
  },

  onShow() {
    const user = app.globalData.userInfo || {}
    const hour = new Date().getHours()
    this.setData({
      userInfo: user,
      greeting: hour < 12 ? '早上好' : hour < 18 ? '下午好' : '晚上好'
    })
    this.loadNotices()
  },

  async loadNotices() {
    try {
      const data = await request.get('/notifications', { type: 1, page: 1, pageSize: 3 })
      this.setData({ notices: data.records || data.list || [] })
    } catch { /* optional */ }
  },

  goToOrder() { if (!app.checkLogin()) return; wx.switchTab({ url: '/pages/order/index' }) },
  goToReservation() { if (!app.checkLogin()) return; wx.switchTab({ url: '/pages/reservation/index' }) },
  goToFeedback() { if (!app.checkLogin()) return; wx.navigateTo({ url: '/pages/feedback/index' }) },
  goToMenu() { wx.navigateTo({ url: '/pages/menu/index' }) },
  goToSurvey() { if (!app.checkLogin()) return; wx.navigateTo({ url: '/pages/survey/index' }) },
  goToNotifications() { if (!app.checkLogin()) return; wx.navigateTo({ url: '/pages/mine/notification' }) }
})
```

- [ ] **Step 6: 更新首页样式**

`home/index.wxss` —— 替换为以下内容：

```css
.home-page { min-height: 100vh; background: #f5f5f5; padding-bottom: 100rpx; }
.user-bar { display: flex; justify-content: space-between; align-items: center; background: linear-gradient(135deg, #1890FF, #36cfc9); padding: 40rpx 32rpx 60rpx; }
.user-info { display: flex; align-items: center; gap: 20rpx; }
.avatar { width: 80rpx; height: 80rpx; border-radius: 40rpx; border: 4rpx solid rgba(255,255,255,0.5); }
.user-text { display: flex; flex-direction: column; }
.greeting { font-size: 32rpx; color: #fff; font-weight: 500; }
.dept { font-size: 24rpx; color: rgba(255,255,255,0.8); margin-top: 4rpx; }
.bell-icon { font-size: 44rpx; }

.nav-grid { display: flex; padding: 24rpx 16rpx; background: #fff; margin: -24rpx 16rpx 0; border-radius: 16rpx; box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.08); }
.nav-item { flex: 1; display: flex; flex-direction: column; align-items: center; }
.nav-icon-wrap { width: 72rpx; height: 72rpx; border-radius: 36rpx; display: flex; align-items: center; justify-content: center; margin-bottom: 8rpx; }
.icon-blue { background: #e6f7ff; } .icon-green { background: #f6ffed; }
.icon-orange { background: #fff7e6; } .icon-purple { background: #f9f0ff; } .icon-red { background: #fff1f0; }
.nav-emoji { font-size: 36rpx; }
.nav-label { font-size: 22rpx; color: #666; }

.banner { margin: 24rpx 16rpx; border-radius: 12rpx; overflow: hidden; }
.banner-item { background: #fff; padding: 24rpx; font-size: 26rpx; color: #333; }
```

- [ ] **Step 7: Commit**

```bash
git add canteen-miniapp/pages/reservation/detail/ canteen-miniapp/pages/home/
git commit -m "feat(miniapp): 预定详情页 + 首页增强（用户信息+公告+导航）"
```

---

## Task 10: 最终验证与集成

- [ ] **Step 1: 后端完整编译 + 测试**

```bash
cd "C:/Users/25714/Desktop/项目/食堂订餐小程序/canteen-server"
"C:/tools/apache-maven-3.9.16/bin/mvn.cmd" clean compile test -q
```
Expected: BUILD SUCCESS, all tests pass

- [ ] **Step 2: 确认所有后端文件结构**

```bash
find canteen-server/src/main/java/com/canteen/ -name "*.java" | sort
find canteen-server/src/test/java/ -name "*.java" | sort
```

Expected output includes:
- common/config/*, common/exception/*, common/filter/*, common/resolver/*, common/response/*, common/util/*, common/annotation/*
- auth/controller/*, auth/dto/*, auth/entity/*, auth/mapper/*, auth/service/*
- dish/controller/*, dish/dto/*, dish/entity/*, dish/mapper/*, dish/service/*
- menu/controller/*, menu/dto/*, menu/entity/*, menu/mapper/*, menu/service/*
- order/controller/*, order/dto/*, order/entity/*, order/mapper/*, order/service/*
- test/.../order/service/OrderServiceTest.java

- [ ] **Step 3: 确认小程序页面完整性**

```bash
for p in login home order/confirm order/success reservation/index reservation/detail; do
  echo "=== pages/$p ==="
  ls canteen-miniapp/pages/$p/index.* 2>/dev/null
done
```

- [ ] **Step 4: 最终 Commit**

```bash
git add -A
git status
git diff --cached --stat
git commit -m "feat(p1): 核心订餐流程完成 — 菜品+菜谱+订单API + 小程序7页面3组件"
```

---

## 完成标准

- [ ] Spring Boot 后端编译通过，4 个模块完整实现（auth + dish + menu + order）
- [ ] OrderServiceTest 3 个核心测试用例通过（正常下单、重复下单、取消释放库存）
- [ ] 小程序 7 个页面完整实现（login、home、order、confirm、success、reservation、detail）
- [ ] 小程序 3 个公共组件完整实现（dish-card、spec-popup、cart-bar）
- [ ] 所有页面均有加载状态、空状态、错误状态处理
- [ ] 订单状态机：已预约 → 已取消（跳转回预定记录）、已取餐/已过期
- [ ] 购物车跨页面一致性（通过 app.globalData.cart 管理）
- [ ] 重复下单、库存不足等异常场景均有提示