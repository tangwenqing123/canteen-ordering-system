package com.canteen.notification.service;

import com.canteen.notification.dto.NotificationRequest;
import com.canteen.notification.dto.NotificationVO;

import java.util.List;
import java.util.Map;

public interface NotificationService {
    Map<String, Object> listNotifications(Long userId, String type, int page, int pageSize);
    Map<String, Object> listAllNotifications(Integer status, String type, int page, int pageSize);
    void markRead(Long userId, Long notificationId);
    Map<String, Object> getUnreadCount(Long userId);
    void createNotification(NotificationRequest request);
    void publishNotification(Long id);
    void deleteNotification(Long id);
}
