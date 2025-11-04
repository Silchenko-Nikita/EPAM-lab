package com.epam.service.profile;

import com.epam.module.dto.UserDto;
import com.epam.module.entity.User;

public interface CredentialsProvider {
    void provideUsernameToUser(User user, UserDto dto);
    String provideUsernameAndPasswordToUser(User user, UserDto dto);
}
