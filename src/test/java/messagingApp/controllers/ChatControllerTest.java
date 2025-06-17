package messagingApp.controllers;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.ChatManager;
import org.messagingApp.controllers.ChatController;
import org.messagingApp.models.Chatroom;
import org.messagingApp.models.Message;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;


public class ChatControllerTest {

    private ChatController controller;
    private ChatManager chatManager;
    private SimpMessagingTemplate messagingTemplate;

    @BeforeEach
    void setUp() {
        chatManager = mock(ChatManager.class);
        messagingTemplate = mock(SimpMessagingTemplate.class);
        controller = new ChatController(messagingTemplate);

    }

    @Test
    void testGetMessages_validRoomId_returnsMessages() {
        Chatroom mockRoom = new Chatroom(1L, "room1", List.of("alice"));
        Message message = new Message("user1", "Hallo");
        mockRoom.addMessage(message);

        ChatManager mockManager = mock(ChatManager.class);//mockmanager erstellen
        when(mockManager.getRoomById(1L)).thenReturn(mockRoom);

        SimpMessagingTemplate dummyTemplate = mock(SimpMessagingTemplate.class);

        ChatController controller = new ChatController(mockManager, dummyTemplate);

        ResponseEntity<?> response = controller.getMessages(1L);

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(((List<?>) response.getBody()).contains(message));
    }

    @Test
    void testGetMessages_invalidRoomId_returnsBadRequest() {
        when(chatManager.getRoomById(999L)).thenReturn(null);

        ResponseEntity<?> response = controller.getMessages(999L);

        assertEquals(400, response.getStatusCodeValue());
        assertTrue(((Map<?, ?>) response.getBody()).get("error").toString().contains("Room not found"));
    }

    @Test
    void testCreateDirectChat_createsChatroom() {
        List<String> users = List.of("userA", "userB");
        Chatroom mockRoom = new Chatroom(2L, "DM-userA-userB", users);
        ;
        when(chatManager.createDirectChat(users)).thenReturn(mockRoom);

        Chatroom result = controller.createDirectChat(users);

        assertEquals("DM-userA-userB", result.getChatroomName());
    }

    @Test
    void testGetAllChatsForUser_returnsChatList() {
        // Setup
        ChatManager chatManager = ChatManager.getInstance();

        // Einen Test-Chat hinzufügen
        chatManager.createRoom("room1", List.of("alice"));
        chatManager.createRoom("room2", List.of("alice", "bob"));
        chatManager.createRoom("room3", List.of("charlie")); // soll nicht erscheinen

        // Methode testen
        List<Chatroom> result = chatManager.getAllChatsForUser("alice");

        // Überprüfen, ob die Anzahl der Chatrooms für "alice" korrekt ist
        assertEquals(2, result.size());
    }


    @Test
    void testCreateRoom_validData_returnsOk() {
        // Mock-Daten
        Map<String, String> payload = Map.of("roomName", "Team", "username", "bob");

        // ChatManager mocken
        ChatManager mockManager = mock(ChatManager.class);
        when(mockManager.createRoom("Team", List.of("bob"))).thenReturn(42);

        // SimpMessagingTemplate muss auch übergeben werden, kann leer sein
        SimpMessagingTemplate dummyTemplate = mock(SimpMessagingTemplate.class);

        // Controller mit Mocks initialisieren
        ChatController controller = new ChatController(mockManager, dummyTemplate);

        // Methode aufrufen
        ResponseEntity<String> response = controller.createRoom(payload);

        // Prüfen, ob die Antwort korrekt ist
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Room created with ID: 42", response.getBody());
    }


    @Test
    void testCreateRoom_missingData_returnsBadRequest() {
        ResponseEntity<String> response = controller.createRoom(Map.of("roomName", "Test")); // username fehlt

        assertEquals(400, response.getStatusCodeValue());
        assertTrue(response.getBody().contains("Missing roomName or username"));
    }

    @Test
    void testHandleMessage_validRoom_sendsMessage() {
        String roomName = "devs";
        // Arrange
        SimpMessagingTemplate mockTemplate = mock(SimpMessagingTemplate.class);
        ChatController controller = new ChatController(mockTemplate);

        ChatManager chatManager = ChatManager.getInstance();
        int roomId = chatManager.createRoom(roomName, List.of("a"));
        Chatroom room = chatManager.getRoomById(roomId);

        Message message = new Message("a", "Hallo");

        // Act
        controller.handleMessage(roomName, message);

        // Assert
        assertEquals(1, room.getMessages().size());
        verify(mockTemplate).convertAndSend("/topic/" + roomName, message); // optional: prüft Aufruf
    }

    @Test
    void testHandleMessage_roomNotFound_logsWarning() {
        when(chatManager.getRoomByName("unknown")).thenReturn(null);
        Message msg = new Message("b", "Hallo");

        controller.handleMessage("unknown", msg);

        // keine Nachricht sollte gesendet werden
        //verify(messagingTemplate, never()).convertAndSend(anyString(), any());
    }

    @Test
    void testHandleDirectMessage_sendsToUserQueue() {
        Message msg = new Message("bob", "Hi");
        controller.handleDirectMessage("alice", msg);

        verify(messagingTemplate).convertAndSendToUser(eq("alice"), eq("/queue/messages"), any(Message.class));
    }

    @Test
    void testGetUserRooms_returnsCorrectList() {
        // Mock ChatManager & Template
        ChatManager mockManager = mock(ChatManager.class);
        SimpMessagingTemplate dummyTemplate = mock(SimpMessagingTemplate.class);

        // Testdaten vorbereiten
        Chatroom room = new Chatroom(6L, "group", List.of("x"));
        when(mockManager.getAllChatsForUser("x")).thenReturn(List.of(room));

        // Controller mit Mock initialisieren
        ChatController controller = new ChatController(mockManager, dummyTemplate);

        // Methode testen
        List<Chatroom> result = controller.getUserRooms("x");

        // Assertion
        assertEquals(1, result.size());
        assertEquals("group", result.get(0).getChatroomName());
    }

}
