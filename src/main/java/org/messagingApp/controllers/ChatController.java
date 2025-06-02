
package org.messagingApp.controllers;

import org.messagingApp.ChatManager;
import org.messagingApp.UserManager;
import org.messagingApp.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.websocket.server.PathParam;

import java.util.List;


@RequestMapping("/api/chat")//this is the endpoint
@RestController
public class ChatController {

    private ChatManager chatManager;

    @Autowired
    public ChatController() {
        this.chatManager = ChatManager.getInstance();
    }

    @GetMapping("/{roomName}/messages")
    public List<String> getMessages(@PathVariable("roomName") String roomName) {
        Chatroom room = chatManager.getRoomByName(roomName);
        if (room != null) {
            return room.getMessages().stream()
                    .map(Message::getContent)
                    .toList();
        } else {
            return List.of("NOT FOUND: " + roomName); // Return an empty list if the room does not exist
        }
    }
}
