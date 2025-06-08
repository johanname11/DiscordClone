package org.messagingApp;

import java.util.List;

import org.messagingApp.models.Chatroom;
import org.messagingApp.models.User;

public class ChatManager {
    private static ChatManager instance;

    private List<Chatroom> chatrooms;
    private UserManager userManager;

    private ChatManager() {
        userManager = UserManager.getInstance();
        chatrooms = List.of(new Chatroom("testRoom", List.of(userManager.getUser("testUser1"), userManager.getUser("testUser2"))));
    }
    public static synchronized ChatManager getInstance() {
        if (instance == null) {
            instance = new ChatManager();
        }
        return instance;
    }

    public int createRoom(String roomName,List<User> users) {
        Chatroom room = new Chatroom(roomName, users);
        this.chatrooms.add(room);
        return room.getId();
    }

    public Chatroom getRoomByName(String roomName) {
        return chatrooms.stream()
                .filter(room -> room.getChatroomName().equals(roomName))
                .findFirst()
                .orElse(null);
    }

    private void deleteRoom(int roomId) {
        // Logic to delete a chat room
    }


}