package org.messagingApp.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.messagingApp.UserManager;
import org.messagingApp.models.User;
import org.messagingApp.repositories.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class UserManagerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserManager userManager;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        // Make the first encode return a predictable stub
        when(passwordEncoder.encode(anyString()))
                .thenAnswer(inv -> "stubHash-" + inv.getArgument(0));

        userManager = new UserManager(passwordEncoder, userRepository);

        // Prepare existing users
        User u1 = new User("testUser1", "test1@mail.com", "stubHash-pw1");
        User u2 = new User("testUser2", "test2@mail.com", "stubHash-pw2");

        when(userRepository.findByUsername("testUser1"))
                .thenReturn(Optional.of(u1));
        when(userRepository.findByUsername("testUser2"))
                .thenReturn(Optional.of(u2));
        when(userRepository.findAll())
                .thenReturn(List.of(u1, u2));
        when(userRepository.findByUsernameContainingIgnoreCase(anyString()))
                .thenAnswer(inv -> {
                    String q = inv.getArgument(0, String.class).toLowerCase();
                    List<User> all = List.of(u1, u2);
                    List<User> filtered = new ArrayList<>();
                    for (User u : all) {
                        if (u.getUsername().toLowerCase().contains(q)) {
                            filtered.add(u);
                        }
                    }
                    return filtered;
                });
    }

    @Test
    void testRegisterUser_successful_doubleHashing() {
        String username = "newUser";
        String email    = "new@mail.com";
        String rawPwd   = "secret";
        String interim  = "stubHash-" + rawPwd;  // what our mock PasswordEncoder returns

        // No existing user
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

        // Capture the saved user
        doAnswer(inv -> {
            User saved = inv.getArgument(0);
            String stored = saved.getPassword();

            // 1) It must not be the raw password:
            assertNotEquals(rawPwd, stored);

            // 2) It must not be just the interim stub:
            assertNotEquals(interim, stored);

            // 3) It must match the interim when run through BCrypt:
            BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();
            assertTrue(
                    bcrypt.matches(interim, stored),
                    "BCrypt should match the stubHash against the stored hash"
            );

            assertEquals(username, saved.getUsername());
            assertEquals(email,    saved.getEmail());
            return saved;
        }).when(userRepository).save(any(User.class));

        boolean result = userManager.registerUser(username, email, rawPwd);
        assertTrue(result);

        verify(passwordEncoder).encode(rawPwd);
        verify(userRepository).save(any(User.class));
    }
}
