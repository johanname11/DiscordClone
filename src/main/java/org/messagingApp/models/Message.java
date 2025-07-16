package org.messagingApp.models;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
/**
 * Represents a chat message with metadata for persistence.
 */
@Document(collection = "messages")

public class Message {

    private static final Logger logger = LoggerFactory.getLogger(Message.class);

    @Id
    private String id;
    private String sender;
    private String content;
    private LocalDateTime timestamp;
    /** Default constructor for frameworks. */
    public Message() {
        logger.info("Neue Message-Instanz erstellt (default Konstruktor)");
    }
    /**
     * @param sender message author
     * @param content message text
     */
    public Message(String sender, String content) {
        this.sender = sender;
        this.content = content;
        this.timestamp = LocalDateTime.now();
        logger.info("Neue Message erstellt von '{}' mit Inhalt '{}'", sender, content);
    }

    /** @return unique id */
    public String getId() { return id; }
    /** @param id set unique id */
    public void setId(String id) { this.id = id; }

    /** @return sender name */
    public String getSender() { return sender; }
    /** @param sender set sender name */
    public void setSender(String sender) { this.sender = sender; logger.debug("Sender set: {}", sender); }

    /** @return message text */
    public String getContent() { return content; }
    /** @param content set message text */
    public void setContent(String content) { this.content = content; logger.debug("Content set: {}", content); }

    /** @return timestamp */
    public LocalDateTime getTimestamp() { return timestamp; }
    /** @param timestamp set timestamp */
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; logger.debug("Timestamp set: {}", timestamp); }
}


