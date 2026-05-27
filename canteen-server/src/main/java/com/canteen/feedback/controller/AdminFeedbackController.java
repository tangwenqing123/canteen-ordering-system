package com.canteen.feedback.controller;

import com.canteen.common.response.Result;
import com.canteen.feedback.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/feedbacks")
@RequiredArgsConstructor
public class AdminFeedbackController {

    private final FeedbackService feedbackService;

    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam(required = false) Integer status,
                                            @RequestParam(required = false) String feedbackType,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(feedbackService.listAllFeedback(status, feedbackType, keyword, page, pageSize));
    }

    @PutMapping("/{id}/reply")
    public Result<Void> reply(@PathVariable Long id, @RequestBody Map<String, String> body) {
        feedbackService.replyFeedback(id, body.get("replyContent"));
        return Result.success();
    }
}
