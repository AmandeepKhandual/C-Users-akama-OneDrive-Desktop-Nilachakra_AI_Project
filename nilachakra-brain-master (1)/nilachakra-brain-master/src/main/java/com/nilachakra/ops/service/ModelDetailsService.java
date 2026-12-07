package com.nilachakra.ops.service;

import com.nilachakra.ops.dto.ModelInfoDTO;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ModelDetailsService {
    Mono<List<ModelInfoDTO>> getAllModels(Boolean active);

    Mono<ModelInfoDTO> getModelByModelId(Integer modelId);
}
