package org.messagingApp.controllers;

import org.messagingApp.UserManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegisterController {

    private final UserManager userManager;
    private static final Logger logger = LoggerFactory.getLogger(RegisterController.class);

    // mit Singleton gearbeitet
    public RegisterController() {
        this.userManager = UserManager.getInstance();
        logger.info("RegisterController initialized");
    }

    @GetMapping("/register")
    public String showRegisterPage() {
        logger.info("Registerseite aufgerufen");
        return "register"; // Spring erwartet register.html im templates Ordner
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
                               @RequestParam String email,
                               @RequestParam String password) {
        logger.info("Registrierungsversuch: username={}, email={}", username, email);

        boolean registered = userManager.registerUser(username, email, password);

        if (registered) {
            logger.info("Benutzer '{}' erfolgreich registriert", username);
            return "redirect:/index.html?username=" + username;
        } else {
            logger.warn("Registrierung fehlgeschlagen: Benutzer '{}' existiert bereits", username);
            return "redirect:/register?error=userexists";
        }
    }
}
