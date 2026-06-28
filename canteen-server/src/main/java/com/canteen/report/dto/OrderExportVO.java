package com.canteen.report.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class OrderExportVO {

    @ExcelProperty("订单号")
    @ColumnWidth(22)
    private String orderNo;

    @ExcelProperty("员工姓名")
    @ColumnWidth(12)
    private String userName;

    @ExcelProperty("工号")
    @ColumnWidth(15)
    private String employeeNo;

    @ExcelProperty("部门")
    @ColumnWidth(15)
    private String department;

    @ExcelProperty("就餐日期")
    @ColumnWidth(14)
    private String menuDate;

    @ExcelProperty("餐段")
    @ColumnWidth(10)
    private String mealTypeName;

    @ExcelProperty("金额")
    @ColumnWidth(12)
    private BigDecimal totalAmount;

    @ExcelProperty("状态")
    @ColumnWidth(10)
    private String statusName;

    @ExcelProperty("取餐时间")
    @ColumnWidth(20)
    private String pickupTime;

    @ExcelProperty("下单时间")
    @ColumnWidth(20)
    private LocalDateTime createdAt;

    @ExcelIgnore
    private Long id;
}
