package com.canteen.feedback.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.List;

@Data
public class FeedbackRequest {
    @NotBlank private String feedbackType;
    @NotBlank private String content;
    private List<String> images;
    private Boolean isAnonymous;
}
