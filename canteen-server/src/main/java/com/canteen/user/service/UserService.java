package com.canteen.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.user.dto.UserRequest;
import com.canteen.user.dto.UserResponse;

public interface UserService {
    Page<UserResponse> listUsers(String keyword, String department, Integer status, int page, int pageSize);
    UserResponse createUser(UserRequest request);
    UserResponse updateUser(Long id, UserRequest request);
    void updateStatus(Long id, Integer status);
    void deleteUser(Long id);
}
