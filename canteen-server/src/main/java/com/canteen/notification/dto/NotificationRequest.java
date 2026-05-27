package com.canteen.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NotificationRequest {
    @NotBlank private String title;
    @NotNull private Integer type;
    @NotBlank private String content;
    private String image;
    private Boolean isPush;
}
