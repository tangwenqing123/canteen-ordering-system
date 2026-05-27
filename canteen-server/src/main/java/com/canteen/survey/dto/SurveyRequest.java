package com.canteen.survey.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SurveyRequest {
    @NotBlank private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    @NotEmpty @Valid private List<QuestionReq> questions;

    @Data
    public static class QuestionReq {
        @NotBlank private String title;
        @NotNull private Integer questionType;
        private List<String> options;
        private Integer isRequired;
        private Integer sortOrder;
    }
}
