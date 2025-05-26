package org.messagingApp.models;
import java.util.ArrayList;
import java.util.List;

public class Chatroom {

    private Integer chatroomId; //ID to make rooms unique, thus allowing duplicate names
    private String chatroomName;
    private List<String> users;
    private List<String> messages;
    private boolean gameActive;

    public Chatroom(String chatroomName) {
        this.chatroomName = chatroomName;
        users = new ArrayList<>(); //list of users that are in a specific chatroom instance
        messages = new ArrayList<>();
        gameActive = false;
    }

    public void addUser(String username) { //if user is not in group,they are added
        if (!users.contains(username)) {
            users.add(username);
        }
    }

    public void removeUser(String username) { //checks if user is in group and removes them
        if (users.contains(username)) {
            users.remove(username);
        }
    }

    public void sendMessage(String username, String message) { //checks if user is in chat and appends message to messages
        if (users.contains(username)) {
            String formattedMessage = username + ": " + message;
            messages.add(formattedMessage);
        }
    }

    public void startGame() { //there is currently no need for this, reserved for future game implementation
        if (!gameActive) {
            gameActive = true;
        }
    }

    public void quitGame() { //there is currently no need for this, reserved for future game implementation
        if (gameActive) {
            gameActive = false;
        }
    }

    public void endChat() { //removes users,messages and sets game state to false
        users.clear();
        messages.clear();
        gameActive = false;
    }

    public List<String> getUsers() {
        return users;
    }

    public List<String> getMessages() {
        return messages;
    }

    public Integer getChatroomId(){
        return chatroomId;
    }

    public String getChatroomName(){
        return chatroomName;
    }

    public boolean isGameActive() {
        return gameActive;
    }
}
