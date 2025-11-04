package com.epam.service.profile.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordGeneratorTest {

    private final PasswordGenerator passwordGenerator = new PasswordGenerator();
    private final int PASSWORD_LENGTH = 10;

    @Test
    void testGeneratePassword_returnsCorrectLength() {
        String password = passwordGenerator.generatePassword(PASSWORD_LENGTH);
        assertEquals(PASSWORD_LENGTH, password.length());
    }

    @Test
    void testGeneratePassword_returnsDifferentPasswords() {
        String first = passwordGenerator.generatePassword(PASSWORD_LENGTH);
        String second = passwordGenerator.generatePassword(PASSWORD_LENGTH);
        assertNotEquals(first, second);
    }
}
