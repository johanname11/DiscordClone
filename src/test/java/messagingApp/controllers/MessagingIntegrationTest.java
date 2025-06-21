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

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class MessagingIntegrationTest {

    private UserManager userManager;
    private ChatManager chatManager;

    private UserRepository userRepositoryMock;
    private ChatroomRepository chatroomRepositoryMock;

    private String uniqueUsername(String base) {
        return base + "-" + UUID.randomUUID();
    }

    @BeforeEach
    void setup() {
        // Mock-Repositories
        userRepositoryMock = Mockito.mock(UserRepository.class);
        chatroomRepositoryMock = Mockito.mock(ChatroomRepository.class);

        // Singleton-Instanzen initialisieren
        userManager = UserManager.getInstance(userRepositoryMock);
        chatManager = ChatManager.getInstance(chatroomRepositoryMock, userRepositoryMock);
    }

    @Test
    void testFullFlow_UserRegistrationAndChatroomCreation() {
        // Eindeutige Usernamen
        String aliceName = uniqueUsername("alice");
        String bobName = uniqueUsername("bob");

        // Manuelle User-Objekte erstellen
        User alice = new User(aliceName, "alice@example.com", "pw1");
        User bob = new User(bobName, "bob@example.com", "pw2");

        // Repositories vorbereiten
        Mockito.when(userRepositoryMock.findByUsername(aliceName)).thenReturn(Optional.empty());
        Mockito.when(userRepositoryMock.findByUsername(bobName)).thenReturn(Optional.empty());

        Mockito.when(userRepositoryMock.save(Mockito.any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Registrierung
        boolean reg1 = userManager.registerUser(aliceName, "alice@example.com", "pw1");
        boolean reg2 = userManager.registerUser(bobName, "bob@example.com", "pw2");

        assertTrue(reg1);
        assertTrue(reg2);

        // Jetzt müssen wir findByUsername() aktualisieren für getUser(...)
        Mockito.when(userRepositoryMock.findByUsername(aliceName)).thenReturn(Optional.of(alice));
        Mockito.when(userRepositoryMock.findByUsername(bobName)).thenReturn(Optional.of(bob));

        // Nutzer auslesen
        User fetchedAlice = userManager.getUser(aliceName);
        User fetchedBob = userManager.getUser(bobName);

        assertNotNull(fetchedAlice);
        assertNotNull(fetchedBob);

        // Chatroom erstellen
        Chatroom chatroom = chatManager.createDirectChat(List.of(aliceName, bobName));

        assertNotNull(chatroom);
        assertTrue(chatroom.getUsers().contains(aliceName));
        assertTrue(chatroom.getUsers().contains(bobName));
        assertTrue(chatroom.getChatroomName().contains(aliceName));
        assertTrue(chatroom.getChatroomName().contains(bobName));
    }
}
