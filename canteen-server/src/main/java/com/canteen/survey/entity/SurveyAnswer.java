package com.canteen.survey.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("survey_answer")
public class SurveyAnswer {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long surveyId;
    private Long questionId;
    private Long userId;
    private String answer;
    @TableField("create_time")
    private LocalDateTime createdAt;
}
