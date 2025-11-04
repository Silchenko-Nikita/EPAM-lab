package com.epam.module.dto;

import lombok.Data;
import lombok.ToString;

@Data
public class UserDto {
    private Long userId;

    @ToString.Exclude
    private String firstName;

    @ToString.Exclude
    private String lastName;

    @ToString.Exclude
    private String username;

    @ToString.Exclude
    private String password;

    private boolean active;
}
