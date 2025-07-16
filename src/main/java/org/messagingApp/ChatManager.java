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
/**
 * Service for core chatroom operations, including creation and lookup.
 */
@Service
public class ChatManager {

    private final ChatroomRepository chatroomRepository;
    private final UserManager userManager;

    private static final Logger logger = LoggerFactory.getLogger(ChatManager.class);
    /**
     * Constructs ChatManager with required repository and user service.
     *
     * @param chatroomRepository repository for Chatroom persistence
     * @param userManager service for user-related operations
     */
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
    /**
     * Generates a unique identifier for a new chatroom.
     *
     * @return a random UUID string
     */
    private String generateId() {
        return UUID.randomUUID().toString();
    }


    /**
     * Creates or retrieves a direct one-on-one chatroom for given participants.
     *
     * @param participants list of two usernames
     * @return existing or newly created Chatroom
     * @throws IllegalArgumentException if any participant does not exist
     */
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
    /**
     * Creates a new group chat with the given name and users.
     *
     * @param roomName human-readable name for the group
     * @param usernames list of participant usernames
     * @return the created Chatroom
     */
    public Chatroom createGroupChat(String roomName, List<String> usernames) {
        String newId = generateId();
        Chatroom room = new Chatroom(newId, roomName, usernames);
        chatroomRepository.save(room);
        logger.info("Neuer Gruppenchat erstellt: {} mit ID {} und Nutzern {}", roomName, newId, usernames);
        return room;
    }
    /**
     * Retrieves a chatroom by its unique ID.
     *
     * @param chatroomId identifier of the room
     * @return Chatroom or null if not found
     */
    public Chatroom getRoomById(String chatroomId) {
        logger.info("Suche Chatroom mit ID {}", chatroomId);
        return chatroomRepository.findByChatroomId(chatroomId).orElse(null);
    }
    /**
     * Retrieves a chatroom by its human-readable name.
     *
     * @param roomName name of the room
     * @return Chatroom or null if not found
     */
    public Chatroom getRoomByName(String roomName) {
        logger.info("Suche Chatroom mit Namen '{}'", roomName);
        return chatroomRepository.findByChatroomName(roomName).orElse(null);
    }

    /**
     * Lists all chatrooms that include the given user.
     *
     * @param username username to filter by
     * @return list of Chatrooms the user participates in
     */
    public List<Chatroom> getAllChatsForUser(String username) {
        logger.info("Hole alle Chats für Benutzer '{}'", username);
        return chatroomRepository.findAll().stream()
                .filter(room -> room.getUsers().contains(username))
                .collect(Collectors.toList());
    }
    /**
     * Deletes a chatroom by its identifier.
     *
     * @param roomId ID of the room to delete
     */
    public void deleteRoom(String roomId) {
        logger.info("Lösche Chatroom mit ID {}", roomId);
        chatroomRepository.deleteByChatroomId(roomId);
    }

    /**
     * Persists updates made to a Chatroom entity.
     *
     * @param room the Chatroom to save
     */
    public void saveChatroom(Chatroom room) {
        chatroomRepository.save(room);
    }
}
