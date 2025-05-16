package org.messagingApp.models;

public class UserFactory {

        public static User createUser(String username, String email, String password) {
            // Add validation, password hashing, etc. if needed
            return new User(username, email, password);
        }


}
