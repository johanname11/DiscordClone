package org.messagingApp.repositories;
import org.messagingApp.models.User;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

//schnittsetell für db operationen
public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByUsername(String username);
    List<User> findByUsernameContainingIgnoreCase(String query);

}
