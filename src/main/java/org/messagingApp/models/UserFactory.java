package org.messagingApp.models;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserFactory {

    private static final Logger logger = LoggerFactory.getLogger(UserFactory.class);

    public static User createUser(String username, String email, String password) {
        User user = new User(username, email, password);
        logger.info("UserFactory: Neuer User erstellt mit username='{}', email='{}'", username, email);
        return user;
    }
}
