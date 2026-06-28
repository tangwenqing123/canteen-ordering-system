package com.canteen.report.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ConsumptionExportVO {

    @ExcelProperty("员工姓名")
    @ColumnWidth(12)
    private String userName;

    @ExcelProperty("工号")
    @ColumnWidth(15)
    private String employeeNo;

    @ExcelProperty("部门")
    @ColumnWidth(15)
    private String department;

    @ExcelProperty("订单号")
    @ColumnWidth(22)
    private String orderNo;

    @ExcelProperty("消费金额")
    @ColumnWidth(12)
    private BigDecimal amount;

    @ExcelProperty("消费日期")
    @ColumnWidth(14)
    private String consumptionDate;

    @ExcelProperty("餐段")
    @ColumnWidth(10)
    private String mealTypeName;

    @ExcelIgnore
    private Long id;
}
