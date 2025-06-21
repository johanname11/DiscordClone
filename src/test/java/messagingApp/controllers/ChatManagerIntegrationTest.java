package messagingApp.controllers;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.messagingApp.ChatManager;
import org.messagingApp.models.Chatroom;
import org.messagingApp.repositories.ChatroomRepository;
import org.messagingApp.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.AutoConfigureDataMongo;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@AutoConfigureDataMongo
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ChatManagerIntegrationTest {

    private ChatroomRepository chatroomRepository;

    private UserRepository userRepository;

    private ChatManager chatManager;

    @BeforeAll
    void setup() {
        chatroomRepository.deleteAll();
        chatManager = ChatManager.getInstance(chatroomRepository, userRepository);
    }

    @Test
    void testCreateAndFindRoom() {
        chatManager.createRoom("IntegrationRoom", List.of("alice"));
        Chatroom room = chatManager.getRoomByName("IntegrationRoom");
        assertNotNull(room);
        assertEquals("IntegrationRoom", room.getChatroomName());
    }
}

