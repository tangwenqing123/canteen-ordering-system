package com.canteen.report.service;

import java.util.Map;

public interface ReportService {
    Map<String, Object> dailyReport(String date);
    Map<String, Object> weeklyReport(String weekStart);
    Map<String, Object> customReport(String startDate, String endDate);
    Map<String, Object> exportReport(String startDate, String endDate);
}
