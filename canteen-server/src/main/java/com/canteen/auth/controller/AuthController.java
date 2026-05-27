package com.canteen.auth.controller;

import com.canteen.auth.dto.*;
import com.canteen.auth.service.AuthService;
import com.canteen.common.response.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/sms/send")
    public Result<Void> sendSmsCode(@RequestBody @Valid SmsCodeRequest request) {
        authService.sendSmsCode(request);
        return Result.success();
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @PostMapping("/admin/login")
    public Result<LoginResponse> adminLogin(@RequestBody @Valid AdminLoginRequest request) {
        return Result.success(authService.adminLogin(request));
    }

    @PostMapping("/refresh")
    public Result<LoginResponse> refreshToken(@RequestBody @Valid RefreshTokenRequest request) {
        return Result.success(authService.refreshToken(request));
    }
}