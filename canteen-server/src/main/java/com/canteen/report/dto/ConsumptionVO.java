package com.canteen.report.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ConsumptionVO {
    private Long id;
    private Long userId;
    private String userName;
    private String employeeNo;
    private String department;
    private Long orderId;
    private String orderNo;
    private BigDecimal amount;
    private String consumptionDate;
    private Integer mealType;
    private String mealTypeName;
    private String createTime;
}
