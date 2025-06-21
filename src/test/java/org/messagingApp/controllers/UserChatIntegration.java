package org.messagingApp.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.messagingApp.ChatManager;
import org.messagingApp.UserManager;
import org.messagingApp.models.Chatroom;
import org.messagingApp.models.User;
import org.messagingApp.repositories.ChatroomRepository;
import org.messagingApp.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional  // Rollback nach jedem Test
public class UserChatIntegration {

    @Autowired
    private UserManager userManager;

    @Autowired
    private ChatManager chatManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChatroomRepository chatroomRepository;

    @BeforeEach
    void setup() {
        // Cleanup falls nötig, z.B. alle User/Chatrooms löschen
        chatroomRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void testRegisterUserAndCreateChatroom() {
        // Registrieren
        boolean success = userManager.registerUser("alice", "alice@example.com", "password123");
        assertTrue(success);

        User alice = userManager.getUser("alice");
        assertNotNull(alice);
        assertEquals("alice", alice.getUsername());

        // Chatroom erstellen
        Chatroom chatroom = chatManager.createDirectChat(List.of("alice", "testUser1"));
        assertNotNull(chatroom);
        assertTrue(chatroom.getUsers().contains("alice"));
        assertTrue(chatroom.getUsers().contains("testUser1"));

        // Chatroom auch im Repository vorhanden?
        Optional<Chatroom> found = chatroomRepository.findByChatroomName(chatroom.getChatroomName());
        assertTrue(found.isPresent());
    }

    // Weitere Tests analog...
}
