package org.messagingApp.models;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;



@Document(collection = "users")

public class User {

    private static final Logger logger = LoggerFactory.getLogger(User.class);

    @Id
    private String id;// for mongo db uniqueness
    private String username;
    private String email;
    private String password;
    public User() {} // <- Wichtig für Deserialisierung aus DB

    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
        logger.info("Neuer User erstellt: username='{}', email='{}'", username, email);
    }
    // Getter/Setter für id:
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        logger.debug("Username geändert von '{}' zu '{}'", this.username, username);
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        logger.debug("Email geändert von '{}' zu '{}'", this.email, email);
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        logger.debug("Passwort geändert für User '{}'", username);
        this.password = password;
    }

}
