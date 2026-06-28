package com.canteen.feedback.controller;

import com.canteen.common.annotation.RequireAuth;
import com.canteen.common.resolver.AuthUser;
import com.canteen.common.response.Result;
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

    @PostMapping
    public Result<Void> submit(@RequireAuth AuthUser authUser,
                               @Valid @RequestBody FeedbackRequest request) {
        feedbackService.submitFeedback(authUser.getId(), request);
        return Result.success();
    }

    @GetMapping
    public Result<Map<String, Object>> list(@RequireAuth AuthUser authUser,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(feedbackService.listMyFeedback(authUser.getId(), page, pageSize));
    }
}
