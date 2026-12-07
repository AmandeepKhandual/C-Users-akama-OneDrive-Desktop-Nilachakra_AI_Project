package com.nilachakra.ops.service;

import com.nilachakra.ops.dto.NewUserRequestDTO;
import com.nilachakra.ops.dto.NewUserResponseDTO;
import reactor.core.publisher.Mono;

import java.util.Map;

public interface UserDetailsService {
    Mono<NewUserResponseDTO> registerNewUser(NewUserRequestDTO newUserRequestDTO);

    Mono<Map<String, Boolean>> checkUsername(String username);

    Mono<Map<String, Boolean>> checkPhoneNo(Long phoneNo);

    Mono<Map<String, Boolean>> checkMailId(String mailId);
}

