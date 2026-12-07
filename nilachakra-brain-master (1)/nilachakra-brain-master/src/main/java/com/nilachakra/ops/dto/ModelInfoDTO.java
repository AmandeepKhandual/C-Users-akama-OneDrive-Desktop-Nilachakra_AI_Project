package com.nilachakra.ops.dto;

import lombok.Data;

@Data
public class ModelInfoDTO {
    private Integer modelId;
    private String familyName;
    private String modelName;
    private String displayName;
    private Boolean isDefault;
}
