package com.canteen.report.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ReportExportVO {

    @ExcelProperty("日期")
    @ColumnWidth(14)
    private String date;

    @ExcelProperty("订单数")
    @ColumnWidth(12)
    private Integer orderCount;

    @ExcelProperty("销售金额")
    @ColumnWidth(14)
    private BigDecimal amount;
}
