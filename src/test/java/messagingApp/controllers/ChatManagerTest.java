package messagingApp.controllers;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.ChatManager;
import org.messagingApp.models.Chatroom;

import static org.junit.jupiter.api.Assertions.*;

public class ChatManagerTest {

    ChatManager chatManager;

    // Hilfsmethode zum Zurücksetzen des Singletons für Test-Isolation
    private void resetSingleton() throws Exception {
        Field instance = ChatManager.class.getDeclaredField("instance");
        instance.setAccessible(true);
        instance.set(null, null);
    }

    @BeforeEach
    void setup() throws Exception {
        resetSingleton();
        chatManager = ChatManager.getInstance();
    }

    @Test
    void testSingletonInstanceIsNotNull() {
        assertNotNull(chatManager);
    }

    @Test
    void testCreateDirectChat_newChatCreated() {
        List<String> participants = List.of("alice", "bob");
        Chatroom chatroom = chatManager.createDirectChat(participants);

        assertNotNull(chatroom);
        assertEquals("DM-alice-bob", chatroom.getChatroomName());
        assertTrue(chatroom.getUsers().containsAll(participants));
        assertEquals(2, chatroom.getUsers().size());
    }

    @Test
    void testCreateDirectChat_existingChatReturned() {
        List<String> participants = List.of("testUser1", "testUser2");
        Chatroom first = chatManager.createDirectChat(participants);
        Chatroom second = chatManager.createDirectChat(participants);

        assertSame(first, second, "Das selbe Chatroom-Objekt sollte zurückgegeben werden");
    }

    @Test
    void testCreateDirectChat_participantsDifferentOrder_sameChat() {
        List<String> participants1 = List.of("alice", "bob");
        List<String> participants2 = List.of("bob", "alice");

        Chatroom chat1 = chatManager.createDirectChat(participants1);
        Chatroom chat2 = chatManager.createDirectChat(participants2);

        assertSame(chat1, chat2, "Teilnehmer in anderer Reihenfolge erzeugen den selben Chat");
    }

    @Test
    void testCreateDirectChat_emptyParticipants() {
        List<String> emptyList = List.of();
        Chatroom chatroom = chatManager.createDirectChat(emptyList);

        assertNotNull(chatroom);
        assertTrue(chatroom.getUsers().isEmpty());
    }

    @Test
    void testCreateRoom_createsGroupChat() {
        List<String> users = List.of("alice", "bob", "carol");
        int id = chatManager.createRoom("GroupChat1", users);

        Chatroom room = chatManager.getRoomById(id);
        assertNotNull(room);
        assertEquals("GroupChat1", room.getChatroomName());
        assertTrue(room.getUsers().containsAll(users));
        assertEquals(3, room.getUsers().size());
        assertTrue(room.isGroup());
    }

    @Test
    void testGetRoomById_foundAndNotFound() {
        int id = chatManager.createRoom("TestRoom", List.of("user1"));

        Chatroom room = chatManager.getRoomById(id);
        assertNotNull(room);
        assertEquals("TestRoom", room.getChatroomName());

        Chatroom missing = chatManager.getRoomById(9999L);
        assertNull(missing);
    }

    @Test
    void testGetAllChatsForUser_returnsCorrectChats() {
        chatManager.createRoom("Group1", List.of("userA", "userB"));
        chatManager.createRoom("Group2", List.of("userA", "userC"));
        chatManager.createDirectChat(List.of("userA", "userD"));

        List<Chatroom> userAChats = chatManager.getAllChatsForUser("userA");
        assertEquals(3, userAChats.size());

        List<Chatroom> userBChats = chatManager.getAllChatsForUser("userB");
        assertEquals(1, userBChats.size());

        List<Chatroom> userXChats = chatManager.getAllChatsForUser("nonexistentUser");
        assertTrue(userXChats.isEmpty());
    }

    @Test
    void testGetRoomByName_foundAndNotFound() {
        int id = chatManager.createRoom("MyRoom", List.of("user1"));
        Chatroom room = chatManager.getRoomByName("MyRoom");
        assertNotNull(room);
        assertEquals(id, room.getId());

        Chatroom missing = chatManager.getRoomByName("NoRoom");
        assertNull(missing);
    }
}
