package org.messagingApp.models;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    private final Map<String, User> users = new HashMap<>(); // In-memory storage

    public boolean registerUser(String username, String email, String password) {
        if (users.containsKey(username)) {
            return false; // user already exists
        }
        User user = UserFactory.createUser(username, email, password);
        users.put(username, user);
        return true;
    }

    public User findUserByUsername(String username) {
        return users.get(username);
    }
}

