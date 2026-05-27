package com.canteen.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.common.exception.BusinessException;
import com.canteen.dish.entity.Dish;
import com.canteen.dish.entity.DishSpec;
import com.canteen.dish.mapper.DishMapper;
import com.canteen.dish.mapper.DishSpecMapper;
import com.canteen.menu.entity.Menu;
import com.canteen.menu.mapper.MenuMapper;
import com.canteen.order.dto.OrderRequest;
import com.canteen.order.dto.OrderVO;
import com.canteen.order.entity.Order;
import com.canteen.order.entity.OrderItem;
import com.canteen.order.mapper.OrderItemMapper;
import com.canteen.order.mapper.OrderMapper;
import com.canteen.order.service.OrderService;
import com.canteen.auth.entity.User;
import com.canteen.auth.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final MenuMapper menuMapper;
    private final DishMapper dishMapper;
    private final DishSpecMapper specMapper;
    private final UserMapper userMapper;

    private static final Map<Integer, String> STATUS_NAMES = Map.of(
            1, "已预约", 2, "已取餐", 3, "已取消", 4, "已过期");

    @Override
    @Transactional
    public OrderVO createOrder(Long userId, OrderRequest request) {
        LocalDate menuDate = LocalDate.parse(request.getMenuDate());
        Integer mealType = request.getMealType();

        // Check duplicate order
        boolean exists = orderMapper.exists(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getMenuDate, menuDate)
                .eq(Order::getMealType, mealType)
                .ne(Order::getStatus, 3));
        if (exists) {
            throw new BusinessException(409, "该餐段已预约，不可重复下单");
        }

        // Find menu
        Menu menu = menuMapper.selectOne(new LambdaQueryWrapper<Menu>()
                .eq(Menu::getMenuDate, menuDate)
                .eq(Menu::getMealType, mealType)
                .eq(Menu::getStatus, 1));
        if (menu == null) {
            throw new BusinessException(400, "该时段暂无可用菜谱");
        }

        // Build order
        String orderNo = "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", new Random().nextInt(10000));

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderRequest.OrderItemRequest itemReq : request.getItems()) {
            Dish dish = dishMapper.selectById(itemReq.getDishId());
            if (dish == null || dish.getStatus() != 1) {
                throw new BusinessException(400, "菜品不存在或已下架: " + itemReq.getDishId());
            }
            DishSpec spec = specMapper.selectById(itemReq.getSpecId());
            if (spec == null) {
                throw new BusinessException(400, "规格不存在: " + itemReq.getSpecId());
            }
            if (spec.getStock() < itemReq.getQuantity()) {
                throw new BusinessException(400,
                        dish.getName() + "(" + spec.getName() + ") 库存不足");
            }

            // Deduct stock
            specMapper.update(null, new LambdaUpdateWrapper<DishSpec>()
                    .eq(DishSpec::getId, spec.getId())
                    .setSql("stock = stock - " + itemReq.getQuantity()));

            BigDecimal itemTotal = spec.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);

            OrderItem oi = new OrderItem();
            oi.setDishId(dish.getId());
            oi.setSpecId(spec.getId());
            oi.setDishName(dish.getName());
            oi.setSpecName(spec.getName());
            oi.setPrice(spec.getPrice());
            oi.setQuantity(itemReq.getQuantity());
            orderItems.add(oi);
        }

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setMenuId(menu.getId());
        order.setMenuDate(menuDate);
        order.setMealType(mealType);
        order.setTotalAmount(totalAmount);
        order.setStatus(1);
        order.setPickupTime(request.getPickupTime());
        orderMapper.insert(order);

        for (OrderItem oi : orderItems) {
            oi.setOrderId(order.getId());
            orderItemMapper.insert(oi);
        }

        OrderVO vo = toVO(order);
        vo.setItems(orderItems.stream().map(this::toItemVO).toList());
        return vo;
    }

    @Override
    public Map<String, Object> listMyOrders(Long userId, Integer status, int page, int pageSize) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .ne(Order::getStatus, 4) // exclude expired
                .orderByDesc(Order::getCreatedAt);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        Page<Order> result = orderMapper.selectPage(Page.of(page, pageSize), wrapper);

        List<OrderVO> list = result.getRecords().stream().map(o -> {
            OrderVO vo = toVO(o);
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, o.getId()));
            vo.setItems(items.stream().map(this::toItemVO).toList());
            return vo;
        }).toList();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", list);
        data.put("total", result.getTotal());
        data.put("page", page);
        data.put("pageSize", pageSize);
        return data;
    }

    @Override
    public OrderVO getOrderDetail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        OrderVO vo = toVO(order);
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        vo.setItems(items.stream().map(this::toItemVO).toList());
        return vo;
    }

    @Override
    @Transactional
    public void cancelOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作此订单");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException(409, "仅已预约状态可取消");
        }

        order.setStatus(3);
        order.setCancelReason("用户取消");
        orderMapper.updateById(order);

        // Restore stock
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            specMapper.update(null, new LambdaUpdateWrapper<DishSpec>()
                    .eq(DishSpec::getId, item.getSpecId())
                    .setSql("stock = stock + " + item.getQuantity()));
        }
    }

    private OrderVO toVO(Order order) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setUserId(order.getUserId());
        vo.setMenuDate(order.getMenuDate());
        vo.setMealType(order.getMealType());
        vo.setMealTypeName(order.getMealType() == 1 ? "早餐" : "午餐");
        vo.setTotalAmount(order.getTotalAmount());
        vo.setStatus(order.getStatus());
        vo.setStatusName(STATUS_NAMES.getOrDefault(order.getStatus(), ""));
        vo.setCancelReason(order.getCancelReason());
        vo.setPickupTime(order.getPickupTime());
        vo.setCreatedAt(order.getCreatedAt());

        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            vo.setUserName(user.getName());
            vo.setDepartment(user.getDepartment());
        }
        return vo;
    }

    private OrderVO.OrderItemVO toItemVO(OrderItem item) {
        OrderVO.OrderItemVO vo = new OrderVO.OrderItemVO();
        vo.setDishId(item.getDishId());
        vo.setDishName(item.getDishName());
        vo.setSpecId(item.getSpecId());
        vo.setSpecName(item.getSpecName());
        vo.setPrice(item.getPrice());
        vo.setQuantity(item.getQuantity());
        return vo;
    }
}
