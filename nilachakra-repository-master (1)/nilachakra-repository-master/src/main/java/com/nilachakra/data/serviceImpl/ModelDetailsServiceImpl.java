package com.nilachakra.data.serviceImpl;

import com.nilachakra.data.DTO.ModelInfoDTO;
import com.nilachakra.data.repository.ModelDetailsRepo;
import com.nilachakra.data.service.ModelDetailsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class ModelDetailsServiceImpl implements ModelDetailsService {
    @Autowired
    private ModelDetailsRepo modelDetailsRepo;


    @Override
    public List<ModelInfoDTO> getAllModels(Boolean active) {
        if (active == null) {
            active = true;
        }
        List<ModelInfoDTO> models = modelDetailsRepo.getAllModels(active);
        log.info("Exiting getAllModels, fetched {} models", models.size());
        return models;
    }

    @Override
    public ModelInfoDTO getModelByModelId(Integer modelId) {
        try {
            Optional<ModelInfoDTO> modelInfoDTO = modelDetailsRepo.getModelByModelId(modelId);

            if (modelInfoDTO.isPresent()) {
                return modelInfoDTO.get();
            } else {
                throw new RuntimeException("Model details not found for ID:" + modelId);
            }
        } catch (Exception e) {
            log.error("Exception in getModelByModelId for ID={} - {}", modelId, e.getMessage(), e);
            throw e;
        }
    }
}
