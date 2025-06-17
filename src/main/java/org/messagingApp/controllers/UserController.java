package org.messagingApp.controllers;

import java.util.List;

import org.messagingApp.UserManager;
import org.messagingApp.models.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api/users") // this is the endpoint
@RestController
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private UserManager userManager;
    private UserService userService;

    /*
    //@Autowired
    public UserController() {
        this.userService = new UserService();
        this.userManager = UserManager.getInstance();
        logger.info("UserController initialized");
    }*/

    // Konstruktor für Tests oder manuelles Wiring
    public UserController(UserService userService, UserManager userManager) {
        this.userService = userService;
        this.userManager = userManager;
    }
    // Default-Konstruktor für Produktion
    public UserController() {
        this(new UserService(), UserManager.getInstance());
    }





    @GetMapping("/search")
    public List<String> searchUsers(@RequestParam("query") String query) {
        logger.info("User-Suche gestartet mit Query: '{}'", query);
        List<String> results = userService.searchUsers(query);
        logger.info("User-Suche für Query '{}' ergab {} Treffer", query, results.size());
        return results;
    }

    @GetMapping("/all")
    public List<String> getAllUsers() {
        logger.info("Abruf aller Usernamen");
        List<String> allUsers = userService.printAllUsernames();
        logger.info("Insgesamt {} User gefunden", (allUsers == null ? "null" : allUsers.size()));
        return allUsers;
    }
}
