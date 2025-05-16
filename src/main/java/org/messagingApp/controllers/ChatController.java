package org.messagingApp.controllers;

import org.messagingApp.models.ChatService;
import org.messagingApp.models.DirectMessage;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class ChatController {

    private final ChatService chatService; // implementing chat service

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    // entry point: taking the message
    // webserver listens in direct for the new messages
    @MessageMapping("/direct")  // receives from: /app/direct
    public void handleDirectMessage(DirectMessage message, Principal principal) {
        // Use the WebSocket-authenticated user as the sender
        message.setSender(principal.getName());

        // Send the message using the service
        chatService.sendMessage(message); // passes the message to chatService
        // service is then taking the input and sending to the frontend
    }
}
