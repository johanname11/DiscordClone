package org.messagingApp.controllers;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.messagingApp.models.Message;

public class MessageTest {
    @Test
    void testConstructorSetsFieldsAndTimestamp() {
        String sender = "alice";
        String content = "Hello World";

        Message msg = new Message(sender, content);

        assertEquals(sender, msg.getSender());
        assertEquals(content, msg.getContent());
        assertNotNull(msg.getTimestamp());

        // Timestamp sollte ungefähr "jetzt" sein (innerhalb von 1 Sekunde)
        assertTrue(msg.getTimestamp().isBefore(LocalDateTime.now().plusSeconds(1)));
        assertTrue(msg.getTimestamp().isAfter(LocalDateTime.now().minusSeconds(1)));
    }

    @Test
    void testSettersAndGetters() {
        Message msg = new Message();

        LocalDateTime now = LocalDateTime.of(2025, 6, 17, 15, 30);
        msg.setTimestamp(now);
        msg.setSender("bob");
        msg.setContent("Test message");

        assertEquals(now, msg.getTimestamp());
        assertEquals("bob", msg.getSender());
        assertEquals("Test message", msg.getContent());
    }
}
