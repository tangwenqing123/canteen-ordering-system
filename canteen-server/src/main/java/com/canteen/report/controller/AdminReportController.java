package com.canteen.report.controller;

import com.canteen.common.response.Result;
import com.canteen.common.util.ExcelUtil;
import com.canteen.report.dto.ReportExportVO;
import com.canteen.report.service.ReportService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/reports")
@RequiredArgsConstructor
public class AdminReportController {

    private final ReportService reportService;

    @GetMapping("/daily")
    public Result<?> daily(@RequestParam String date) {
        return Result.success(reportService.dailyReport(date));
    }

    @GetMapping("/weekly")
    public Result<?> weekly(@RequestParam String weekStart) {
        return Result.success(reportService.weeklyReport(weekStart));
    }

    @GetMapping("/custom")
    public Result<?> custom(@RequestParam String startDate, @RequestParam String endDate) {
        return Result.success(reportService.customReport(startDate, endDate));
    }

    @GetMapping("/export")
    public void export(@RequestParam String startDate, @RequestParam String endDate, HttpServletResponse response) throws IOException {
        Map<String, Object> report = reportService.exportReport(startDate, endDate);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> dailyTrend = (List<Map<String, Object>>) report.get("dailyTrend");
        List<ReportExportVO> exportData = dailyTrend.stream().map(point -> {
            ReportExportVO vo = new ReportExportVO();
            vo.setDate((String) point.get("date"));
            vo.setOrderCount(((Number) point.get("orderCount")).intValue());
            vo.setAmount(new BigDecimal(point.get("amount").toString()));
            return vo;
        }).toList();
        ExcelUtil.write(response, "报表_" + startDate + "_" + endDate + ".xlsx", "报表", ReportExportVO.class, exportData);
    }
}
