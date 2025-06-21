package messagingApp.controllers;

import org.junit.jupiter.api.Test;
import org.messagingApp.models.Chatroom;
import org.messagingApp.repositories.ChatroomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class MongoDBConnectionTest {

    @Autowired
    private ChatroomRepository chatroomRepository;

    @Test
    public void testSaveAndFindChatroom() {
        Chatroom chatroom = new Chatroom(100L, "testRoom", List.of("user1", "user2"));
        chatroomRepository.save(chatroom);

        Optional<Chatroom> found = chatroomRepository.findByChatroomName("testRoom");
        assertTrue(found.isPresent());
        assertEquals("testRoom", found.get().getChatroomName());
    }
}
