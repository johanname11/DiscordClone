package org.messagingApp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.messagingApp.models.Chatroom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ChatManager {
    private static ChatManager instance;

    private static final Logger logger = LoggerFactory.getLogger(ChatManager.class);

    private static final Map<Long, Chatroom> chatRooms = new HashMap<>();
    private static final AtomicLong idGenerator = new AtomicLong();

    private List<Chatroom> chatrooms; //list with rooms
    private UserManager userManager;

    private ChatManager() {
        userManager = UserManager.getInstance();// singleton muster
        
        chatrooms = new ArrayList<>();
        chatrooms.add(new Chatroom(idGenerator.getAndIncrement(), "testRoom", List.of("testUser1", "testUser2")));
        logger.info("ChatManager initialisiert mit einem Test-Chatroom.");
    }

    public static synchronized ChatManager getInstance() {
        if (instance == null) {
            instance = new ChatManager();
            logger.info("ChatManager Singleton-Instanz erstellt.");
        }
        return instance;
    }


    // Erstelle oder finde bestehenden Direct Chat
    public Chatroom createDirectChat(List<String> participants) {
        logger.info("Versuche, Direct Chat für Teilnehmer {} zu erstellen oder zu finden.", participants);

        // chatroom already exists ?
        for (Chatroom room : chatrooms) {
            if (room.getUsers().containsAll(participants) && participants.containsAll(room.getUsers())) {
                logger.info("Direkter Chat bereits vorhanden: {}", room.getChatroomName());
                return room;
            }
        }

        long newId = idGenerator.getAndIncrement();
        String name = "DM-" + String.join("-", participants);

        Chatroom newRoom = new Chatroom(newId, name, participants);
        chatrooms.add(newRoom);
        logger.info("Neuer Direct Chat erstellt: {} mit ID {}", newRoom.getChatroomName(), newId);
        return newRoom;
    }

    // create group chat --> benennung ändern
    public int createRoom(String roomName, List<String> usernames) {
        long newId = idGenerator.getAndIncrement();
        Chatroom room = new Chatroom(newId, roomName, usernames);
        chatrooms.add(room);
        logger.info("Neuer Gruppenchat erstellt: {} mit ID {} und Nutzern {}", roomName, newId, usernames);
        return Math.toIntExact(room.getId());
    }

    public Chatroom getRoomById(long id) {
        logger.info("Suche Chatroom mit ID {}", id);
        for (Chatroom room : chatrooms) {
            if (room.getId() == id) {
                logger.info("Chatroom gefunden: {}", room.getChatroomName());
                return room;
            }
        }
        logger.warn("Kein Chatroom mit ID {} gefunden.", id);
        return null;
    }


    public List<Chatroom> getAllChatsForUser(String username) {
        logger.info("Hole alle Chats für Benutzer '{}'", username);

        List<Chatroom> result = chatrooms.stream()
                .filter(room -> room.getUsers() != null && room.getUsers().contains(username))
                .collect(Collectors.toList());

        logger.info("Gefundene Chatrooms für '{}': {}", username, result.size());

        return result;
    }

    public Chatroom getRoomByName(String roomName) {
        logger.info("Suche Chatroom mit Namen '{}'", roomName);
        return chatrooms.stream()
                .filter(room -> room.getChatroomName().equals(roomName))
                .findFirst()
                .orElseGet(() -> {
                    logger.warn("Kein Chatroom mit Namen '{}' gefunden.", roomName);
                    return null;
                });
    }


    //noch leer
    private void deleteRoom(int roomId) {
        // Logik zum Löschen eines Chatrooms
        logger.info("Lösche Chatroom mit ID {}", roomId);
        // ...
    }
}
