package com.epam.module.dto;

import lombok.Data;
import lombok.ToString;

@Data
public class UserCreateResponse {

    @ToString.Exclude
    private String username;

    @ToString.Exclude
    private String password;
}
