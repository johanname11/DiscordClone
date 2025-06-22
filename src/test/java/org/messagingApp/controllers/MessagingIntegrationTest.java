package org.messagingApp.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.ChatManager;
import org.messagingApp.UserManager;
import org.messagingApp.models.Chatroom;
import org.messagingApp.models.Message;
import org.messagingApp.models.User;
import org.messagingApp.repositories.ChatroomRepository;
import org.messagingApp.repositories.UserRepository;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class MessagingIntegrationTest {

    private UserManager userManager;
    private ChatManager chatManager;

    private UserRepository userRepositoryMock;
    private ChatroomRepository chatroomRepositoryMock;

    private List<Chatroom> savedChatrooms;

    private String uniqueUsername(String base) {
        return base + "-" + UUID.randomUUID();
    }

    @BeforeEach
    void setup() {
        userRepositoryMock = Mockito.mock(UserRepository.class);
        chatroomRepositoryMock = Mockito.mock(ChatroomRepository.class);

        // Für Chatroom-Speicherung Simulation
        savedChatrooms = new ArrayList<>();
        when(chatroomRepositoryMock.findAll()).thenReturn(savedChatrooms);
        when(chatroomRepositoryMock.count()).thenReturn(1L); // Verhindert "testRoom" beim Konstruktor

        doAnswer(invocation -> {
            Chatroom saved = invocation.getArgument(0);
            savedChatrooms.add(saved);
            return saved;
        }).when(chatroomRepositoryMock).save(any(Chatroom.class));

        userManager = new UserManager(userRepositoryMock);
        chatManager = new ChatManager(chatroomRepositoryMock, userManager);
    }

    @Test
    void testFullFlow_UserRegistrationAndChatroomCreation() {
        String aliceName = uniqueUsername("alice");
        String bobName = uniqueUsername("bob");

        User alice = new User(aliceName, "alice@example.com", "pw1");
        User bob = new User(bobName, "bob@example.com", "pw2");

        // Registrierung vorbereiten
        when(userRepositoryMock.findByUsername(aliceName)).thenReturn(Optional.empty());
        when(userRepositoryMock.findByUsername(bobName)).thenReturn(Optional.empty());

        when(userRepositoryMock.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Registrierung
        assertTrue(userManager.registerUser(aliceName, "alice@example.com", "pw1"));
        assertTrue(userManager.registerUser(bobName, "bob@example.com", "pw2"));

        // Nach Registrierung: findByUsername aktualisieren
        when(userRepositoryMock.findByUsername(aliceName)).thenReturn(Optional.of(alice));
        when(userRepositoryMock.findByUsername(bobName)).thenReturn(Optional.of(bob));

        assertNotNull(userManager.getUser(aliceName));
        assertNotNull(userManager.getUser(bobName));

        // Chat erstellen
        Chatroom room = chatManager.createDirectChat(List.of(aliceName, bobName));

        assertNotNull(room);
        assertTrue(room.getUsers().containsAll(List.of(aliceName, bobName)));
        assertTrue(room.getChatroomName().contains(aliceName));
        assertTrue(room.getChatroomName().contains(bobName));

        // Sicherstellen, dass gespeichert wurde
        verify(chatroomRepositoryMock, times(1)).save(any(Chatroom.class));
    }

    @Test
    void testUserRegistrationChatCreationAndMessageSending() {
        String aliceName = uniqueUsername("alice");
        String bobName = uniqueUsername("bob");

        User alice = new User(aliceName, "alice@example.com", "pw1");
        User bob = new User(bobName, "bob@example.com", "pw2");

        // Registrierung vorbereiten
        when(userRepositoryMock.findByUsername(aliceName)).thenReturn(Optional.empty());
        when(userRepositoryMock.findByUsername(bobName)).thenReturn(Optional.empty());

        when(userRepositoryMock.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Registrierung
        assertTrue(userManager.registerUser(aliceName, "alice@example.com", "pw1"));
        assertTrue(userManager.registerUser(bobName, "bob@example.com", "pw2"));

        // Nach Registrierung: findByUsername aktualisieren
        when(userRepositoryMock.findByUsername(aliceName)).thenReturn(Optional.of(alice));
        when(userRepositoryMock.findByUsername(bobName)).thenReturn(Optional.of(bob));

        assertNotNull(userManager.getUser(aliceName));
        assertNotNull(userManager.getUser(bobName));

        // Chatroom erstellen
        Chatroom room = chatManager.createDirectChat(List.of(aliceName, bobName));
        assertNotNull(room);

        // Nachricht erstellen und senden
        Message message = new Message();
        message.setSender(aliceName);
        message.setContent("Hallo Bob, wie geht's?");
        message.setTimestamp(LocalDateTime.now());

        room.addMessage(message); // wichtig: Methode muss Liste initialisieren

        // Speichern
        chatroomRepositoryMock.save(room);

        // Sicherstellen, dass gespeichert wurde
        verify(chatroomRepositoryMock, times(2)).save(any(Chatroom.class)); // 1x bei Chat-Erstellung, 1x bei Nachricht

        // Prüfen, ob Nachricht drin ist
        assertEquals(1, room.getMessages().size());
        Message savedMessage = room.getMessages().get(0);
        assertEquals("Hallo Bob, wie geht's?", savedMessage.getContent());
        assertEquals(aliceName, savedMessage.getSender());
        assertNotNull(savedMessage.getTimestamp());
    }
}
