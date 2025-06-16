package org.messagingApp.config;
import org.slf4j.Logger;         // Dies ist die SLF4J-API
import org.slf4j.LoggerFactory;  // Dies ist die SLF4J-API
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {


    private static final Logger logger = LoggerFactory.getLogger(WebSocketConfig.class);




  //entry point for websocket config 
  @Override
  public void registerStompEndpoints(StompEndpointRegistry registry) {
    registry.addEndpoint("/ws") // your STOMP endpoint
            .setHandshakeHandler(new CustomHandshakeHandler()) 
            .setAllowedOriginPatterns("*")
            .withSockJS(); // or .withSockJS() if you’re using it
  }

  @Override
  public void configureMessageBroker(MessageBrokerRegistry config) {
    config.setApplicationDestinationPrefixes("/app"); // matches @MessageMapping
    config.enableSimpleBroker("/topic", "/queue");//for group messaging 
    config.setUserDestinationPrefix("/user"); // needed for convertAndSendToUser
  }

}