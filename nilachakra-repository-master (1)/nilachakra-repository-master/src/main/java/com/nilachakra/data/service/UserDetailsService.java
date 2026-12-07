package com.nilachakra.data.service;

import com.nilachakra.data.DTO.NewUserRequestDTO;
import com.nilachakra.data.DTO.NewUserResponseDTO;
import com.nilachakra.data.DTO.UserDetailsDTO;
import com.nilachakra.data.entity.UserDetails;

import java.util.Map;

public interface UserDetailsService {
    NewUserResponseDTO registerNewUser(NewUserRequestDTO newUserRequestDTO);

    Map<String, Boolean> checkUsername(String username);

    Map<String, Boolean> checkPhoneNo(Long phoneNo);

    Map<String, Boolean> checkMailId(String mailId);

    UserDetailsDTO findByUserName(String userName);

    UserDetailsDTO findByMailId(String mailId);
}
