package com.canteen.common.resolver;

import com.canteen.common.annotation.RequireAuth;
import com.canteen.common.exception.AuthException;
import com.canteen.common.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
@RequiredArgsConstructor
public class AuthUserArgumentResolver implements HandlerMethodArgumentResolver {

    private final JwtUtil jwtUtil;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterAnnotation(RequireAuth.class) != null;
    }

    @Override
    public Object resolveArgument(MethodParameter parameter,
                                  ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest,
                                  WebDataBinderFactory binderFactory) {
        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
        if (request == null) {
            throw new AuthException("无法获取请求信息");
        }
        String header = request.getHeader("Authorization");
        RequireAuth annotation = parameter.getParameterAnnotation(RequireAuth.class);
        boolean required = annotation != null && annotation.required();

        if (header == null || !header.startsWith("Bearer ")) {
            if (!required) return null;
            throw new AuthException("未提供有效的认证凭证");
        }
        String token = header.substring(7);
        if (!jwtUtil.validateToken(token)) {
            if (!required) return null;
            throw new AuthException("Token 无效或已过期");
        }
        Long userId = jwtUtil.getUserIdFromToken(token);
        String role = jwtUtil.getRoleFromToken(token);
        return new AuthUser(userId, role);
    }
}