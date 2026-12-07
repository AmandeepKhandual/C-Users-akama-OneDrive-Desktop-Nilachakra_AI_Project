package com.nilachakra.data.DTO;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class UserDetailsDTO {
    private String fullName;
    private String userName;
    private String password;
    private String provider;
    private Boolean activeUser;
    private String mailId;
    private Long phoneNo;
    private List<String> roles;
}
