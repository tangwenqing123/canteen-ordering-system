package com.canteen.report.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.common.response.Result;
import com.canteen.common.util.ExcelUtil;
import com.canteen.report.dto.ConsumptionExportVO;
import com.canteen.report.dto.ConsumptionVO;
import com.canteen.report.service.ConsumptionService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/consumptions")
@RequiredArgsConstructor
public class AdminConsumptionController {

    private final ConsumptionService consumptionService;

    @GetMapping
    public Result<Page<ConsumptionVO>> list(
            @RequestParam(required = false) String employeeNo,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(consumptionService.listConsumptions(employeeNo, department, startDate, endDate, page, pageSize));
    }

    @GetMapping("/export")
    public void export(
            @RequestParam(required = false) String employeeNo,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletResponse response) throws IOException {
        List<ConsumptionVO> records = consumptionService.exportConsumptions(employeeNo, department, startDate, endDate);
        List<ConsumptionExportVO> exportData = records.stream().map(r -> {
            ConsumptionExportVO vo = new ConsumptionExportVO();
            vo.setUserName(r.getUserName());
            vo.setEmployeeNo(r.getEmployeeNo());
            vo.setDepartment(r.getDepartment());
            vo.setOrderNo(r.getOrderNo());
            vo.setAmount(r.getAmount());
            vo.setConsumptionDate(r.getConsumptionDate());
            vo.setMealTypeName(r.getMealTypeName());
            return vo;
        }).toList();
        ExcelUtil.write(response, "消费记录.xlsx", "消费记录", ConsumptionExportVO.class, exportData);
    }
}
