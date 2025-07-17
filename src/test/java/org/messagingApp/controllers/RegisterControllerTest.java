package org.messagingApp.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.UserManager;
import org.messagingApp.controllers.RegisterController;
import org.messagingApp.exceptions.InvalidInputException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class RegisterControllerTest {
    private UserManager mockUserManager;
    private RegisterController controller;

    @BeforeEach
    void setUp() {
        mockUserManager = mock(UserManager.class);
        controller = new RegisterController(mockUserManager);
    }

    @Test
    void testShowRegisterPage_returnsRegisterBody() {
        ResponseEntity<String> response = controller.showRegisterPage();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("register", response.getBody());
    }

    @Test
    void testRegisterUser_successfulRegistration_returnsCreatedWithRedirect() {
        when(mockUserManager.registerUser("alice", "alice@example.com", "password123"))
                .thenReturn(true);

        ResponseEntity<Void> response =
                controller.registerUser("alice", "alice@example.com", "password123");

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(
                "/index.html?username=alice",
                response.getHeaders().getFirst(HttpHeaders.LOCATION)
        );
        verify(mockUserManager).registerUser("alice", "alice@example.com", "password123");
    }

    @Test
    void testRegisterUser_userAlreadyExists_returnsConflictWithErrorRedirect() {
        when(mockUserManager.registerUser("bob", "bob@example.com", "secret"))
                .thenReturn(false);

        ResponseEntity<Void> response =
                controller.registerUser("bob", "bob@example.com", "secret");

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(
                "/register?error=userexists",
                response.getHeaders().getFirst(HttpHeaders.LOCATION)
        );
        verify(mockUserManager).registerUser("bob", "bob@example.com", "secret");
    }

    @Test
    void testRegisterUser_emptyUsername_throwsInvalidInputException() {
        assertThrows(
                InvalidInputException.class,
                () -> controller.registerUser("", "test@example.com", "pw")
        );
        verify(mockUserManager, never()).registerUser(any(), any(), any());
    }

    @Test
    void testRegisterUser_nullEmail_throwsInvalidInputException() {
        assertThrows(
                InvalidInputException.class,
                () -> controller.registerUser("test", null, "pw")
        );
        verify(mockUserManager, never()).registerUser(any(), any(), any());
    }

    @Test
    void testRegisterUser_emptyPassword_throwsInvalidInputException() {
        assertThrows(
                InvalidInputException.class,
                () -> controller.registerUser("user", "user@example.com", "")
        );
        verify(mockUserManager, never()).registerUser(any(), any(), any());
    }

    @Test
    void testRegisterUser_whitespaceUsername_throwsInvalidInputException() {
        assertThrows(
                InvalidInputException.class,
                () -> controller.registerUser("   ", "mail@test.com", "pass123")
        );
        verify(mockUserManager, never()).registerUser(any(), any(), any());
    }
}
