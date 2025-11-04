package com.epam.service.profile.impl;

import com.epam.module.dto.UserDto;
import com.epam.module.entity.Trainee;
import com.epam.module.entity.Trainer;
import com.epam.module.entity.User;
import com.epam.service.profile.CredentialsProvider;
import com.epam.storage.TraineeRepository;
import com.epam.storage.TrainerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class CredentialsProviderImpl implements CredentialsProvider {
    private final int PASSWORD_LENGTH = 10;

    private final UsernameGenerator usernameGenerator;
    private final PasswordGenerator passwordGenerator;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;

    private final PasswordEncoder passwordEncoder;

    @Override
    public void provideUsernameToUser(User user, UserDto dto) {
        Set<String> existingUsernames = new HashSet<>();

        for (Trainer t : trainerRepository.findAll(Pageable.unpaged())) {
            User boundUser = t.getUser();
            if (boundUser.getUsername().equals(user.getUsername())
                    && boundUser.getFirstName().equals(user.getFirstName())
                    && boundUser.getLastName().equals(user.getLastName())) {

                return;
            }
            existingUsernames.add(boundUser.getUsername());
        }

        for (Trainee t : traineeRepository.findAll(Pageable.unpaged())) {
            User boundUser = t.getUser();
            if (boundUser.getUsername().equals(user.getUsername())
                    && boundUser.getFirstName().equals(user.getFirstName())
                    && boundUser.getLastName().equals(user.getLastName())) {
                return;
            }
            existingUsernames.add(boundUser.getUsername());
        }

        if (usernameGenerator != null) {
            user.setUsername(usernameGenerator.generateUsername(dto.getFirstName(), dto.getLastName(), existingUsernames));
        }
    }

    private String providePasswordToUser(User user) {
        if (passwordGenerator != null) {
            String rawPassword = passwordGenerator.generatePassword(PASSWORD_LENGTH);
            user.setPassword(passwordEncoder.encode(rawPassword));

            return rawPassword;
        }

        return null;
    }

    @Override
    public String provideUsernameAndPasswordToUser(User user, UserDto dto) {
        provideUsernameToUser(user, dto);
        return providePasswordToUser(user);
    }
}
