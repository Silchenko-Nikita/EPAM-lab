package com.epam.service.profile.impl;

import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class UsernameGenerator {
    public String generateUsername(String firstName, String lastName, Set<String> existingUsernames) {
        String base = firstName + "." + lastName;
        String username = base;
        int counter = 1;
        while (existingUsernames.contains(username)) {
            username = base + counter;
            counter++;
        }
        return username;
    }
}
