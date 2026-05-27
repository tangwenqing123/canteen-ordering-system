package com.canteen.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserRequest {
    @NotBlank(message = "姓名不能为空")
    private String name;

    private String department;

    private String employeeNo;

    @NotBlank(message = "手机号不能为空")
    private String phone;

    private String cardNo;
}
