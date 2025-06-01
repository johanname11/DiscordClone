package org.messagingApp.models;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserFactory {
    public static User createUser(String username, String email, String password) {
        User user = new User(username, email, password);
        return user;
    }
}
