package messagingApp.controllers;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.UserManager;
import org.messagingApp.models.User;
import org.messagingApp.models.UserService;

public class UserServiceTest {

    UserManager mockUserManager;
    UserService userService;

    @BeforeEach
    void setUp() {
        mockUserManager = mock(UserManager.class);
        userService = new UserService(mockUserManager);
    }

    @Test
    void testPrintAllUsernames_returnsAllUsernames() {
        Map<String, User> fakeUsers = Map.of(
                "alice", new User("alice", "alice@example.com", "pw123"),
                "bob", new User("bob", "bob@example.com", "pw456")
        );
        when(mockUserManager.getUsers()).thenReturn(fakeUsers);

        List<String> usernames = userService.printAllUsernames();

        assertEquals(2, usernames.size());
        assertTrue(usernames.containsAll(List.of("alice", "bob")));
        verify(mockUserManager).getUsers();
    }

    @Test
    void testSearchUsers_findsMatchingUsernames() {
        Map<String, User> fakeUsers = Map.of(
                "alice", new User("alice", "alice@example.com", "pw123"),
                "bob", new User("bob", "bob@example.com", "pw456"),
                "alex", new User("alex", "alex@example.com", "pw789")
        );
        when(mockUserManager.getUsers()).thenReturn(fakeUsers);

        List<String> results = userService.searchUsers("al");

        assertEquals(2, results.size());
        assertTrue(results.contains("alice"));
        assertTrue(results.contains("alex"));
        assertFalse(results.contains("bob"));
        verify(mockUserManager).getUsers();
    }

    @Test
    void testSearchUsers_emptyQuery_returnsAll() {
        Map<String, User> fakeUsers = Map.of(
                "alice", new User("alice", "alice@example.com", "pw123"),
                "bob", new User("bob", "bob@example.com", "pw456")
        );
        when(mockUserManager.getUsers()).thenReturn(fakeUsers);

        List<String> results = userService.searchUsers("");

        assertEquals(2, results.size());
        assertTrue(results.contains("alice"));
        assertTrue(results.contains("bob"));
        verify(mockUserManager).getUsers();
    }

    @Test
    void testPrintAllUsernames_emptyMap_returnsEmptyList() {
        when(mockUserManager.getUsers()).thenReturn(Map.of());

        List<String> usernames = userService.printAllUsernames();

        assertTrue(usernames.isEmpty());
        verify(mockUserManager).getUsers();
    }
}


