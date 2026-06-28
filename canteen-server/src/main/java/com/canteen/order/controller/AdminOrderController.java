package com.canteen.order.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.common.response.Result;
import com.canteen.common.util.ExcelUtil;
import com.canteen.order.dto.OrderVO;
import com.canteen.order.service.AdminOrderService;
import com.canteen.report.dto.OrderExportVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    @GetMapping
    public Result<Page<OrderVO>> list(
            @RequestParam(required = false) String menuDate,
            @RequestParam(required = false) Integer mealType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(adminOrderService.listOrders(menuDate, mealType, status, department, keyword, page, pageSize));
    }

    @GetMapping("/export")
    public void export(
            @RequestParam(required = false) String menuDate,
            @RequestParam(required = false) Integer mealType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String keyword,
            HttpServletResponse response) throws IOException {
        List<OrderVO> orders = adminOrderService.exportOrders(menuDate, mealType, status, department, keyword);
        List<OrderExportVO> exportData = orders.stream().map(o -> {
            OrderExportVO vo = new OrderExportVO();
            vo.setOrderNo(o.getOrderNo());
            vo.setUserName(o.getUserName());
            vo.setEmployeeNo(o.getEmployeeNo());
            vo.setDepartment(o.getDepartment());
            vo.setMenuDate(o.getMenuDate() != null ? o.getMenuDate().toString() : "");
            vo.setMealTypeName(o.getMealTypeName());
            vo.setTotalAmount(o.getTotalAmount());
            vo.setStatusName(o.getStatusName());
            vo.setPickupTime(o.getPickupTime());
            vo.setCreatedAt(o.getCreatedAt());
            return vo;
        }).toList();
        ExcelUtil.write(response, "订单数据.xlsx", "订单", OrderExportVO.class, exportData);
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        return Result.success(adminOrderService.getStatistics());
    }

    @PutMapping("/{id}/pickup")
    public Result<Void> pickup(@PathVariable Long id) {
        adminOrderService.markPickup(id);
        return Result.success();
    }

    @GetMapping("/date-config")
    public Result<List<Map<String, Object>>> getDateConfig() {
        return Result.success(adminOrderService.getDateConfig());
    }

    @PutMapping("/date-config")
    public Result<Void> updateDateConfig(@RequestBody List<Map<String, Object>> config) {
        adminOrderService.updateDateConfig(config);
        return Result.success();
    }
}
