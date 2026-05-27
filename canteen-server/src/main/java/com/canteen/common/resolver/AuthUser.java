package com.canteen.common.resolver;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthUser {

    private Long id;
    private String role;
}