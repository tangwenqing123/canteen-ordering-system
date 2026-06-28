package com.canteen.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.canteen.dish.mapper.DishSpecMapper;
import com.canteen.menu.entity.Menu;
import com.canteen.menu.mapper.MenuMapper;
import com.canteen.order.entity.Order;
import com.canteen.order.entity.OrderItem;
import com.canteen.order.mapper.OrderItemMapper;
import com.canteen.order.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderScheduledTask {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final DishSpecMapper specMapper;
    private final MenuMapper menuMapper;

    @Scheduled(cron = "0 0 8 * * ?")
    @Transactional
    public void expireOverdueOrders() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getMenuDate, yesterday)
                .eq(Order::getStatus, 1);
        var orders = orderMapper.selectList(wrapper);
        if (orders.isEmpty()) return;

        int count = 0;
        for (Order o : orders) {
            o.setStatus(3);
            o.setCancelReason("超期自动取消");
            if (orderMapper.updateById(o) > 0) count++;

            // Restore stock
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, o.getId()));
            for (OrderItem item : items) {
                specMapper.restoreStock(item.getSpecId(), item.getQuantity());
            }
        }
        log.info("[定时任务] 过期订单取消完成: date={}, count={}", yesterday, count);
    }

    @Scheduled(cron = "0 0 16 * * ?")
    public void remindMenuPublish() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        Long breakfastCount = menuMapper.selectCount(new LambdaQueryWrapper<Menu>()
                .eq(Menu::getMenuDate, tomorrow).eq(Menu::getMealType, 1));
        Long lunchCount = menuMapper.selectCount(new LambdaQueryWrapper<Menu>()
                .eq(Menu::getMenuDate, tomorrow).eq(Menu::getMealType, 2));

        if (breakfastCount == 0) {
            log.warn("[定时任务] 次日早餐菜谱未发布: date={}", tomorrow);
        }
        if (lunchCount == 0) {
            log.warn("[定时任务] 次日午餐菜谱未发布: date={}", tomorrow);
        }
        if (breakfastCount > 0 && lunchCount > 0) {
            log.info("[定时任务] 次日菜谱已全部发布: date={}", tomorrow);
        }
    }
}
