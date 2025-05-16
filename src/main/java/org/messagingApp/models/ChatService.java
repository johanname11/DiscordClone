package org.messagingApp.models;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
    public class ChatService {

        private final SimpMessagingTemplate messagingTemplate;

        public ChatService(SimpMessagingTemplate messagingTemplate) {
            this.messagingTemplate = messagingTemplate;
        }

        public void sendMessage(DirectMessage message) {
            messagingTemplate.convertAndSendToUser(
                    message.getRecipient(), //username of person
                    "/queue/messages",//logical  channel that our websocket client subsribes to
                    message // ehre comes message
            );
        }
    }


