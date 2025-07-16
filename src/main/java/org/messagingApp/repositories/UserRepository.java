package org.messagingApp.repositories;
import org.messagingApp.models.User;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
/**
 * Repository interface for CRUD operations on User entities.
 */
public interface UserRepository extends MongoRepository<User, String> {


    /**
     * Looks up a user by exact username.
     *
     * @param username login name to search for
     * @return optional containing the User if present
     */
    Optional<User> findByUsername(String username);

    /**
     * Searches for users whose usernames contain the given query, case-insensitive.
     *
     * @param query substring to search within usernames
     * @return list of matching User entities
     */
    List<User> findByUsernameContainingIgnoreCase(String query);

}
