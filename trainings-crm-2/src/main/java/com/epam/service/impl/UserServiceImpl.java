package com.epam.service.impl;

import com.epam.module.dto.ChangeLoginRequest;
import com.epam.module.entity.User;
import com.epam.service.UserService;
import com.epam.storage.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Log4j2
@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public boolean updatePassword(ChangeLoginRequest changeLoginRequest) {
        LOGGER.info("Updating user's password with given username");

        User user = userRepository.findByUsername(changeLoginRequest.getUsername()).orElseThrow(EntityNotFoundException::new);

        if (!passwordEncoder.matches(changeLoginRequest.getOldPassword(), user.getPassword())) {
            return false;
        }

        user.setPassword(passwordEncoder.encode(changeLoginRequest.getNewPassword()));
        userRepository.save(user);

        return true;
    }
}
