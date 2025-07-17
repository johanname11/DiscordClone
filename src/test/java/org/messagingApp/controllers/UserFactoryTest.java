package org.messagingApp.models;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class UserFactoryTest {

    @Test
    void testCreateUser_encodesPassword() {
        String username = "testUser";
        String email    = "test@example.com";
        String rawPwd   = "secret";

        User u = UserFactory.createUser(username, email, rawPwd);

        // Basic sanity
        assertEquals(username, u.getUsername());
        assertEquals(email,    u.getEmail());

        String stored = u.getPassword();
        // It must not be the plain text
        assertNotEquals(rawPwd, stored);

        // And it must be a valid bcrypt hash that matches the raw password:
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        assertTrue(encoder.matches(rawPwd, stored),
                "BCrypt should match the raw password against the stored hash");
    }
}
