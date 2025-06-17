package org.messagingApp.models;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.messagingApp.UserManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    UserManager userManager = UserManager.getInstance();

    // Neuer Konstruktor zur Injektion für Tests
    public UserService(UserManager userManager) {
        this.userManager = userManager;
    }

    // Default-Konstruktor für Prod-Code
    public UserService() {
        this(UserManager.getInstance());
    }
    public List<String> printAllUsernames() {
        List<String> usernames = new ArrayList<>(userManager.getUsers().keySet());
        logger.info("Alle Benutzernamen abgerufen, Anzahl: {}", usernames.size());
        return usernames;
    }

    // In UserService.java
    public boolean registerUser(String username, String email, String password) {
        return userManager.registerUser(username, email, password);
    }
    public List<String> searchUsers(String query) {
        List<String> result = userManager.getUsers().keySet().stream()
                .filter(username -> username.toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
        logger.info("Benutzersuche mit Query '{}', Treffer: {}", query, result.size());
        return result;
    }
}
