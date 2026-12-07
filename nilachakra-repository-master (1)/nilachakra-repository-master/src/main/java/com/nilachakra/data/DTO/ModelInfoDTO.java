package com.nilachakra.data.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class ModelInfoDTO {
    private Integer modelId;
    private String familyName;
    private String modelName;
    private String displayName;
    private Boolean isDefault;

    public ModelInfoDTO(Integer modelId, String familyName, String modelName, String displayName, Boolean isDefault) {
        this.modelId = modelId;
        this.familyName = familyName;
        this.modelName = modelName;
        this.displayName = displayName;
        this.isDefault = isDefault;
    }
}
