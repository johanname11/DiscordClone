package org.messagingApp.models;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserService {

    private static final Map<String, User> users = new HashMap<>(); // In-memory storage

    public void printAllUsernames() {
        Map<String, User> users = UserFactory.getUsers(); // Access the map

        for (String username : users.keySet()) {
            System.out.println("User: " + username);
        }
    }

    public static List<String> searchUsers(String query) {
        return UserFactory.getUsers().keySet().stream()
                .filter(username -> username.toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
    }

}

