package com.canteen.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.auth.entity.User;
import com.canteen.order.entity.Order;
import com.canteen.order.mapper.OrderMapper;
import com.canteen.report.dto.ConsumptionVO;
import com.canteen.report.entity.ConsumptionRecord;
import com.canteen.report.mapper.ConsumptionRecordMapper;
import com.canteen.report.service.ConsumptionService;
import com.canteen.auth.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConsumptionServiceImpl implements ConsumptionService {

    private final ConsumptionRecordMapper consumptionMapper;
    private final UserMapper userMapper;
    private final OrderMapper orderMapper;

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public Page<ConsumptionVO> listConsumptions(String employeeNo, String department, String startDate, String endDate, int page, int pageSize) {
        LambdaQueryWrapper<ConsumptionRecord> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(ConsumptionRecord::getConsumptionDate, LocalDate.parse(startDate));
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(ConsumptionRecord::getConsumptionDate, LocalDate.parse(endDate));
        }
        wrapper.orderByDesc(ConsumptionRecord::getCreateTime);

        Page<ConsumptionRecord> result = consumptionMapper.selectPage(Page.of(page, pageSize), wrapper);

        Set<Long> userIds = result.getRecords().stream().map(ConsumptionRecord::getUserId).collect(Collectors.toSet());
        Set<Long> orderIds = result.getRecords().stream().map(ConsumptionRecord::getOrderId).collect(Collectors.toSet());

        Map<Long, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            userMapper.selectBatchIds(userIds).forEach(u -> userMap.put(u.getId(), u));
        }

        Map<Long, Order> orderMap = new HashMap<>();
        if (!orderIds.isEmpty()) {
            orderMapper.selectBatchIds(orderIds).forEach(o -> orderMap.put(o.getId(), o));
        }

        // Filter by department/employeeNo
        List<ConsumptionRecord> filtered = result.getRecords();
        if (department != null && !department.isEmpty()) {
            filtered = filtered.stream().filter(r -> {
                User u = userMap.get(r.getUserId());
                return u != null && department.equals(u.getDepartment());
            }).toList();
        }
        if (employeeNo != null && !employeeNo.isEmpty()) {
            filtered = filtered.stream().filter(r -> {
                User u = userMap.get(r.getUserId());
                return u != null && employeeNo.equals(u.getEmployeeNo());
            }).toList();
        }

        Page<ConsumptionVO> voPage = new Page<>(page, pageSize, result.getTotal());
        List<ConsumptionRecord> finalFiltered = filtered;
        voPage.setRecords(finalFiltered.stream().map(r -> {
            ConsumptionVO vo = new ConsumptionVO();
            vo.setId(r.getId());
            vo.setUserId(r.getUserId());
            vo.setOrderId(r.getOrderId());
            vo.setAmount(r.getAmount());
            vo.setConsumptionDate(r.getConsumptionDate().toString());
            vo.setMealType(r.getMealType());
            vo.setMealTypeName(r.getMealType() == 1 ? "早餐" : "午餐");
            vo.setCreateTime(r.getCreateTime() != null ? r.getCreateTime().format(DTF) : "");

            User u = userMap.get(r.getUserId());
            if (u != null) {
                vo.setUserName(u.getName());
                vo.setEmployeeNo(u.getEmployeeNo());
                vo.setDepartment(u.getDepartment());
            }

            Order o = orderMap.get(r.getOrderId());
            if (o != null) {
                vo.setOrderNo(o.getOrderNo());
            }
            return vo;
        }).toList());
        return voPage;
    }

    @Override
    public List<ConsumptionVO> exportConsumptions(String employeeNo, String department, String startDate, String endDate) {
        LambdaQueryWrapper<ConsumptionRecord> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(ConsumptionRecord::getConsumptionDate, LocalDate.parse(startDate));
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(ConsumptionRecord::getConsumptionDate, LocalDate.parse(endDate));
        }
        wrapper.orderByDesc(ConsumptionRecord::getCreateTime);
        List<ConsumptionRecord> records = consumptionMapper.selectList(wrapper);

        Set<Long> userIds = records.stream().map(ConsumptionRecord::getUserId).collect(Collectors.toSet());
        Set<Long> orderIds = records.stream().map(ConsumptionRecord::getOrderId).collect(Collectors.toSet());

        Map<Long, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            userMapper.selectBatchIds(userIds).forEach(u -> userMap.put(u.getId(), u));
        }
        Map<Long, Order> orderMap = new HashMap<>();
        if (!orderIds.isEmpty()) {
            orderMapper.selectBatchIds(orderIds).forEach(o -> orderMap.put(o.getId(), o));
        }

        List<ConsumptionRecord> filtered = records;
        if (department != null && !department.isEmpty()) {
            filtered = filtered.stream().filter(r -> {
                User u = userMap.get(r.getUserId());
                return u != null && department.equals(u.getDepartment());
            }).toList();
        }
        if (employeeNo != null && !employeeNo.isEmpty()) {
            filtered = filtered.stream().filter(r -> {
                User u = userMap.get(r.getUserId());
                return u != null && employeeNo.equals(u.getEmployeeNo());
            }).toList();
        }

        return filtered.stream().map(r -> {
            ConsumptionVO vo = new ConsumptionVO();
            vo.setId(r.getId());
            vo.setUserId(r.getUserId());
            vo.setOrderId(r.getOrderId());
            vo.setAmount(r.getAmount());
            vo.setConsumptionDate(r.getConsumptionDate().toString());
            vo.setMealType(r.getMealType());
            vo.setMealTypeName(r.getMealType() == 1 ? "早餐" : "午餐");
            vo.setCreateTime(r.getCreateTime() != null ? r.getCreateTime().format(DTF) : "");

            User u = userMap.get(r.getUserId());
            if (u != null) {
                vo.setUserName(u.getName());
                vo.setEmployeeNo(u.getEmployeeNo());
                vo.setDepartment(u.getDepartment());
            }
            Order o = orderMap.get(r.getOrderId());
            if (o != null) {
                vo.setOrderNo(o.getOrderNo());
            }
            return vo;
        }).toList();
    }
}
