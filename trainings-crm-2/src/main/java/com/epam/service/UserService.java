package com.epam.service;

import com.epam.module.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Set;

/**
 * Service interface for managing {@link UserDto} entities.
 */
public interface UserService {
    /**
     * Updates an existing user's data.
     *
     * @param changeLoginRequest the {@link ChangeLoginRequest} object with username, oldPassword, newPassword
     * @return true if passwords match and update was successful, false otherwise
     * @throws java.util.NoSuchElementException if no user is found with the given ID
     */
    boolean updatePassword(ChangeLoginRequest changeLoginRequest);
}
