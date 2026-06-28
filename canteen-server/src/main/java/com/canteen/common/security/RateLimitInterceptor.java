package com.canteen.common.security;

import com.canteen.common.response.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;

@Slf4j
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final int MAX_REQUESTS_PER_MINUTE = 30;
    private static final int AUTH_MAX_REQUESTS_PER_MINUTE = 10;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final Cache<String, RateWindow> windowCache = Caffeine.newBuilder()
            .expireAfterWrite(2, TimeUnit.MINUTES)
            .maximumSize(50000)
            .build();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String ip = getClientIp(request);
        String path = request.getRequestURI();
        String key = ip + ":" + path;

        int maxRequests = path.contains("/auth/") ? AUTH_MAX_REQUESTS_PER_MINUTE : MAX_REQUESTS_PER_MINUTE;
        long now = System.currentTimeMillis();

        RateWindow window = windowCache.get(key, k -> {
            RateWindow w = new RateWindow();
            w.windowStart = now;
            w.count = 1;
            return w;
        });

        synchronized (window) {
            if (now - window.windowStart > 60_000) {
                window.windowStart = now;
                window.count = 1;
                return true;
            }
            if (window.count >= maxRequests) {
                log.warn("限流触发: ip={}, path={}, count={}", ip, path, window.count);
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(objectMapper.writeValueAsString(Result.error(429, "请求过于频繁，请稍后再试")));
                return false;
            }
            window.count++;
        }
        return true;
    }

    private String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isEmpty()) {
            return xff.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) return xRealIp;
        return request.getRemoteAddr();
    }

    private static class RateWindow {
        long windowStart;
        int count;
    }
}
