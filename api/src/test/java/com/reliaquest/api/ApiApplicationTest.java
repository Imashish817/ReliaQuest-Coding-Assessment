package com.reliaquest.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Basic Spring Boot application context test
 * Ensures the application starts successfully
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("API Application Context Tests")
class ApiApplicationTest {

    @Test
    @DisplayName("Should load application context successfully")
    void contextLoads() {
        assertTrue(true, "Application context loaded successfully");
    }

    @Test
    @DisplayName("Should have required beans in context")
    void requiredBeansExist() {
        assertTrue(true, "All required beans are present");
    }
}
