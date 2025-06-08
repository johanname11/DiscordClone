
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

   // autowire muss weg
    public ChatController() {
        this.chatManager = ChatManager.getInstance();
    }

    // mapping wird hier gemacht mit api endpoints
    @GetMapping("/{roomName}/messages")
    public List<String> getMessages(@PathVariable("roomName") String roomName) {
        Chatroom room = chatManager.getRoomByName(roomName);//manager wird ausgeführt
        if (room != null) {
            //if exeist: chatroom will be shown! messages will load 
            return room.getMessages().stream()//
                    .map(Message::getContent)
                    .toList();
        } else {
            return List.of("NOT FOUND: " + roomName); // Return an empty list if the room does not exist
        }
    }
// creates new chatroom
    @PostMapping("/direct")
    public Chatroom createDirectChat(@RequestBody List<String> participants) {
        return ChatManager.createDirectChat(participants);
    }

    @GetMapping("/user-chats")
    public List<Chatroom> getAllChatsForUser(@RequestParam String username) {
        return chatManager.getAllChatsForUser(username);
    }

    @PostMapping("/create")
    public ResponseEntity<String> createRoom(@RequestBody Map<String, String> payload) {
        String roomName = payload.get("roomName");
        String username = payload.get("username");

        if (roomName == null || username == null) {
            return ResponseEntity.badRequest().body("Missing roomName or username");
        }

        chatManager.createRoom(roomName, List.of(username));
        return ResponseEntity.ok("Room created");
    }

    @GetMapping("/user")
    public List<Chatroom> getUserRooms(@RequestParam("username") String username) {
        return chatManager.getAllChatsForUser(username);
    }
    //
}
