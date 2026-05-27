package com.canteen.common.exception;

import com.canteen.common.response.ResultCode;

public class AuthException extends BusinessException {

    public AuthException(String message) {
        super(ResultCode.UNAUTHORIZED.getCode(), message);
    }
}