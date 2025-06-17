package messagingApp.controllers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.ChatManager;
import org.messagingApp.UserManager;
import org.messagingApp.models.Chatroom;
import org.messagingApp.models.User;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
public class UserGroupChatIntegration {

    private UserManager userManager;
    private ChatManager chatManager;

    @BeforeEach
    void setup() throws Exception {
        resetSingleton(UserManager.class, "instance");
        resetSingleton(ChatManager.class, "instance");

        userManager = UserManager.getInstance();
        chatManager = ChatManager.getInstance();
    }

    @Test
    void testGroupChatWithMultipleRegisteredUsers() {
        // 1. Mehrere User registrieren
        assertTrue(userManager.registerUser("bob", "bob@mail.com", "pass1"));
        assertTrue(userManager.registerUser("carol", "carol@mail.com", "pass2"));
        assertTrue(userManager.registerUser("dave", "dave@mail.com", "pass3"));

        // 2. Alle User existieren jetzt im UserManager
        assertNotNull(userManager.getUser("bob"));
        assertNotNull(userManager.getUser("carol"));
        assertNotNull(userManager.getUser("dave"));

        // 3. Erstelle Gruppenchat
        int chatroomId = chatManager.createRoom("DevTeam", List.of("bob", "carol", "dave"));
        Chatroom chatroom = chatManager.getRoomById(chatroomId);

        assertNotNull(chatroom, "Gruppenchat sollte erstellt werden.");
        assertEquals("DevTeam", chatroom.getChatroomName());
        assertEquals(3, chatroom.getUsers().size(), "Chatroom sollte drei Teilnehmer enthalten.");
        assertTrue(chatroom.getUsers().containsAll(List.of("bob", "carol", "dave")));
    }

    @Test
    void testUserCannotRegisterTwice() {
        // Erstregistrierung
        boolean firstTry = userManager.registerUser("alice", "alice@mail.com", "pw123");
        assertTrue(firstTry, "Erstregistrierung sollte erfolgreich sein.");

        // Zweitversuch mit gleichem Namen
        boolean secondTry = userManager.registerUser("alice", "alice2@mail.com", "anderepw");
        assertFalse(secondTry, "Zweitregistrierung mit gleichem Namen sollte fehlschlagen.");
    }

    // Utility-Methode zum Zurücksetzen von Singletons
    private void resetSingleton(Class<?> clazz, String fieldName) throws Exception {
        var field = clazz.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(null, null);
    }
}
