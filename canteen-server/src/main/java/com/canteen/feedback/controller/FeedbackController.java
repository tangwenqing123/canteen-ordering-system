package com.canteen.feedback.controller;

import com.canteen.common.response.Result;
import com.canteen.common.util.JwtUtil;
import com.canteen.feedback.dto.FeedbackRequest;
import com.canteen.feedback.service.FeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/feedbacks")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final JwtUtil jwtUtil;

    @PostMapping
    public Result<Void> submit(@RequestHeader("Authorization") String token,
                               @Valid @RequestBody FeedbackRequest request) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        feedbackService.submitFeedback(userId, request);
        return Result.success();
    }

    @GetMapping
    public Result<Map<String, Object>> list(@RequestHeader("Authorization") String token,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        return Result.success(feedbackService.listMyFeedback(userId, page, pageSize));
    }
}
