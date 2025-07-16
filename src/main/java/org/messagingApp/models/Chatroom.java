package org.messagingApp.models;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Represents a chatroom stored in MongoDB, with ID, name, participants, and messages.
 */
@Document(collection = "Chatroom")
public class Chatroom {

    private static final Logger logger = LoggerFactory.getLogger(Chatroom.class);

    @Id
    private String id;
    private final String chatroomId; // Long für Konsistenz
    private final String chatroomName;
    private final List<String> users;
    private List<Message> messages;

    /**
     * Initializes chatroom with given ID, name, and participants.
     * Messages list starts empty.
     *
     * @param id unique DB identifier
     * @param chatroomName display name
     * @param users initial participants
     */
    public Chatroom(String id, String chatroomName, List<String> users) {
        this.chatroomId = id;
        this.chatroomName = chatroomName;
        this.users = new ArrayList<>(users);
        this.messages = new ArrayList<>();
        logger.info("Chatroom '{}' (ID: {}) created with users: {}", chatroomName, id, users);
    }


    /**
     * Adds a message to the chatroom.
     *
     * @param message the message to add
     */
    public void addMessage(Message message) {
        if (messages == null) {
            messages = new ArrayList<>();
        }
        messages.add(message);
        logger.info("Message added to chatroom '{}': {}: {}", chatroomName, message.getSender(), message.getContent());
    }
    /**
     * Removes a message from the chatroom.
     *
     * @param message the message to remove
     */
    public void removeMessage(Message message) {
        messages.remove(message);
        logger.info("Message removed from chatroom '{}': {}: {}", chatroomName, message.getSender(), message.getContent());
    }
    /**
     * Adds a user if not already in chatroom.
     *
     * @param username the user to add
     */
    public void addUser(String username) {
        if (!users.contains(username)) {
            users.add(username);
            logger.info("User '{}' added to chatroom '{}'", username, chatroomName);
        } else {
            logger.warn("User '{}' already in chatroom '{}'", username, chatroomName);
        }
    }

    /**
     * Removes a user from chatroom.
     *
     * @param username the user to remove
     */
    public void removeUser(String username) {
        if (users.remove(username)) {
            logger.info("User '{}' removed from chatroom '{}'", username, chatroomName);
        } else {
            logger.warn("User '{}' not found in chatroom '{}'", username, chatroomName);
        }
    }

    /** @return participants list */
    public List<String> getUsers() { return users; }
    /** @return messages list */
    public List<Message> getMessages() { return messages; }
    /** @return chatroom ID */
    public String getId() { return chatroomId; }
    /** @return chatroom name */
    public String getChatroomName() { return chatroomName; }
    /** @return true if group chat (>2 users) */
    public boolean isGroup() { return users.size() > 2; }
}
