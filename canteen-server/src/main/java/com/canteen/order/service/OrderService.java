package com.canteen.order.service;

import com.canteen.order.dto.OrderRequest;
import com.canteen.order.dto.OrderVO;

import java.util.Map;

public interface OrderService {
    OrderVO createOrder(Long userId, OrderRequest request);
    Map<String, Object> listMyOrders(Long userId, Integer status, int page, int pageSize);
    OrderVO getOrderDetail(Long orderId);
    void cancelOrder(Long userId, Long orderId);
}
