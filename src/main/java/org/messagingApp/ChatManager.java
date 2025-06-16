package org.messagingApp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import org.messagingApp.models.Chatroom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ChatManager {
    private static ChatManager instance;

    private static final Logger logger = LoggerFactory.getLogger(ChatManager.class);




    private static final Map<Long, Chatroom> chatRooms = new HashMap<>();
    private static final AtomicLong idGenerator = new AtomicLong();

    //
    private List<Chatroom> chatrooms; //list with rooms
    private UserManager userManager;

    private ChatManager() {
       // userManager = UserManager.getInstance();

        /*chatrooms = List.of(new Chatroom("testRoom", List.of(
                userManager.getUser("testUser1").getUsername(),
                userManager.getUser("testUser2").getUsername()
        )));*/
        chatrooms.add(new Chatroom("testRoom", List.of("testUser1", "testUser2")));
    }
    public static synchronized ChatManager getInstance() {
        if (instance == null) {
            instance = new ChatManager();

        }
        return instance;
    }

    // Erstelle oder finde bestehenden Direct Chat
    public Chatroom createDirectChat(List<String> participants) {
        // Check if a DM already exists between these users
        for (Chatroom room : chatrooms) {
            if (room.getUsers().containsAll(participants)) {
                return room;
            }
        }

        // If not, create a new one
        Chatroom newRoom = new Chatroom("DM-" + participants, participants);
        chatrooms.add(newRoom);
        return newRoom;
    }

    //create a room
    /*
    public int createRoom(String roomName,List<User> users) {
        Chatroom room = new Chatroom(roomName, users);//create new object
        this.chatrooms.add(room); //add to list of chatrooms
        return Math.toIntExact(room.getId());//return id
    }*/
    public int createRoom(String roomName, List<String> usernames) {
        Chatroom room = new Chatroom(roomName, usernames); // This matches perfectly
        this.chatrooms.add(room);
        return Math.toIntExact(room.getId());
    }


    //all chats for a user
    public List<Chatroom> getAllChatsForUser(String username) {
   //     logger.info("Hole alle Chats für Benutzer '{}'", username);

        List<Chatroom> result = new ArrayList<>();
        for(Chatroom room : chatrooms) {

            result.add(room);
        }

  //      logger.info("Gefundene Chats für '{}' : {}", username, result.size());
        return result;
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