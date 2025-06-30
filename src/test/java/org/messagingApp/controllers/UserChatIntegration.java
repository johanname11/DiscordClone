package org.messagingApp.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.messagingApp.ChatManager;
import org.messagingApp.UserManager;
import org.messagingApp.models.Chatroom;
import org.messagingApp.models.Message;
import org.messagingApp.models.User;
import org.messagingApp.repositories.ChatroomRepository;
import org.messagingApp.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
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
    void testRegisterUsersCreateChatroomAndSendMessage() {
        // Registrierung
        assertTrue(userManager.registerUser("alice", "alice@example.com", "pw123"));
        assertTrue(userManager.registerUser("bob", "bob@example.com", "pw456"));

        // Prüfung ob gespeichert
        User alice = userManager.getUser("alice");
        User bob = userManager.getUser("bob");

        assertNotNull(alice);
        assertNotNull(bob);
        assertEquals("alice", alice.getUsername());
        assertEquals("bob", bob.getUsername());

        // Chatroom erstellen
        Chatroom chatroom = chatManager.createDirectChat(List.of("alice", "bob"));
        assertNotNull(chatroom);
        assertTrue(chatroom.getUsers().contains("alice"));
        assertTrue(chatroom.getUsers().contains("bob"));

        // Nachricht hinzufügen
        Message message = new Message("alice", "Hey Bob! Das ist eine Testnachricht.");
        chatroom.addMessage(message);

        // Chatroom mit Nachricht speichern
        chatroomRepository.save(chatroom);

        // Aus DB laden und prüfen
        Optional<Chatroom> loadedRoomOpt = chatroomRepository.findByChatroomName(chatroom.getChatroomName());
        assertTrue(loadedRoomOpt.isPresent());

        Chatroom loadedRoom = loadedRoomOpt.get();
        assertEquals(1, loadedRoom.getMessages().size());

        Message savedMsg = loadedRoom.getMessages().get(0);
        assertEquals("alice", savedMsg.getSender());
        assertEquals("Hey Bob! Das ist eine Testnachricht.", savedMsg.getContent());
        assertNotNull(savedMsg.getTimestamp());
    }

    @Test
    void testRegisterDuplicateUsernameFails() {
        boolean first = userManager.registerUser("bob", "bob@example.com", "pw");
        boolean second = userManager.registerUser("bob", "bob2@example.com", "pw2");

        assertTrue(first);
        assertFalse(second, "Zweite Registrierung mit gleichem Benutzernamen sollte fehlschlagen.");
    }


    @Test
    public void testCreateDirectChatWithInvalidUser() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                chatManager.createDirectChat(List.of("carol", "notExists"))
        );
        assertEquals("User does not exist: carol", exception.getMessage());
    }





    // 🔴 Edge Case 4: Leerer Benutzername
    @Test
    void testRegisterUserWithEmptyUsernameFails() {
        boolean result = userManager.registerUser("", "empty@example.com", "pw");
        assertFalse(result, "Leerer Benutzername sollte nicht erlaubt sein.");
    }



    // 🔴 Edge Case 6: Benutzer holen, der nicht existiert
    @Test
    void testGetNonexistentUserReturnsNull() {
        User ghost = userManager.getUser("doesNotExist");
        assertNull(ghost);
    }

    // Weitere Tests analog...
}
