package org.messagingApp.controllers;

import org.messagingApp.models.ChatService;
import org.messagingApp.models.Chatroom;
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
import java.util.ArrayList;
import java.util.List;



@RequestMapping("/api/users")//this is the endpoint
@RestController
public class ChatController {

    private List<String> users;
    private List<Chatroom> chatrooms;


    private final ChatService chatService; // implementing chat service
    private final UserSearch userSearch;

    @Autowired
    public ChatController(ChatService chatService, UserSearch userSearch) {
        this.chatService = chatService;
        this.userSearch = userSearch;

        users = new ArrayList<>();
        chatrooms = new ArrayList<>(); //global list of all users
    }

    public void addUser(String username) { //if username doesnt exist, add to global list. can be IDs in the future if duplicate names are desired
        if(!users.contains(username)) {
            users.add(username);
        }
    }

    public void createChat(String chatroomName){ //if chatroom name doesnt exist, create instance
        if(!chatrooms.contains(chatroomName)) {
            Chatroom chatroom = new Chatroom(chatroomName);
        }
    }

    public void closeChat(String chatroomName){
        Chatroom closeMe = null; //creates empty chatroom instance
        for (Chatroom chatroom : chatrooms) { //go through all rooms
            if (chatroom.getChatroomName().equals(chatroomName)){ //find room with specified name
                closeMe = chatroom; //empty instance now becomes the instance we want to close
                break;
            }
        }

        if (closeMe != null) { //if an instance has been found
            closeMe.endChat(); //room will be closed
            chatrooms.remove(closeMe); //and removed from the global room list
        }
    }

    public Chatroom getChatroom(String chatroomName){
        for (Chatroom chatroom : chatrooms) {
            if (chatroom.getChatroomName().equals(chatroomName)){
                return chatroom;
            }
        }
        return null; //chatroom has not been found so we return null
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
