package com.nilachakra.ops.serviceimpl;

import com.nilachakra.ops.dto.ModelInfoDTO;
import com.nilachakra.ops.feign.ReposServiceClient;
import com.nilachakra.ops.service.ModelDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ModelDetailsServiceImpl implements ModelDetailsService {
    private final ReposServiceClient reposServiceClient;


    @Override
    public Mono<List<ModelInfoDTO>> getAllModels(Boolean active) {
        // Wrap blocking Feign call in reactive Mono
        return Mono.fromCallable(() -> reposServiceClient.getAllModels(active).getBody())
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<ModelInfoDTO> getModelByModelId(Integer modelId) {
        return Mono.fromCallable(() -> reposServiceClient.getModelById(modelId).getBody())
                .subscribeOn(Schedulers.boundedElastic());
    }
}
