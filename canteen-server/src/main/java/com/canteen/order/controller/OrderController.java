package com.canteen.order.controller;

import com.canteen.common.annotation.RequireAuth;
import com.canteen.common.resolver.AuthUser;
import com.canteen.common.response.Result;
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

    @PostMapping
    public Result<OrderVO> create(@RequireAuth AuthUser authUser,
                                  @Valid @RequestBody OrderRequest request) {
        return Result.success(orderService.createOrder(authUser.getId(), request));
    }

    @GetMapping
    public Result<Map<String, Object>> list(@RequireAuth AuthUser authUser,
                                            @RequestParam(required = false) Integer status,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(orderService.listMyOrders(authUser.getId(), status, page, pageSize));
    }

    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable Long id) {
        return Result.success(orderService.getOrderDetail(id));
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@RequireAuth AuthUser authUser,
                               @PathVariable Long id) {
        orderService.cancelOrder(authUser.getId(), id);
        return Result.success();
    }
}
