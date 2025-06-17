package messagingApp.controllers;


import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.Map;

import org.junit.jupiter.api.*;

import org.messagingApp.UserManager;
import org.messagingApp.models.User;

public class UserManagerTest {

    private UserManager userManager;

    // Hilfsmethode, um Singleton-Instanz zurückzusetzen (für unabhängige Tests)
    private void resetSingleton() throws Exception {
        Field instance = UserManager.class.getDeclaredField("instance");
        instance.setAccessible(true);
        instance.set(null, null);

        // Map zurücksetzen, damit keine Testbenutzer von vorherigen Tests bleiben
        Field usersField = UserManager.class.getDeclaredField("users");
        usersField.setAccessible(true);
        Map<String, User> users = (Map<String, User>) usersField.get(null);
        users.clear();
    }

    @BeforeEach
    void setup() throws Exception {
        resetSingleton();
        userManager = UserManager.getInstance();
    }

    @Test
    void testSingletonInstance() {
        UserManager anotherInstance = UserManager.getInstance();
        assertSame(userManager, anotherInstance, "UserManager sollte ein Singleton sein");
    }

    @Test
    void testInitialUsersPresent() {
        assertTrue(userManager.getUsers().containsKey("testUser1"));
        assertTrue(userManager.getUsers().containsKey("testUser2"));
    }

    @Test
    void testRegisterUserSuccess() {
        boolean result = userManager.registerUser("newUser", "new@example.com", "password123");
        assertTrue(result, "Neuer User sollte erfolgreich registriert werden");

        User user = userManager.getUser("newUser");
        assertNotNull(user);
        assertEquals("newUser", user.getUsername());
        assertEquals("new@example.com", user.getEmail());
    }

    @Test
    void testRegisterUserDuplicateFails() {
        boolean firstRegister = userManager.registerUser("dupUser", "dup@example.com", "pwd");
        assertTrue(firstRegister);

        boolean secondRegister = userManager.registerUser("dupUser", "other@example.com", "pwd2");
        assertFalse(secondRegister, "Registrierung mit vorhandenem Username sollte fehlschlagen");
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
        assertNull(user, "Nicht existierender User sollte null zurückgeben");
    }

    @Test
    void testGetUsersReturnsMap() {
        Map<String, User> usersMap = userManager.getUsers();
        assertNotNull(usersMap);
        assertTrue(usersMap.size() >= 2); // initial 2 Testuser
    }

    @Test
    void testRegisterUserWithEmptyUsername() {
        boolean result = userManager.registerUser("", "email@example.com", "pwd");
        assertTrue(result, "Registrierung mit leerem Benutzernamen erlaubt? Je nach Anforderungen.");
        // Je nach Anforderung hier ggf. eine Validierung hinzufügen im UserManager.
    }

    @Test
    void testRegisterUserWithNulls() {
        assertThrows(NullPointerException.class, () -> {
            userManager.registerUser(null, null, null);
        }, "Sollte NullPointerException werfen bei null-Parametern");
        // Optional: Implementiere in UserManager Validierung und Fehlerbehandlung
    }
}
