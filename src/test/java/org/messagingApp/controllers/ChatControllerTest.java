package org.messagingApp.controllers;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.ChatManager;
import org.messagingApp.controllers.ChatController;
import org.messagingApp.models.Chatroom;
import org.messagingApp.models.Message;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;

public class ChatControllerTest {

    private ChatController controller;

    @Mock
    private ChatManager chatManager;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new ChatController(chatManager, messagingTemplate);
    }

    @Test
    void testGetMessages_validRoomId_returnsMessages() {
        Chatroom room = new Chatroom("1", "room1", List.of("alice"));  // ID jetzt String
        Message message = new Message("user1", "Hallo");
        room.addMessage(message);

        when(chatManager.getRoomById("1")).thenReturn(room);

        ResponseEntity<?> response = controller.getMessages("1");

        assertEquals(200, response.getStatusCodeValue());
        List<?> messages = (List<?>) response.getBody();
        assertTrue(messages.contains(message));
    }

    @Test
    void testGetMessages_invalidRoomId_returnsBadRequest() {
        when(chatManager.getRoomById("999")).thenReturn(null);

        ResponseEntity<?> response = controller.getMessages("999");

        assertEquals(400, response.getStatusCodeValue());
        assertTrue(((Map<?, ?>) response.getBody()).get("error").toString().contains("Room not found"));
    }

    @Test
    void testCreateDirectChat_createsChatroom() {
        List<String> users = List.of("userA", "userB");
        Chatroom mockRoom = new Chatroom("2", "DM-userA-userB", users);  // ID String
        when(chatManager.createDirectChat(users)).thenReturn(mockRoom);

        Chatroom result = controller.createDirectChat(users);

        assertEquals("DM-userA-userB", result.getChatroomName());
    }

    @Test
    void testGetAllChatsForUser_returnsChatList() {
        Chatroom room1 = new Chatroom("1", "room1", List.of("alice"));
        Chatroom room2 = new Chatroom("2", "room2", List.of("alice", "bob"));
        when(chatManager.getAllChatsForUser("alice")).thenReturn(List.of(room1, room2));

        List<Chatroom> result = controller.getAllChatsForUser("alice");

        assertEquals(2, result.size());
    }

    /*
    @Test
    void testCreateRoom_validData_returnsOk() {
        Map<String, String> payload = Map.of("roomName", "Team", "username", "bob");
        Chatroom mockRoom = new Chatroom("42", "Team", List.of("bob")); // ID String

        when(chatManager.createRoom("Team", List.of("bob"))).thenReturn(mockRoom);

        ResponseEntity<String> response = controller.createRoom(payload);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("42", response.getBody().getId());
        assertEquals("Team", response.getBody().getChatroomName());
        assertTrue(response.getBody().getUsers().contains("bob"));
    }
    */

    @Test
    void testCreateRoom_missingData_returnsBadRequest() {
        ResponseEntity<String> response = controller.createRoom(Map.of("roomName", "Test")); // username fehlt

        assertEquals(400, response.getStatusCodeValue());
        assertTrue(response.getBody().contains("Missing roomName or username"));
    }

    @Test
    void testHandleMessage_validRoom_sendsMessage() {
        String roomName = "devs";
        Chatroom room = new Chatroom("1", roomName, List.of("a"));
        when(chatManager.getRoomByName(roomName)).thenReturn(room);

        Message message = new Message("a", "Hallo");

        controller.handleMessage(roomName, message);

        assertEquals(1, room.getMessages().size());
        verify(messagingTemplate).convertAndSend("/topic/" + roomName, message);
    }

    @Test
    void testHandleMessage_roomNotFound_logsWarning() {
        when(chatManager.getRoomByName("unknown")).thenReturn(null);
        Message msg = new Message("b", "Hallo");

        controller.handleMessage("unknown", msg);

        // keine Nachricht sollte gesendet werden
        // verify(messagingTemplate, never()).convertAndSend(anyString(), any());
    }

    @Test
    void testHandleDirectMessage_sendsToUserQueue() {
        Message msg = new Message("bob", "Hi");

        controller.handleDirectMessage("alice", msg);

        verify(messagingTemplate).convertAndSendToUser(eq("alice"), eq("/queue/messages"), eq(msg));
    }

    @Test
    void testGetUserRooms_returnsCorrectList() {
        Chatroom room = new Chatroom("6", "group", List.of("x"));
        when(chatManager.getAllChatsForUser("x")).thenReturn(List.of(room));

        List<Chatroom> result = controller.getUserRooms("x");

        assertEquals(1, result.size());
        assertEquals("group", result.get(0).getChatroomName());
    }

}
