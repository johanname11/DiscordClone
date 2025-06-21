package org.messagingApp.controllers;

import org.junit.jupiter.api.*;
import org.messagingApp.models.Chatroom;
import org.messagingApp.repositories.ChatroomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest  // Kompletten Spring Kontext laden
public class ChatroomRepositoryIntegrationTest {

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:6.0.6");

    @Autowired
    private ChatroomRepository chatroomRepository;

    @BeforeAll
    static void beforeAll() {
        System.setProperty("spring.data.mongodb.uri", mongoDBContainer.getReplicaSetUrl());
    }

    @BeforeEach
    void cleanDB() {
        chatroomRepository.deleteAll();
    }

    @Test
    void testSaveAndFindChatroom() {
        Chatroom room = new Chatroom(1L, "Room1", List.of("user1", "user2"));
        chatroomRepository.save(room);

        Optional<Chatroom> found = chatroomRepository.findByChatroomName("Room1");
        assertThat(found).isPresent();
        assertThat(found.get().getUsers()).contains("user1", "user2");
    }
}
