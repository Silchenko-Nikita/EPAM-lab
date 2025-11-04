package com.epam.service.profile.impl;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UsernameGeneratorTest {
    private final UsernameGenerator generator = new UsernameGenerator();

    @Test
    void testGenerateUsername_unique() {
        String result = generator.generateUsername("John", "Doe", Set.of());
        assertEquals("John.Doe", result);
    }

    @Test
    void testGenerateUsername_conflictOnce() {
        String result = generator.generateUsername("John", "Doe", Set.of("John.Doe"));
        assertEquals("John.Doe1", result);
    }

    @Test
    void testGenerateUsername_conflictTwice() {
        String result = generator.generateUsername("John", "Doe", Set.of("John.Doe", "John.Doe1"));
        assertEquals("John.Doe2", result);
    }
}
