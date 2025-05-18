package org.messagingApp.models;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    private static final Map<String, User> users = new HashMap<>(); // In-memory storage

    // save this in my registerUser
    public  boolean registerUser(String username, String email, String password) {
        if (users.containsKey(username)) {
            // fehlermedlung hinzufoügne die im ui ausgegeben werden kann
            return false; // user already exists
        }
        //factory cereates the user
        User user = UserFactory.createUser(username, email, password);
        users.put(username, user);// addet to hashmap
        return true;
    }

    public User findUserByUsername(String username) {
        return users.get(username);
    }
}

