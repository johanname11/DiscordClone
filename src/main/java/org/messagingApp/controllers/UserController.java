package org.messagingApp.controllers;

import org.messagingApp.models.User;
import org.messagingApp.models.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Show register page (optional if you're redirecting from somewhere)
    @GetMapping("/register")
    public String showRegisterPage() {
        return "register"; // returns register.html
    }

    // Handle form submission
    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
                               @RequestParam String email,
                               @RequestParam String password) {

        userService.registerUser(username, email, password);
        return "redirect:/index.html"; // go to chatroom after registration
    }
}