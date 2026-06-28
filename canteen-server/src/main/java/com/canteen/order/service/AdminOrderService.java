package com.canteen.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.order.dto.OrderVO;
import java.util.List;
import java.util.Map;

public interface AdminOrderService {
    Page<OrderVO> listOrders(String menuDate, Integer mealType, Integer status, String department, String keyword, int page, int pageSize);
    Map<String, Object> getStatistics();
    void markPickup(Long id);
    List<Map<String, Object>> getDateConfig();
    void updateDateConfig(List<Map<String, Object>> config);
    List<OrderVO> exportOrders(String menuDate, Integer mealType, Integer status, String department, String keyword);
}
