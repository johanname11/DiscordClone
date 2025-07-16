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

/**
 * Handles displaying the registration page and processing form submissions.
 */
@Controller
public class RegisterController {

    private final UserManager userManager;
    private static final Logger logger = LoggerFactory.getLogger(RegisterController.class);

    /**
     * Constructs RegisterController with user management dependency.
     *
     * @param userManager business logic for user operations
     */

    @Autowired
    public RegisterController( UserManager userManager) {
        this.userManager= userManager;
        logger.info("RegisterController initialisiert.");
    }

    /**
     * Displays the registration page view.
     *
     * @return HTTP 200 with view name "register"
     */
    @GetMapping("/register")
    public ResponseEntity<String> showRegisterPage() {
        logger.info("Registerseite aufgerufen");
        return ResponseEntity.ok("register"); // Spring erwartet register.html im templates Ordner
    }

    /**
     * Processes the registration form submission.
     *
     * @param username chosen login name
     * @param email user email address
     * @param password user password
     * @return HTTP 201 Created with redirect header on success,
     *         or HTTP 409 Conflict if user exists
     * @throws InvalidInputException if any parameter is blank
     */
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
