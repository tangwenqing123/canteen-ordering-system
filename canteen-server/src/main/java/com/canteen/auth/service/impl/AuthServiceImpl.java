package com.canteen.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.canteen.auth.dto.*;
import com.canteen.auth.entity.Admin;
import com.canteen.auth.entity.User;
import com.canteen.auth.mapper.AdminMapper;
import com.canteen.auth.mapper.UserMapper;
import com.canteen.auth.service.AuthService;
import com.canteen.common.exception.AuthException;
import com.canteen.common.exception.BusinessException;
import com.canteen.common.response.ResultCode;
import com.canteen.common.util.JwtUtil;
import com.canteen.common.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final AdminMapper adminMapper;
    private final JwtUtil jwtUtil;
    private final RedisUtil redisUtil;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void sendSmsCode(SmsCodeRequest request) {
        String phone = request.getPhone();
        String cacheKey = "sms:code:" + phone;
        if (redisUtil.hasKey(cacheKey)) {
            throw new BusinessException(ResultCode.TOO_MANY_REQUESTS.getCode(), "60秒内不可重复发送");
        }
        String code = "000000";
        redisUtil.set(cacheKey, code, 300, TimeUnit.SECONDS);
        log.info("发送验证码到 {}: {}", phone, code);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        String phone = request.getPhone();
        String code = request.getCode();
        String cacheKey = "sms:code:" + phone;
        Object cachedCode = redisUtil.get(cacheKey);
        if (cachedCode == null || !code.equals(cachedCode.toString())) {
            throw new BusinessException("验证码错误或已过期");
        }
        redisUtil.delete(cacheKey);

        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        if (user == null || user.getStatus() != 1) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "非内部员工无法登录");
        }
        if (request.getOpenid() != null && !request.getOpenid().isEmpty()) {
            user.setOpenid(request.getOpenid());
            userMapper.updateById(user);
        }

        String token = jwtUtil.generateToken(user.getId(), "USER");
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo(
                user.getId(), user.getName(), user.getDepartment(), user.getPhone()
        );
        return new LoginResponse(token, refreshToken, 604800, userInfo);
    }

    @Override
    public LoginResponse adminLogin(AdminLoginRequest request) {
        Admin admin = adminMapper.selectOne(
                new LambdaQueryWrapper<Admin>().eq(Admin::getUsername, request.getUsername())
        );
        if (admin == null || !passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            throw new AuthException("用户名或密码错误");
        }
        if (admin.getStatus() != 1) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "账号已被禁用");
        }

        String token = jwtUtil.generateToken(admin.getId(), "ADMIN");
        String refreshToken = jwtUtil.generateRefreshToken(admin.getId());

        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo(
                admin.getId(), admin.getRealName(), "管理员", ""
        );
        return new LoginResponse(token, refreshToken, 604800, userInfo);
    }

    @Override
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new AuthException("refreshToken 无效或已过期");
        }
        Long userId = jwtUtil.getUserIdFromToken(refreshToken);
        String role = jwtUtil.getRoleFromToken(refreshToken);

        String newToken = jwtUtil.generateToken(userId, role);
        String newRefreshToken = jwtUtil.generateRefreshToken(userId);
        return new LoginResponse(newToken, newRefreshToken, 604800, null);
    }
}