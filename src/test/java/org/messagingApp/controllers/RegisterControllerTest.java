package org.messagingApp.controllers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.UserManager;
import org.messagingApp.controllers.RegisterController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
    void testShowRegisterPage_returnsRegisterView() {
        // When
        String view = controller.showRegisterPage();

        // Then
        assertEquals("register", view);
    }

    @Test
    void testRegisterUser_successfulRegistration_redirectsToIndex() {
        // Given
        when(mockUserManager.registerUser("alice", "alice@example.com", "password123")).thenReturn(true);

        // When
        String result = controller.registerUser("alice", "alice@example.com", "password123");

        // Then
        assertEquals("redirect:/index.html?username=alice", result);
        verify(mockUserManager).registerUser("alice", "alice@example.com", "password123");
    }

    @Test
    void testRegisterUser_userAlreadyExists_redirectsToRegisterWithError() {
        // Given
        when(mockUserManager.registerUser("bob", "bob@example.com", "secret")).thenReturn(false);

        // When
        String result = controller.registerUser("bob", "bob@example.com", "secret");

        // Then
        assertEquals("redirect:/register?error=userexists", result);
        verify(mockUserManager).registerUser("bob", "bob@example.com", "secret");
    }
    @Test
    void testRegisterUser_emptyUsername_redirectsToRegisterWithInvalidError() {
        String result = controller.registerUser("", "test@example.com", "pw");

        assertEquals("redirect:/register?error=invalid", result);
        verify(mockUserManager, never()).registerUser(any(), any(), any());
    }

    @Test
    void testRegisterUser_existingUser_redirectsToRegisterWithUserExistsError() {
        when(mockUserManager.registerUser("bob", "test@example.com", "pw")).thenReturn(false);

        String result = controller.registerUser("bob", "test@example.com", "pw");

        assertEquals("redirect:/register?error=userexists", result);
    }


    @Test
    void testRegisterUser_nullEmail_redirectsToRegisterWithInvalidError() {
        String result = controller.registerUser("test", null, "pw");

        assertEquals("redirect:/register?error=invalid", result);
        verify(mockUserManager, never()).registerUser(any(), any(), any());
    }



    @Test
    void testRegisterUser_emptyPassword_redirectsToRegisterWithInvalidError() {
        String result = controller.registerUser("user", "user@example.com", "");

        assertEquals("redirect:/register?error=invalid", result);
        verify(mockUserManager, never()).registerUser(any(), any(), any());
    }


    @Test
    void testRegisterUser_invalidEmailFormat_treatedAsValidInput() {
        when(mockUserManager.registerUser("bob", "not-an-email", "1234")).thenReturn(false);

        String result = controller.registerUser("bob", "not-an-email", "1234");

        assertEquals("redirect:/register?error=userexists", result);
    }

    @Test
    void testRegisterUser_withEmptyUsername_redirectsToError() {
        String result = controller.registerUser("   ", "mail@test.com", "pass123");
        assertTrue(result.contains("error=invalid"));
    }





}
