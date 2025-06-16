package org.messagingApp.models;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Message {

    private static final Logger logger = LoggerFactory.getLogger(Message.class);

    private String sender;
    private String content;
    private LocalDateTime timestamp;

    public Message() {
        logger.info("Neue Message-Instanz erstellt (default Konstruktor)");
    }

    public Message(String sender, String content) {
        this.sender = sender;
        this.content = content;
        this.timestamp = LocalDateTime.now();
        logger.info("Neue Message erstellt von '{}' mit Inhalt '{}'", sender, content);
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getSender() {
        return sender;
    }

    public String getContent() {
        return content;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
        logger.debug("Timestamp gesetzt: {}", timestamp);
    }

    public void setSender(String sender) {
        this.sender = sender;
        logger.debug("Sender gesetzt: {}", sender);
    }

    public void setContent(String content) {
        this.content = content;
        logger.debug("Content gesetzt: {}", content);
    }

}
