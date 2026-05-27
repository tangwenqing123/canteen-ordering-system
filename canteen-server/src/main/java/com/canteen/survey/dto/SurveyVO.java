package com.canteen.survey.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SurveyVO {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private Boolean submitted;

    @Data
    public static class DetailVO {
        private Long id;
        private String title;
        private String description;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private Integer status;
        private List<QuestionVO> questions;
    }

    @Data
    public static class QuestionVO {
        private Long id;
        private String title;
        private Integer questionType;
        private List<String> options;
        private Integer isRequired;
        private Integer sortOrder;
    }
}
