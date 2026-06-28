package com.canteen.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.canteen.common.exception.BusinessException;
import com.canteen.common.util.OrderNoGenerator;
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
import com.canteen.auth.entity.User;
import com.canteen.auth.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock OrderMapper orderMapper;
    @Mock OrderItemMapper orderItemMapper;
    @Mock MenuMapper menuMapper;
    @Mock DishMapper dishMapper;
    @Mock DishSpecMapper specMapper;
    @Mock UserMapper userMapper;
    @Mock OrderNoGenerator orderNoGenerator;
    @InjectMocks OrderServiceImpl orderService;

    private OrderRequest request;
    private Dish dish;
    private DishSpec spec;
    private Menu menu;
    private User user;

    @BeforeEach
    void setUp() {
        request = new OrderRequest();
        request.setMenuDate("2026-05-27");
        request.setMealType(2);
        request.setPickupTime("12:00-12:30");

        OrderRequest.OrderItemRequest item = new OrderRequest.OrderItemRequest();
        item.setDishId(1L);
        item.setSpecId(1L);
        item.setQuantity(2);
        request.setItems(List.of(item));

        dish = new Dish();
        dish.setId(1L);
        dish.setName("红烧排骨");
        dish.setCategoryId(1L);
        dish.setPrice(new BigDecimal("15.00"));
        dish.setStatus(1);

        spec = new DishSpec();
        spec.setId(1L);
        spec.setDishId(1L);
        spec.setName("大份");
        spec.setPrice(new BigDecimal("15.00"));
        spec.setStock(50);

        menu = new Menu();
        menu.setId(10L);
        menu.setMenuDate(LocalDate.parse("2026-05-27"));
        menu.setMealType(2);
        menu.setStatus(1);

        user = new User();
        user.setId(100L);
        user.setName("张三");
        user.setDepartment("技术部");
    }

    @Test
    void shouldCreateOrderSuccessfully() {
        when(orderMapper.exists(any(LambdaQueryWrapper.class))).thenReturn(false);
        when(menuMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(menu);
        when(dishMapper.selectById(1L)).thenReturn(dish);
        when(specMapper.selectById(1L)).thenReturn(spec);
        when(userMapper.selectById(100L)).thenReturn(user);
        when(orderNoGenerator.generate()).thenReturn("ORD202605271200000001");
        when(orderMapper.insert(any(Order.class))).thenReturn(1);
        when(orderItemMapper.insert(any(OrderItem.class))).thenReturn(1);

        OrderVO result = orderService.createOrder(100L, request);

        assertThat(result.getOrderNo()).startsWith("ORD");
        assertThat(result.getTotalAmount()).isEqualByComparingTo(new BigDecimal("30.00"));
        assertThat(result.getStatus()).isEqualTo(1);
        assertThat(result.getItems()).hasSize(1);

        // Verify stock deducted
        verify(specMapper).update(any(), argThat(w -> w != null));
    }

    @Test
    void shouldRejectDuplicateOrder() {
        when(orderMapper.exists(any(LambdaQueryWrapper.class))).thenReturn(true);

        assertThatThrownBy(() -> orderService.createOrder(100L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已预约");
    }

    @Test
    void shouldRejectNoMenuAvailable() {
        when(orderMapper.exists(any(LambdaQueryWrapper.class))).thenReturn(false);
        when(menuMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertThatThrownBy(() -> orderService.createOrder(100L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("菜谱");
    }

    @Test
    void shouldRejectInsufficientStock() {
        spec.setStock(1);
        when(orderMapper.exists(any(LambdaQueryWrapper.class))).thenReturn(false);
        when(menuMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(menu);
        when(orderNoGenerator.generate()).thenReturn("ORD202605271200000099");
        when(dishMapper.selectById(1L)).thenReturn(dish);
        when(specMapper.selectById(1L)).thenReturn(spec);

        assertThatThrownBy(() -> orderService.createOrder(100L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("库存不足");
    }

    @Test
    void shouldCancelOrderAndRestoreStock() {
        Order order = new Order();
        order.setId(200L);
        order.setOrderNo("ORD20260527120000");
        order.setUserId(100L);
        order.setStatus(1);
        when(orderMapper.selectById(200L)).thenReturn(order);

        OrderItem item = new OrderItem();
        item.setId(1L);
        item.setSpecId(1L);
        item.setQuantity(2);
        when(orderItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(item));

        orderService.cancelOrder(100L, 200L);

        assertThat(order.getStatus()).isEqualTo(3);
        verify(orderMapper).updateById(order);
        verify(specMapper).update(any(), any());
    }

    @Test
    void shouldRejectCancelByOtherUser() {
        Order order = new Order();
        order.setId(200L);
        order.setUserId(200L);
        when(orderMapper.selectById(200L)).thenReturn(order);

        assertThatThrownBy(() -> orderService.cancelOrder(100L, 200L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("无权操作");
    }

    @Test
    void shouldRejectCancelNonAppointedOrder() {
        Order order = new Order();
        order.setId(200L);
        order.setUserId(100L);
        order.setStatus(2); // already picked up
        when(orderMapper.selectById(200L)).thenReturn(order);

        assertThatThrownBy(() -> orderService.cancelOrder(100L, 200L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已预约");
    }
}
