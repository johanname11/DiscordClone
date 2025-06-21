package org.messagingApp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.messagingApp.models.User;
import org.messagingApp.models.UserFactory;
import org.messagingApp.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserManager {

    private static final Logger logger = LoggerFactory.getLogger(UserManager.class);
    private static UserManager instance;
    private final UserRepository userRepository;

    private UserManager(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /*
    private UserManager(UserRepository userRepository) {
        this.userRepository = userRepository;
        users.put("testUser1", UserFactory.createUser("testUser1", "1", "123"));
        users.put("testUser2", UserFactory.createUser("testUser2", "1", "123"));
        logger.info("UserManager initialisiert mit Testbenutzern.");
    }*/

    /*
    public Map<String, User> getUsers() {
        return users;
    }*/

    public static synchronized UserManager getInstance(UserRepository userRepository) {
        if (instance == null) {
            instance = new UserManager( userRepository);
            logger.info("UserManager Singleton-Instanz erstellt.");
        }
        return instance;
    }

    public static synchronized UserManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("UserManager wurde noch nicht initialisiert!");
        }
        return instance;
    }

    public boolean registerUser(String username, String email, String password) {

        if (username == null || email == null || password == null) {
            logger.warn("Registrierung fehlgeschlagen: Einer der Parameter ist null.");
            throw new NullPointerException("Username, Email und Passwort dürfen nicht null sein.");
        }
        if (userRepository.findByUsername(username).isPresent()) {
            logger.warn("Registrierungsversuch fehlgeschlagen: Benutzer '{}' existiert bereits.", username);
            return false;
        }
        User user = UserFactory.createUser(username, email, password);
        userRepository.save(user); // save to db
        logger.info("Neuer Benutzer registriert: '{}', E-Mail: '{}'", username, email);
        return true;
    }

    public User getUser(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    public List<String> printAllUsernames() {
        List<String> usernames = userRepository.findAll().stream()
                .map(User::getUsername)
                .collect(Collectors.toList());
        logger.info("Alle Benutzernamen abgerufen, Anzahl: {}", usernames.size());
        return usernames;
    }

    public List<String> searchUsers(String query) {
        List<User> users= userRepository.findByUsernameContainingIgnoreCase(query);
        List<String> result = users.stream()
                .map(User::getUsername)
                .collect(Collectors.toList());
        logger.info("Benutzersuche mit Query '{}', Treffer: {}", query, result.size());
        return result;
    }

}
