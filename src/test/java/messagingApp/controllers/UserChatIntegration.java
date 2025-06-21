package messagingApp.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.ChatManager;
import org.messagingApp.UserManager;
import org.messagingApp.models.Chatroom;
import org.messagingApp.models.User;
import org.messagingApp.repositories.ChatroomRepository;
import org.messagingApp.repositories.UserRepository;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UserChatIntegration {

    private UserManager userManager;
    private ChatManager chatManager;

    private UserRepository userRepositoryMock;
    private ChatroomRepository chatroomRepositoryMock;

    @BeforeEach
    void setup() throws Exception {
        // Mock-Repositories erzeugen
        userRepositoryMock = Mockito.mock(UserRepository.class);
        chatroomRepositoryMock = Mockito.mock(ChatroomRepository.class);

        // Singletons zurücksetzen
        resetSingleton(UserManager.class, "instance");
        resetSingleton(ChatManager.class, "instance");

        // Instanzen initialisieren mit Mocks
        userManager = UserManager.getInstance(userRepositoryMock);
        chatManager = ChatManager.getInstance(chatroomRepositoryMock, userRepositoryMock);
    }

    @Test
    void testRegisterUserAndCreateChatroom() {
        // Simuliere Registrierung (nur im Speicher, da Mocks)
        boolean success = userManager.registerUser("alice", "alice@example.com", "password123");
        assertTrue(success);

        User alice = userManager.getUser("alice");
        assertNotNull(alice);

        Chatroom chatroom = chatManager.createDirectChat(List.of("alice", "testUser1"));
        assertNotNull(chatroom);
        assertTrue(chatroom.getUsers().contains("alice"));
        assertTrue(chatroom.getUsers().contains("testUser1"));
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

    // Utility-Methode zum Zurücksetzen von Singletons
    private void resetSingleton(Class<?> clazz, String fieldName) throws Exception {
        Field instance = clazz.getDeclaredField(fieldName);
        instance.setAccessible(true);
        instance.set(null, null);
    }
}
