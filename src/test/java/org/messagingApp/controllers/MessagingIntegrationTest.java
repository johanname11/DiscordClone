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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class MessagingIntegrationTest {

    private UserManager userManager;
    private ChatManager chatManager;

    private UserRepository userRepositoryMock;
    private ChatroomRepository chatroomRepositoryMock;
    private PasswordEncoder passwordEncoderMock;

    private List<Chatroom> savedChatrooms;

    private String uniqueUsername(String base) {
        return base + "-" + UUID.randomUUID();
    }

    @BeforeEach
    void setup() {
        userRepositoryMock       = mock(UserRepository.class);
        chatroomRepositoryMock   = mock(ChatroomRepository.class);
        passwordEncoderMock      = mock(PasswordEncoder.class);

        // Make encode(...) just return the raw password
        when(passwordEncoderMock.encode(anyString()))
                .thenAnswer(inv -> inv.getArgument(0));

        // Prevent the "testRoom" creation in ChatManager ctor
        when(chatroomRepositoryMock.count()).thenReturn(1L);

        // Backing list for saved rooms
        savedChatrooms = new ArrayList<>();
        when(chatroomRepositoryMock.findAll())
                .thenAnswer(inv -> new ArrayList<>(savedChatrooms));
        doAnswer(inv -> {
            Chatroom room = inv.getArgument(0);
            savedChatrooms.add(room);
            return room;
        }).when(chatroomRepositoryMock).save(any(Chatroom.class));

        // Real managers with mocks wired in
        userManager = new UserManager(passwordEncoderMock, userRepositoryMock);
        chatManager = new ChatManager(chatroomRepositoryMock, userManager);
    }

    @Test
    void testFullFlow_UserRegistrationAndChatroomCreation() {
        String aliceName = uniqueUsername("alice");
        String bobName   = uniqueUsername("bob");

        // Before registering, no user exists
        when(userRepositoryMock.findByUsername(aliceName))
                .thenReturn(Optional.empty());
        when(userRepositoryMock.findByUsername(bobName))
                .thenReturn(Optional.empty());

        // Saving returns the same user
        when(userRepositoryMock.save(any(User.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // Register two users
        assertTrue(userManager.registerUser(aliceName, "a@ex.com", "pw1"));
        assertTrue(userManager.registerUser(bobName,   "b@ex.com", "pw2"));

        // After registration, stub them as present
        User alice = new User(aliceName, "a@ex.com", "pw1");
        User bob   = new User(bobName,   "b@ex.com", "pw2");
        when(userRepositoryMock.findByUsername(aliceName))
                .thenReturn(Optional.of(alice));
        when(userRepositoryMock.findByUsername(bobName))
                .thenReturn(Optional.of(bob));

        // Confirm getUser()
        assertNotNull(userManager.getUser(aliceName));
        assertNotNull(userManager.getUser(bobName));

        // Create or fetch direct chat
        Chatroom room = chatManager.createDirectChat(List.of(aliceName, bobName));
        assertNotNull(room);
        assertTrue(room.getUsers().containsAll(List.of(aliceName, bobName)));
        assertTrue(room.getChatroomName().contains(aliceName));
        assertTrue(room.getChatroomName().contains(bobName));

        // Exactly one save -> chatroom creation
        verify(chatroomRepositoryMock, times(1)).save(any(Chatroom.class));
    }

    @Test
    void testUserRegistrationChatCreationAndMessageSending() {
        String aliceName = uniqueUsername("alice");
        String bobName   = uniqueUsername("bob");

        // Same stubs for registration
        when(userRepositoryMock.findByUsername(aliceName))
                .thenReturn(Optional.empty());
        when(userRepositoryMock.findByUsername(bobName))
                .thenReturn(Optional.empty());
        when(userRepositoryMock.save(any(User.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // Register
        assertTrue(userManager.registerUser(aliceName, "a@ex.com", "pw1"));
        assertTrue(userManager.registerUser(bobName,   "b@ex.com", "pw2"));

        // Stub present after register
        User alice = new User(aliceName, "a@ex.com", "pw1");
        User bob   = new User(bobName,   "b@ex.com", "pw2");
        when(userRepositoryMock.findByUsername(aliceName))
                .thenReturn(Optional.of(alice));
        when(userRepositoryMock.findByUsername(bobName))
                .thenReturn(Optional.of(bob));

        // Create chatroom
        Chatroom room = chatManager.createDirectChat(List.of(aliceName, bobName));
        assertNotNull(room);

        // Build and add message
        Message message = new Message();
        message.setSender(aliceName);
        message.setContent("Hallo Bob, wie geht's?");
        message.setTimestamp(LocalDateTime.now());
        room.addMessage(message);

        // Save updated room a second time
        chatroomRepositoryMock.save(room);

        // Two saves: one for creation, one for message
        verify(chatroomRepositoryMock, times(2)).save(any(Chatroom.class));

        // Verify the message stuck
        assertEquals(1, room.getMessages().size());
        Message saved = room.getMessages().get(0);
        assertEquals("Hallo Bob, wie geht's?", saved.getContent());
        assertEquals(aliceName, saved.getSender());
        assertNotNull(saved.getTimestamp());
    }
}
