package com.canteen.survey.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class SurveySubmitRequest {
    @NotEmpty @Valid private List<AnswerItem> answers;

    @Data
    public static class AnswerItem {
        @NotNull private Long questionId;
        @NotBlank private String answer;
    }
}
