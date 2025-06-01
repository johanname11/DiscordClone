package org.messagingApp;
package org.messagingApp.models;

import org.messagingApp.models.User;
import org.messagingApp.models.UserFactory;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class UserManager {

    private static final Map<String, User> users = new HashMap<>(); // In-memory storage

    private static UserManager instance;

    private UserManager() {
        // Initialization code here
    }

    public static synchronized UserManager getInstance() {
        if (instance == null) {
            instance = new UserManager();
        }
        return instance;
    }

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






}
