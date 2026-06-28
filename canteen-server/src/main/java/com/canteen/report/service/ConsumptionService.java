package com.canteen.report.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.report.dto.ConsumptionVO;

import java.util.List;

public interface ConsumptionService {
    Page<ConsumptionVO> listConsumptions(String employeeNo, String department, String startDate, String endDate, int page, int pageSize);
    List<ConsumptionVO> exportConsumptions(String employeeNo, String department, String startDate, String endDate);
}
