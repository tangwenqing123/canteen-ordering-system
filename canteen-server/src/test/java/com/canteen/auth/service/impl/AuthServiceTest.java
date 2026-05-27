package com.canteen.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.canteen.auth.dto.*;
import com.canteen.auth.entity.Admin;
import com.canteen.auth.entity.User;
import com.canteen.auth.mapper.AdminMapper;
import com.canteen.auth.mapper.UserMapper;
import com.canteen.common.exception.AuthException;
import com.canteen.common.exception.BusinessException;
import com.canteen.common.util.JwtUtil;
import com.canteen.common.util.RedisUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserMapper userMapper;
    @Mock AdminMapper adminMapper;
    @Mock JwtUtil jwtUtil;
    @Mock RedisUtil redisUtil;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks AuthServiceImpl authService;

    @Test
    void shouldSendSmsCodeSuccessfully() {
        SmsCodeRequest request = new SmsCodeRequest();
        request.setPhone("13800138000");
        when(redisUtil.hasKey(anyString())).thenReturn(false);

        int expireIn = authService.sendSmsCode(request);

        assertThat(expireIn).isEqualTo(300);
        verify(redisUtil).set(contains("13800138000"), anyString(), eq(300L), any());
    }

    @Test
    void shouldRejectSmsCodeRateLimit() {
        SmsCodeRequest request = new SmsCodeRequest();
        request.setPhone("13800138000");
        when(redisUtil.hasKey(anyString())).thenReturn(true);

        assertThatThrownBy(() -> authService.sendSmsCode(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("60秒");
    }

    @Test
    void shouldLoginSuccessfully() {
        when(jwtUtil.generateToken(anyLong(), anyString())).thenReturn("test-token");
        when(jwtUtil.generateRefreshToken(anyLong(), anyString())).thenReturn("test-refresh");

        LoginRequest request = new LoginRequest();
        request.setPhone("13800138000");
        request.setCode("123456");

        User user = new User();
        user.setId(1L);
        user.setName("张三");
        user.setDepartment("技术部");
        user.setPhone("13800138000");
        user.setStatus(1);

        when(redisUtil.get("sms:code:13800138000")).thenReturn("123456");
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(user);

        LoginResponse response = authService.login(request);

        assertThat(response.getToken()).isEqualTo("test-token");
        assertThat(response.getUser().getName()).isEqualTo("张三");
        assertThat(response.getUser().getDepartment()).isEqualTo("技术部");
        verify(redisUtil).delete("sms:code:13800138000");
    }

    @Test
    void shouldRejectLoginWithWrongCode() {
        LoginRequest request = new LoginRequest();
        request.setPhone("13800138000");
        request.setCode("wrong");

        when(redisUtil.get("sms:code:13800138000")).thenReturn("123456");

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("验证码");
    }

    @Test
    void shouldRejectLoginForNonEmployee() {
        LoginRequest request = new LoginRequest();
        request.setPhone("13800138000");
        request.setCode("123456");

        when(redisUtil.get("sms:code:13800138000")).thenReturn("123456");
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("非内部员工");
    }

    @Test
    void shouldAdminLoginSuccessfully() {
        when(jwtUtil.generateToken(anyLong(), anyString())).thenReturn("test-token");
        when(jwtUtil.generateRefreshToken(anyLong(), anyString())).thenReturn("test-refresh");

        AdminLoginRequest request = new AdminLoginRequest();
        request.setUsername("admin");
        request.setPassword("password123");

        Admin admin = new Admin();
        admin.setId(1L);
        admin.setUsername("admin");
        admin.setPassword("$2a$10$encoded");
        admin.setRealName("系统管理员");
        admin.setStatus(1);

        when(adminMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(admin);
        when(passwordEncoder.matches("password123", "$2a$10$encoded")).thenReturn(true);

        LoginResponse response = authService.adminLogin(request);

        assertThat(response.getToken()).isEqualTo("test-token");
        assertThat(response.getUser().getName()).isEqualTo("系统管理员");
    }

    @Test
    void shouldRejectAdminLoginWithWrongPassword() {
        AdminLoginRequest request = new AdminLoginRequest();
        request.setUsername("admin");
        request.setPassword("wrong");

        Admin admin = new Admin();
        admin.setId(1L);
        admin.setPassword("$2a$10$encoded");

        when(adminMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(admin);
        when(passwordEncoder.matches("wrong", "$2a$10$encoded")).thenReturn(false);

        assertThatThrownBy(() -> authService.adminLogin(request))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("用户名或密码错误");
    }

    @Test
    void shouldRejectAdminLoginWhenDisabled() {
        AdminLoginRequest request = new AdminLoginRequest();
        request.setUsername("admin");
        request.setPassword("password123");

        Admin admin = new Admin();
        admin.setId(1L);
        admin.setPassword("$2a$10$encoded");
        admin.setStatus(0);

        when(adminMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(admin);
        when(passwordEncoder.matches("password123", "$2a$10$encoded")).thenReturn(true);

        assertThatThrownBy(() -> authService.adminLogin(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("禁用");
    }
}
