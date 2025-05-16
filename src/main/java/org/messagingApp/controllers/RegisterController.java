package org.messagingApp.controllers;

import org.messagingApp.models.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class RegisterController {

    private final UserService userService;

    public RegisterController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
                               @RequestParam String email,
                               @RequestParam String password) {
        boolean registered = userService.registerUser(username, email, password);

        if (registered) {
            // ✅ Registration successful → redirect to chat
            return "redirect:/index.html";
        } else {
            // ❌ Username already exists → redirect back to register
            return "redirect:/register?error";
        }
    }

    @GetMapping("/register")
    public String showRegisterPage() {
        return "register.html";
    }
}
