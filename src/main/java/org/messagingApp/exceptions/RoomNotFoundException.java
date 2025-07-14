package org.messagingApp.exceptions;

public class RoomNotFoundException extends RuntimeException {
    public RoomNotFoundException(String id) {
        super("Room not found: " + id);
    }
}
