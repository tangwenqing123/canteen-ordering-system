package com.canteen.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.auth.entity.User;
import com.canteen.common.exception.BusinessException;
import com.canteen.order.dto.OrderVO;
import com.canteen.order.entity.Order;
import com.canteen.order.entity.OrderItem;
import com.canteen.order.mapper.OrderItemMapper;
import com.canteen.order.mapper.OrderMapper;
import com.canteen.order.service.AdminOrderService;
import com.canteen.auth.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminOrderServiceImpl implements AdminOrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;

    @Override
    public Page<OrderVO> listOrders(String menuDate, Integer mealType, Integer status,
                                     String department, String keyword, int page, int pageSize) {
        // 1. If department or keyword specified, filter matching userIds first
        Set<Long> filteredUserIds = null;
        if ((department != null && !department.isEmpty()) || (keyword != null && !keyword.isEmpty())) {
            LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
            if (department != null && !department.isEmpty()) {
                userWrapper.eq(User::getDepartment, department);
            }
            if (keyword != null && !keyword.isEmpty()) {
                userWrapper.and(w -> w
                        .like(User::getName, keyword)
                        .or()
                        .like(User::getEmployeeNo, keyword));
            }
            filteredUserIds = userMapper.selectList(userWrapper)
                    .stream().map(User::getId).collect(Collectors.toSet());
        }

        // 2. Build order query
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .orderByDesc(Order::getCreatedAt);
        if (menuDate != null && !menuDate.isEmpty()) {
            wrapper.eq(Order::getMenuDate, LocalDate.parse(menuDate));
        }
        if (mealType != null) {
            wrapper.eq(Order::getMealType, mealType);
        }
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        if (filteredUserIds != null) {
            if (filteredUserIds.isEmpty()) {
                Page<OrderVO> empty = new Page<>(page, pageSize, 0);
                empty.setRecords(Collections.emptyList());
                return empty;
            }
            wrapper.in(Order::getUserId, filteredUserIds);
        }

        // 3. Paginated query (total and records are consistent)
        Page<Order> result = orderMapper.selectPage(Page.of(page, pageSize), wrapper);

        // 4. Populate user info
        Set<Long> userIds = result.getRecords().stream().map(Order::getUserId).collect(Collectors.toSet());
        Map<Long, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            userMapper.selectBatchIds(userIds).forEach(u -> userMap.put(u.getId(), u));
        }

        Page<OrderVO> voPage = new Page<>(page, pageSize, result.getTotal());
        voPage.setRecords(result.getRecords().stream()
                .map(o -> toVO(o, userMap))
                .toList());
        return voPage;
    }

    @Override
    public Map<String, Object> getStatistics() {
        LocalDate today = LocalDate.now();
        List<Order> todayOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getMenuDate, today)
                .ne(Order::getStatus, 3));

        int breakfastCount = 0, lunchCount = 0;
        Map<String, Integer> deptCount = new LinkedHashMap<>();

        Set<Long> userIds = todayOrders.stream().map(Order::getUserId).collect(Collectors.toSet());
        Map<Long, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            userMapper.selectBatchIds(userIds).forEach(u -> userMap.put(u.getId(), u));
        }

        for (Order o : todayOrders) {
            if (o.getMealType() == 1) breakfastCount++;
            else if (o.getMealType() == 2) lunchCount++;

            User u = userMap.get(o.getUserId());
            String dept = u != null && u.getDepartment() != null ? u.getDepartment() : "未知";
            deptCount.merge(dept, 1, Integer::sum);
        }

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("breakfastCount", breakfastCount);
        stats.put("lunchCount", lunchCount);
        stats.put("totalCount", breakfastCount + lunchCount);
        stats.put("byDepartment", deptCount.entrySet().stream()
                .map(e -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("department", e.getKey());
                    item.put("count", e.getValue());
                    return item;
                }).toList());
        return stats;
    }

    @Override
    @Transactional
    public void markPickup(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) throw new BusinessException("订单不存在");
        if (order.getStatus() != 1) throw new BusinessException("仅已预约状态的订单可标记取餐");
        order.setStatus(2);
        orderMapper.updateById(order);
        log.info("标记取餐: 订单号={}", order.getOrderNo());
    }

    @Override
    public List<Map<String, Object>> getDateConfig() {
        LocalDate today = LocalDate.now();
        List<Map<String, Object>> config = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = today.plusDays(i);
            for (int mt = 1; mt <= 2; mt++) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("date", date.toString());
                item.put("mealType", mt);
                item.put("mealTypeName", mt == 1 ? "早餐" : "午餐");
                item.put("isOpen", true);
                config.add(item);
            }
        }
        return config;
    }

    @Override
    public void updateDateConfig(List<Map<String, Object>> config) {
        // For now, date config is stored in-memory/app-level.
        // A full implementation would persist to a table.
        log.info("更新预约日期配置: {} 条记录", config.size());
    }

    @Override
    public List<OrderVO> exportOrders(String menuDate, Integer mealType, Integer status, String department, String keyword) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (menuDate != null && !menuDate.isEmpty()) {
            wrapper.eq(Order::getMenuDate, LocalDate.parse(menuDate));
        }
        if (mealType != null) {
            wrapper.eq(Order::getMealType, mealType);
        }
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreatedAt);
        List<Order> orders = orderMapper.selectList(wrapper);

        Set<Long> userIds = orders.stream().map(Order::getUserId).collect(Collectors.toSet());
        Map<Long, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            userMapper.selectBatchIds(userIds).forEach(u -> {
                boolean match = true;
                if (department != null && !department.isEmpty() && !department.equals(u.getDepartment())) match = false;
                if (keyword != null && !keyword.isEmpty()) {
                    boolean kwMatch = (u.getName() != null && u.getName().contains(keyword))
                            || (u.getEmployeeNo() != null && u.getEmployeeNo().contains(keyword));
                    if (!kwMatch) match = false;
                }
                if (match) userMap.put(u.getId(), u);
            });
        }

        return orders.stream()
                .filter(o -> userMap.containsKey(o.getUserId()))
                .map(o -> toVO(o, userMap))
                .toList();
    }

    private OrderVO toVO(Order o, Map<Long, User> userMap) {
        OrderVO vo = new OrderVO();
        vo.setId(o.getId());
        vo.setOrderNo(o.getOrderNo());
        vo.setUserId(o.getUserId());
        vo.setMenuDate(o.getMenuDate());
        vo.setMealType(o.getMealType());
        vo.setMealTypeName(o.getMealType() == 1 ? "早餐" : "午餐");
        vo.setTotalAmount(o.getTotalAmount());
        vo.setStatus(o.getStatus());
        vo.setStatusName(getStatusName(o.getStatus()));
        vo.setPickupTime(o.getPickupTime());
        vo.setCreatedAt(o.getCreatedAt());

        User u = userMap.get(o.getUserId());
        if (u != null) {
            vo.setUserName(u.getName());
            vo.setEmployeeNo(u.getEmployeeNo());
            vo.setDepartment(u.getDepartment());
        }

        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, o.getId()));
        if (items != null) {
            vo.setItems(items.stream().map(item -> {
                OrderVO.OrderItemVO iv = new OrderVO.OrderItemVO();
                iv.setDishId(item.getDishId());
                iv.setDishName(item.getDishName());
                iv.setSpecId(item.getSpecId());
                iv.setSpecName(item.getSpecName());
                iv.setPrice(item.getPrice());
                iv.setQuantity(item.getQuantity());
                return iv;
            }).toList());
        }
        return vo;
    }

    private String getStatusName(Integer status) {
        return switch (status) {
            case 1 -> "已预约";
            case 2 -> "已取餐";
            case 3 -> "已取消";
            default -> "未知";
        };
    }
}
