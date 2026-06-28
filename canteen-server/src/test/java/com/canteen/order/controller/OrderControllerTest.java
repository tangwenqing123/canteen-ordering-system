package com.canteen.order.controller;

import com.canteen.common.util.JwtUtil;
import com.canteen.order.dto.OrderRequest;
import com.canteen.order.dto.OrderVO;
import com.canteen.order.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@AutoConfigureMockMvc(addFilters = false)
class OrderControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private OrderService orderService;
    @MockBean private JwtUtil jwtUtil;

    private String authHeader() {
        return "Bearer test-token";
    }

    @Test
    void shouldCreateOrder() throws Exception {
        OrderRequest request = new OrderRequest();
        request.setMenuDate("2026-05-27");
        request.setMealType(2);
        request.setPickupTime("12:00-12:30");
        OrderRequest.OrderItemRequest item = new OrderRequest.OrderItemRequest();
        item.setDishId(1L);
        item.setSpecId(1L);
        item.setQuantity(1);
        request.setItems(List.of(item));

        OrderVO vo = new OrderVO();
        vo.setId(1L);
        vo.setOrderNo("ORD202605271200000001");
        vo.setTotalAmount(new BigDecimal("15.00"));
        vo.setStatus(1);

        when(jwtUtil.getUserIdFromToken("test-token")).thenReturn(100L);
        when(orderService.createOrder(eq(100L), any(OrderRequest.class))).thenReturn(vo);

        mockMvc.perform(post("/api/v1/orders")
                        .header("Authorization", authHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.orderNo").value("ORD202605271200000001"))
                .andExpect(jsonPath("$.data.totalAmount").value(15.00));
    }

    @Test
    void shouldListOrders() throws Exception {
        when(jwtUtil.getUserIdFromToken("test-token")).thenReturn(100L);
        when(orderService.listMyOrders(eq(100L), isNull(), eq(1), eq(20)))
                .thenReturn(Map.of("list", List.of(), "total", 0L));

        mockMvc.perform(get("/api/v1/orders")
                        .header("Authorization", authHeader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void shouldCancelOrder() throws Exception {
        when(jwtUtil.getUserIdFromToken("test-token")).thenReturn(100L);

        mockMvc.perform(put("/api/v1/orders/1/cancel")
                        .header("Authorization", authHeader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
