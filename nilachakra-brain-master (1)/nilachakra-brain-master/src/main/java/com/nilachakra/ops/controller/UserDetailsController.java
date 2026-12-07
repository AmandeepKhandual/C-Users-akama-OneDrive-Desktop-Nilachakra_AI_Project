package com.nilachakra.ops.controller;

import com.nilachakra.ops.dto.NewUserRequestDTO;
import com.nilachakra.ops.dto.NewUserResponseDTO;
import com.nilachakra.ops.service.UserDetailsService;
import com.nilachakra.ops.util.GlobalResponseHandler;
import com.nilachakra.ops.util.TraceUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserDetailsController {

    private final UserDetailsService userDetailsService;

    @PostMapping("/register")
    public Mono<ResponseEntity<GlobalResponseHandler<NewUserResponseDTO>>> registerNewUser(
            @RequestBody NewUserRequestDTO requestDTO) {

        String traceId = TraceUtil.generateTraceId();

        return userDetailsService.registerNewUser(requestDTO)
                .map(user -> ResponseEntity.ok(GlobalResponseHandler.success(user,
                        "User registered successfully", HttpStatus.OK.value(), traceId)));
    }

    @GetMapping("/check-username")
    public Mono<ResponseEntity<GlobalResponseHandler<Map<String, Boolean>>>> checkUsername(@RequestParam String userName) {
        String traceId = TraceUtil.generateTraceId();

        return userDetailsService.checkUsername(userName)
                .map(result -> ResponseEntity.ok(GlobalResponseHandler.success(result,
                        "Username checked", HttpStatus.OK.value(), traceId)));
    }

    @GetMapping("/check-email")
    public Mono<ResponseEntity<GlobalResponseHandler<Map<String, Boolean>>>> checkEmail(@RequestParam String mailId) {
        String traceId = TraceUtil.generateTraceId();

        return userDetailsService.checkMailId(mailId)
                .map(result -> ResponseEntity.ok(GlobalResponseHandler.success(result,
                        "Email checked", HttpStatus.OK.value(), traceId)));
    }

    @GetMapping("/check-phone")
    public Mono<ResponseEntity<GlobalResponseHandler<Map<String, Boolean>>>> checkPhone(@RequestParam Long phoneNo) {
        String traceId = TraceUtil.generateTraceId();

        return userDetailsService.checkPhoneNo(phoneNo)
                .map(result -> ResponseEntity.ok(GlobalResponseHandler.success(result,
                        "Phone checked", HttpStatus.OK.value(), traceId)));
    }
}
