package messagingApp.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.ChatManager;
import org.messagingApp.UserManager;
import org.messagingApp.models.UserService;
import org.messagingApp.models.Chatroom;
import org.messagingApp.models.User;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MessagingIntegrationTest {

    private UserService userService;
    private ChatManager chatManager;

    @BeforeEach
    void setup() {
        // Für echte Integrationstests nutzen wir die Singleton-Instanzen
        userService = new UserService();
        chatManager = ChatManager.getInstance();

        // Reset für wiederholte Tests (nur im Testcode!)
        resetUserManager();
        resetChatManager();
    }

    void resetUserManager() {
        var users = UserManager.getInstance().getUsers();
        users.clear();  // Vorsicht: Singleton-Map direkt manipuliert!
    }

    void resetChatManager() {
        // Zugriff auf interne Liste per Reflection oder eigenen Reset-Methode, z. B.:
        // Optional: Methode im ChatManager hinzufügen: `public void clearChatrooms()`
    }

    @Test
    void testFullFlow_UserRegistrationAndChatroomCreation() {
        // Step 1: Benutzer registrieren
        boolean reg1 = userService.registerUser("alice", "alice@example.com", "pw1");
        boolean reg2 = userService.registerUser("bob", "bob@example.com", "pw2");

        assertTrue(reg1, "Alice sollte erfolgreich registriert werden");
        assertTrue(reg2, "Bob sollte erfolgreich registriert werden");

        User alice = UserManager.getInstance().getUser("alice");
        User bob = UserManager.getInstance().getUser("bob");

        assertNotNull(alice, "Benutzer Alice sollte existieren");
        assertNotNull(bob, "Benutzer Bob sollte existieren");

        // Step 2: Direct Chat zwischen Alice und Bob erstellen
        Chatroom room = chatManager.createDirectChat(List.of("alice", "bob"));

        assertNotNull(room, "Chatroom sollte erstellt werden");
        assertEquals("DM-alice-bob", room.getChatroomName(), "Chatroom-Name sollte korrekt sein");
        assertTrue(room.getUsers().contains("alice"));
        assertTrue(room.getUsers().contains("bob"));

        // Step 3: Alle Chats von Alice abfragen
        List<Chatroom> aliceChats = chatManager.getAllChatsForUser("alice");
        assertEquals(1, aliceChats.size(), "Alice sollte einen Chat haben");
        assertEquals(room.getId(), aliceChats.get(0).getId(), "Chat-ID sollte übereinstimmen");
    }}