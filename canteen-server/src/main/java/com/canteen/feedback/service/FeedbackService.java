package com.canteen.feedback.service;

import com.canteen.feedback.dto.FeedbackRequest;
import com.canteen.feedback.dto.FeedbackVO;

import java.util.Map;

public interface FeedbackService {
    void submitFeedback(Long userId, FeedbackRequest request);
    Map<String, Object> listMyFeedback(Long userId, int page, int pageSize);
    Map<String, Object> listAllFeedback(Integer status, String feedbackType, String keyword, int page, int pageSize);
    void replyFeedback(Long feedbackId, String replyContent);
}
