package com.canteen.feedback.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class FeedbackVO {
    private Long id;
    private Long userId;
    private String userName;
    private String feedbackType;
    private String content;
    private List<String> images;
    private Boolean isAnonymous;
    private String replyContent;
    private LocalDateTime replyAt;
    private Integer status;
    private LocalDateTime createdAt;
}
