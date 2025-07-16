package org.messagingApp.controllers;

import java.util.List;

import org.messagingApp.UserManager;
import org.messagingApp.exceptions.InvalidInputException;

import org.messagingApp.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
/**
 * Exposes endpoints for searching and retrieving users.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserManager userManager;

    /**
     * Injects UserManager for business logic.
     *
     * @param userManager service for user operations
     */
    @Autowired
    public UserController(UserManager userManager) {
        this.userManager = userManager;
        logger.info("UserController initialized with UserManager via DI");
    }


    /**
     * Searches users by query substring.
     *
     * @param query search term
     * @return list of matching usernames
     * @throws InvalidInputException if query is blank
     */
    @GetMapping("/search")
    public ResponseEntity<List<String>> searchUsers(@RequestParam("query") String query) {
        if (query == null || query.isBlank()) {
            logger.warn("Search query is blank");
            throw new InvalidInputException("Query parameter must not be blank");
        }
        List<String> results = userManager.searchUsers(query);
        logger.info("User-Suche für Query '{}' ergab {} Treffer", query, results.size());
        return ResponseEntity.ok(results);
    }

    /**
     * Retrieves all usernames.
     *
     * @return list of all usernames
     */
    @GetMapping("/all")
    public ResponseEntity<List<String>> getAllUsers() {
        logger.info("all usernames requested, returning all usernames in database, separated by comma");
        List<String> allUsers = userManager.printAllUsernames();
        logger.info(" {} User found", (allUsers == null ? "null" : allUsers.size()));
        return ResponseEntity.ok(allUsers);
    }
}
