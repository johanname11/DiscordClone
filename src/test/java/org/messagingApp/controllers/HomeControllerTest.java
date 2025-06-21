package org.messagingApp.controllers;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.messagingApp.controllers.HomeController;
public class HomeControllerTest {
    @Test
    void testRedirectToIndex() {
        // Arrange
        HomeController controller = new HomeController();

        // Act
        String result = controller.redirectToIndex();

        // Assert
        assertEquals("redirect:/index.html", result);
    }

}
