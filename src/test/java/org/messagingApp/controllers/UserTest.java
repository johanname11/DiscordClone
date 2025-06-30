package org.messagingApp.controllers;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.messagingApp.models.User;

public class UserTest {
    @Test
    void testConstructorAndGetters() {
        User user = new User("alice", "alice@example.com", "secret");

        assertEquals("alice", user.getUsername());
        assertEquals("alice@example.com", user.getEmail());
        assertEquals("secret", user.getPassword());
    }

    @Test
    void testSetters() {
        User user = new User("bob", "bob@example.com", "1234");

        user.setUsername("bob_new");
        user.setEmail("bob_new@example.com");
        user.setPassword("abcd");

        assertEquals("bob_new", user.getUsername());
        assertEquals("bob_new@example.com", user.getEmail());
        assertEquals("abcd", user.getPassword());
    }
}
