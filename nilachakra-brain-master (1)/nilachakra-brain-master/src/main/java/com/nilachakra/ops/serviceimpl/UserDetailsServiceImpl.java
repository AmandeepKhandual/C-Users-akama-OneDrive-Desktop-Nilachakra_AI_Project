package com.nilachakra.ops.serviceimpl;

import com.nilachakra.ops.dto.NewUserRequestDTO;
import com.nilachakra.ops.dto.NewUserResponseDTO;
import com.nilachakra.ops.feign.ReposServiceClient;
import com.nilachakra.ops.service.UserDetailsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    private final ReposServiceClient reposServiceClient;

    @Override
    public Mono<NewUserResponseDTO> registerNewUser(NewUserRequestDTO requestDTO) {
        return Mono.fromCallable(() -> reposServiceClient.registerUser(requestDTO).getBody())
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Map<String, Boolean>> checkUsername(String userName) {
        return Mono.fromCallable(() -> reposServiceClient.checkUsername(userName).getBody())
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Map<String, Boolean>> checkPhoneNo(Long phoneNo) {
        return Mono.fromCallable(() -> reposServiceClient.checkPhone(phoneNo).getBody())
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Map<String, Boolean>> checkMailId(String mailId) {
        return Mono.fromCallable(() -> reposServiceClient.checkEmail(mailId).getBody())
                .subscribeOn(Schedulers.boundedElastic());
    }
}
