package org.messagingApp.repositories;

import org.messagingApp.models.Chatroom;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
/**
 * Repository interface for CRUD operations on Chatroom entities.
 */
@Repository
public interface ChatroomRepository extends MongoRepository<Chatroom, String> {

    /**
     * Finds a chatroom by its name.
     *
     * @param chatroomName the human-readable name of the chatroom
     * @return optional containing the Chatroom if found
     */
    Optional<Chatroom> findByChatroomName(String chatroomName);
    /**
     * Finds a chatroom by its unique identifier.
     *
     * @param chatroomId the unique ID of the chatroom
     * @return optional containing the Chatroom if found
     */
    Optional<Chatroom> findByChatroomId(String chatroomId);  // <-- Hier suchen wir nach deinem long chatroomId


    /**
     * Deletes a chatroom by its unique identifier.
     *
     * @param chatroomId the ID of the chatroom to delete
     */
    void deleteByChatroomId(String chatroomId);

}


