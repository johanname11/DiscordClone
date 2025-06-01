package org.messagingApp.controllers;

import org.messagingApp.UserManager;
import org.messagingApp.models.UserManager;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class RegisterController {

    private final UserManager userManager;

    public RegisterController() {
        this.userManager = UserManager.getInstance();
    }

    @GetMapping("/register")
    public String showRegisterPage() {
        return "register"; // Spring erwartet register.html im templates Ordner
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
                               @RequestParam String email,
                               @RequestParam String password) {
        boolean registered = userManager.registerUser(username, email, password);

        if (registered) {
            return "redirect:/index.html?username=" + username;
        } else {
            return "redirect:/register?error=userexists";
        }
    }


}