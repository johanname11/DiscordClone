package org.messagingApp.controllers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.messagingApp.ChatManager;
import org.messagingApp.models.Chatroom;
import org.messagingApp.models.Message;
import org.messagingApp.repositories.ChatroomRepository;
import org.messagingApp.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api/chat") // this is the endpoint
@RestController
public class ChatController {



    private ChatManager chatManager;

    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

    private final SimpMessagingTemplate messagingTemplate;// spring boot objekt mit dem man nachrichten an den ChatController senden kann
    private UserRepository userRepository;


    @Autowired
    //chat manger übergeben __> chatanchrichtne an client pushen
    //simpMessagignTemplate zum daten übertragen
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

    // Gibt Nachrichten für Raum mit id aus
    //http anwort mit sattuscode und header
    @GetMapping("/{id}/messages")
    public ResponseEntity<?> getMessages(@PathVariable("id") String id) {
        logger.info("Anfrage: Nachrichten für Raum mit ID {}", id);
        Chatroom room = chatManager.getRoomById(id);

        if (room != null) {
            logger.info("Raum {} gefunden, sende {} Nachrichten", id, room.getMessages().size());
            return ResponseEntity.ok(room.getMessages());
        } else {
            logger.warn("Raum mit ID {} nicht gefunden", id);
            return ResponseEntity.badRequest().body(Map.of("error", "Room not found: " + id));
        }
    }

    // Direktchat erstellen
    @PostMapping("/direct")
    public ResponseEntity<Chatroom> createDirectChat(@RequestBody List<String> participants) {
        logger.info("Erstelle Direktchat für Teilnehmer: {}", participants);
        Chatroom chatroom = chatManager.createDirectChat(participants);
        if (participants == null || participants.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        logger.info("Direktchat erstellt mit Name {}", chatroom.getChatroomName());
        return ResponseEntity.status(HttpStatus.CREATED).body(chatroom);
    }

    // Alle Chats für User holen
    @GetMapping("/user-chats")
    public ResponseEntity<List<Chatroom>> getAllChatsForUser(@RequestParam String username) {
        logger.info("Hole alle Chats für User '{}'", username);
        List<Chatroom> chats = chatManager.getAllChatsForUser(username);

        return ResponseEntity.ok(chats);
    }

    // Gruppenchat erstellen

    @PostMapping("/create")
    public ResponseEntity<String> createRoom(@RequestBody Map<String, String> payload) {
        String roomName = payload.get("roomName");
        String username = payload.get("username");

        logger.info("Erstelle neuen Gruppenchat mit Name '{}' und Nutzer '{}'", roomName, username);

        if (roomName == null || username == null) {
            logger.warn("Fehlende Parameter: roomName oder username");
            return ResponseEntity.badRequest().body("Missing roomName or username");
        }

        Chatroom room = chatManager.createGroupChat(roomName, List.of(username));
        logger.info("Gruppenchat '{}' erstellt mit ID {}", roomName, room.getId());

        return ResponseEntity.ok("room" + room.getId() + "created");

    }

    @MessageMapping("/chat/{roomName}")
    public void handleMessage(@DestinationVariable String roomName, Message message) {
        logger.info("Empfange Nachricht für Raum '{}': {}: {}", roomName, message.getSender(), message.getContent());
        message.setTimestamp(LocalDateTime.now());

        Chatroom room = chatManager.getRoomByName(roomName);
        if (room != null) {
            room.addMessage(message);
            chatManager.saveChatroom(room);  // Änderungen in DB speichern

            messagingTemplate.convertAndSend("/topic/" + roomName, message);
            logger.info("Nachricht an Raum '{}' gesendet", roomName);
        } else {
            logger.warn("Raum '{}' nicht gefunden. Nachricht nicht gesendet.", roomName);
        }
    }

    @MessageMapping("/direct/{recipientUsername}")
    public void handleDirectMessage(@DestinationVariable String recipientUsername, Message message) {
        logger.info("Direktnachricht an '{}': {}: {}", recipientUsername, message.getSender(), message.getContent());
        message.setTimestamp(LocalDateTime.now());

        // Nachricht nur an den Empfänger schicken
        messagingTemplate.convertAndSendToUser(recipientUsername, "/queue/messages", message);
    }
    // Für Suche
    @GetMapping("/user/chatrooms")
    public ResponseEntity<List<Chatroom>> getUserRooms(@RequestParam String username) {
        logger.info("Hole Chatrooms für User '{}'", username);
        List<Chatroom> rooms = chatManager.getAllChatsForUser(username);
        return ResponseEntity.ok(rooms);
    }
}
