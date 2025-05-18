package org.messagingApp.models;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserFactory {

    private static final Map<String, User> users = new ConcurrentHashMap<>();

    public static User createUser(String username, String email, String password) {
        User user = new User(username, email, password);
        users.put(username, user); // Save user in the map
        return user;
    }

    public static Map<String, User> getUsers() {
        return users;
    }




}
