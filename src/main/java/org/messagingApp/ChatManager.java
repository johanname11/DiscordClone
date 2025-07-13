package org.messagingApp;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.messagingApp.models.Chatroom;
import org.messagingApp.repositories.ChatroomRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChatManager {

    private final ChatroomRepository chatroomRepository;
    private final UserManager userManager;

    private static final Logger logger = LoggerFactory.getLogger(ChatManager.class);

    @Autowired
    public ChatManager(ChatroomRepository chatroomRepository, UserManager userManager) {
        this.chatroomRepository = chatroomRepository;
        this.userManager = userManager;

        // Initialer Test-Chatroom (nur beim ersten Start)
        if (chatroomRepository.count() == 0) {
            Chatroom testRoom = new Chatroom(
                    generateId(),
                    "testRoom",
                    List.of("testUser1", "testUser2")
            );
            chatroomRepository.save(testRoom);
            logger.info("Test-Chatroom zur Datenbank hinzugefügt.");
        }

        logger.info("ChatManager initialisiert.");
    }

    // Hilfsmethode zur Generierung einer neuen UUID als String
    private String generateId() {
        return UUID.randomUUID().toString();
    }

    // Erstelle oder finde bestehenden Direct Chat
    public Chatroom createDirectChat(List<String> participants) {
        logger.info("Versuche, Direct Chat für Teilnehmer {} zu erstellen oder zu finden.", participants);


        for (String participant : participants) {
            if(!userManager.userExists(participant)) {
                logger.warn("Teilnehmer '{}' existiert bereits.", participant);
                throw new IllegalArgumentException("User does not exist: " + participant);

            }
            else {
                logger.info("Teilnehmer '{}' existiert.", participant);
        }}
        List<Chatroom> allRooms = chatroomRepository.findAll();

        // Prüfen, ob Chatroom mit genau diesen Teilnehmern existiert
        for (Chatroom room : allRooms) {
            if (room.getUsers().containsAll(participants) && participants.containsAll(room.getUsers())) {
                logger.info("Direkter Chat bereits vorhanden: {}", room.getChatroomName());
                return room;
            }
        }

        String newId = generateId();
        String name = "DM-" + String.join("-", participants);

        Chatroom newRoom = new Chatroom(newId, name, participants);
        chatroomRepository.save(newRoom);
        logger.info("Neuer Direct Chat erstellt: {} mit ID {}", newRoom.getChatroomName(), newId);
        return newRoom;
    }

    // Erstelle Gruppenchat
    public Chatroom createGroupChat(String roomName, List<String> usernames) {
        String newId = generateId();
        Chatroom room = new Chatroom(newId, roomName, usernames);
        chatroomRepository.save(room);
        logger.info("Neuer Gruppenchat erstellt: {} mit ID {} und Nutzern {}", roomName, newId, usernames);
        return room;
    }

    public Chatroom getRoomById(String chatroomId) {
        logger.info("Suche Chatroom mit ID {}", chatroomId);
        return chatroomRepository.findByChatroomId(chatroomId).orElse(null);
    }

    public Chatroom getRoomByName(String roomName) {
        logger.info("Suche Chatroom mit Namen '{}'", roomName);
        return chatroomRepository.findByChatroomName(roomName).orElse(null);
    }


    public List<Chatroom> getAllChatsForUser(String username) {
        logger.info("Hole alle Chats für Benutzer '{}'", username);
        return chatroomRepository.findAll().stream()
                .filter(room -> room.getUsers().contains(username))
                .collect(Collectors.toList());
    }

    public void deleteRoom(String roomId) {
        logger.info("Lösche Chatroom mit ID {}", roomId);
        chatroomRepository.deleteByChatroomId(roomId);
    }

    public void saveChatroom(Chatroom room) {
        chatroomRepository.save(room);
    }
}
