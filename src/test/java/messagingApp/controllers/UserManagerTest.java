package messagingApp.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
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
    void setup() throws Exception {
        MockitoAnnotations.openMocks(this); // Mocks initialisieren

        // Singleton zurücksetzen via Reflection
        resetSingleton(UserManager.class, "instance");

        // UserManager mit Mock initialisieren
        userManager = UserManager.getInstance(userRepository);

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
    void testSingletonInstance() {
        UserManager anotherInstance = UserManager.getInstance();
        assertSame(userManager, anotherInstance, "UserManager sollte ein Singleton sein");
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

        // Kein User mit "newUser" im Repo vorhanden
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

        // Beim Speichern keine Aktion nötig, kann aber geprüft werden
        doAnswer(invocation -> {
            User u = invocation.getArgument(0);
            assertEquals(username, u.getUsername());
            assertEquals(email, u.getEmail());
            return null;
        }).when(userRepository).save(any(User.class));

        boolean result = userManager.registerUser(username, email, pwd);
        assertTrue(result, "Neuer User sollte erfolgreich registriert werden");

        // getUser soll jetzt Optional.empty zurückgeben, da Mock noch nicht aktualisiert (hier Test nur RegisterUser-Return)
    }

    @Test
    void testRegisterUserDuplicateFails() {
        String username = "dupUser";

        // Erste Registrierung: User noch nicht vorhanden
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).then(invocation -> null);
        boolean firstRegister = userManager.registerUser(username, "dup@example.com", "pwd");
        assertTrue(firstRegister);

        // Zweiter Versuch: User bereits vorhanden
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(new User(username, "dup@example.com", "pwd")));
        boolean secondRegister = userManager.registerUser(username, "other@example.com", "pwd2");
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
        }, "Sollte NullPointerException werfen bei null-Parametern");
    }

    // Hilfsmethode zum Zurücksetzen des Singleton-Instances via Reflection
    private void resetSingleton(Class<?> clazz, String fieldName) throws Exception {
        Field field = clazz.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(null, null);
    }
}
