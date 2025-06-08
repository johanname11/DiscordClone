package org.messagingApp.controllers;

import org.messagingApp.UserManager;
import org.messagingApp.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RequestMapping("/api/users")//this is the endpoint
@RestController
public class UserController {

    private UserManager userManager;
    private UserService userService;

    //ist nicht autowired
    public UserController () {
        this.userService = new UserService();
        this.userManager = UserManager.getInstance();
    }


    @GetMapping("/search")
    public List<String> searchUsers(@RequestParam("query") String query) {
        return userService.searchUsers(query);
    }
}
