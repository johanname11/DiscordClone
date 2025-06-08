package org.messagingApp.models;

import java.util.ArrayList;
import java.util.List;

public class Chatroom {

    private final long chatroomId; // Long für Konsistenz
    private final String chatroomName;
    private final List<String> users;
    private final List<Message> messages;

    public Chatroom(String chatroomName, List<String> usernames) {
        this.chatroomId = (long) (Math.random() * 10000); // Achtung: Nur temporär!
        this.chatroomName = chatroomName;
        this.users = new ArrayList<>(usernames);
        this.messages = new ArrayList<>();
        this.addMessage(new Message("ghost", "Welcome to " + chatroomName + "!"));
    }

    public void addMessage(Message message) {
        messages.add(message);
    }

    public void addUser(String username) {
        if (!users.contains(username)) {
            users.add(username);
        }
    }

    public void removeUser(String username) {
        users.remove(username);
    }

    public List<String> getUsers() {
        return users;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public long getId() {
        return chatroomId;
    }

    public String getChatroomName() {
        return chatroomName;
    }

    public boolean isGroup() {
        return users.size() > 2;
    }
}
