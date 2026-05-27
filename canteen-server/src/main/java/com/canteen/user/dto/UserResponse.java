package com.canteen.user.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String name;
    private String department;
    private String employeeNo;
    private String phone;
    private String cardNo;
    private Integer status;
    private String createdAt;
}
