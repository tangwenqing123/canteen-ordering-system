package com.canteen.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.canteen.dish.entity.Dish;
import com.canteen.dish.entity.DishCategory;
import com.canteen.dish.mapper.DishCategoryMapper;
import com.canteen.dish.mapper.DishMapper;
import com.canteen.order.entity.Order;
import com.canteen.order.entity.OrderItem;
import com.canteen.order.mapper.OrderItemMapper;
import com.canteen.order.mapper.OrderMapper;
import com.canteen.report.service.ReportService;
import com.canteen.auth.entity.User;
import com.canteen.auth.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final DishMapper dishMapper;
    private final DishCategoryMapper categoryMapper;
    private final UserMapper userMapper;

    @Override
    public Map<String, Object> dailyReport(String date) {
        LocalDate d = LocalDate.parse(date);
        return buildReport(d, d);
    }

    @Override
    public Map<String, Object> weeklyReport(String weekStart) {
        LocalDate start = LocalDate.parse(weekStart);
        LocalDate end = start.plusDays(6);
        return buildReport(start, end);
    }

    @Override
    public Map<String, Object> customReport(String startDate, String endDate) {
        return buildReport(LocalDate.parse(startDate), LocalDate.parse(endDate));
    }

    private Map<String, Object> buildReport(LocalDate start, LocalDate end) {
        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .between(Order::getMenuDate, start, end)
                .ne(Order::getStatus, 3));

        if (orders.isEmpty()) return emptyReport(start, end);

        List<Long> orderIds = orders.stream().map(Order::getId).toList();
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().in(OrderItem::getOrderId, orderIds));

        // Category breakdown
        Map<Long, Dish> dishMap = loadDishMap(items);
        Map<Long, DishCategory> catMap = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(DishCategory::getId, c -> c));
        Map<String, Integer> catCount = new LinkedHashMap<>();
        Map<String, BigDecimal> catAmount = new LinkedHashMap<>();
        for (OrderItem item : items) {
            Dish dish = dishMap.get(item.getDishId());
            String catName = dish != null && catMap.containsKey(dish.getCategoryId())
                    ? catMap.get(dish.getCategoryId()).getName() : "未分类";
            catCount.merge(catName, item.getQuantity(), Integer::sum);
            catAmount.merge(catName, item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())), BigDecimal::add);
        }
        int totalItems = catCount.values().stream().mapToInt(Integer::intValue).sum();

        // Department contribution
        Map<Long, User> userMap = loadUserMap(orders);
        Map<String, Integer> deptCount = new LinkedHashMap<>();
        for (Order o : orders) {
            User u = userMap.get(o.getUserId());
            String dept = u != null && u.getDepartment() != null ? u.getDepartment() : "未知";
            deptCount.merge(dept, 1, Integer::sum);
        }

        // Daily trend
        Map<LocalDate, List<Order>> byDate = orders.stream().collect(Collectors.groupingBy(Order::getMenuDate));
        List<Map<String, Object>> dailyTrend = new ArrayList<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            List<Order> dayOrders = byDate.getOrDefault(d, Collections.emptyList());
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("date", d.format(DateTimeFormatter.ISO_LOCAL_DATE));
            point.put("orderCount", dayOrders.size());
            point.put("amount", dayOrders.stream().map(Order::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
            dailyTrend.add(point);
        }

        BigDecimal totalAmount = orders.stream().map(Order::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("period", Map.of("start", start.toString(), "end", end.toString()));
        result.put("totalOrders", orders.size());
        result.put("totalAmount", totalAmount);
        result.put("categoryBreakdown", catCount.entrySet().stream().map(e -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("categoryName", e.getKey());
            m.put("count", e.getValue());
            m.put("amount", catAmount.getOrDefault(e.getKey(), BigDecimal.ZERO));
            m.put("percentage", totalItems > 0 ? Math.round(e.getValue() * 1000.0 / totalItems) / 10.0 : 0);
            return m;
        }).toList());
        result.put("dailyTrend", dailyTrend);
        result.put("departmentContribution", deptCount.entrySet().stream().map(e -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("department", e.getKey());
            m.put("count", e.getValue());
            m.put("percentage", orders.size() > 0 ? Math.round(e.getValue() * 1000.0 / orders.size()) / 10.0 : 0);
            return m;
        }).toList());
        return result;
    }

    private Map<String, Object> emptyReport(LocalDate start, LocalDate end) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("period", Map.of("start", start.toString(), "end", end.toString()));
        result.put("totalOrders", 0);
        result.put("totalAmount", 0);
        result.put("categoryBreakdown", Collections.emptyList());
        result.put("dailyTrend", Collections.emptyList());
        result.put("departmentContribution", Collections.emptyList());
        return result;
    }

    private Map<Long, Dish> loadDishMap(List<OrderItem> items) {
        Set<Long> dishIds = items.stream().map(OrderItem::getDishId).collect(Collectors.toSet());
        if (dishIds.isEmpty()) return Collections.emptyMap();
        return dishMapper.selectBatchIds(dishIds).stream().collect(Collectors.toMap(Dish::getId, d -> d));
    }

    @Override
    public Map<String, Object> exportReport(String startDate, String endDate) {
        return buildReport(LocalDate.parse(startDate), LocalDate.parse(endDate));
    }

    private Map<Long, User> loadUserMap(List<Order> orders) {
        Set<Long> userIds = orders.stream().map(Order::getUserId).collect(Collectors.toSet());
        if (userIds.isEmpty()) return Collections.emptyMap();
        return userMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(User::getId, u -> u));
    }
}
