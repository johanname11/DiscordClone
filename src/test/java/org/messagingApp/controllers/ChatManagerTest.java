package org.messagingApp.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.ChatManager;
import org.messagingApp.UserManager;
import org.messagingApp.models.Chatroom;
import org.messagingApp.repositories.ChatroomRepository;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ChatManagerTest {

    private ChatroomRepository chatroomRepository;
    private UserManager userManager;
    private ChatManager chatManager;

    @BeforeEach
    void setup() {
        chatroomRepository = mock(ChatroomRepository.class);
        userManager = mock(UserManager.class);

        // Prevent test-room creation in constructor
        when(chatroomRepository.count()).thenReturn(1L);

        // Allow all users to “exist” for direct-chat tests
        when(userManager.userExists(anyString())).thenReturn(true);

        chatManager = new ChatManager(chatroomRepository, userManager);
    }

    @Test
    void testCreateDirectChat_returnsExistingChat_ifPresent() {
        List<String> participants = List.of("alice", "bob");
        Chatroom existing = new Chatroom("1", "DM-alice-bob", participants);

        when(chatroomRepository.findAll()).thenReturn(List.of(existing));

        Chatroom result = chatManager.createDirectChat(participants);

        assertEquals("DM-alice-bob", result.getChatroomName());
        // Should not save since it already exists
        verify(chatroomRepository, never()).save(any());
    }

    @Test
    void testCreateDirectChat_createsNewChat_ifNoneExists() {
        List<String> participants = List.of("alice", "charlie");
        when(chatroomRepository.findAll()).thenReturn(new ArrayList<>());

        Chatroom result = chatManager.createDirectChat(participants);

        assertNotNull(result);
        assertTrue(result.getChatroomName().startsWith("DM-"));
        assertEquals(participants, result.getUsers());
        // Should persist the new room
        verify(chatroomRepository, times(1)).save(any(Chatroom.class));
    }

    @Test
    void testCreateGroupChat_generatesChatWithCorrectNameAndUsers() {
        List<String> users = List.of("alice", "bob");

        Chatroom result = chatManager.createGroupChat("group1", users);

        assertNotNull(result.getId(), "Generated ID should not be null");
        assertFalse(result.getId().isBlank(), "Generated ID should not be blank");
        assertEquals("group1", result.getChatroomName());
        assertEquals(users, result.getUsers());
        verify(chatroomRepository).save(any(Chatroom.class));
    }

    @Test
    void testGetRoomById_returnsCorrectRoom() {
        Chatroom room = new Chatroom("2", "room2", List.of("alice"));
        when(chatroomRepository.findByChatroomId("2")).thenReturn(Optional.of(room));

        Chatroom result = chatManager.getRoomById("2");

        assertNotNull(result);
        assertEquals("room2", result.getChatroomName());
    }

    @Test
    void testGetRoomById_returnsNull_ifNotFound() {
        when(chatroomRepository.findByChatroomId("5")).thenReturn(Optional.empty());

        Chatroom result = chatManager.getRoomById("5");

        assertNull(result);
    }

    @Test
    void testGetRoomByName_returnsCorrectRoom() {
        Chatroom room = new Chatroom("3", "room3", List.of("bob"));
        when(chatroomRepository.findByChatroomName("room3")).thenReturn(Optional.of(room));

        Chatroom result = chatManager.getRoomByName("room3");

        assertNotNull(result);
        assertEquals("3", result.getId());
    }

    @Test
    void testGetRoomByName_returnsNull_ifNotFound() {
        when(chatroomRepository.findByChatroomName("nope")).thenReturn(Optional.empty());

        Chatroom result = chatManager.getRoomByName("nope");

        assertNull(result);
    }

    @Test
    void testGetAllChatsForUser_returnsMatchingRooms() {
        Chatroom r1 = new Chatroom("1", "a", List.of("alice", "bob"));
        Chatroom r2 = new Chatroom("2", "b", List.of("bob", "charlie"));
        Chatroom r3 = new Chatroom("3", "c", List.of("alice"));

        when(chatroomRepository.findAll()).thenReturn(List.of(r1, r2, r3));

        List<Chatroom> result = chatManager.getAllChatsForUser("bob");

        assertEquals(2, result.size());
        assertTrue(result.contains(r1));
        assertTrue(result.contains(r2));
    }

    @Test
    void testDeleteRoom_delegatesToRepository() {
        doNothing().when(chatroomRepository).deleteByChatroomId("42");

        chatManager.deleteRoom("42");

        verify(chatroomRepository, times(1)).deleteByChatroomId("42");
    }
}
