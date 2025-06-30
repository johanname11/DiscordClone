package org.messagingApp.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.ChatManager;
import org.messagingApp.models.Chatroom;
import org.messagingApp.models.Message;
import org.messagingApp.models.User;
import org.messagingApp.repositories.ChatroomRepository;
import org.messagingApp.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class MongoIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChatroomRepository chatroomRepository;

    @Autowired
    private ChatManager chatManager;

    @BeforeEach
    void cleanup() {
        chatroomRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void testCreateUserCreateDirectChatAndAddMessage() {
        // 1. User anlegen (UserManager fehlt, also direkt UserRepository)
        User alice = new User();
        alice.setUsername("alice");
        alice.setEmail("alice@example.com");
        alice.setPassword("password123");
        userRepository.save(alice);

        User bob = new User();
        bob.setUsername("bob");
        bob.setEmail("bob@example.com");
        bob.setPassword("password456");
        userRepository.save(bob);

        // 2. Direktchat anlegen (über ChatManager)
        Chatroom chatroom = chatManager.createDirectChat(List.of("alice", "bob"));
        assertNotNull(chatroom);
        assertTrue(chatroom.getUsers().containsAll(List.of("alice", "bob")));

        // 3. Nachricht erstellen und hinzufügen
        Message message = new Message();
        message.setSender("alice");
        message.setContent("Hallo Bob, wie geht's?");
        message.setTimestamp(LocalDateTime.now());

        // Chatroom holen, Nachricht hinzufügen, speichern
        Chatroom roomFromDb = chatManager.getRoomByName(chatroom.getChatroomName());
        assertNotNull(roomFromDb);

        roomFromDb.addMessage(message);  // Methode addMessage vorhanden im Modell, oder manuell Liste adden
        chatroomRepository.save(roomFromDb); // Speichern

        // 4. Verifizieren
        Optional<Chatroom> chatroomOpt = chatroomRepository.findById(roomFromDb.getId());
        assertTrue(chatroomOpt.isPresent());

        Chatroom savedRoom = chatroomOpt.get();
        assertFalse(savedRoom.getMessages().isEmpty());

        Message savedMessage = savedRoom.getMessages().get(0);
        assertEquals("alice", savedMessage.getSender());
        assertEquals("Hallo Bob, wie geht's?", savedMessage.getContent());
        assertNotNull(savedMessage.getTimestamp());
    }
}
