package org.messagingApp.models;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserSearch {


    public void printAllUsernames() {
        Map<String, User> users = UserFactory.getUsers(); // Access the map

        for (String username : users.keySet()) {
            System.out.println("User: " + username);
        }
    }
    Map<String, User> users = UserFactory.getUsers();


    // takes the inputs for search whyt you type in the input field
    public static List<String> searchUsers(String query) {
        return UserFactory.getUsers().keySet().stream()
                .filter(username -> username.toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
    }
}
