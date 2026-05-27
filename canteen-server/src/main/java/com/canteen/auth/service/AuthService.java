package com.canteen.auth.service;

import com.canteen.auth.dto.*;

public interface AuthService {

    void sendSmsCode(SmsCodeRequest request);

    LoginResponse login(LoginRequest request);

    LoginResponse adminLogin(AdminLoginRequest request);

    LoginResponse refreshToken(RefreshTokenRequest request);
}