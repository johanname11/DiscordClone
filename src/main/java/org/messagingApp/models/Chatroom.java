package org.messagingApp.models;
import java.util.ArrayList;
import java.util.List;

public class Chatroom {

    private Integer chatroomId; //ID to make rooms unique, thus allowing duplicate names
    private String chatroomName;
    private List<String> users;
    private List<Message> messages;

    public Chatroom(String chatroomName, List<User> users) {
        this.chatroomId = (int) (Math.random() * 10000); //replace with a proper ID generation strategy
        this.chatroomName = chatroomName;
        this.users = new ArrayList<String>();
        this.users.addAll(users.stream().map(User::getUsername).toList());
        this.messages = new ArrayList<Message>();
        this.addMessage(new Message("ghost", "Welcome to " + chatroomName + "!")); //adds welcome message
    }

    public void addMessage(Message message) { //adds message to chatroom
        messages.add(message);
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

    public List<String> getUsers() {
        return users;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public Integer getId(){
        return chatroomId;
    }

    public String getChatroomName(){
        return chatroomName;
    }
}
