package org.messagingApp.controllers;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.ChatManager;
import org.messagingApp.controllers.ChatController;
import org.messagingApp.exceptions.InvalidInputException;
import org.messagingApp.exceptions.RoomNotFoundException;
import org.messagingApp.models.Chatroom;
import org.messagingApp.models.Message;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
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
        // Note the correct ordering of parameters
        controller = new ChatController(messagingTemplate, chatManager);
    }

    @Test
    void testGetMessages_validRoomId_returnsMessages() {
        Chatroom room = new Chatroom("1", "room1", List.of("alice"));
        Message message = new Message("user1", "Hallo");
        room.addMessage(message);

        when(chatManager.getRoomById("1")).thenReturn(room);

        ResponseEntity<?> response = controller.getMessages("1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<Message> messages = (List<Message>) response.getBody();
        assertNotNull(messages);
        assertTrue(messages.contains(message));
    }

    @Test
    void testGetMessages_invalidRoomId_throwsNotFound() {
        when(chatManager.getRoomById("999")).thenReturn(null);

        assertThrows(RoomNotFoundException.class, () -> controller.getMessages("999"));
    }

    @Test
    void testCreateDirectChat_createsChatroom() {
        List<String> users = List.of("userA", "userB");
        Chatroom mockRoom = new Chatroom("2", "DM-userA-userB", users);
        when(chatManager.createDirectChat(users)).thenReturn(mockRoom);

        ResponseEntity<Chatroom> response = controller.createDirectChat(users);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Chatroom result = response.getBody();
        assertNotNull(result);
        assertEquals("DM-userA-userB", result.getChatroomName());
    }

    @Test
    void testGetAllChatsForUser_returnsChatList() {
        Chatroom room1 = new Chatroom("1", "room1", List.of("alice"));
        Chatroom room2 = new Chatroom("2", "room2", List.of("alice", "bob"));
        when(chatManager.getAllChatsForUser("alice")).thenReturn(List.of(room1, room2));

        ResponseEntity<List<Chatroom>> response = controller.getAllChatsForUser("alice");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<Chatroom> result = response.getBody();
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void testCreateRoom_missingData_throwsInvalidInput() {
        // payload missing "username"
        Map<String,String> bad = Map.of("roomName","Test");
        assertThrows(InvalidInputException.class, () -> controller.createRoom(bad));
    }

    @Test
    void testHandleMessage_validRoom_sendsMessage() {
        String roomName = "devs";
        Chatroom room = new Chatroom("1", roomName, List.of("a"));
        when(chatManager.getRoomByName(roomName)).thenReturn(room);

        Message message = new Message("a", "Hallo");
        controller.handleMessage(roomName, message);

        // message added and sent to topic
        assertEquals(1, room.getMessages().size());
        verify(messagingTemplate).convertAndSend("/topic/" + roomName, message);
    }

    @Test
    void testHandleMessage_roomNotFound_throws() {
        when(chatManager.getRoomByName("unknown")).thenReturn(null);
        Message msg = new Message("b", "Hallo");

        assertThrows(RoomNotFoundException.class,
                () -> controller.handleMessage("unknown", msg));
    }

    @Test
    void testHandleDirectMessage_sendsToUserQueue() {
        Message msg = new Message("bob", "Hi");

        controller.handleDirectMessage("alice", msg);

        verify(messagingTemplate)
                .convertAndSendToUser(eq("alice"), eq("/queue/messages"), eq(msg));
    }

    @Test
    void testGetUserRooms_returnsCorrectList() {
        Chatroom room = new Chatroom("6", "group", List.of("x"));
        when(chatManager.getAllChatsForUser("x")).thenReturn(List.of(room));

        ResponseEntity<List<Chatroom>> response = controller.getUserRooms("x");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<Chatroom> result = response.getBody();
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("group", result.get(0).getChatroomName());
    }
}
