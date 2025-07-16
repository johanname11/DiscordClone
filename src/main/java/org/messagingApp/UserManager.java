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
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
/**
 * Service managing user operations, including authentication and registration.
 */
@Service
public class UserManager implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(UserManager.class);
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    /**
     * Constructs UserManager with required dependencies.
     *
     * @param passwordEncoder for hashing passwords
     * @param userRepository repository for User persistence
     */
    @Autowired
    public UserManager(PasswordEncoder passwordEncoder, UserRepository userRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }


    /**
     * Checks if a user exists by username.
     *
     * @param username login name to check
     * @return true if user is present
     */

    public boolean userExists(String username) {
        return userRepository.findByUsername(username).isPresent(); // oder was auch immer du nutzt
    }
    /**
     * Retrieves a User entity by username.
     *
     * @param username login name
     * @return User or null if not found
     */
    public User getUser(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }
    /**
     * Returns all usernames in the system.
     *
     * @return list of usernames
     */
    public List<String> printAllUsernames() {
        List<String> usernames = userRepository.findAll().stream()
                .map(User::getUsername)
                .collect(Collectors.toList());
        logger.info("Alle Benutzernamen abgerufen, Anzahl: {}", usernames.size());
        return usernames;}

    /**
     * Searches for usernames containing the given query.
     *
     * @param query substring to search for
     * @return list of matching usernames
     */
    public List<String> searchUsers(String query) {
        List<User> users= userRepository.findByUsernameContainingIgnoreCase(query);
        List<String> result = users.stream()
                .map(User::getUsername)
                .collect(Collectors.toList());
        logger.info("Benutzersuche mit Query '{}', Treffer: {}", query, result.size());
        return result;
    }
    /**
     * Loads user details for Spring Security authentication.
     *
     * @param username login name
     * @return UserDetails for authentication
     * @throws UsernameNotFoundException if user not found
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository
                .findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User '" + username + "' nicht gefunden"));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())      // hashed password
                .roles("USER")
                .build();
    }

    /**
     * Registers a new user with validation and password hashing.
     *
     * @param username chosen login name
     * @param email user email address
     * @param rawPassword plain-text password
     * @return true if registration succeeded, false otherwise
     */
    public boolean registerUser(String username, String email, String rawPassword) {
        //validaiton
        if (username == null || username.trim().isEmpty()
                || email    == null || email.trim().isEmpty()
                || rawPassword == null || rawPassword.trim().isEmpty()) {

            logger.warn("Registrierung fehlgeschlagen: Ungültige Eingaben (username='{}', email='{}')",
                    username, email);
            return false;
        }

        // duplicate check
        if (userRepository.findByUsername(username).isPresent()) {
            logger.warn("Registrierungsversuch fehlgeschlagen: Benutzer '{}' existiert bereits.", username);
            return false;
        }

        //hash password
        String hashed = passwordEncoder.encode(rawPassword);

        // create user
        User newUser = UserFactory.createUser(username, email, hashed);
        userRepository.save(newUser);

        logger.info("Benutzer '{}' erfolgreich angelegt (E-Mail: '{}').", username, email);
        return true;
    }


}
