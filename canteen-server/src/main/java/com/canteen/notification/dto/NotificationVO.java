package com.canteen.notification.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificationVO {
    private Long id;
    private String title;
    private Integer type;
    private String content;
    private String image;
    private Integer status;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private Boolean isRead;
}
