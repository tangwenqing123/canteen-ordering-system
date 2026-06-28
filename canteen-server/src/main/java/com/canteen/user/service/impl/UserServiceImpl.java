package com.canteen.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.auth.entity.User;
import com.canteen.common.exception.BusinessException;
import com.canteen.user.dto.UserRequest;
import com.canteen.user.dto.UserResponse;
import com.canteen.auth.mapper.UserMapper;
import com.canteen.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    public Page<UserResponse> listUsers(String keyword, String department, Integer status, int page, int pageSize) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .ne(User::getStatus, 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getName, keyword).or().like(User::getPhone, keyword));
        }
        if (department != null && !department.isEmpty()) {
            wrapper.eq(User::getDepartment, department);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> result = userMapper.selectPage(Page.of(page, pageSize), wrapper);
        Page<UserResponse> voPage = new Page<>(page, pageSize, result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(u -> {
            UserResponse r = new UserResponse();
            BeanUtils.copyProperties(u, r);
            r.setCreatedAt(u.getCreateTime() != null ? u.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
            return r;
        }).toList());
        return voPage;
    }

    @Override
    public UserResponse createUser(UserRequest request) {
        User existing = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, request.getPhone()));
        if (existing != null) {
            throw new BusinessException("手机号已存在");
        }
        User user = new User();
        BeanUtils.copyProperties(request, user);
        user.setStatus(1);
        userMapper.insert(user);
        log.info("新增员工: {} ({})", user.getName(), user.getPhone());
        UserResponse r = new UserResponse();
        BeanUtils.copyProperties(user, r);
        return r;
    }

    @Override
    public UserResponse updateUser(Long id, UserRequest request) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("员工不存在");
        }
        BeanUtils.copyProperties(request, user);
        userMapper.updateById(user);
        UserResponse r = new UserResponse();
        BeanUtils.copyProperties(user, r);
        return r;
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("员工不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public void deleteUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("员工不存在");
        }
        user.setStatus(0);
        userMapper.updateById(user);
    }
}
