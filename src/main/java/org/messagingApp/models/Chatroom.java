package org.messagingApp.models;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "Chatroom")
public class Chatroom {

    private static final Logger logger = LoggerFactory.getLogger(Chatroom.class);

    @Id
    private String id;
    private final String chatroomId; // Long für Konsistenz
    private final String chatroomName;
    private final List<String> users;
    private List<Message> messages;

    public Chatroom(String id, String chatroomName, List<String> users) {
        this.chatroomId = id;
        this.chatroomName = chatroomName;
        this.users = new ArrayList<>(users);
        this.messages = new ArrayList<>();
        logger.info("Chatroom '{}' (ID: {}) created with users: {}", chatroomName, id, users);
    }

    public void addMessage(Message message) {
        if (messages == null) {
            messages = new ArrayList<>();
        }
        messages.add(message);
        logger.info("Message added to chatroom '{}': {}: {}", chatroomName, message.getSender(), message.getContent());
    }

    public void removeMessage(Message message) {
        messages.remove(message);
        logger.info("Message removed from chatroom '{}': {}: {}", chatroomName, message.getSender(), message.getContent());
    }
    public void addUser(String username) {
        if (!users.contains(username)) {
            users.add(username);
            logger.info("User '{}' added to chatroom '{}'", username, chatroomName);
        } else {
            logger.warn("User '{}' already in chatroom '{}'", username, chatroomName);
        }
    }

    public void removeUser(String username) {
        if (users.remove(username)) {
            logger.info("User '{}' removed from chatroom '{}'", username, chatroomName);
        } else {
            logger.warn("User '{}' not found in chatroom '{}'", username, chatroomName);
        }
    }

    public List<String> getUsers() {
        return users;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public String getId() {
        return chatroomId;
    }

    public String getChatroomName() {
        return chatroomName;
    }

    public boolean isGroup() {
        return users.size() > 2;
    }
}
