package com.nilachakra.data.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NewUserRequestDTO {
    private String firstName;
    private String lastName;
    private String mailId;
    private Long phoneNo;
    private String userName;
    private String password;
    private String provider;
}
