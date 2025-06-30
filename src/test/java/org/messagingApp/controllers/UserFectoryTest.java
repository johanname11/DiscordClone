package org.messagingApp.controllers;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.messagingApp.models.User;
import org.messagingApp.models.UserFactory;

public class UserFectoryTest {
    @Test
    void testCreateUser() {
        String username = "testUser";
        String email = "test@example.com";
        String password = "secret";

        User user = UserFactory.createUser(username, email, password);

        assertNotNull(user);
        assertEquals(username, user.getUsername());
        assertEquals(email, user.getEmail());
        assertEquals(password, user.getPassword());
    }
}
