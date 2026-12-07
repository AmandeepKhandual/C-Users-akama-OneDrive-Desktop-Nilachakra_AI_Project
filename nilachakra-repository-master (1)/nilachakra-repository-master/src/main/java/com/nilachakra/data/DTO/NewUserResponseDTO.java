package com.nilachakra.data.DTO;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class NewUserResponseDTO {
    private String userName;
    private List<String> roles;
}
