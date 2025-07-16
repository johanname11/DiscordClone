package org.messagingApp.models;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
/**
 * Factory creating Users with encrypted passwords.
 */
public class UserFactory {

    private static final Logger logger = LoggerFactory.getLogger(UserFactory.class);

    private PasswordEncoder passwordEncoder;

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    /**
     * @param username login name
     * @param email user email
     * @param password raw password
     * @return new User with hashed password
     */
    public static User createUser(String username, String email, String password) {
        String hashedPassword = encoder.encode(password);

        User user = new User(username, email, hashedPassword); // hashed password
        logger.info("UserFactory: Neuer User erstellt mit username='{}', email='{}'", username, email);
        return user;
    }
}
