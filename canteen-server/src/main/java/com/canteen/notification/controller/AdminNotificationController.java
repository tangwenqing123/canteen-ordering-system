package com.canteen.notification.controller;

import com.canteen.common.response.Result;
import com.canteen.notification.dto.NotificationRequest;
import com.canteen.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/notifications")
@RequiredArgsConstructor
public class AdminNotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public Result<?> list(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(notificationService.listAllNotifications(status, type, page, pageSize));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody NotificationRequest request) {
        notificationService.createNotification(request);
        return Result.success();
    }

    @PutMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        notificationService.publishNotification(id);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return Result.success();
    }
}
