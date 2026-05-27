package com.canteen.notification.controller;

import com.canteen.common.response.Result;
import com.canteen.common.util.JwtUtil;
import com.canteen.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final JwtUtil jwtUtil;

    @GetMapping
    public Result<Map<String, Object>> list(@RequestHeader("Authorization") String token,
                                            @RequestParam(required = false) Integer type,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        return Result.success(notificationService.listNotifications(userId, type, page, pageSize));
    }

    @PutMapping("/{id}/read")
    public Result<Void> markRead(@RequestHeader("Authorization") String token,
                                 @PathVariable Long id) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        notificationService.markRead(userId, id);
        return Result.success();
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Object>> unreadCount(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        return Result.success(notificationService.getUnreadCount(userId));
    }
}
