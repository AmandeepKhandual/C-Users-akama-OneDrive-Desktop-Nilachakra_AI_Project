package com.nilachakra.data.controller;

import com.nilachakra.data.DTO.NewUserRequestDTO;
import com.nilachakra.data.DTO.NewUserResponseDTO;
import com.nilachakra.data.DTO.UserDetailsDTO;
import com.nilachakra.data.service.UserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserDetailsController {
    private final UserDetailsService userDetailsService;

    @PostMapping("/register")
    public ResponseEntity<NewUserResponseDTO> registerUser(@RequestBody NewUserRequestDTO newUserRequestDTO) {
        NewUserResponseDTO response = userDetailsService.registerNewUser(newUserRequestDTO);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check-username")
    public ResponseEntity<Map<String, Boolean>> checkUsername(@RequestParam String userName) {
        Map<String, Boolean> response = userDetailsService.checkUsername(userName);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check-email")
    public ResponseEntity<Map<String, Boolean>> checkEmail(@RequestParam String mailId) {
        Map<String, Boolean> response = userDetailsService.checkMailId(mailId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check-phone")
    public ResponseEntity<Map<String, Boolean>> checkPhone(@RequestParam Long phoneNo) {
        Map<String, Boolean> response = userDetailsService.checkPhoneNo(phoneNo);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-username/{userName}")
    public ResponseEntity<UserDetailsDTO> findByUserName(@PathVariable String userName) {
        UserDetailsDTO byUserName = userDetailsService.findByUserName(userName);
        return ResponseEntity.ok(byUserName);
    }

    @GetMapping("/by-mail/{mailId}")
    public ResponseEntity<UserDetailsDTO> findByMailId(@PathVariable String mailId) {
        UserDetailsDTO byMail = userDetailsService.findByMailId(mailId);
        return ResponseEntity.ok(byMail);
    }
}
