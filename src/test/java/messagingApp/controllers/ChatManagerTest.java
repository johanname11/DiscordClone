package messagingApp.controllers;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.ChatManager;
import org.mockito.ArgumentCaptor;
import org.messagingApp.models.Chatroom;
import org.messagingApp.repositories.ChatroomRepository;
import org.messagingApp.repositories.UserRepository;

public class ChatManagerTest {

    private ChatroomRepository chatroomRepository;
    private UserRepository userRepository;
    private ChatManager chatManager;

    @BeforeEach
    void setup() {
        chatroomRepository = mock(ChatroomRepository.class);
        userRepository = mock(UserRepository.class);

        // Singleton zurücksetzen (wenn nötig, sonst instanziiere ChatManager neu)
        // Angenommen ChatManager speichert die Instanz statisch, hier per Reflection zurücksetzen:
        // Oder einfach neu starten bei jedem Test
        // Für Testzwecke besser keine Singletons, oder Testklasse neu starten

        // Mock chatroomRepository.count() zu 0, damit Test-Chatroom hinzugefügt wird
        when(chatroomRepository.count()).thenReturn(0L);

        // Mock chatroomRepository.save so, dass es das Objekt zurückgibt
        when(chatroomRepository.save(any(Chatroom.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        chatManager = ChatManager.getInstance(chatroomRepository, userRepository);
    }

    @Test
    void testCreateDirectChat_returnsExistingChat_ifPresent() {
        List<String> participants = List.of("alice", "bob");

        Chatroom existingChat = new Chatroom(1L, "DM-alice-bob", participants);

        // Mock findAll mit einem Chatroom, der genau diese Teilnehmer hat
        when(chatroomRepository.findAll()).thenReturn(List.of(existingChat));

        Chatroom result = chatManager.createDirectChat(participants);

        // Es soll der bestehende Chat zurückgegeben werden, nicht neu erstellt
        assertEquals(existingChat.getChatroomName(), result.getChatroomName());
        verify(chatroomRepository, never()).save(any());
    }

    @Test
    void testCreateDirectChat_createsNewChat_ifNoneExists() {
        List<String> participants = List.of("alice", "charlie");

        // Mock findAll mit leerer Liste
        when(chatroomRepository.findAll()).thenReturn(new ArrayList<>());

        Chatroom result = chatManager.createDirectChat(participants);

        assertNotNull(result);
        assertTrue(result.getChatroomName().startsWith("DM-"));
        assertEquals(participants, result.getUsers());
        verify(chatroomRepository, times(1)).save(any(Chatroom.class));
    }

    @Test
    void testCreateRoom_createsGroupChatAndReturnsId() {
        String roomName = "groupChat";
        List<String> users = List.of("alice", "bob");

        int id = chatManager.createRoom(roomName, users);

        assertTrue(id >= 0);

        // Prüfe, ob save mit Chatroom aufgerufen wurde mit korrekten Daten
        ArgumentCaptor<Chatroom> captor = ArgumentCaptor.forClass(Chatroom.class);
        verify(chatroomRepository).save(captor.capture());
        Chatroom savedRoom = captor.getValue();

        assertEquals(roomName, savedRoom.getChatroomName());
        assertEquals(users, savedRoom.getUsers());
    }

    @Test
    void testGetRoomById_returnsRoom() {
        Chatroom room = new Chatroom(2L, "room2", List.of("alice"));

        when(chatroomRepository.findByChatroomId(2L)).thenReturn(Optional.of(room));

        Chatroom result = chatManager.getRoomById(2L);

        assertNotNull(result);
        assertEquals("room2", result.getChatroomName());
    }

    @Test
    void testGetRoomById_returnsNullIfNotFound() {
        when(chatroomRepository.findByChatroomId(5L)).thenReturn(Optional.empty());

        Chatroom result = chatManager.getRoomById(5L);

        assertNull(result);
    }

    @Test
    void testGetRoomByName_returnsRoom() {
        Chatroom room = new Chatroom(3L, "myRoom", List.of("bob"));

        when(chatroomRepository.findByChatroomName("myRoom")).thenReturn(Optional.of(room));

        Chatroom result = chatManager.getRoomByName("myRoom");

        assertNotNull(result);
        assertEquals(3L, result.getId());
    }

    @Test
    void testGetRoomByName_returnsNullIfNotFound() {
        when(chatroomRepository.findByChatroomName("unknown")).thenReturn(Optional.empty());

        Chatroom result = chatManager.getRoomByName("unknown");

        assertNull(result);
    }

    @Test
    void testGetAllChatsForUser_returnsCorrectRooms() {
        Chatroom room1 = new Chatroom(1L, "chat1", List.of("alice", "bob"));
        Chatroom room2 = new Chatroom(2L, "chat2", List.of("bob", "charlie"));
        Chatroom room3 = new Chatroom(3L, "chat3", List.of("alice"));

        when(chatroomRepository.findAll()).thenReturn(List.of(room1, room2, room3));

        List<Chatroom> result = chatManager.getAllChatsForUser("bob");

        assertEquals(2, result.size());
        assertTrue(result.contains(room1));
        assertTrue(result.contains(room2));
    }

    @Test
    void testDeleteRoom_callsRepositoryDelete() {
        long roomId = 42L;

        doNothing().when(chatroomRepository).deleteByChatroomId(roomId);

        chatManager.deleteRoom(roomId);

        verify(chatroomRepository, times(1)).deleteByChatroomId(roomId);
    }
}
