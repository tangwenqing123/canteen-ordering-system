package com.canteen.notification.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.common.exception.BusinessException;
import com.canteen.notification.dto.NotificationRequest;
import com.canteen.notification.dto.NotificationVO;
import com.canteen.notification.entity.Notification;
import com.canteen.notification.entity.NotificationRead;
import com.canteen.notification.mapper.NotificationMapper;
import com.canteen.notification.mapper.NotificationReadMapper;
import com.canteen.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;
    private final NotificationReadMapper notificationReadMapper;

    @Override
    public Map<String, Object> listNotifications(Long userId, String type, int page, int pageSize) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<Notification>()
                .eq(Notification::getStatus, 1)
                .orderByDesc(Notification::getPublishedAt);
        if (type != null) wrapper.eq(Notification::getType, type);

        Page<Notification> result = notificationMapper.selectPage(Page.of(page, pageSize), wrapper);

        List<Long> notificationIds = result.getRecords().stream().map(Notification::getId).toList();
        List<Long> readIds = (notificationIds.isEmpty() || userId == null) ? Collections.emptyList()
                : notificationReadMapper.selectList(new LambdaQueryWrapper<NotificationRead>()
                        .in(NotificationRead::getNotificationId, notificationIds)
                        .eq(NotificationRead::getUserId, userId))
                .stream().map(NotificationRead::getNotificationId).toList();

        List<NotificationVO> list = result.getRecords().stream().map(n -> toVO(n, readIds)).toList();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", list);
        data.put("total", result.getTotal());
        data.put("page", page);
        data.put("pageSize", pageSize);
        return data;
    }

    @Override
    public void markRead(Long userId, Long notificationId) {
        boolean exists = notificationReadMapper.exists(new LambdaQueryWrapper<NotificationRead>()
                .eq(NotificationRead::getNotificationId, notificationId)
                .eq(NotificationRead::getUserId, userId));
        if (!exists) {
            NotificationRead nr = new NotificationRead();
            nr.setNotificationId(notificationId);
            nr.setUserId(userId);
            nr.setReadAt(LocalDateTime.now());
            notificationReadMapper.insert(nr);
        }
    }

    @Override
    public Map<String, Object> getUnreadCount(Long userId) {
        List<Long> allPublishedIds = notificationMapper.selectList(
                new LambdaQueryWrapper<Notification>().eq(Notification::getStatus, 1))
                .stream().map(Notification::getId).toList();
        if (allPublishedIds.isEmpty()) return Map.of("count", 0L);

        List<Long> readIds = notificationReadMapper.selectList(
                new LambdaQueryWrapper<NotificationRead>().in(NotificationRead::getNotificationId, allPublishedIds)
                        .eq(NotificationRead::getUserId, userId))
                .stream().map(NotificationRead::getNotificationId).toList();
        return Map.of("count", allPublishedIds.size() - readIds.size());
    }

    @Override
    public void createNotification(NotificationRequest request) {
        Notification n = new Notification();
        n.setTitle(request.getTitle());
        n.setType(request.getType());
        n.setContent(request.getContent());
        n.setImage(request.getImage());
        n.setIsPush(request.getIsPush() != null && request.getIsPush() ? 1 : 0);
        n.setStatus(0);
        notificationMapper.insert(n);
    }

    @Override
    public void publishNotification(Long id) {
        Notification n = notificationMapper.selectById(id);
        if (n == null) throw new BusinessException(404, "通知不存在");
        n.setStatus(1);
        n.setPublishedAt(LocalDateTime.now());
        notificationMapper.updateById(n);
    }

    @Override
    public void deleteNotification(Long id) {
        notificationMapper.deleteById(id);
    }

    @Override
    public Map<String, Object> listAllNotifications(Integer status, String type, int page, int pageSize) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(Notification::getStatus, status);
        if (type != null) wrapper.eq(Notification::getType, type);
        wrapper.orderByDesc(Notification::getCreatedAt);

        Page<Notification> result = notificationMapper.selectPage(Page.of(page, pageSize), wrapper);
        List<NotificationVO> list = result.getRecords().stream().map(n -> toVO(n, Collections.emptyList())).toList();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", list);
        data.put("total", result.getTotal());
        data.put("page", page);
        data.put("pageSize", pageSize);
        return data;
    }

    private NotificationVO toVO(Notification n, List<Long> readIds) {
        NotificationVO vo = new NotificationVO();
        vo.setId(n.getId());
        vo.setTitle(n.getTitle());
        vo.setType(n.getType());
        vo.setContent(n.getContent());
        vo.setImage(n.getImage());
        vo.setStatus(n.getStatus());
        vo.setPublishedAt(n.getPublishedAt());
        vo.setCreatedAt(n.getCreatedAt());
        vo.setIsRead(readIds.contains(n.getId()));
        return vo;
    }
}
