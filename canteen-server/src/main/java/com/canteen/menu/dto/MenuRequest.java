package com.canteen.menu.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class MenuRequest {
    @NotNull(message = "日期不能为空")
    private LocalDate menuDate;

    @NotNull(message = "餐段不能为空")
    private Integer mealType;

    private Integer status;
    private List<Long> dishIds;
}
