package org.messagingApp.models;

import org.messagingApp.UserManager;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserService {

    UserManager userManager = UserManager.getInstance();

    public void printAllUsernames() {
        Map<String, User> users = userManager.getUsers();

        for (String username : users.keySet()) {
            System.out.println("User: " + username);
        }
    }

    public List<String> searchUsers(String query) {
        return userManager.getUsers().keySet().stream()
                .filter(username -> username.toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
    }

}

