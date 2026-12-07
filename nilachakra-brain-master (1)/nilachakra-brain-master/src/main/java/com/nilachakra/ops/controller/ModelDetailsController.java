package com.nilachakra.ops.controller;

import com.nilachakra.ops.dto.ModelInfoDTO;
import com.nilachakra.ops.service.ModelDetailsService;
import com.nilachakra.ops.util.GlobalResponseHandler;
import com.nilachakra.ops.util.TraceUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/models")
public class ModelDetailsController {

    private final ModelDetailsService modelDetailsService;

    @GetMapping
    public Mono<GlobalResponseHandler<List<ModelInfoDTO>>> getAllModels(@RequestParam(required = false) Boolean active) {
        String traceId = TraceUtil.generateTraceId();
        return modelDetailsService.getAllModels(active)
                .map(models -> GlobalResponseHandler.success(models,
                        "Models fetched successfully",
                        HttpStatus.OK.value(),
                        traceId));
    }

    @GetMapping("/{modelId}")
    public Mono<GlobalResponseHandler<ModelInfoDTO>> getModelByModelId(@PathVariable Integer modelId) {
        String traceId = TraceUtil.generateTraceId();
        return modelDetailsService.getModelByModelId(modelId)
                .map(model -> GlobalResponseHandler.success(model,
                        "Model fetched successfully",
                        HttpStatus.OK.value(),
                        traceId));
    }
}
