package com.nilachakra.data.service;

import com.nilachakra.data.DTO.ModelInfoDTO;

import java.util.List;

public interface ModelDetailsService {
    List<ModelInfoDTO> getAllModels(Boolean isActive);

    ModelInfoDTO getModelByModelId(Integer modelId);
}
