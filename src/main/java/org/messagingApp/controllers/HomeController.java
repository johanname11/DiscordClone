package org.messagingApp.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class HomeController {

    @GetMapping("/")
    public String redirectToRegister() {
        // This redirects to register.html from /static folder
        return "redirect:/register.html";
    }
}


