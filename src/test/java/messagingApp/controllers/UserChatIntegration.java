package messagingApp.controllers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.ChatManager;
import org.messagingApp.UserManager;
import org.messagingApp.models.Chatroom;
import org.messagingApp.models.User;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UserChatIntegration {

    private UserManager userManager;
    private ChatManager chatManager;

    @BeforeEach
    void setup() throws Exception {
        // Singleton zurücksetzen – nur nötig, wenn du mehrfach startest oder mocks testest
        resetSingleton(UserManager.class, "instance");
        resetSingleton(ChatManager.class, "instance");

        userManager = UserManager.getInstance();
        chatManager = ChatManager.getInstance();
    }

    @Test
    void testRegisterUserAndCreateChatroom() {
        // 1. User registrieren
        boolean success = userManager.registerUser("alice", "alice@example.com", "password123");
        assertTrue(success, "Benutzerregistrierung sollte erfolgreich sein.");

        User alice = userManager.getUser("alice");
        assertNotNull(alice, "Registrierter Benutzer sollte abrufbar sein.");

        // 2. Chatroom erstellen mit anderem Test-User
        Chatroom chatroom = chatManager.createDirectChat(List.of("alice", "testUser1"));
        assertNotNull(chatroom, "Chatroom sollte erstellt werden.");
        assertTrue(chatroom.getUsers().contains("alice"), "Chatroom sollte 'alice' enthalten.");
        assertTrue(chatroom.getUsers().contains("testUser1"), "Chatroom sollte 'testUser1' enthalten.");
    }

    // Utility-Methode zum Zurücksetzen von Singletons
    private void resetSingleton(Class<?> clazz, String fieldName) throws Exception {
        var field = clazz.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(null, null);
    }

    @Test
    void testGetAllChatsForUser() {
        userManager.registerUser("nina", "nina@example.com", "pw");
        userManager.registerUser("lara", "lara@example.com", "pw");
        userManager.registerUser("tim", "tim@example.com", "pw");

        chatManager.createRoom("project", List.of("nina", "lara"));
        chatManager.createRoom("fun", List.of("nina", "tim"));

        List<Chatroom> chats = chatManager.getAllChatsForUser("nina");

        assertEquals(2, chats.size());
        assertTrue(chats.stream().anyMatch(room -> room.getChatroomName().equals("project")));
        assertTrue(chats.stream().anyMatch(room -> room.getChatroomName().equals("fun")));
    }

    @Test
    void testGetRoomByNameExists() {
        chatManager.createRoom("testgruppe", List.of("testUser1"));
        Chatroom found = chatManager.getRoomByName("testgruppe");
        assertNotNull(found);
        assertEquals("testgruppe", found.getChatroomName());
    }

    @Test
    void testGetRoomByNameNotFound() {
        Chatroom notFound = chatManager.getRoomByName("unbekannt");
        assertNull(notFound);
    }

    @Test
    void testGetUserValidAndInvalid() {
        userManager.registerUser("bob", "bob@example.com", "pw");

        User found = userManager.getUser("bob");
        assertNotNull(found);
        assertEquals("bob", found.getUsername());

        User notFound = userManager.getUser("ghost");
        assertNull(notFound);
    }


}


