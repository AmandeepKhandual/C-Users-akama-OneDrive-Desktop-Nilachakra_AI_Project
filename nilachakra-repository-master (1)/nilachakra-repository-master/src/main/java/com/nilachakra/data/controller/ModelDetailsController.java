package com.nilachakra.data.controller;

import com.nilachakra.data.DTO.ModelInfoDTO;
import com.nilachakra.data.service.ModelDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/models")
public class ModelDetailsController {
    @Autowired
    private ModelDetailsService modelDetailsService;

    // Get all models (optional filter by active)
    @GetMapping
    public ResponseEntity<List<ModelInfoDTO>> getAllModels(
            @RequestParam(name = "active", required = false, defaultValue = "true") Boolean active) {
        List<ModelInfoDTO> models = modelDetailsService.getAllModels(active);
        return ResponseEntity.ok(models);
    }

    // Get a single model by ID
    @GetMapping("/{modelId}")
    public ResponseEntity<ModelInfoDTO> getModelById(@PathVariable Integer modelId) {
        Optional<ModelInfoDTO> modelInfo = Optional.ofNullable(modelDetailsService.getModelByModelId(modelId));
        return ResponseEntity.of(modelInfo);
    }
}
