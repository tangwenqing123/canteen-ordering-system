package com.canteen.order.controller;

import com.canteen.common.response.Result;
import com.canteen.common.util.JwtUtil;
import com.canteen.order.dto.OrderRequest;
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
    private final JwtUtil jwtUtil;

    @PostMapping
    public Result<OrderVO> create(@RequestHeader("Authorization") String token,
                                  @Valid @RequestBody OrderRequest request) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        return Result.success(orderService.createOrder(userId, request));
    }

    @GetMapping
    public Result<Map<String, Object>> list(@RequestHeader("Authorization") String token,
                                            @RequestParam(required = false) Integer status,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        return Result.success(orderService.listMyOrders(userId, status, page, pageSize));
    }

    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable Long id) {
        return Result.success(orderService.getOrderDetail(id));
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@RequestHeader("Authorization") String token,
                               @PathVariable Long id) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        orderService.cancelOrder(userId, id);
        return Result.success();
    }
}
