package org.messagingApp.controllers;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.models.Chatroom;
import org.messagingApp.repositories.ChatroomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class MongoDBConnectionTest {

    @Autowired
    private ChatroomRepository chatroomRepository;

    private final String testRoomName = "testRoom-" + UUID.randomUUID();

    @AfterEach
    void cleanup() {
        chatroomRepository.findByChatroomName(testRoomName)
                .ifPresent(chatroom -> chatroomRepository.deleteByChatroomId(chatroom.getId()));
    }

    @Test
    public void testSaveAndFindChatroom() {
        Chatroom chatroom = new Chatroom("9999", testRoomName, List.of("user1", "user2"));  // ID als String
        chatroomRepository.save(chatroom);

        Optional<Chatroom> found = chatroomRepository.findByChatroomName(testRoomName);

        assertTrue(found.isPresent(), "Chatroom should be found in DB");
        assertEquals(testRoomName, found.get().getChatroomName());
        assertEquals(List.of("user1", "user2"), found.get().getUsers());
    }
}
