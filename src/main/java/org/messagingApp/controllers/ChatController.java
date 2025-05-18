package org.messagingApp.controllers;

import org.messagingApp.models.ChatService;
import org.messagingApp.models.DirectMessage;
import org.messagingApp.models.UserSearch;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;


@RequestMapping("/api/users")//this is the endpoint
@RestController
public class ChatController {

    private final ChatService chatService; // implementing chat service
    private final UserSearch userSearch;

    @Autowired
    public ChatController(ChatService chatService, UserSearch userSearch) {
        this.chatService = chatService;
        this.userSearch = userSearch;
    }


    // entry point: taking the message
    // webserver listens in direct for the new messages
    // takes direct messsage object
    @MessageMapping("/direct")  // receives from: /app/direct
    public void handleDirectMessage(DirectMessage message, Principal principal) {
        // Use the WebSocket-authenticated user as the sender
        message.setSender(principal.getName());

        // Send the message using the service
        //message is send with service
        chatService.sendMessage(message); // passes the message to chatService
        // service is then taking the input and sending to the frontend
    }


    @GetMapping("/search")
    public List<String> searchUsers(@RequestParam("query") String query) {
        return UserSearch.searchUsers(query);
    }
}
