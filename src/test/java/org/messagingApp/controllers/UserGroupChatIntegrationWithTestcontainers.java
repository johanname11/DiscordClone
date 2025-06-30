package org.messagingApp.controllers;

import org.junit.jupiter.api.*;
import org.messagingApp.ChatManager;
import org.messagingApp.UserManager;
import org.messagingApp.models.Chatroom;
import org.messagingApp.models.User;
import org.messagingApp.repositories.ChatroomRepository;
import org.messagingApp.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
public class UserGroupChatIntegrationWithTestcontainers {

    // Testcontainers MongoDB-Container (wird vor den Tests automatisch gestartet)
    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:6.0.6");

    // Dynamisches Setzen der MongoDB-URI für Spring Boot
    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
    }

    @Autowired
    private UserManager userManager;

    @Autowired
    private ChatManager chatManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChatroomRepository chatroomRepository;

    @BeforeEach
    void setup() {
        chatroomRepository.deleteAll();
        userRepository.deleteAll();
    }

    @AfterEach
    void cleanup() {
        chatroomRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void testGroupChatWithMultipleRegisteredUsers() {
        assertTrue(userManager.registerUser("bob", "bob@mail.com", "pass1"));
        assertTrue(userManager.registerUser("carol", "carol@mail.com", "pass2"));
        assertTrue(userManager.registerUser("dave", "dave@mail.com", "pass3"));

        User bob = userManager.getUser("bob");
        User carol = userManager.getUser("carol");
        User dave = userManager.getUser("dave");

        assertNotNull(bob);
        assertNotNull(carol);
        assertNotNull(dave);

        Chatroom groupChat = chatManager.createRoom("StudyGroup", List.of("bob", "carol", "dave"));
        assertNotNull(groupChat);
        assertEquals("StudyGroup", groupChat.getChatroomName());
        assertTrue(groupChat.getUsers().containsAll(List.of("bob", "carol", "dave")));

        Optional<Chatroom> foundGroup = chatroomRepository.findByChatroomName("StudyGroup");
        assertTrue(foundGroup.isPresent());

        List<Chatroom> bobsChats = chatManager.getAllChatsForUser("bob");
        assertTrue(bobsChats.stream().anyMatch(chat -> chat.getChatroomName().equals("StudyGroup")));
    }
}
