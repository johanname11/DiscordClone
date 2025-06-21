package org.messagingApp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.messagingApp.models.Chatroom;
import org.messagingApp.repositories.ChatroomRepository;
import org.messagingApp.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChatManager {

    private final ChatroomRepository chatroomRepository;
    private final UserManager userManager;


    private static final Logger logger = LoggerFactory.getLogger(ChatManager.class);
    private static final AtomicLong idGenerator = new AtomicLong();

    @Autowired
    public ChatManager(ChatroomRepository chatroomRepository, UserManager userManager) {
        this.chatroomRepository = chatroomRepository;
        this.userManager = userManager;

        // Initialer Test-Chatroom (nur beim ersten Start)
        if (chatroomRepository.count() == 0) {
            Chatroom testRoom = new Chatroom(
                    idGenerator.getAndIncrement(),
                    "testRoom",
                    List.of("testUser1", "testUser2")
            );
            chatroomRepository.save(testRoom);
            logger.info("Test-Chatroom zur Datenbank hinzugefügt.");
        }

        logger.info("ChatManager initialisiert.");
    }


    // Erstelle oder finde bestehenden Direct Chat
    public Chatroom createDirectChat(List<String> participants) {
        logger.info("Versuche, Direct Chat für Teilnehmer {} zu erstellen oder zu finden.", participants);

        List<Chatroom> allRooms = chatroomRepository.findAll();

        // chatroom already exists ?
        for (Chatroom room : allRooms) {
            if (room.getUsers().containsAll(participants) && participants.containsAll(room.getUsers())) {
                logger.info("Direkter Chat bereits vorhanden: {}", room.getChatroomName());
                return room;
            }
        }

        long newId = idGenerator.getAndIncrement();
        String name = "DM-" + String.join("-", participants);


        Chatroom newRoom = new Chatroom(newId, name, participants);
        chatroomRepository.save(newRoom);// save new room
        logger.info("Neuer Direct Chat erstellt: {} mit ID {}", newRoom.getChatroomName(), newId);
        return newRoom;
    }

    // create group chat --> benennung ändern
    public Chatroom createRoom(String roomName, List<String> usernames) {
        long newId = idGenerator.getAndIncrement();
        Chatroom room = new Chatroom(newId, roomName, usernames);
        chatroomRepository.save(room);
        logger.info("Neuer Gruppenchat erstellt: {} mit ID {} und Nutzern {}", roomName, newId, usernames);
        return room;
    }

    public Chatroom getRoomById(long chatroomId) {
        logger.info("Suche Chatroom mit ID {}", chatroomId);
        return chatroomRepository.findByChatroomId(chatroomId).orElse(null);//?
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



    //noch leer
    public void deleteRoom(long roomId) {
        logger.info("Lösche Chatroom mit ID {}", roomId);
        chatroomRepository.deleteByChatroomId(roomId);
    }

}
