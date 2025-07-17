package org.messagingApp.models;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

public class ChatroomTest {

    private Chatroom chatroom;
    private Message message1;
    private Message message2;

    @BeforeEach
    void setUp() {
        // ID is now a String
        chatroom = new Chatroom("1", "TestRoom", List.of("alice", "bob"));
        message1 = new Message("alice", "Hello");
        message2 = new Message("bob", "Hi there");
    }

    @Test
    void testAddAndRemoveMessage() {
        // initial state
        assertTrue(chatroom.getMessages().isEmpty(), "Should start with no messages");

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
        chatroom.addUser("alice");  // already present
        assertEquals(before, chatroom.getUsers().size(), "Should not add duplicate");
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
        assertEquals(before, chatroom.getUsers().size(), "No change when user not present");
    }

    @Test
    void testIsGroup() {
        assertFalse(chatroom.isGroup(), "2 users → not a group");
        chatroom.addUser("charlie");
        assertTrue(chatroom.isGroup(), "3 users → is a group");
    }

    @Test
    void testGetters() {
        assertEquals("1", chatroom.getId());
        assertEquals("TestRoom", chatroom.getChatroomName());

        List<String> users = chatroom.getUsers();
        assertEquals(2, users.size());
        assertTrue(users.containsAll(List.of("alice", "bob")));

        assertTrue(chatroom.getMessages().isEmpty(), "No messages initially");
    }
}
