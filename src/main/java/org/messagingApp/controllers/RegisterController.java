package org.messagingApp.controllers;

import org.messagingApp.UserManager;
import org.messagingApp.repositories.UserRepository;
import org.messagingApp.exceptions.UserAlreadyExistsException;
import org.messagingApp.exceptions.InvalidInputException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<String> showRegisterPage() {
        logger.info("Registerseite aufgerufen");
        return ResponseEntity.ok("register"); // Spring erwartet register.html im templates Ordner
    }


    @PostMapping("/register")
    public ResponseEntity<Void> registerUser(@RequestParam String username,
                                             @RequestParam String email,
                                             @RequestParam String password) {

        if (username == null || username.isBlank() || email == null || email.isBlank() || password == null || password.isBlank()) {
            logger.warn("Registrierung fehlgeschlagen: Ungültige Eingaben");
            HttpHeaders headers = new HttpHeaders();
            headers.add("Location", "/register?error=invalid");
            throw new InvalidInputException("Username, email and password must not be empty");

        }
        logger.info("Registrierungsversuch: username={}, email={}", username, email);
        boolean registered = userManager.registerUser(username, email, password);
        if (registered) {
            logger.info("Benutzer '{}' erfolgreich registriert", username);
            HttpHeaders headers = new HttpHeaders();
            headers.add("Location", "/index.html?username=" + username);
            return new ResponseEntity<>(headers, HttpStatus.CREATED);
        } else {
            logger.warn("Registrierung fehlgeschlagen: Benutzer '{}' existiert bereits", username);
            HttpHeaders headers = new HttpHeaders();
            headers.add("Location", "/register?error=userexists");
            return new ResponseEntity<>(headers, HttpStatus.CONFLICT);
        }}

}
