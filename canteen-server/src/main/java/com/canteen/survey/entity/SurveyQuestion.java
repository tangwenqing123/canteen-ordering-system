package com.canteen.survey.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("survey_question")
public class SurveyQuestion {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long surveyId;
    private String title;
    private Integer questionType;
    private String options;
    private Integer isRequired;
    private Integer sortOrder;
    @TableField("create_time")
    private LocalDateTime createdAt;
}
