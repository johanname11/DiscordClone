package org.messagingApp.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.UserManager;
import org.messagingApp.controllers.UserController;
import org.messagingApp.repositories.UserRepository;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class UserControllerTest {

    private UserManager mockUserManager;
    private UserController controller;

    @BeforeEach
    void setUp() {
        mockUserManager = mock(UserManager.class);
        controller = new UserController(mockUserManager); // ACHTUNG: dafür brauchen wir einen passenden Konstruktor!
    }

    @Test
    void testSearchUsers_foundUsers() {
        when(mockUserManager.searchUsers("a")).thenReturn(Arrays.asList("alice", "adam"));

        List<String> result = controller.searchUsers("a");

        assertEquals(2, result.size());
        assertTrue(result.contains("alice"));
        assertTrue(result.contains("adam"));
        verify(mockUserManager).searchUsers("a");
    }

    @Test
    void testSearchUsers_noMatch() {
        when(mockUserManager.searchUsers("zzz")).thenReturn(Collections.emptyList());

        List<String> result = controller.searchUsers("zzz");

        assertTrue(result.isEmpty());
        verify(mockUserManager).searchUsers("zzz");
    }

    @Test
    void testSearchUsers_nullQuery_returnsEmptyList() {
        when(mockUserManager.searchUsers(null)).thenReturn(Collections.emptyList());

        List<String> result = controller.searchUsers(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockUserManager).searchUsers(null);
    }

    @Test
    void testGetAllUsers_returnsUsers() {
        when(mockUserManager.printAllUsernames()).thenReturn(Arrays.asList("alice", "bob"));

        List<String> result = controller.getAllUsers();

        assertEquals(2, result.size());
        assertTrue(result.contains("alice"));
        assertTrue(result.contains("bob"));
        verify(mockUserManager).printAllUsernames();
    }

    @Test
    void testGetAllUsers_returnsEmptyList() {
        when(mockUserManager.printAllUsernames()).thenReturn(Collections.emptyList());

        List<String> result = controller.getAllUsers();

        assertTrue(result.isEmpty());
        verify(mockUserManager).printAllUsernames();
    }

    @Test
    void testGetAllUsers_returnsNullListHandledGracefully() {
        when(mockUserManager.printAllUsernames()).thenReturn(null);

        List<String> result = controller.getAllUsers();

        assertNull(result); // Oder: assertTrue(result.isEmpty());
        verify(mockUserManager).printAllUsernames();
    }
}
