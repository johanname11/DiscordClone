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
    public RegisterController(UserRepository userRepository) {
        this.userManager = UserManager.getInstance(userRepository);
        logger.info("RegisterController initialisiert.");
    }

    // Konstruktor für Tests
    public RegisterController(UserManager userManager) {

        this.userManager = userManager;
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

        // **Hier die Validierung ganz am Anfang**
        if (username == null || username.trim().isEmpty() ||
                email == null || email.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
            logger.warn("Registrierung fehlgeschlagen: Ungültige Eingaben");
            return "redirect:/register?error=invalid";
        }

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
