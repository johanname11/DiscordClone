package org.messagingApp.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.UserManager;
import org.messagingApp.controllers.UserController;
import org.messagingApp.exceptions.InvalidInputException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserControllerTest {

    private UserManager mockUserManager;
    private UserController controller;

    @BeforeEach
    void setUp() {
        mockUserManager = mock(UserManager.class);
        controller = new UserController(mockUserManager);
    }

    @Test
    void testSearchUsers_foundUsers() {
        when(mockUserManager.searchUsers("a"))
                .thenReturn(List.of("alice", "adam"));

        ResponseEntity<List<String>> response = controller.searchUsers("a");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<String> result = response.getBody();
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("alice"));
        assertTrue(result.contains("adam"));
        verify(mockUserManager).searchUsers("a");
    }

    @Test
    void testSearchUsers_noMatch() {
        when(mockUserManager.searchUsers("zzz"))
                .thenReturn(List.of());

        ResponseEntity<List<String>> response = controller.searchUsers("zzz");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<String> result = response.getBody();
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockUserManager).searchUsers("zzz");
    }

    @Test
    void testSearchUsers_nullQuery_throwsInvalidInput() {
        assertThrows(
                InvalidInputException.class,
                () -> controller.searchUsers(null)
        );
        verify(mockUserManager, never()).searchUsers(any());
    }

    @Test
    void testSearchUsers_blankQuery_throwsInvalidInput() {
        assertThrows(
                InvalidInputException.class,
                () -> controller.searchUsers("   ")
        );
        verify(mockUserManager, never()).searchUsers(any());
    }

    @Test
    void testGetAllUsers_returnsUsers() {
        when(mockUserManager.printAllUsernames())
                .thenReturn(List.of("alice", "bob"));

        ResponseEntity<List<String>> response = controller.getAllUsers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<String> result = response.getBody();
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("alice"));
        assertTrue(result.contains("bob"));
        verify(mockUserManager).printAllUsernames();
    }

    @Test
    void testGetAllUsers_returnsEmptyList() {
        when(mockUserManager.printAllUsernames())
                .thenReturn(List.of());

        ResponseEntity<List<String>> response = controller.getAllUsers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<String> result = response.getBody();
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockUserManager).printAllUsernames();
    }

    @Test
    void testGetAllUsers_returnsNull() {
        when(mockUserManager.printAllUsernames())
                .thenReturn(null);

        ResponseEntity<List<String>> response = controller.getAllUsers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
        verify(mockUserManager).printAllUsernames();
    }
}
