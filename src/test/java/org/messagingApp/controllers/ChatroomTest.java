package org.messagingApp.controllers;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.messagingApp.models.Chatroom;
import org.messagingApp.models.Message;

import java.util.Arrays;
import java.util.List;

public class ChatroomTest {

    private Chatroom chatroom;
    private Message message1;
    private Message message2;

    @BeforeEach
    void setUp() {
        chatroom = new Chatroom("1", "TestRoom", Arrays.asList("alice", "bob"));  // ID als String
        message1 = new Message("alice", "Hello");
        message2 = new Message("bob", "Hi there");
    }

    @Test
    void testAddAndRemoveMessage() {
        chatroom.addMessage(message1);
        chatroom.addMessage(message2);

        List<Message> messages = chatroom.getMessages();
        assertEquals(2, messages.size());
        assertTrue(messages.contains(message1));
        assertTrue(messages.contains(message2));

        chatroom.removeMessage(message1);
        messages = chatroom.getMessages();
        assertEquals(1, messages.size());
        assertFalse(messages.contains(message1));
    }

    @Test
    void testAddUser_newUser() {
        chatroom.addUser("charlie");
        List<String> users = chatroom.getUsers();
        assertEquals(3, users.size());
        assertTrue(users.contains("charlie"));
    }

    @Test
    void testAddUser_existingUser() {
        int before = chatroom.getUsers().size();
        chatroom.addUser("alice");  // alice ist schon drin
        int after = chatroom.getUsers().size();
        assertEquals(before, after); // keine Verdopplung
    }

    @Test
    void testRemoveUser_existingUser() {
        chatroom.removeUser("bob");
        List<String> users = chatroom.getUsers();
        assertEquals(1, users.size());
        assertFalse(users.contains("bob"));
    }

    @Test
    void testRemoveUser_nonExistingUser() {
        int before = chatroom.getUsers().size();
        chatroom.removeUser("nonexistent");
        int after = chatroom.getUsers().size();
        assertEquals(before, after); // keine Veränderung
    }

    @Test
    void testIsGroup() {
        // Aktuell 2 Nutzer → false
        assertFalse(chatroom.isGroup());

        chatroom.addUser("charlie");
        // Jetzt 3 Nutzer → true
        assertTrue(chatroom.isGroup());
    }

    @Test
    void testGetters() {
        assertEquals("1", chatroom.getId());  // String statt Long
        assertEquals("TestRoom", chatroom.getChatroomName());

        List<String> users = chatroom.getUsers();
        assertEquals(2, users.size());
        assertTrue(users.containsAll(Arrays.asList("alice", "bob")));

        List<Message> messages = chatroom.getMessages();
        assertTrue(messages.isEmpty());
    }
}
