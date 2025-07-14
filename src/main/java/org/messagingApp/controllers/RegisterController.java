package org.messagingApp.controllers;

import org.messagingApp.UserManager;
import org.messagingApp.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegisterController {

    private final UserManager userManager;
    private static final Logger logger = LoggerFactory.getLogger(RegisterController.class);



    @Autowired
    public RegisterController( UserManager userManager) {
        this.userManager= userManager;
        logger.info("RegisterController initialisiert.");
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

        // 1. Validation (wird jetzt auch im Manager nochmals geprüft)
        if (username == null || username.trim().isEmpty() ||
                email    == null || email.trim().isEmpty()    ||
                password == null || password.trim().isEmpty()) {

            logger.warn("Registrierung fehlgeschlagen: Ungültige Eingaben");
            return "redirect:/register?error=invalid";
        }

        logger.info("Registrierungsversuch: username={}, email={}", username, email);

        // 2. Delegate to UserManager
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
