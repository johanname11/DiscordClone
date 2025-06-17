package org.messagingApp;

import java.util.HashMap;
import java.util.Map;

import org.messagingApp.models.User;
import org.messagingApp.models.UserFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserManager {

    private static final Logger logger = LoggerFactory.getLogger(UserManager.class);

    private static final Map<String, User> users = new HashMap<>(); // In-memory storage

    private static UserManager instance;

    private UserManager() {
        users.put("testUser1", UserFactory.createUser("testUser1", "1", "123"));
        users.put("testUser2", UserFactory.createUser("testUser2", "1", "123"));
        logger.info("UserManager initialisiert mit Testbenutzern.");
    }

    public Map<String, User> getUsers() {
        return users;
    }

    public static synchronized UserManager getInstance() {
        if (instance == null) {
            instance = new UserManager();
            logger.info("UserManager Singleton-Instanz erstellt.");
        }
        return instance;
    }

    public boolean registerUser(String username, String email, String password) {

        if (username == null || email == null || password == null) {
            logger.warn("Registrierung fehlgeschlagen: Einer der Parameter ist null.");
            throw new NullPointerException("Username, Email und Passwort dürfen nicht null sein.");
        }
        if (users.containsKey(username)) {
            logger.warn("Registrierungsversuch fehlgeschlagen: Benutzer '{}' existiert bereits.", username);
            return false;
        }
        User user = UserFactory.createUser(username, email, password);
        users.put(username, user);
        logger.info("Neuer Benutzer registriert: '{}', E-Mail: '{}'", username, email);
        return true;
    }

    public User getUser(String username) {
        User user = users.get(username);
        if (user != null) {
            logger.info("Benutzer '{}' gefunden.", username);
        } else {
            logger.warn("Benutzer '{}' nicht gefunden.", username);
        }
        return user;
    }
}
