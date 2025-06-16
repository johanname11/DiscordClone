package org.messagingApp.models;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);

    private final SimpMessagingTemplate messagingTemplate;

    public ChatService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
        logger.info("ChatService initialized");
    }

    // the service is for overtaking the message
    /*
    public void sendMessage(Message message) {
        logger.info("Sending message from '{}' to '{}': {}", 
                    message.getSender(), message.getRecipient(), message.getContent());

        messagingTemplate.convertAndSendToUser(
                message.getRecipient(), // username of person
                "/queue/messages", // logical channel that our websocket client subscribes to --> endpoint
                message // here comes message
        );

        logger.info("Message sent successfully");
    }
    */
}
