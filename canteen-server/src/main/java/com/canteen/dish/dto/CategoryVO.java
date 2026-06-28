package com.canteen.dish.dto;

import lombok.Data;
import java.io.Serializable;

@Data
public class CategoryVO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private String name;
    private String icon;
    private Integer sortOrder;
}
