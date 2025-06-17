package messagingApp.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.UserManager;
import org.messagingApp.controllers.UserController;
import org.messagingApp.models.UserService;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class UserControllerTest {

    private UserService mockUserService;
    private UserManager mockUserManager;
    private UserController controller;

    @BeforeEach
    void setUp() {
        mockUserService = mock(UserService.class);
        mockUserManager = mock(UserManager.class);
        controller = new UserController(mockUserService, mockUserManager);
    }

    // -------------------- TEST: searchUsers --------------------

    @Test
    void testSearchUsers_foundUsers() {
        when(mockUserService.searchUsers("a")).thenReturn(Arrays.asList("alice", "adam"));

        List<String> result = controller.searchUsers("a");

        assertEquals(2, result.size());
        assertTrue(result.contains("alice"));
        assertTrue(result.contains("adam"));
        verify(mockUserService).searchUsers("a");
    }

    @Test
    void testSearchUsers_noMatch() {
        when(mockUserService.searchUsers("zzz")).thenReturn(Collections.emptyList());

        List<String> result = controller.searchUsers("zzz");

        assertTrue(result.isEmpty());
        verify(mockUserService).searchUsers("zzz");
    }

    @Test
    void testSearchUsers_emptyQuery_returnsAllOrNoneDependingOnLogic() {
        when(mockUserService.searchUsers("")).thenReturn(Collections.emptyList());

        List<String> result = controller.searchUsers("");

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(mockUserService).searchUsers("");
    }

    @Test
    void testSearchUsers_nullQuery_returnsEmptyListOrThrows() {
        when(mockUserService.searchUsers(null)).thenReturn(Collections.emptyList());

        List<String> result = controller.searchUsers(null);

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(mockUserService).searchUsers(null);
    }

    // -------------------- TEST: getAllUsers --------------------

    @Test
    void testGetAllUsers_returnsUsers() {
        when(mockUserService.printAllUsernames()).thenReturn(Arrays.asList("alice", "bob"));

        List<String> result = controller.getAllUsers();

        assertEquals(2, result.size());
        assertTrue(result.contains("alice"));
        assertTrue(result.contains("bob"));
        verify(mockUserService).printAllUsernames();
    }

    @Test
    void testGetAllUsers_returnsEmptyList() {
        when(mockUserService.printAllUsernames()).thenReturn(Collections.emptyList());

        List<String> result = controller.getAllUsers();

        assertTrue(result.isEmpty());
        verify(mockUserService).printAllUsernames();
    }

    @Test
    void testGetAllUsers_returnsNullListHandledGracefully() {
        when(mockUserService.printAllUsernames()).thenReturn(null);

        List<String> result = controller.getAllUsers();

        // Defensive handling – abhängig von gewünschtem Verhalten
        assertNull(result); // oder: assertTrue(result.isEmpty());
        verify(mockUserService).printAllUsernames();
    }
}
