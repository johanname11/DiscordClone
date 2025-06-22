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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserManager {

    private static final Logger logger = LoggerFactory.getLogger(UserManager.class);

    private final UserRepository userRepository;

    @Autowired
    public UserManager(UserRepository userRepository) {
        this.userRepository = userRepository;
    }



    public boolean registerUser(String username, String email, String password) {

        if (username == null || username.trim().isEmpty() ||
                email == null || email.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {

            logger.warn("Registrierung fehlgeschlagen: Einer der Parameter ist null oder leer.");
            return false; // oder throw new IllegalArgumentException(...)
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

    public boolean userExists(String username) {
        return userRepository.findByUsername(username).isPresent(); // oder was auch immer du nutzt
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
