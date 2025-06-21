package messagingApp.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.ChatManager;
import org.messagingApp.UserManager;
import org.messagingApp.repositories.ChatroomRepository;
import org.messagingApp.repositories.UserRepository;
import org.messagingApp.models.Chatroom;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserGroupChatIntegration {

    private UserManager userManager;
    private ChatManager chatManager;

    private UserRepository mockUserRepository;
    private ChatroomRepository mockChatroomRepository;

    @BeforeEach
    void setup() throws Exception {
        // Mocks anlegen
        mockUserRepository = mock(UserRepository.class);
        mockChatroomRepository = mock(ChatroomRepository.class);

        // Singletons zurücksetzen (private static instance Felder)
        resetSingleton(UserManager.class, "instance");
        resetSingleton(ChatManager.class, "instance");

        // Singletons mit Mocks initialisieren
        userManager = UserManager.getInstance(mockUserRepository);
        chatManager = ChatManager.getInstance(mockChatroomRepository, mockUserRepository);
    }

    @Test
    void testGroupChatWithMultipleRegisteredUsers() {
        // Beispielhafte Registrierung (hier müsste ggf. UserRepository Verhalten definiert werden, wenn nötig)

        // Einfachheitshalber UserManager Methoden ohne Mock-Setup, falls sie intern UserRepository nutzen, ggf. anpassen.

        assertTrue(userManager.registerUser("bob", "bob@mail.com", "pass1"));
        assertTrue(userManager.registerUser("carol", "carol@mail.com", "pass2"));
        assertTrue(userManager.registerUser("dave", "dave@mail.com", "pass3"));

        assertNotNull(userManager.getUser("bob"));
        assertNotNull(userManager.getUser("carol"));
        assertNotNull(userManager.getUser("dave"));

        int chatroomId = chatManager.createRoom("DevTeam", List.of("bob", "carol", "dave"));
        Chatroom chatroom = chatManager.getRoomById(chatroomId);

        assertNotNull(chatroom);
        assertEquals("DevTeam", chatroom.getChatroomName());
        assertEquals(3, chatroom.getUsers().size());
        assertTrue(chatroom.getUsers().containsAll(List.of("bob", "carol", "dave")));
    }

    @Test
    void testUserCannotRegisterTwice() {
        assertTrue(userManager.registerUser("alice", "alice@mail.com", "pw123"));
        assertFalse(userManager.registerUser("alice", "alice2@mail.com", "anderepw"));
    }

    private void resetSingleton(Class<?> clazz, String fieldName) throws Exception {
        Field field = clazz.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(null, null);
    }
}
