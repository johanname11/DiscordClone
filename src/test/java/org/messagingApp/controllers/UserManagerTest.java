package org.messagingApp.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.*;

import org.junit.jupiter.api.*;
import org.mockito.*;
import org.messagingApp.UserManager;
import org.messagingApp.models.User;
import org.messagingApp.repositories.UserRepository;

public class UserManagerTest {

    private UserManager userManager;

    @Mock
    private UserRepository userRepository;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this); // Mocks initialisieren

        // UserManager als normale Instanz (kein Singleton mehr)
        userManager = new UserManager(userRepository);

        // Beispielhafte Initialdaten vorbereiten (testUser1, testUser2)
        User testUser1 = new User("testUser1", "test1@mail.com", "pw1");
        User testUser2 = new User("testUser2", "test2@mail.com", "pw2");

        when(userRepository.findByUsername("testUser1")).thenReturn(Optional.of(testUser1));
        when(userRepository.findByUsername("testUser2")).thenReturn(Optional.of(testUser2));
        when(userRepository.findAll()).thenReturn(List.of(testUser1, testUser2));

        // Generisches findByUsername: wenn nicht testUser1/2, dann leer
        when(userRepository.findByUsername(argThat(username -> !username.equals("testUser1") && !username.equals("testUser2"))))
                .thenReturn(Optional.empty());

        // Generische Suche: Einfach alle User zurückgeben, falls query leer oder ähnlich
        when(userRepository.findByUsernameContainingIgnoreCase(anyString()))
                .thenAnswer(invocation -> {
                    String q = invocation.getArgument(0, String.class).toLowerCase();
                    List<User> allUsers = List.of(testUser1, testUser2);
                    List<User> filtered = new ArrayList<>();
                    for (User u : allUsers) {
                        if (u.getUsername().toLowerCase().contains(q)) {
                            filtered.add(u);
                        }
                    }
                    return filtered;
                });
    }

    @Test
    void testInitialUsersPresent() {
        assertNotNull(userManager.getUser("testUser1"));
        assertNotNull(userManager.getUser("testUser2"));
    }

    @Test
    void testRegisterUserSuccess() {
        String username = "newUser";
        String email = "new@example.com";
        String pwd = "password123";

        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

        doAnswer(invocation -> {
            User u = invocation.getArgument(0);
            assertEquals(username, u.getUsername());
            assertEquals(email, u.getEmail());
            return null;
        }).when(userRepository).save(any(User.class));

        boolean result = userManager.registerUser(username, email, pwd);
        assertTrue(result);
    }

    @Test
    void testRegisterUserDuplicateFails() {
        String username = "dupUser";

        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(null);
        boolean firstRegister = userManager.registerUser(username, "dup@example.com", "pwd");
        assertTrue(firstRegister);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(new User(username, "dup@example.com", "pwd")));
        boolean secondRegister = userManager.registerUser(username, "other@example.com", "pwd2");
        assertFalse(secondRegister);
    }

    @Test
    void testGetUserExists() {
        User user = userManager.getUser("testUser1");
        assertNotNull(user);
        assertEquals("testUser1", user.getUsername());
    }

    @Test
    void testGetUserNotExists() {
        User user = userManager.getUser("nonExistingUser");
        assertNull(user);
    }

    @Test
    void testPrintAllUsernames() {
        List<String> usernames = userManager.printAllUsernames();
        assertTrue(usernames.contains("testUser1"));
        assertTrue(usernames.contains("testUser2"));
    }

    @Test
    void testSearchUsers() {
        List<String> results = userManager.searchUsers("testUser");
        assertTrue(results.contains("testUser1"));
        assertTrue(results.contains("testUser2"));
    }

    @Test
    void testRegisterUserWithNulls() {
        assertThrows(NullPointerException.class, () -> {
            userManager.registerUser(null, null, null);
        });
    }
}
