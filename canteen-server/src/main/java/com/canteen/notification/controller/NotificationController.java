package com.canteen.notification.controller;

import com.canteen.common.annotation.RequireAuth;
import com.canteen.common.resolver.AuthUser;
import com.canteen.common.response.Result;
import com.canteen.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public Result<Map<String, Object>> list(@RequireAuth(required = false) AuthUser authUser,
                                            @RequestParam(required = false) String type,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = authUser != null ? authUser.getId() : null;
        return Result.success(notificationService.listNotifications(userId, type, page, pageSize));
    }

    @PutMapping("/{id}/read")
    public Result<Void> markRead(@RequireAuth AuthUser authUser,
                                 @PathVariable Long id) {
        notificationService.markRead(authUser.getId(), id);
        return Result.success();
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Object>> unreadCount(@RequireAuth AuthUser authUser) {
        return Result.success(notificationService.getUnreadCount(authUser.getId()));
    }
}
