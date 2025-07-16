package org.messagingApp.controllers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.messagingApp.ChatManager;
import org.messagingApp.models.Chatroom;
import org.messagingApp.models.Message;

import org.messagingApp.exceptions.RoomNotFoundException;
import org.messagingApp.exceptions.InvalidInputException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

/**
 * Exposes REST and WebSocket endpoints for chat operations,
 * delegating core logic to ChatManager and handling errors.
 */
@RequestMapping("/api/chat") // this is the endpoint
@RestController
public class ChatController { // core chat service




    private ChatManager chatManager;

    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

    private final SimpMessagingTemplate messagingTemplate;// spring boot objekt mit dem man nachrichten an den ChatController senden kann

    /**
     * Constructs ChatController with required dependencies.
     *
     * @param messagingTemplate for sending messages to clients
     * @param chatManager core business logic for chats
     */
    @Autowired
    public ChatController(SimpMessagingTemplate messagingTemplate, ChatManager chatManager) {
        this.chatManager = chatManager;   // vom Spring Container geliefert
        this.messagingTemplate = messagingTemplate;
        logger.info("ChatController initialized");
    }

    // Wird im Test manuell verwendet
    public ChatController(ChatManager chatManager, SimpMessagingTemplate messagingTemplate) {
        this.chatManager = chatManager;
        this.messagingTemplate = messagingTemplate;
        logger.info("ChatController initialized");
    }

    /**
     * Retrieves messages for a given chatroom ID.
     *
     * @param id identifier of the chatroom
     * @return 200 OK with list of messages, or throws if room not found
     */
    @GetMapping("/{id}/messages")
    public ResponseEntity<?> getMessages(@PathVariable("id") String id) {
        logger.info("Anfrage: Nachrichten für Raum mit ID {}", id);
        Chatroom room = chatManager.getRoomById(id);

        if (room != null) {
            logger.info("Raum {} gefunden, sende {} Nachrichten", id, room.getMessages().size());
            throw new RoomNotFoundException(id);

        } else {
            logger.warn("Raum mit ID {} nicht gefunden", id);
            return ResponseEntity.ok(room.getMessages());
        }
    }

    /**
     * Creates a direct chat with specified participants.
     *
     * @param participants list of usernames
     * @return 201 Created with Chatroom, or throws on invalid input
     */
    @PostMapping("/direct")
    public ResponseEntity<Chatroom> createDirectChat(@RequestBody List<String> participants) {
        logger.info("Erstelle Direktchat für Teilnehmer: {}", participants);
        Chatroom chatroom = chatManager.createDirectChat(participants);
        if (participants == null || participants.isEmpty()) {
            logger.warn("Invalid participants list");
            throw new InvalidInputException("Participant list must not be empty");

        }
        logger.info("Direktchat erstellt mit Name {}", chatroom.getChatroomName());
        return ResponseEntity.status(HttpStatus.CREATED).body(chatroom);
    }

    /**
     * Retrieves all chats for a specific user.
     *
     * @param username the user's name
     * @return 200 OK with list of Chatrooms
     */
    @GetMapping("/user-chats")
    public ResponseEntity<List<Chatroom>> getAllChatsForUser(@RequestParam String username) {
        logger.info("Hole alle Chats für User '{}'", username);
        if (username == null || username.isBlank()) {
            logger.warn("Username parameter missing");
            throw new InvalidInputException("Username must be provided");
        }
        List<Chatroom> chats = chatManager.getAllChatsForUser(username);

        return ResponseEntity.ok(chats);
    }
    /**
     * Creates a new group chat.
     *
     * @param payload must include roomName and username
     * @return 200 OK with room ID string
     */
    @PostMapping("/create")
    public ResponseEntity<String> createRoom(@RequestBody Map<String, String> payload) {
        String roomName = payload.get("roomName");
        String username = payload.get("username");

        logger.info("Erstelle neuen Gruppenchat mit Name '{}' und Nutzer '{}'", roomName, username);

        if (roomName == null || username == null) {
            logger.warn("Fehlende Parameter: roomName oder username");
            throw new InvalidInputException("roomName and username are required");

        }

        Chatroom room = chatManager.createGroupChat(roomName, List.of(username));
        logger.info("Gruppenchat '{}' erstellt mit ID {}", roomName, room.getId());

        return ResponseEntity.ok("room" + room.getId() + "created");

    }
    /**
     * Handles incoming WebSocket messages for a specific room.
     *
     * @param roomName target chatroom name
     * @param message payload to broadcast
     */
    @MessageMapping("/chat/{roomName}")
    public void handleMessage(@DestinationVariable String roomName, Message message) {
        logger.info("Empfange Nachricht für Raum '{}': {}: {}", roomName, message.getSender(), message.getContent());
        message.setTimestamp(LocalDateTime.now());

        Chatroom room = chatManager.getRoomByName(roomName);
        if (room == null) {
            logger.error("Raum '{}' nicht gefunden", roomName);
            throw new RoomNotFoundException(roomName);
        }
        else  {
            room.addMessage(message);
            chatManager.saveChatroom(room);  // Änderungen in DB speichern

            messagingTemplate.convertAndSend("/topic/" + roomName, message);
            logger.info("Nachricht an Raum '{}' gesendet", roomName);
        }
    }
    /**
     * Sends a direct WebSocket message to a specific user queue.
     *
     * @param recipientUsername target user
     * @param message payload to send
     */
    @MessageMapping("/direct/{recipientUsername}")
    public void handleDirectMessage(@DestinationVariable String recipientUsername, Message message) {
        logger.info("Direktnachricht an '{}': {}: {}", recipientUsername, message.getSender(), message.getContent());

        if (recipientUsername == null || recipientUsername.isBlank()) {
            logger.warn("Recipient username missing");
            throw new InvalidInputException("Recipient username is required");
        }
        message.setTimestamp(LocalDateTime.now());

        // Nachricht nur an den Empfänger schicken
        messagingTemplate.convertAndSendToUser(recipientUsername, "/queue/messages", message);
    }
    /**
     * Alias for getAllChatsForUser, used for searching user rooms.
     */
    @GetMapping("/user/chatrooms")
    public ResponseEntity<List<Chatroom>> getUserRooms(@RequestParam String username) {
        logger.info("Hole Chatrooms für User '{}'", username); if (username == null || username.isBlank()) {
            logger.warn("Username parameter missing");
            throw new InvalidInputException("Username must be provided");
        }
        List<Chatroom> rooms = chatManager.getAllChatsForUser(username);
        return ResponseEntity.ok(rooms);
    }
}
