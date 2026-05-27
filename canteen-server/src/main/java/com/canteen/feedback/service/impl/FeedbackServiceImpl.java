package com.canteen.feedback.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.canteen.auth.entity.User;
import com.canteen.auth.mapper.UserMapper;
import com.canteen.common.exception.BusinessException;
import com.canteen.feedback.dto.FeedbackRequest;
import com.canteen.feedback.dto.FeedbackVO;
import com.canteen.feedback.entity.Feedback;
import com.canteen.feedback.mapper.FeedbackMapper;
import com.canteen.feedback.service.FeedbackService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackMapper feedbackMapper;
    private final UserMapper userMapper;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void submitFeedback(Long userId, FeedbackRequest request) {
        Feedback f = new Feedback();
        f.setUserId(userId);
        f.setFeedbackType(request.getFeedbackType());
        f.setContent(request.getContent());
        f.setIsAnonymous(request.getIsAnonymous() != null && request.getIsAnonymous() ? 1 : 0);
        try {
            f.setImages(request.getImages() != null ? objectMapper.writeValueAsString(request.getImages()) : null);
        } catch (JsonProcessingException e) {
            f.setImages("[]");
        }
        f.setStatus(0);
        feedbackMapper.insert(f);
    }

    @Override
    public Map<String, Object> listMyFeedback(Long userId, int page, int pageSize) {
        Page<Feedback> result = feedbackMapper.selectPage(Page.of(page, pageSize),
                new LambdaQueryWrapper<Feedback>().eq(Feedback::getUserId, userId)
                        .orderByDesc(Feedback::getCreatedAt));
        return buildPageResult(result, page, pageSize);
    }

    @Override
    public Map<String, Object> listAllFeedback(Integer status, String feedbackType, String keyword, int page, int pageSize) {
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<Feedback>()
                .orderByDesc(Feedback::getCreatedAt);
        if (status != null) wrapper.eq(Feedback::getStatus, status);
        if (feedbackType != null) wrapper.eq(Feedback::getFeedbackType, feedbackType);
        if (keyword != null) wrapper.like(Feedback::getContent, keyword);

        Page<Feedback> result = feedbackMapper.selectPage(Page.of(page, pageSize), wrapper);
        return buildPageResult(result, page, pageSize);
    }

    @Override
    public void replyFeedback(Long feedbackId, String replyContent) {
        Feedback f = feedbackMapper.selectById(feedbackId);
        if (f == null) throw new BusinessException(404, "反馈不存在");
        f.setReplyContent(replyContent);
        f.setReplyAt(LocalDateTime.now());
        f.setStatus(1);
        feedbackMapper.updateById(f);
    }

    private Map<String, Object> buildPageResult(Page<Feedback> result, int page, int pageSize) {
        List<FeedbackVO> list = result.getRecords().stream().map(f -> {
            FeedbackVO vo = new FeedbackVO();
            vo.setId(f.getId());
            vo.setUserId(f.getId());
            vo.setFeedbackType(f.getFeedbackType());
            vo.setContent(f.getContent());
            vo.setIsAnonymous(f.getIsAnonymous() == 1);
            vo.setReplyContent(f.getReplyContent());
            vo.setReplyAt(f.getReplyAt());
            vo.setStatus(f.getStatus());
            vo.setCreatedAt(f.getCreatedAt());
            try {
                vo.setImages(f.getImages() != null ? objectMapper.readValue(f.getImages(), List.class) : Collections.emptyList());
            } catch (JsonProcessingException e) {
                vo.setImages(Collections.emptyList());
            }
            if (f.getUserId() != null) {
                User user = userMapper.selectById(f.getUserId());
                vo.setUserName(user != null ? user.getName() : (f.getIsAnonymous() == 1 ? "匿名" : ""));
            }
            return vo;
        }).toList();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("list", list);
        data.put("total", result.getTotal());
        data.put("page", page);
        data.put("pageSize", pageSize);
        return data;
    }
}
