package org.messagingApp;

import org.messagingApp.repositories.UserRepository;
import org.messagingApp.models.User;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
/**
 * Main application class for the Spring Boot messaging service.
 */
@EnableMongoRepositories(basePackages = "org.messagingApp.repositories")

@SpringBootApplication
public class MessagingStompWebsocketApplication {

    /**
     * Entry point for launching the application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(MessagingStompWebsocketApplication.class, args);
    }


}
