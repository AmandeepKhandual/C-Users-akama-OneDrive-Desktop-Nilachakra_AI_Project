package com.nilachakra.data.serviceImpl;

import com.nilachakra.data.DTO.NewUserRequestDTO;
import com.nilachakra.data.DTO.NewUserResponseDTO;
import com.nilachakra.data.DTO.UserDetailsDTO;
import com.nilachakra.data.entity.RoleDetails;
import com.nilachakra.data.entity.UserDetails;
import com.nilachakra.data.exception.DuplicateFieldException;
import com.nilachakra.data.exception.UserNotFoundException;
import com.nilachakra.data.repository.RoleDetailsRepo;
import com.nilachakra.data.repository.UserDetailsRepo;
import com.nilachakra.data.service.UserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserDetailsRepo userDetailsRepo;
    private final RoleDetailsRepo roleDetailsRepo;

    @Override
    public NewUserResponseDTO registerNewUser(NewUserRequestDTO newUserRequestDTO) {
        if (userDetailsRepo.existsByMailId(newUserRequestDTO.getMailId())) {
            throw new DuplicateFieldException("This email is already registered.");
        }
        if (userDetailsRepo.existsByPhoneNo(newUserRequestDTO.getPhoneNo())) {
            throw new DuplicateFieldException("Phone number already registered.");
        }
        if (userDetailsRepo.existsByUserName(newUserRequestDTO.getUserName())) {
            throw new DuplicateFieldException("Username already taken.");
        }
        RoleDetails userRole = roleDetailsRepo.findByRoleName("USER").orElseThrow(() -> new RuntimeException("Role does not exist"));
        UserDetails userDetails = getUserDetails(newUserRequestDTO, userRole);
        UserDetails saveNewUser = userDetailsRepo.save(userDetails);
        List<String> roleList = saveNewUser.getRoles().stream().map(RoleDetails::getRoleName).toList();

        return NewUserResponseDTO.builder()
                .userName(saveNewUser.getUserName()).roles(roleList).build();
    }

    private static UserDetails getUserDetails(NewUserRequestDTO newUserRequestDTO, RoleDetails userRole) {
        UserDetails userDetails = new UserDetails();
        userDetails.setFirstName(newUserRequestDTO.getFirstName());
        userDetails.setLastName(newUserRequestDTO.getLastName());
        userDetails.setMailId(newUserRequestDTO.getMailId());
        userDetails.setPhoneNo(newUserRequestDTO.getPhoneNo());
        userDetails.setUserName(newUserRequestDTO.getUserName());
        userDetails.setPassword(newUserRequestDTO.getPassword());
        userDetails.setCreatedBy(newUserRequestDTO.getFirstName());
        userDetails.setProvider(newUserRequestDTO.getProvider());
        userDetails.setRoles(Collections.singleton(userRole));
        return userDetails;
    }

    @Override
    public Map<String, Boolean> checkUsername(String username) {
        boolean exists = userDetailsRepo.existsByUserName(username);
        Map<String, Boolean> response = new HashMap<>();
        response.put("available", !exists);
        return response;
    }

    @Override
    public Map<String, Boolean> checkPhoneNo(Long phoneNo) {
        boolean exists = userDetailsRepo.existsByPhoneNo(phoneNo);
        Map<String, Boolean> response = new HashMap<>();
        response.put("available", !exists);
        return response;
    }

    @Override
    public Map<String, Boolean> checkMailId(String mailId) {
        boolean exists = userDetailsRepo.existsByMailId(mailId);
        Map<String, Boolean> response = new HashMap<>();
        response.put("available", !exists);
        return response;
    }

    @Override
    public UserDetailsDTO findByUserName(String userName) {
        return userDetailsRepo.findByUserName(userName)
                .map(user -> UserDetailsDTO.builder()
                        .fullName(user.getFirstName() + " " + user.getLastName())
                        .userName(user.getUserName())
                        .password(user.getPassword())
                        .provider(user.getProvider())
                        .activeUser(user.getIsActive())
                        .mailId(user.getMailId())
                        .phoneNo(user.getPhoneNo())
                        .roles(user.getRoles().stream().map(RoleDetails::getRoleName).toList())
                        .build()
                )
                .orElseThrow(() -> new UserNotFoundException("User not found with userName " + userName));
    }


    @Override
    public UserDetailsDTO findByMailId(String mailId) {
        return userDetailsRepo.findByUserName(mailId).map(
                        user -> UserDetailsDTO.builder()
                                .fullName(user.getFirstName() + " " + user.getLastName())
                                .userName(user.getUserName())
                                .password(user.getPassword())
                                .provider(user.getProvider())
                                .activeUser(user.getIsActive())
                                .mailId(user.getMailId())
                                .phoneNo(user.getPhoneNo())
                                .roles(user.getRoles().stream().map(RoleDetails::getRoleName).toList())
                                .build()
                )
                .orElseThrow(() -> new UserNotFoundException("User not found with mailId " + mailId));
    }
}
